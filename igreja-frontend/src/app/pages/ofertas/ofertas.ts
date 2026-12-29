import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { OfertaService } from '../../core/lancamento.service';
import { ImportarCsvComponent } from '../importacao/importar-csv';
import { MembroAutocompleteComponent } from '../../shared/membro-autocomplete';
import { MembroService } from '../../core/membro.service';
import { RelatorioService } from '../../core/relatorio.service';
import { CampanhaService } from '../../core/campanha.service';
import {
  FORMAS_PAGAMENTO,
  Campanha,
  FormaPagamento,
  Membro,
  Oferta,
  TIPOS_OFERTA,
  TipoOferta,
  hojeIso,
  mensagemErro,
  rotuloCargoMembro,
  rotuloFormaPagamento,
  rotuloTipoOferta,
} from '../../core/models';

@Component({
  selector: 'app-ofertas',
  imports: [CommonModule, ReactiveFormsModule, FormsModule, ImportarCsvComponent, MembroAutocompleteComponent],
  templateUrl: './ofertas.html',
})
export class OfertasComponent implements OnInit {
  private readonly service = inject(OfertaService);
  private readonly membroService = inject(MembroService);
  private readonly relatorioService = inject(RelatorioService);
  private readonly campanhaService = inject(CampanhaService);
  private readonly fb = inject(FormBuilder);

  gerandoPdf = signal(false);
  ofertas = signal<Oferta[]>([]);
  /** Paginação: 10 ofertas por página (pagina 0-based, como na API), igual à de dízimos. */
  readonly tamanhoPagina = 10;
  paginaAtual = signal(0);
  totalPaginas = signal(0);
  totalElementos = signal(0);
  /** Soma em R$ de todas as ofertas do filtro (não só da página). */
  totalValorFiltrado = signal(0);
  membros = signal<Membro[]>([]);
  campanhas = signal<Campanha[]>([]);
  erro = signal('');
  sucesso = signal('');
  editandoId = signal<number | null>(null);
  comprovanteSelecionado = signal<File | null>(null);

  filtroInicio = '';
  filtroFim = '';
  filtroTipo = '' as '' | TipoOferta;
  filtroMembroId = '';
  /** '' = todas · 'SEM_CAMPANHA' = sem campanha · id = campanha específica */
  filtroCampanhaId = '';
  filtroFormaPagamento = '' as '' | FormaPagamento;

  readonly formas = FORMAS_PAGAMENTO;
  readonly tipos = TIPOS_OFERTA;
  rotuloTipo = rotuloTipoOferta;
  rotuloForma = rotuloFormaPagamento;

  readonly form = this.fb.nonNullable.group({
    membroId: [''],
    tipo: ['MISSIONARIA' as TipoOferta, Validators.required],
    valor: [null as number | null, [Validators.required, Validators.min(0.01)]],
    formaPagamento: ['PIX' as FormaPagamento, Validators.required],
    data: [hojeIso(), Validators.required],
    observacao: [''],
    campanhaId: [''],
    contabilizarDashboard: [true],
  });

