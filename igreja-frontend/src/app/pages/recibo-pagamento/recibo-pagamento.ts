import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ReciboService } from '../../core/recibo.service';
import { Recibo, hojeIso, mensagemErro } from '../../core/models';

const UNIDADES = ['', 'um', 'dois', 'três', 'quatro', 'cinco', 'seis', 'sete', 'oito', 'nove'];
const DEZENA_ESPECIAL = ['dez', 'onze', 'doze', 'treze', 'quatorze', 'quinze', 'dezesseis', 'dezessete', 'dezoito', 'dezenove'];
const DEZENAS = ['', '', 'vinte', 'trinta', 'quarenta', 'cinquenta', 'sessenta', 'setenta', 'oitenta', 'noventa'];
const CENTENAS = ['', 'cento', 'duzentos', 'trezentos', 'quatrocentos', 'quinhentos', 'seiscentos', 'setecentos', 'oitocentos', 'novecentos'];

/** Três dígitos (0–999) por extenso, ex.: 150 -> "cento e cinquenta". */
function grupoPorExtenso(n: number): string {
  if (n === 100) return 'cem';
  const partes: string[] = [];
  const centenas = Math.floor(n / 100);
  const resto = n % 100;
  if (centenas) partes.push(CENTENAS[centenas]);
  if (resto >= 10 && resto < 20) {
    partes.push(DEZENA_ESPECIAL[resto - 10]);
  } else {
    if (resto >= 20) partes.push(DEZENAS[Math.floor(resto / 10)]);
    const unidades = resto % 10;
    if (unidades) partes.push(UNIDADES[unidades]);
  }
  return partes.join(' e ');
}

/** Valor em R$ por extenso (reais + centavos), para preencher a quantia do recibo automaticamente. */
export function valorPorExtenso(valor: number): string {
  if (!valor || valor <= 0) return '';
  const centavosTotal = Math.round(valor * 100);
  const reais = Math.floor(centavosTotal / 100);
  const centavos = centavosTotal % 100;
  const partes: string[] = [];

  if (reais > 0) {
    const milhar = Math.floor(reais / 1000) % 1000;
    const milhoes = Math.floor(reais / 1000000);
    const grupos: string[] = [];
    if (milhoes) grupos.push(grupoPorExtenso(milhoes) + (milhoes === 1 ? ' milhão' : ' milhões'));
    if (milhar) grupos.push(grupoPorExtenso(milhar) + ' mil');
    const resto = reais % 1000;
    if (resto) grupos.push(grupoPorExtenso(resto));
    const extensoReais = grupos.join(', ');
    partes.push(extensoReais + (reais === 1 ? ' real' : ' reais'));
  }
  if (centavos > 0) {
    partes.push(grupoPorExtenso(centavos) + (centavos === 1 ? ' centavo' : ' centavos'));
  }
  // Cada palavra com a primeira letra maiuscula (Reais, Centavos...), exceto o "e" isolado, que fica minúsculo
  return partes.join(' e ').replace(/[^\s]+/gu, (palavra) =>
    palavra.toLowerCase() === 'e' ? 'e' : palavra.charAt(0).toUpperCase() + palavra.slice(1).toLowerCase());
}

@Component({
  selector: 'app-recibo-pagamento',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './recibo-pagamento.html',
})
export class ReciboPagamentoComponent implements OnInit {
  private readonly service = inject(ReciboService);
  private readonly fb = inject(FormBuilder);

  recibos = signal<Recibo[]>([]);
  erro = signal('');
  sucesso = signal('');
  editandoId = signal<number | null>(null);
  gerandoPdfId = signal<number | null>(null);

  readonly form = this.fb.nonNullable.group({
    valor: [null as number | null, [Validators.required, Validators.min(0.01)]],
    valorExtenso: [''],
    referenteA: [''],
    data: [hojeIso(), Validators.required],
    nome: ['', Validators.required],
    rg: [''],
    cpf: [''],
  });

  ngOnInit(): void {
    this.carregar();
  }

  carregar(): void {
    this.erro.set('');
    this.service.listar().subscribe({
      next: (lista) => this.recibos.set(lista),
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  /** Preenche o valor por extenso a partir do valor numérico digitado (continua editável). */
  gerarExtenso(): void {
    const valor = this.form.controls.valor.value;
    this.form.controls.valorExtenso.setValue(valor ? valorPorExtenso(Number(valor)) : '');
  }

  salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.erro.set('');
    const v = this.form.getRawValue();
    const dados = {
      valor: v.valor ?? 0,
      valorExtenso: v.valorExtenso || undefined,
      referenteA: v.referenteA || undefined,
      data: v.data,
      nome: v.nome,
      rg: v.rg || undefined,
      cpf: v.cpf || undefined,
    };
    const id = this.editandoId();
    const operacao = id ? this.service.atualizar(id, dados) : this.service.cadastrar(dados);
    operacao.subscribe({
      next: () => {
        this.sucesso.set(id ? 'Recibo atualizado.' : 'Recibo cadastrado — clique em 📄 PDF para imprimir.');
        this.cancelar();
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  editar(r: Recibo): void {
    this.editandoId.set(r.id);
    this.sucesso.set('');
    this.form.setValue({
      valor: Number(r.valor),
      valorExtenso: r.valorExtenso ?? '',
      referenteA: r.referenteA ?? '',
      data: r.data.substring(0, 10),
      nome: r.nome,
      rg: r.rg ?? '',
      cpf: r.cpf ?? '',
    });
  }

  cancelar(): void {
    this.editandoId.set(null);
    this.form.reset({ valorExtenso: '', referenteA: '', data: hojeIso(), nome: '', rg: '', cpf: '' });
  }

  /** Baixa o PDF do recibo, idêntico ao modelo em papel. */
  baixarPdf(r: Recibo): void {
    this.erro.set('');
    this.gerandoPdfId.set(r.id);
    this.service.gerarPdf(r.id).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `recibo-${r.id}.pdf`;
        a.click();
        URL.revokeObjectURL(url);
        this.gerandoPdfId.set(null);
      },
      error: (err) => {
        this.gerandoPdfId.set(null);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  excluir(r: Recibo): void {
    if (!confirm('Excluir este recibo?')) return;
    this.service.excluir(r.id).subscribe({
      next: () => this.carregar(),
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }
}
