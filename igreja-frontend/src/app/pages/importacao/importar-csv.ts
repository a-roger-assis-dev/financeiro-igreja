import { Component, inject, output, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { firstValueFrom } from 'rxjs';
import { DizimoService, OfertaService } from '../../core/lancamento.service';
import { MembroService } from '../../core/membro.service';
import {
  FormaPagamento,
  Membro,
  TipoOferta,
  mensagemErro,
} from '../../core/models';

type TipoRegistro = 'DIZIMO' | 'OFERTA';

interface LinhaImportacao {
  numero: number;
  nome: string;
  valor: number;
  formaPagamento: FormaPagamento;
  data: string; // ISO yyyy-MM-dd
  tipoRegistro: TipoRegistro;
  tipoOferta?: TipoOferta;
  membroId?: number;
  /** placeholder que será renomeado, quando o nome ainda não é membro real */
  renomearDe?: string;
  erro?: string;
}

const semAcento = (t: string): string =>
  t.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase().trim();

const chaveNome = (t: string): string => semAcento(t).replace(/\s+/g, ' ');

/** Parser CSV simples: aceita , ou ; como delimitador e campos entre aspas. */
function parseCsv(texto: string): string[][] {
  const primeira = texto.split(/\r?\n/)[0] ?? '';
  const delim = primeira.includes(';') && !primeira.includes(',') ? ';' : ',';
  const linhas: string[][] = [];
  let linha: string[] = [];
  let campo = '';
  let aspas = false;
  for (let i = 0; i < texto.length; i++) {
    const c = texto[i];
    if (aspas) {
      if (c === '"') {
        if (texto[i + 1] === '"') {
          campo += '"';
          i++;
        } else {
          aspas = false;
        }
      } else {
        campo += c;
      }
    } else if (c === '"') {
      aspas = true;
    } else if (c === delim) {
      linha.push(campo);
      campo = '';
    } else if (c === '\n' || c === '\r') {
      if (c === '\r' && texto[i + 1] === '\n') i++;
      linha.push(campo);
      campo = '';
      if (linha.some((v) => v.trim() !== '')) linhas.push(linha);
      linha = [];
    } else {
      campo += c;
    }
  }
  linha.push(campo);
  if (linha.some((v) => v.trim() !== '')) linhas.push(linha);
  return linhas;
}

function parseForma(valor: string): FormaPagamento | null {
  const v = semAcento(valor ?? '');
  if (v.startsWith('pix')) return 'PIX';
  if (v.startsWith('dinheiro') || v === 'din') return 'DINHEIRO';
  return null;
}

function parseValor(valor: string): number {
  let v = (valor ?? '').replace(/R\$\s*/gi, '').trim();
  if (v.includes(',') && v.includes('.')) v = v.replace(/\./g, '').replace(',', '.');
  else if (v.includes(',')) v = v.replace(',', '.');
  const n = Number(v);
  return Number.isFinite(n) ? n : NaN;
}

function parseData(valor: string): string | null {
  const v = (valor ?? '').trim();
  const iso = /^(\d{4})-(\d{2})-(\d{2})$/.exec(v);
  if (iso) return v;
  const br = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(v);
  if (br) return `${br[3]}-${br[2]}-${br[1]}`;
  return null;
}

function parseTipoOferta(valor: string | undefined): TipoOferta | null {
  const v = semAcento(valor ?? '').replace(/[^a-z]/g, '');
  if (!v) return null;
  if (v === 'missionaria' || v === 'missoes') return 'MISSIONARIA';
  if (v === 'escolabiblicadominical' || v === 'ebd') return 'ESCOLA_BIBLICA_DOMINICAL';
  if (v === 'assistenciasocial') return 'ASSISTENCIA_SOCIAL';
  if (v === 'alcada') return 'ALCADA';
  if (v === 'usointernocongregacao') return 'USO_INTERNO_CONGREGACAO';
  return null;
}

@Component({
  selector: 'app-importar-csv',
  imports: [CommonModule],
  templateUrl: './importar-csv.html',
})
export class ImportarCsvComponent {
  private readonly membroService = inject(MembroService);
  private readonly dizimoService = inject(DizimoService);
  private readonly ofertaService = inject(OfertaService);

  /** Avisa a página pai para recarregar a lista após importar. */
  readonly importado = output<void>();

  linhas = signal<LinhaImportacao[]>([]);
  fechado = signal(true); // abre fechada; o botão "Importar CSV" abre sob demanda
  importando = signal(false);
  resultado = signal('');
  erroGeral = signal('');

  fechar(): void {
    this.fechado.set(true);
  }

  get temErros(): boolean {
    return this.linhas().some((l) => !!l.erro);
  }

  get totalDizimos(): number {
    return this.linhas().filter((l) => !l.erro && l.tipoRegistro === 'DIZIMO').length;
  }

  get totalOfertas(): number {
    return this.linhas().filter((l) => !l.erro && l.tipoRegistro === 'OFERTA').length;
  }

  get nomesNovos(): number {
    return new Set(
      this.linhas().filter((l) => !l.erro && l.renomearDe).map((l) => chaveNome(l.nome)),
    ).size;
  }

  async aoSelecionarArquivo(evento: Event): Promise<void> {
    const input = evento.target as HTMLInputElement;
    const arquivo = input.files?.[0];
    this.linhas.set([]);
    this.resultado.set('');
    this.erroGeral.set('');
    if (!arquivo) return;
    try {
      const texto = await arquivo.text();
      await this.montarPrevia(texto);
    } catch (err) {
      this.erroGeral.set('Erro ao ler o CSV: ' + mensagemErro(err));
    }
  }

  private async montarPrevia(texto: string): Promise<void> {
    const brutas = parseCsv(texto);
    if (brutas.length < 2) {
      this.erroGeral.set('CSV sem linhas de dados (cabeçalho + ao menos 1 linha).');
      return;
    }
    const cab = brutas[0].map((c) => semAcento(c).replace(/[^a-z]/g, ''));
    const idx = (nome: string): number => cab.indexOf(nome);
    const iNome = idx('nome');
    const iValor = idx('valor');
    const iForma = idx('formapagamento');
    const iData = idx('data');
    const iTipoReg = idx('tiporegistro');
    const iTipoOferta = idx('tipooferta');
    if (iNome < 0 || iValor < 0 || iForma < 0 || iData < 0) {
      this.erroGeral.set('Cabeçalho inválido. Esperado: nome,valor,formaPagamento,data,tipoRegistro,tipoOferta');
      return;
    }

    const membros = await firstValueFrom(this.membroService.listar());
    const reais = new Map<string, Membro>();
    const placeholders: Membro[] = [];
    for (const m of membros) {
      if (m.nome.trim().toLowerCase().startsWith('a cadastrar')) {
        placeholders.push(m);
      } else {
        reais.set(chaveNome(m.nome), m);
      }
    }
    placeholders.sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR'));
    const atribuidos = new Map<string, Membro>(); // chave do nome -> membro (real ou placeholder renomeado)
    let proximoPlaceholder = 0;

    const linhas: LinhaImportacao[] = brutas.slice(1).map((cols, i) => {
      const numero = i + 2;
      const nome = (cols[iNome] ?? '').trim();
      const erroBase: LinhaImportacao = {
        numero,
        nome,
        valor: NaN,
        formaPagamento: 'PIX',
        data: '',
        tipoRegistro: 'DIZIMO',
      };
      if (!nome) return { ...erroBase, erro: 'Nome vazio' };
      const valor = parseValor(cols[iValor] ?? '');
      if (!Number.isFinite(valor) || valor <= 0) return { ...erroBase, erro: `Valor inválido: "${cols[iValor] ?? ''}"` };
      const forma = parseForma(cols[iForma] ?? '');
      if (!forma) return { ...erroBase, erro: `Forma inválida: "${cols[iForma] ?? ''}" (use PIX ou DINHEIRO)` };
      const data = parseData(cols[iData] ?? '');
      if (!data) return { ...erroBase, erro: `Data inválida: "${cols[iData] ?? ''}" (use 2026-12-01 ou 01/12/2026)` };

      const regTxt = semAcento(iTipoReg >= 0 ? (cols[iTipoReg] ?? '') : '');
      let tipoRegistro: TipoRegistro;
      if (regTxt.startsWith('oferta')) tipoRegistro = 'OFERTA';
      else tipoRegistro = 'DIZIMO';

      let tipoOferta: TipoOferta | undefined;
      if (tipoRegistro === 'OFERTA') {
        const t = parseTipoOferta(iTipoOferta >= 0 ? cols[iTipoOferta] : undefined);
        if (!t) {
          return {
            ...erroBase, valor, formaPagamento: forma, data, tipoRegistro,
            erro: 'Oferta sem tipoOferta válido (MISSIONARIA, ESCOLA_BIBLICA_DOMINICAL, ASSISTENCIA_SOCIAL, ALCADA ou USO_INTERNO_CONGREGACAO)',
          };
        }
        tipoOferta = t;
      }

      const chave = chaveNome(nome);
      let membro = atribuidos.get(chave) ?? reais.get(chave);
      let renomearDe: string | undefined;
      if (!membro) {
        const placeholder = placeholders[proximoPlaceholder++];
        if (!placeholder) {
          return { ...erroBase, valor, formaPagamento: forma, data, tipoRegistro, tipoOferta, erro: 'Sem membro "A cadastrar" disponível para renomear' };
        }
        renomearDe = placeholder.nome;
        membro = placeholder;
        atribuidos.set(chave, placeholder);
      } else {
        atribuidos.set(chave, membro);
      }

      return {
        numero, nome, valor, formaPagamento: forma, data, tipoRegistro, tipoOferta,
        membroId: membro.id, renomearDe,
      };
    });

    this.linhas.set(linhas);
  }

  async importar(): Promise<void> {
    const linhas = this.linhas().filter((l) => !l.erro);
    if (linhas.length === 0 || this.temErros) return;
    this.importando.set(true);
    this.erroGeral.set('');
    try {
      // 1) Renomear placeholders dos nomes novos (uma vez por nome)
      const membros = await firstValueFrom(this.membroService.listar());
      const porId = new Map(membros.map((m) => [m.id, m]));
      const renomeados = new Set<string>();
      for (const linha of linhas) {
        if (!linha.renomearDe || linha.membroId === undefined) continue;
        const chave = chaveNome(linha.nome);
        if (renomeados.has(chave)) continue;
        renomeados.add(chave);
        const atual = porId.get(linha.membroId);
        if (!atual) throw new Error(`Membro placeholder ${linha.membroId} não encontrado`);
        await firstValueFrom(this.membroService.atualizar(atual.id, {
          nome: linha.nome,
          email: atual.email,
          cpf: atual.cpf,
          telefone: atual.telefone,
          dataNascimento: atual.dataNascimento ?? '',
          dataCasamento: atual.dataCasamento ?? null,
          cargo: atual.cargo ?? 'MEMBRO',
        }));
      }

      // 2) Lançar dízimos/ofertas linha a linha
      let feitos = 0;
      for (const linha of linhas) {
        if (linha.membroId === undefined) continue;
        if (linha.tipoRegistro === 'DIZIMO') {
          await firstValueFrom(this.dizimoService.cadastrar({
            membroId: linha.membroId, valor: linha.valor,
            formaPagamento: linha.formaPagamento, data: linha.data,
          }));
        } else {
          await firstValueFrom(this.ofertaService.cadastrar({
            membroId: linha.membroId, tipo: linha.tipoOferta, valor: linha.valor,
            formaPagamento: linha.formaPagamento, data: linha.data,
          }));
        }
        feitos++;
      }
      this.resultado.set(
        `Importação concluída: ${feitos} lançamento(s) — ${this.totalDizimos} dízimo(s) e ${this.totalOfertas} oferta(s); ` +
        `${this.nomesNovos} membro(s) novo(s) (placeholder renomeado).`,
      );
      this.linhas.set([]);
      this.importado.emit();
    } catch (err) {
      this.erroGeral.set('Erro durante a importação (linhas já lançadas antes do erro permanecem): ' + mensagemErro(err));
      this.importado.emit();
    } finally {
      this.importando.set(false);
    }
  }
}
