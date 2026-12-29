import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { DizimoService } from '../../core/lancamento.service';
import { ImportarCsvComponent } from '../importacao/importar-csv';
import { MembroAutocompleteComponent } from '../../shared/membro-autocomplete';
import { MembroService } from '../../core/membro.service';
import { RelatorioService } from '../../core/relatorio.service';
import {
  Dizimo,
  FORMAS_PAGAMENTO,
  FormaPagamento,
  Membro,
  hojeIso,
  mensagemErro,
  rotuloCargoMembro,
  rotuloFormaPagamento,
} from '../../core/models';

@Component({
  selector: 'app-dizimos',
  imports: [CommonModule, ReactiveFormsModule, FormsModule, ImportarCsvComponent, MembroAutocompleteComponent],
  templateUrl: './dizimos.html',
})
export class DizimosComponent implements OnInit {
  private readonly service = inject(DizimoService);
  private readonly membroService = inject(MembroService);
  private readonly relatorioService = inject(RelatorioService);
  private readonly fb = inject(FormBuilder);

  gerandoPdf = signal(false);
  dizimos = signal<Dizimo[]>([]);
  /** Paginação: 10 dízimos por página (pagina 0-based, como na API), igual à de membros. */
  readonly tamanhoPagina = 10;
  paginaAtual = signal(0);
  totalPaginas = signal(0);
  totalElementos = signal(0);
  /** Soma em R$ de todos os dízimos do filtro (não só da página). */
  totalValorFiltrado = signal(0);
  membros = signal<Membro[]>([]);
  erro = signal('');
  sucesso = signal('');
  editandoId = signal<number | null>(null);
  comprovanteSelecionado = signal<File | null>(null);

  filtroInicio = '';
  filtroFim = '';
  filtroMembroId = '';
  filtroFormaPagamento = '' as '' | FormaPagamento;

  readonly formas = FORMAS_PAGAMENTO;
  rotuloForma = rotuloFormaPagamento;

  readonly form = this.fb.nonNullable.group({
    membroId: ['', Validators.required],
    valor: [null as number | null, [Validators.required, Validators.min(0.01)]],
    formaPagamento: ['PIX' as FormaPagamento, Validators.required],
    data: [hojeIso(), Validators.required],
    observacao: [''],
  });

  ngOnInit(): void {
    this.membroService.listar().subscribe({
      next: (lista) => this.membros.set(lista),
      error: (err) => this.erro.set(mensagemErro(err)),
    });
    this.carregar();
  }

  total(): number {
    return this.totalValorFiltrado();
  }

  /** Etiqueta de identificação (cargo) do membro, para exibir antes do nome. */
  cargoDoMembroId(membroId?: number | null): string | null {
    if (membroId == null) return null;
    const m = this.membros().find((x) => x.id === membroId);
    return m ? rotuloCargoMembro(m.cargo) : null;
  }