  ngOnInit(): void {
    this.campanhaService.listar().subscribe({
      next: (lista) => this.campanhas.set(lista),
      error: () => this.campanhas.set([]),
    });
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
      tipo: this.filtroTipo || undefined,
      campanhaId: this.filtroCampanhaId && this.filtroCampanhaId !== 'SEM_CAMPANHA'
        ? Number(this.filtroCampanhaId) : undefined,
      semCampanha: this.filtroCampanhaId === 'SEM_CAMPANHA' || undefined,
      formaPagamento: this.filtroFormaPagamento || undefined,
    }, pagina, this.tamanhoPagina).subscribe({
      next: (res) => {
        this.ofertas.set(res.conteudo);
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
      membroId: v.membroId ? Number(v.membroId) : null,
      tipo: v.tipo,
      valor: v.valor ?? 0,
      formaPagamento: v.formaPagamento,
      data: v.data,
      observacao: v.observacao || undefined,
      campanhaId: v.campanhaId ? Number(v.campanhaId) : null,
      contabilizarDashboard: v.contabilizarDashboard,
    };
    const id = this.editandoId();
    const operacao = id ? this.service.atualizar(id, dados) : this.service.cadastrar(dados);
    operacao.subscribe({
      next: (salva) => {
        const arquivo = this.comprovanteSelecionado();
        if (!arquivo) {
          this.sucesso.set(id ? 'Oferta atualizada.' : 'Oferta lançada com sucesso.');
          this.cancelar();
          this.carregar();
          return;
        }
        this.service.anexarComprovante(salva.id, arquivo).subscribe({
          next: () => {
            this.sucesso.set((id ? 'Oferta atualizada.' : 'Oferta lançada com sucesso.') + ' Comprovante anexado.');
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
    return this.ofertas().find((o) => o.id === id)?.comprovanteNome ?? null;
  }

  verComprovante(o: Oferta): void {
    this.service.baixarComprovante(o.id).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = o.comprovanteNome || 'comprovante';
        a.click();
        URL.revokeObjectURL(url);
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  removerComprovante(o: Oferta): void {
    if (!confirm(`Remover o comprovante "${o.comprovanteNome || 'anexado'}" desta oferta?`)) return;
    this.service.removerComprovante(o.id).subscribe({
      next: () => {
        this.sucesso.set('Comprovante removido.');
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  editar(o: Oferta): void {
    this.editandoId.set(o.id);
    this.sucesso.set('');
    this.form.setValue({
      membroId: o.membroId ? String(o.membroId) : '',
      tipo: o.tipo,
      valor: Number(o.valor),
      formaPagamento: o.formaPagamento,
      data: o.data.substring(0, 10),
      observacao: o.observacao ?? '',
      campanhaId: o.campanhaId ? String(o.campanhaId) : '',
      contabilizarDashboard: o.contabilizarDashboard !== false,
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
    this.form.reset({ tipo: 'MISSIONARIA', formaPagamento: 'PIX', data: hojeIso(), campanhaId: '', contabilizarDashboard: true });
  }

  /** Gera e baixa o PDF somente de ofertas, com os filtros desta tela (período, tipo, membro). */
  baixarRelatorioPdf(): void {
    this.erro.set('');
    this.gerandoPdf.set(true);
    this.relatorioService.gerarRelatorioOfertasPdf(
      this.filtroInicio || undefined,
      this.filtroFim || undefined,
      this.filtroTipo || undefined,
      this.filtroMembroId ? Number(this.filtroMembroId) : undefined,
      this.filtroCampanhaId && this.filtroCampanhaId !== 'SEM_CAMPANHA'
        ? Number(this.filtroCampanhaId) : undefined,
      this.filtroCampanhaId === 'SEM_CAMPANHA' || undefined,
      this.filtroFormaPagamento || undefined,
    ).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        const periodo = this.filtroInicio && this.filtroFim ? `_${this.filtroInicio}_${this.filtroFim}` : '';
        a.href = url;
        a.download = `relatorio-ofertas${periodo}.pdf`;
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

  /** Gera e baixa o PDF por tipo de oferta (total do tipo + despesas vinculadas) no período filtrado. */
  baixarRelatorioTiposPdf(): void {
    this.erro.set('');
    this.gerandoPdf.set(true);
    this.relatorioService.gerarRelatorioTiposOfertaPdf(
      this.filtroInicio || undefined,
      this.filtroFim || undefined,
    ).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        const periodo = this.filtroInicio && this.filtroFim ? `_${this.filtroInicio}_${this.filtroFim}` : '';
        a.href = url;
        a.download = `relatorio-tipos-oferta${periodo}.pdf`;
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

  excluir(o: Oferta): void {
    if (!confirm('Excluir esta oferta?')) return;
    this.service.excluir(o.id).subscribe({
      next: () => {
        const eraUltimoDaPagina = this.ofertas().length === 1 && this.paginaAtual() > 0;
        this.carregar(eraUltimoDaPagina ? this.paginaAtual() - 1 : this.paginaAtual());
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }
}
