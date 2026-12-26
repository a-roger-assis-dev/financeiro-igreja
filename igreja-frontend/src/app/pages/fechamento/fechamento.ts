import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { BrasaService } from '../../shared/brasa-fundo';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { FechamentoService } from '../../core/fechamento.service';
import { MembroService } from '../../core/membro.service';
import { RelatorioService } from '../../core/relatorio.service';
import { FechamentoMes, Membro, mensagemErro, rotuloCargoMembro } from '../../core/models';

/**
 * Fechamento do mês: ao fechar a competência, nenhum lançamento do período
 * (dízimos, ofertas, despesas, recibos e movimentações) pode ser incluído, editado ou excluído.
 * O histórico guarda quem fechou e a data/hora do fechamento.
 */
@Component({
  selector: 'app-fechamento',
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './fechamento.html',
})
export class FechamentoComponent implements OnInit {
  private readonly service = inject(FechamentoService);
  private readonly membroService = inject(MembroService);
  private readonly relatorioService = inject(RelatorioService);

  fechamentos = signal<FechamentoMes[]>([]);
  /** Somente pastor/tesoureiro podem fechar o mês — puxados da lista de membros. */
  elegiveis = signal<Membro[]>([]);
  rotuloCargo = rotuloCargoMembro;
  erro = signal('');
  sucesso = signal('');
  fechando = signal(false);
  gerandoDemonstrativo = signal(false);

  /** Competência selecionada no formato yyyy-MM (input type=month). */
  competencia = new Date().toISOString().substring(0, 7);
  fechadoPor = '';

  constructor() {
    const brasa = inject(BrasaService);
    brasa.definir('selado');
    inject(DestroyRef).onDestroy(() => brasa.restaurar());
  }

  ngOnInit(): void {
    this.carregar();
    this.membroService.listar().subscribe({
      next: (lista) => this.elegiveis.set(
        lista.filter((m) => m.cargo === 'PASTOR' || m.cargo === 'TESOUREIRO')),
      error: () => this.elegiveis.set([]),
    });
  }

  carregar(): void {
    this.erro.set('');
    this.service.listar().subscribe({
      next: (lista) => this.fechamentos.set(lista),
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  private anoMes(): { ano: number; mes: number } | null {
    const partes = this.competencia.split('-').map(Number);
    if (partes.length !== 2 || partes.some((n) => Number.isNaN(n))) return null;
    return { ano: partes[0], mes: partes[1] };
  }

  /** Fechamento da competência selecionada, se já fechada. */
  fechamentoSelecionado(): FechamentoMes | null {
    const am = this.anoMes();
    if (!am) return null;
    return this.fechamentos().find((f) => f.ano === am.ano && f.mes === am.mes) ?? null;
  }

  /** Baixa o PDF do Demonstrativo de Fechamento da competência selecionada (mês/ano). */
  baixarDemonstrativoFechamento(): void {
    const am = this.anoMes();
    if (!am) {
      this.erro.set('Selecione o mês/ano da competência.');
      return;
    }
    this.erro.set('');
    this.sucesso.set('');
    this.gerandoDemonstrativo.set(true);
    const inicio = `${am.ano}-${String(am.mes).padStart(2, '0')}-01`;
    const ultimoDia = new Date(am.ano, am.mes, 0).getDate();
    const fim = `${am.ano}-${String(am.mes).padStart(2, '0')}-${String(ultimoDia).padStart(2, '0')}`;
    this.relatorioService.gerarDemonstrativoFechamentoPdf(inicio, fim).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `demonstrativo-fechamento_${this.competencia}.pdf`;
        a.click();
        URL.revokeObjectURL(url);
        this.gerandoDemonstrativo.set(false);
      },
      error: (err) => {
        this.gerandoDemonstrativo.set(false);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  fechar(): void {
    const am = this.anoMes();
    if (!am) {
      this.erro.set('Selecione o mês/ano da competência.');
      return;
    }
    if (!this.fechadoPor.trim()) {
      this.erro.set('Informe quem está fechando o mês.');
      return;
    }
    this.erro.set('');
    this.sucesso.set('');
    this.fechando.set(true);
    this.service.fechar(am.ano, am.mes, this.fechadoPor.trim()).subscribe({
      next: () => {
        this.fechando.set(false);
        this.sucesso.set(
          `Mês ${String(am.mes).padStart(2, '0')}/${am.ano} fechado por ${this.fechadoPor.trim()}. `
          + 'Lançamentos do período estão travados.');
        this.fechadoPor = '';
        this.carregar();
      },
      error: (err) => {
        this.fechando.set(false);
        this.erro.set(mensagemErro(err));
      },
    });
  }
}