  carregar(pagina: number = this.paginaAtual()): void {
    this.erro.set('');
    this.service.listarPaginado({
      inicio: this.filtroInicio || undefined,
      fim: this.filtroFim || undefined,
      membroId: this.filtroMembroId ? Number(this.filtroMembroId) : undefined,
      formaPagamento: this.filtroFormaPagamento || undefined,
    }, pagina, this.tamanhoPagina).subscribe({
      next: (res) => {
        this.dizimos.set(res.conteudo);
        this.paginaAtual.set(res.pagina);
        this.totalPaginas.set(res.totalPaginas);
        this.totalElementos.set(res.totalElementos);
        this.totalValorFiltrado.set(Number(res.totalValor ?? 0));
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  filtrar(): void {
    this.paginaAtual.set(0);
    this.carregar(0);
  }

  irParaPagina(pagina: number): void {
    if (pagina < 0 || (this.totalPaginas() > 0 && pagina >= this.totalPaginas())) {
      return;
    }
    this.paginaAtual.set(pagina);
    this.carregar(pagina);
  }

  salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.erro.set('');
    const v = this.form.getRawValue();
    const dados = {
      membroId: Number(v.membroId),
      valor: v.valor ?? 0,
      formaPagamento: v.formaPagamento,
      data: v.data,
      observacao: v.observacao || undefined,
    };
    const id = this.editandoId();
    const operacao = id ? this.service.atualizar(id, dados) : this.service.cadastrar(dados);
    operacao.subscribe({
      next: (salvo) => {
        const arquivo = this.comprovanteSelecionado();
        if (!arquivo) {
          this.sucesso.set(id ? 'Dízimo atualizado.' : 'Dízimo lançado com sucesso.');
          this.cancelar();
          this.carregar();
          return;
        }
        this.service.anexarComprovante(salvo.id, arquivo).subscribe({
          next: () => {
            this.sucesso.set((id ? 'Dízimo atualizado.' : 'Dízimo lançado com sucesso.') + ' Comprovante anexado.');
            this.cancelar();
            this.carregar();
          },
          error: (err) => {
            this.erro.set('Lançamento salvo, mas falha ao anexar o comprovante: ' + mensagemErro(err));
            this.cancelar();
            this.carregar();
          },
        });
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  onComprovanteSelecionado(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    this.comprovanteSelecionado.set(input.files?.[0] ?? null);
  }

  comprovanteDoEditando(): string | null {
    const id = this.editandoId();
    if (id === null) return null;
    return this.dizimos().find((d) => d.id === id)?.comprovanteNome ?? null;
  }

  verComprovante(d: Dizimo): void {
    this.service.baixarComprovante(d.id).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = d.comprovanteNome || 'comprovante';
        a.click();
        URL.revokeObjectURL(url);
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  removerComprovante(d: Dizimo): void {
    if (!confirm(`Remover o comprovante "${d.comprovanteNome || 'anexado'}" deste dízimo?`)) return;
    this.service.removerComprovante(d.id).subscribe({
      next: () => {
        this.sucesso.set('Comprovante removido.');
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  editar(d: Dizimo): void {
    this.editandoId.set(d.id);
    this.sucesso.set('');
    this.form.setValue({
      membroId: String(d.membroId),
      valor: Number(d.valor),
      formaPagamento: d.formaPagamento,
      data: d.data.substring(0, 10),
      observacao: d.observacao ?? '',
    });
    this.rolarParaTopo();
  }

  /** Leva o usuário ao topo da página para ver o formulário de edição. */
  private rolarParaTopo(): void {
    const suave = !window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    window.scrollTo({ top: 0, behavior: suave ? 'smooth' : 'auto' });
  }

  cancelar(): void {
    this.editandoId.set(null);
    this.comprovanteSelecionado.set(null);
    const input = document.getElementById('comprovanteArquivo') as HTMLInputElement | null;
    if (input) input.value = '';
    this.form.reset({ formaPagamento: 'PIX', data: hojeIso() });
  }

  /** Gera e baixa o PDF somente de dízimos por dizimista no período/membro filtrado. */
  baixarRelatorioPdf(): void {
    this.erro.set('');
    this.gerandoPdf.set(true);
    this.relatorioService.gerarRelatorioDizimosPdf(
      this.filtroInicio || undefined,
      this.filtroFim || undefined,
      this.filtroMembroId ? Number(this.filtroMembroId) : undefined,
      this.filtroFormaPagamento || undefined,
    ).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        const periodo = this.filtroInicio && this.filtroFim ? `_${this.filtroInicio}_${this.filtroFim}` : '';
        a.href = url;
        a.download = `relatorio-dizimos${periodo}.pdf`;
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

  excluir(d: Dizimo): void {
    if (!confirm('Excluir este lançamento de dízimo?')) return;
    this.service.excluir(d.id).subscribe({
      next: () => {
        const eraUltimoDaPagina = this.dizimos().length === 1 && this.paginaAtual() > 0;
        this.carregar(eraUltimoDaPagina ? this.paginaAtual() - 1 : this.paginaAtual());
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }
}
