import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { DespesaService } from '../../core/lancamento.service';
import { MembroService } from '../../core/membro.service';
import { ReciboService } from '../../core/recibo.service';
import { RelatorioService } from '../../core/relatorio.service';
import { MembroAutocompleteComponent } from '../../shared/membro-autocomplete';
import {
  CATEGORIAS_DESPESA,
  CategoriaDespesa,
  Despesa,
  FORMAS_PAGAMENTO,
  FormaPagamento,
  Membro,
  Recibo,
  TIPOS_OFERTA,
  TipoOferta,
  hojeIso,
  mensagemErro,
  rotuloCargoMembro,
  rotuloCategoriaDespesa,
  rotuloFormaPagamento,
  rotuloTipoOferta,
} from '../../core/models';

@Component({
  selector: 'app-despesas',
  imports: [CommonModule, ReactiveFormsModule, FormsModule, MembroAutocompleteComponent],
  templateUrl: './despesas.html',
})
export class DespesasComponent implements OnInit {
  private readonly service = inject(DespesaService);
  private readonly membroService = inject(MembroService);
  private readonly reciboService = inject(ReciboService);
  private readonly relatorioService = inject(RelatorioService);
  private readonly fb = inject(FormBuilder);

  gerandoPdf = signal(false);
  gerandoPdfReciboId = signal<number | null>(null);
  despesas = signal<Despesa[]>([]);
  /** Paginação: 10 despesas por página (pagina 0-based, como na API), igual à de dízimos. */
  readonly tamanhoPagina = 10;
  paginaAtual = signal(0);
  totalPaginas = signal(0);
  totalElementos = signal(0);
  /** Soma em R$ de todas as despesas do filtro (não só da página). */
  totalValorFiltrado = signal(0);
  membros = signal<Membro[]>([]);
  recibos = signal<Recibo[]>([]);
  erro = signal('');
  sucesso = signal('');
  editandoId = signal<number | null>(null);

  buscaRecibo = '';
  filtroInicio = '';
  filtroFim = '';
  filtroCategoria = '' as '' | CategoriaDespesa;
  /** Filtro de situação: por padrão o grid abre apenas com as contas não pagas. */
  filtroPaga = 'false' as '' | 'true' | 'false';
  filtroFormaPagamento = '' as '' | FormaPagamento;

  readonly formas = FORMAS_PAGAMENTO;
  readonly categorias = CATEGORIAS_DESPESA;
  readonly tiposOferta = TIPOS_OFERTA;
  rotuloCategoria = rotuloCategoriaDespesa;
  rotuloForma = rotuloFormaPagamento;
  rotuloTipoOfertaUtilizada = rotuloTipoOferta;

  readonly form = this.fb.nonNullable.group({
    descricao: ['', Validators.required],
    categoria: ['OUTRAS' as CategoriaDespesa, Validators.required],
    valor: [null as number | null, [Validators.required, Validators.min(0.01)]],
    formaPagamento: ['PIX' as FormaPagamento, Validators.required],
    data: [hojeIso(), Validators.required],
    observacao: [''],
    dataVencimento: ['', Validators.required],
    paga: [false],
    dataPagamento: [''],
    /** Membro vinculado à despesa — opcional ('' = nenhum membro). */
    membroId: [''],
    /** Recibo de pagamento vinculado à despesa — opcional ('' = nenhum recibo). */
    reciboId: [''],
    /** Tipo da oferta utilizada para pagar a despesa — opcional ('' = não informado). */
    tipoOfertaUtilizada: ['' as '' | TipoOferta],
  });

  ngOnInit(): void {
    this.carregar();
    // Lista de membros para o vínculo opcional; se falhar, a despesa continua lançável sem membro.
    this.membroService.listar().subscribe({
      next: (lista) => this.membros.set(lista),
      error: () => this.membros.set([]),
    });
    // Lista de recibos para associar à despesa; se falhar, a despesa continua lançável sem recibo.
    this.reciboService.listar().subscribe({
      next: (lista) => this.recibos.set(lista),
      error: () => this.recibos.set([]),
    });
  }

  /** Recibos filtrados pela busca por nome do recebedor (sem acento/caixa); vazio = todos. */
  recibosFiltrados(): Recibo[] {
    const termo = this.normalizarTexto(this.buscaRecibo);
    if (!termo) return this.recibos();
    return this.recibos().filter((r) => this.normalizarTexto(r.nome).includes(termo));
  }

