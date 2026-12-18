import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ReservaInvestimentoService } from '../../core/reserva-investimento.service';
import { RelatorioService } from '../../core/relatorio.service';
import {
  MovimentacaoReserva,
  ReservaInvestimento,
  TIPOS_MOVIMENTACAO,
  TIPOS_RESERVA_INVESTIMENTO,
  TipoMovimentacao,
  TipoReservaInvestimento,
  hojeIso,
  mensagemErro,
  rotuloTipoMovimentacao,
  rotuloTipoReserva,
} from '../../core/models';

@Component({
  selector: 'app-reservas-investimentos',
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './reservas-investimentos.html',
})
export class ReservasInvestimentosComponent implements OnInit {
  private readonly service = inject(ReservaInvestimentoService);
  private readonly relatorioService = inject(RelatorioService);
  private readonly fb = inject(FormBuilder);

  contas = signal<ReservaInvestimento[]>([]);
  movimentos = signal<MovimentacaoReserva[]>([]);
  contaSelecionada = signal<ReservaInvestimento | null>(null);
  erro = signal('');
  sucesso = signal('');
  editandoId = signal<number | null>(null);
  gerandoPdf = signal(false);

  filtroBusca = '';
  filtroTipo = '' as '' | TipoReservaInvestimento;

  readonly tipos = TIPOS_RESERVA_INVESTIMENTO;
  readonly tiposMovimentacao = TIPOS_MOVIMENTACAO;
  rotuloTipo = rotuloTipoReserva;
  rotuloMovimentacao = rotuloTipoMovimentacao;

  readonly form = this.fb.nonNullable.group({
    nome: ['', Validators.required],
    tipo: ['RESERVA' as TipoReservaInvestimento, Validators.required],
    instituicao: [''],
    saldoInicial: [null as number | null, [Validators.required, Validators.min(0)]],
    dataAbertura: [''],
    ativo: [true],
    observacao: [''],
  });

  readonly movForm = this.fb.nonNullable.group({
    tipo: ['APORTE' as TipoMovimentacao, Validators.required],
    valor: [null as number | null, [Validators.required, Validators.min(0.01)]],
    data: [hojeIso(), Validators.required],
    observacao: [''],
  });

  ngOnInit(): void {
    this.carregar();
  }

  totalPorTipo(tipo: TipoReservaInvestimento): number {
    return this.contas()
      .filter((c) => c.tipo === tipo)
      .reduce((soma, c) => soma + Number(c.saldoAtual || 0), 0);
  }

  totalGeral(): number {
    return this.contas().reduce((soma, c) => soma + Number(c.saldoAtual || 0), 0);
  }

  carregar(): void {
    this.erro.set('');
    this.service.listar({
      busca: this.filtroBusca || undefined,
      tipo: this.filtroTipo || undefined,
    }).subscribe({
      next: (lista) => {
        this.contas.set(lista);
        const sel = this.contaSelecionada();
        if (sel) {
          const atualizada = lista.find((c) => c.id === sel.id) ?? null;
          this.contaSelecionada.set(atualizada);
          if (atualizada) this.carregarMovimentos(atualizada.id);
        }
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.erro.set('');
    this.sucesso.set('');
    const v = this.form.getRawValue();
    const dados = {
      nome: v.nome,
      tipo: v.tipo,
      instituicao: v.instituicao || undefined,
      saldoInicial: v.saldoInicial ?? 0,
      dataAbertura: v.dataAbertura || null,
      ativo: v.ativo,
      observacao: v.observacao || undefined,
    };
    const id = this.editandoId();
    const operacao = id ? this.service.atualizar(id, dados) : this.service.cadastrar(dados);
    operacao.subscribe({
      next: () => {
        this.sucesso.set(id ? 'Conta atualizada.' : 'Reserva/investimento cadastrado.');
        this.cancelar();
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  editar(conta: ReservaInvestimento): void {
    this.editandoId.set(conta.id);
    this.sucesso.set('');
    this.form.setValue({
      nome: conta.nome,
      tipo: conta.tipo,
      instituicao: conta.instituicao ?? '',
      saldoInicial: Number(conta.saldoInicial || 0),
      dataAbertura: conta.dataAbertura ? conta.dataAbertura.substring(0, 10) : '',
      ativo: !!conta.ativo,
      observacao: conta.observacao ?? '',
    });
  }

  cancelar(): void {
    this.editandoId.set(null);
    this.form.reset({ tipo: 'RESERVA', ativo: true });
  }

  excluir(conta: ReservaInvestimento): void {
    if (!confirm(`Excluir "${conta.nome}"? As movimentações dela também serão excluídas.`)) return;
    this.service.excluir(conta.id).subscribe({
      next: () => {
        if (this.contaSelecionada()?.id === conta.id) this.fecharMovimentos();
        this.sucesso.set('Conta excluída.');
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  selecionarConta(conta: ReservaInvestimento): void {
    this.contaSelecionada.set(conta);
    this.movForm.reset({ tipo: 'APORTE', data: hojeIso() });
    this.carregarMovimentos(conta.id);
  }

  fecharMovimentos(): void {
    this.contaSelecionada.set(null);
    this.movimentos.set([]);
  }

  carregarMovimentos(contaId: number): void {
    this.service.listarMovimentacoes(contaId).subscribe({
      next: (lista) => this.movimentos.set(lista),
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  lancarMovimento(): void {
    const conta = this.contaSelecionada();
    if (!conta || this.movForm.invalid) {
      this.movForm.markAllAsTouched();
      return;
    }
    this.erro.set('');
    this.sucesso.set('');
    const v = this.movForm.getRawValue();
    this.service.lancarMovimentacao(conta.id, {
      tipo: v.tipo,
      valor: v.valor ?? 0,
      data: v.data,
      observacao: v.observacao || undefined,
    }).subscribe({
      next: () => {
        this.sucesso.set('Movimentação lançada. Saldo atualizado.');
        this.movForm.reset({ tipo: 'APORTE', data: hojeIso() });
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  excluirMovimento(mov: MovimentacaoReserva): void {
    const conta = this.contaSelecionada();
    if (!conta) return;
    if (!confirm('Excluir esta movimentação? O saldo será recalculado.')) return;
    this.service.excluirMovimentacao(conta.id, mov.id).subscribe({
      next: () => {
        this.sucesso.set('Movimentação excluída.');
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  /** Gera e baixa o PDF de reservas/investimentos com os filtros atuais da tela. */
  baixarRelatorioPdf(): void {
    this.erro.set('');
    this.gerandoPdf.set(true);
    this.relatorioService.gerarRelatorioReservasPdf({
      busca: this.filtroBusca || undefined,
      tipo: this.filtroTipo || undefined,
    }).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'relatorio-reservas-investimentos.pdf';
        a.click();
        URL.revokeObjectURL(url);
        this.gerandoPdf.set(false);
      },
      error: (err) => {
        this.gerandoPdf.set(false);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  campoInvalido(form: typeof this.form | typeof this.movForm, campo: string): boolean {
    const c = form.controls[campo as keyof typeof form.controls];
    return c.invalid && c.touched;
  }
}