  private normalizarTexto(texto: string): string {
    return (texto ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();
  }

  /** Ao escolher um recibo, limpa a busca para a lista voltar completa com o selecionado visível. */
  aoSelecionarRecibo(): void {
    this.buscaRecibo = '';
  }

  /** Rótulo do recibo no select/coluna: "#id · nome · R$ valor". */
  rotuloRecibo(r: Recibo): string {
    const valor = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(Number(r.valor) || 0);
    return `#${r.id} · ${r.nome} · ${valor}`;
  }

  /** Recibo vinculado à despesa (a partir da lista carregada); null quando sem vínculo. */
  reciboDaDespesa(d: Despesa): Recibo | null {
    if (d.reciboId == null) return null;
    return this.recibos().find((r) => r.id === d.reciboId) ?? null;
  }

  /** Baixa o PDF do recibo de pagamento vinculado a esta despesa. */
  baixarPdfRecibo(d: Despesa): void {
    if (d.reciboId == null) return;
    this.erro.set('');
    this.gerandoPdfReciboId.set(d.reciboId);
    this.reciboService.gerarPdf(d.reciboId).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `recibo-${d.reciboId}.pdf`;
        a.click();
        URL.revokeObjectURL(url);
        this.gerandoPdfReciboId.set(null);
      },
      error: (err) => {
        this.gerandoPdfReciboId.set(null);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  /** Nome do membro vinculado (a partir da lista carregada); '—' quando sem vínculo. */
  nomeDoMembroId(membroId?: number | null): string {
    if (membroId == null) return '—';
    return this.membros().find((m) => m.id === membroId)?.nome ?? `Membro #${membroId}`;
  }

  /** Etiqueta de identificação (cargo) do membro vinculado, para exibir antes do nome. */
  cargoDoMembroId(membroId?: number | null): string | null {
    if (membroId == null) return null;
    const m = this.membros().find((x) => x.id === membroId);
    return m ? rotuloCargoMembro(m.cargo) : null;
  }

  /** Conta vencida: ainda não paga e com data de vencimento anterior a hoje. */
  estaVencida(d: Despesa): boolean {
    if (d.paga || !d.dataVencimento) return false;
    return d.dataVencimento.substring(0, 10) < hojeIso();
  }

  /** Conta não paga que vence na data de hoje. */
  venceHoje(d: Despesa): boolean {
    if (d.paga || !d.dataVencimento) return false;
    return d.dataVencimento.substring(0, 10) === hojeIso();
  }

  /** Dias corridos em atraso de uma conta vencida (0 quando não vencida). */
  diasEmAtraso(d: Despesa): number {
    if (!this.estaVencida(d) || !d.dataVencimento) return 0;
    const vencimento = new Date(`${d.dataVencimento.substring(0, 10)}T00:00:00`);
    const hoje = new Date();
    hoje.setHours(0, 0, 0, 0);
    const diff = hoje.getTime() - vencimento.getTime();
    return isNaN(diff) ? 0 : Math.max(1, Math.round(diff / 86_400_000));
  }

  total(): number {
    return this.totalValorFiltrado();
  }

  carregar(pagina: number = this.paginaAtual()): void {
    this.erro.set('');
    this.service.listarPaginado({
      inicio: this.filtroInicio || undefined,
      fim: this.filtroFim || undefined,
      categoria: this.filtroCategoria || undefined,
      paga: this.filtroPaga === '' ? undefined : this.filtroPaga === 'true',
      formaPagamento: this.filtroFormaPagamento || undefined,
    }, pagina, this.tamanhoPagina).subscribe({
      next: (res) => {
        this.despesas.set(res.conteudo);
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
      descricao: v.descricao,
      categoria: v.categoria,
      valor: v.valor ?? 0,
      formaPagamento: v.formaPagamento,
      data: v.data,
      observacao: v.observacao || undefined,
      dataVencimento: v.dataVencimento,
      paga: v.paga,
      dataPagamento: v.paga ? (v.dataPagamento || hojeIso()) : null,
      membroId: v.membroId ? Number(v.membroId) : null,
      reciboId: v.reciboId ? Number(v.reciboId) : null,
      tipoOfertaUtilizada: v.tipoOfertaUtilizada || null,
    };
    const id = this.editandoId();
    const operacao = id ? this.service.atualizar(id, dados) : this.service.cadastrar(dados);
    operacao.subscribe({
      next: () => {
        this.sucesso.set(id ? 'Despesa atualizada.' : 'Despesa lançada com sucesso.');
        this.cancelar();
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  editar(d: Despesa): void {
    this.buscaRecibo = '';
    this.editandoId.set(d.id);
    this.sucesso.set('');
    this.form.setValue({
      descricao: d.descricao,
      categoria: d.categoria,
      valor: Number(d.valor),
      formaPagamento: d.formaPagamento,
      data: d.data.substring(0, 10),
      observacao: d.observacao ?? '',
      dataVencimento: d.dataVencimento ? d.dataVencimento.substring(0, 10) : '',
      paga: !!d.paga,
      dataPagamento: d.dataPagamento ? d.dataPagamento.substring(0, 10) : '',
      membroId: d.membroId != null ? String(d.membroId) : '',
      reciboId: d.reciboId != null ? String(d.reciboId) : '',
      tipoOfertaUtilizada: d.tipoOfertaUtilizada ?? '',
    });
    this.rolarParaTopo();
  }

  /** Leva o usuário ao topo da página para ver o formulário de edição. */
  private rolarParaTopo(): void {
    const suave = !window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    window.scrollTo({ top: 0, behavior: suave ? 'smooth' : 'auto' });
  }

  cancelar(): void {
    this.buscaRecibo = '';
    this.editandoId.set(null);
    this.form.reset({ categoria: 'OUTRAS', formaPagamento: 'PIX', data: hojeIso(), paga: false, membroId: '', reciboId: '', tipoOfertaUtilizada: '', dataPagamento: '' });
  }

  /** Gera e baixa o PDF de despesas no período filtrado (logo + Assembleia de Deus PSV). */
  baixarRelatorioPdf(): void {
    this.erro.set('');
    this.gerandoPdf.set(true);
    this.relatorioService.gerarRelatorioDespesasPdf(
      this.filtroInicio || undefined,
      this.filtroFim || undefined,
      this.filtroPaga === '' ? undefined : this.filtroPaga === 'true',
      this.filtroFormaPagamento || undefined,
    ).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        const periodo = this.filtroInicio && this.filtroFim ? `_${this.filtroInicio}_${this.filtroFim}` : '';
        a.href = url;
        a.download = `relatorio-despesas${periodo}.pdf`;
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

  excluir(d: Despesa): void {
    if (!confirm('Excluir esta despesa?')) return;
    this.service.excluir(d.id).subscribe({
      next: () => {
        const eraUltimoDaPagina = this.despesas().length === 1 && this.paginaAtual() > 0;
        this.carregar(eraUltimoDaPagina ? this.paginaAtual() - 1 : this.paginaAtual());
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }
}
