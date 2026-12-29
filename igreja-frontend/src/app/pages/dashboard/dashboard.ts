import { Component, DestroyRef, OnInit, effect, inject, signal } from '@angular/core';
import { BrasaService } from '../../shared/brasa-fundo';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DespesaService, DizimoService, ResumoService } from '../../core/lancamento.service';
import { PatrimonioService } from '../../core/patrimonio.service';
import { ReservaInvestimentoService } from '../../core/reserva-investimento.service';
import { PlanejamentoService } from '../../core/planejamento.service';
import { CampanhaService } from '../../core/campanha.service';
import { MembroService } from '../../core/membro.service';
import { ConfiguracaoService } from '../../core/configuracao.service';
import { DashboardCardsService } from '../../core/dashboard-cards.service';
import { DolarHoje, IndicadoresService } from '../../core/indicadores.service';
import { RelatorioService } from '../../core/relatorio.service';
import {
  Campanha,
  Despesa,
  EspacoComprovantes,
  Membro,
  ResumoFinanceiro,
  TipoOferta,
  TIPOS_OFERTA,
  mensagemErro,
  rotuloCargoMembro,
  rotuloCategoriaDespesa,
  rotuloFormaPagamento,
  rotuloTipoOferta,
} from '../../core/models';

/** Membro que dizimava e está há ~2 meses (ou mais) sem contribuir. */
export interface MembroParouDeContribuir {
  membro: Membro;
  ultimoDizimo: string;
  totalDizimos: number;
  diasSemContribuir: number;
}

@Component({
  selector: 'app-dashboard',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './dashboard.html',
})
export class DashboardComponent implements OnInit {
  private readonly resumoService = inject(ResumoService);
  private readonly despesaService = inject(DespesaService);
  private readonly dizimoService = inject(DizimoService);
  private readonly patrimonioService = inject(PatrimonioService);
  private readonly reservaService = inject(ReservaInvestimentoService);
  private readonly planejamentoService = inject(PlanejamentoService);
  private readonly campanhaService = inject(CampanhaService);
  private readonly indicadoresService = inject(IndicadoresService);
  private readonly membroService = inject(MembroService);
  private readonly configuracaoService = inject(ConfiguracaoService);
  readonly cardsService = inject(DashboardCardsService);
  private readonly relatorioService = inject(RelatorioService);

  aniversariantesMes = signal<Membro[]>([]);
  casamentosMes = signal<Membro[]>([]);
  /** Configuração global: exibe todos os aniversários ou nenhum. */
  exibirAniversariosDashboard = signal(true);
  membrosPararamDeContribuir = signal<MembroParouDeContribuir[]>([]);

  dolarHoje = signal<DolarHoje | null>(null);
  taxaSelic = signal<number | null>(null);
  carregandoIndicadores = signal(true);

  campanhasAtivas = signal<Campanha[]>([]);
  planejamentoExecucao = signal<number | null>(null);
  planejamentoAno = signal(new Date().getFullYear());
  reservasTotal = signal(0);
  investimentosTotal = signal(0);
  patrimonioItens = signal(0);
  patrimonioValor = signal(0);
  contasVencendoHoje = signal<Despesa[]>([]);
  despesasVencendoEm5Dias = signal<Despesa[]>([]);
  espacoComprovantes = signal<EspacoComprovantes | null>(null);
  despesasVencidas = signal<Despesa[]>([]);
  gerandoPdf = signal(false);
  /** Valores financeiros comecam mascarados; ficam visiveis quando a pagina e recarregada (F5). */
  valoresVisiveis = signal(false);
  resumo = signal<ResumoFinanceiro | null>(null);
  erro = signal('');
  inicio = '';
  fim = '';

  readonly tipos = TIPOS_OFERTA;
  rotuloTipo = rotuloTipoOferta;
  rotuloForma = rotuloFormaPagamento;
  rotuloCategoria = rotuloCategoriaDespesa;
  rotuloCargo = rotuloCargoMembro;

  private readonly brasa = inject(BrasaService);

  constructor() {
    const ref = inject(DestroyRef);
    effect(() => {
      this.brasa.definir(this.despesasVencidas().length > 0 ? 'alerta' : 'calmo');
    });
    ref.onDestroy(() => this.brasa.restaurar());
  }

  ngOnInit(): void {
    // F5 (recarga da pagina) deixa os valores visiveis; a primeira entrada comeca mascarada.
    if (this.ehRecargaDaPagina()) {
      this.valoresVisiveis.set(true);
    }
    const agora = new Date();
    this.inicio = new Date(agora.getFullYear(), agora.getMonth(), 1).toISOString().substring(0, 10);
    this.fim = new Date(agora.getFullYear(), agora.getMonth() + 1, 0).toISOString().substring(0, 10);
    this.carregar();
  }

  carregar(): void {
    this.erro.set('');
    this.resumoService.resumir({
      inicio: this.inicio || undefined,
      fim: this.fim || undefined,
    }).subscribe({
      next: (r) => this.resumo.set(r),
      error: (err) => this.erro.set(mensagemErro(err)),
    });
    this.carregarLembreteVencimento();
    this.carregarPatrimonio();
    this.carregarReservas();
    this.carregarPlanejamento();
    this.carregarCampanhas();
    this.carregarIndicadores();
    this.carregarAniversariantes();
    this.carregarMembrosPararamDeContribuir();
  }

  /**
   * Membros reais que contribuíam com dízimos e pararam há ~2 meses ou mais
   * (último dízimo há 60+ dias). Ordenados por quem está há mais tempo sem contribuir.
   */
  carregarMembrosPararamDeContribuir(): void {
    this.membroService.listar().subscribe({
      next: (membrosLista) => {
        this.dizimoService.listar({}).subscribe({
          next: (dizimos) => {
            const corte = new Date();
            corte.setDate(corte.getDate() - 60);
            const ultimoPorMembro = new Map<number, { data: string; total: number }>();
            for (const d of dizimos) {
              if (d.membroId == null || !d.data) continue;
              const atual = ultimoPorMembro.get(d.membroId);
              if (!atual) {
                ultimoPorMembro.set(d.membroId, { data: d.data, total: 1 });
              } else {
                atual.total++;
                if (d.data.substring(0, 10) > atual.data.substring(0, 10)) atual.data = d.data;
              }
            }

            const hoje = new Date();
            hoje.setHours(0, 0, 0, 0);
            const pararam: MembroParouDeContribuir[] = [];
            for (const membro of membrosLista) {
              if (membro.nome.trim().toLowerCase().startsWith('a cadastrar')) continue;
              const ultimo = ultimoPorMembro.get(membro.id);
              if (!ultimo) continue; // nunca dizimou: fora da regra
              const dataUltimo = new Date(`${ultimo.data.substring(0, 10)}T00:00:00`);
              if (isNaN(dataUltimo.getTime()) || dataUltimo.getTime() > corte.getTime()) continue;
              const dias = Math.floor((hoje.getTime() - dataUltimo.getTime()) / 86_400_000);
              pararam.push({
                membro,
                ultimoDizimo: ultimo.data,
                totalDizimos: ultimo.total,
                diasSemContribuir: dias,
              });
            }
            pararam.sort(
              (a, b) =>
                b.diasSemContribuir - a.diasSemContribuir ||
                a.membro.nome.localeCompare(b.membro.nome, 'pt-BR'),
            );
            this.membrosPararamDeContribuir.set(pararam);
          },
          error: () => this.membrosPararamDeContribuir.set([]),
        });
      },
      error: () => this.membrosPararamDeContribuir.set([]),
    });
  }

  /**
   * Carrega a configuração global e, se os aniversários estiverem habilitados,
   * busca os aniversariantes do mês corrente (membros reais, sem os placeholders
   * "A cadastrar"), ordenados pelo dia do mês.
   */
  carregarAniversariantes(): void {
    this.configuracaoService.obterAniversariosDashboard().subscribe({
      next: (cfg) => {
        this.exibirAniversariosDashboard.set(cfg.exibirAniversariosDashboard);
        if (!cfg.exibirAniversariosDashboard) {
          this.aniversariantesMes.set([]);
          this.casamentosMes.set([]);
        } else {
          this.carregarAniversariantesDoMes();
        }
      },
      error: () => {
        this.exibirAniversariosDashboard.set(true);
        this.carregarAniversariantesDoMes();
      },
    });
  }

  carregarAniversariantesDoMes(): void {
    const mesAtual = new Date().getMonth() + 1;
    this.membroService.listar().subscribe({
      next: (lista) => {
        const reais = lista.filter((m) => !m.nome.trim().toLowerCase().startsWith('a cadastrar'));
        const doMes = (data?: string | null): boolean =>
          !!data && Number(data.substring(5, 7)) === mesAtual;
        const ordenarPorDia = (campo: 'dataNascimento' | 'dataCasamento') =>
          (a: Membro, b: Membro): number => {
            const diaA = Number((a[campo] ?? '').substring(8, 10));
            const diaB = Number((b[campo] ?? '').substring(8, 10));
            return diaA - diaB || a.nome.localeCompare(b.nome, 'pt-BR');
          };

        this.aniversariantesMes.set(
          reais.filter((m) => doMes(m.dataNascimento)).sort(ordenarPorDia('dataNascimento')),
        );
        this.casamentosMes.set(
          reais.filter((m) => doMes(m.dataCasamento)).sort(ordenarPorDia('dataCasamento')),
        );
      },
      error: () => {
        this.aniversariantesMes.set([]);
        this.casamentosMes.set([]);
      },
    });
  }

  /** Salva a configuração global: todos os aniversários aparecem ou nenhum aparece. */
  alternarExibicaoAniversarios(valor: boolean): void {
    this.exibirAniversariosDashboard.set(valor);
    if (!valor) {
      this.aniversariantesMes.set([]);
      this.casamentosMes.set([]);
    }
    this.configuracaoService.atualizarAniversariosDashboard(valor).subscribe({
      next: (cfg) => {
        this.exibirAniversariosDashboard.set(cfg.exibirAniversariosDashboard);
        if (cfg.exibirAniversariosDashboard) {
          this.carregarAniversariantesDoMes();
        } else {
          this.aniversariantesMes.set([]);
          this.casamentosMes.set([]);
        }
      },
      error: (err) => {
        this.exibirAniversariosDashboard.set(!valor);
        this.erro.set(mensagemErro(err));
        if (!valor) this.carregarAniversariantesDoMes();
      },
    });
  }

  /** Nome do mês corrente capitalizado (ex.: "Dezembro"). */
  mesAtualNome(): string {
    const mes = new Date().toLocaleDateString('pt-BR', { month: 'long' });
    return mes.charAt(0).toUpperCase() + mes.slice(1);
  }

  /** Quantos anos se completam nesta ocorrência anual da data (nascimento ou casamento). */
  anosQueFaraEm(data?: string | null): number | null {
    if (!data) return null;
    const ano = Number(data.substring(0, 4));
    return isNaN(ano) ? null : new Date().getFullYear() - ano;
  }

  /** Idade que a pessoa completa neste aniversário. */
  idadeQueFara(membro: Membro): number | null {
    return this.anosQueFaraEm(membro.dataNascimento);
  }

  /** Anos de casado completados neste aniversário de casamento. */
  anosDeCasamento(membro: Membro): number | null {
    return this.anosQueFaraEm(membro.dataCasamento);
  }

  /** A data (nascimento ou casamento) é hoje? */
  aniversarioHojeEm(data?: string | null): boolean {
    if (!data) return false;
    const hoje = new Date();
    return Number(data.substring(5, 7)) === hoje.getMonth() + 1
      && Number(data.substring(8, 10)) === hoje.getDate();
  }

  /** Aniversário de nascimento é hoje? */
  aniversarioHoje(membro: Membro): boolean {
    return this.aniversarioHojeEm(membro.dataNascimento);
  }

  /** Campanhas ativas para o cartão do Dashboard (uma linha por campanha, com seu próprio %). */
  carregarCampanhas(): void {
    this.campanhaService.listar().subscribe({
      next: (lista) => this.campanhasAtivas.set(lista.filter((c) => c.status === 'ATIVA')),
      error: () => this.campanhasAtivas.set([]),
    });
  }

  totalArrecadadoCampanhasAtivas(): number {
    return this.campanhasAtivas().reduce((soma, c) => soma + Number(c.totalArrecadado || 0), 0);
  }

  /** Percentual formatado com uma casa decimal, ou máscara enquanto os valores estiverem ocultos. */
  percentualFormatado(valor: number): string {
    if (!this.valoresVisiveis()) {
      return '••';
    }
    return Number(valor || 0).toLocaleString('pt-BR', { minimumFractionDigits: 1, maximumFractionDigits: 1 });
  }

  /** Cotação do dólar e taxa Selic do dia (fontes públicas; fora da máscara do olho por serem dados públicos de mercado). */
  carregarIndicadores(): void {
    this.carregandoIndicadores.set(true);
    let pendentes = 2;
    const concluiu = () => {
      pendentes--;
      if (pendentes <= 0) this.carregandoIndicadores.set(false);
    };
    this.indicadoresService.getDolarHoje().subscribe({
      next: (dolar) => { this.dolarHoje.set(dolar); concluiu(); },
      error: () => concluiu(),
    });
    this.indicadoresService.getTaxaSelic().subscribe({
      next: (selic) => { this.taxaSelic.set(selic); concluiu(); },
      error: () => concluiu(),
    });
  }

  /** "2026-12-10 17:27:39" (AwesomeAPI) -> "10/12/2026 17:27" */
  formatarDataHora(dataHoraApi: string): string {
    const m = /^(\d{4})-(\d{2})-(\d{2})[ ](\d{2}):(\d{2})/.exec(dataHoraApi ?? '');
    return m ? `${m[3]}/${m[2]}/${m[1]} ${m[4]}:${m[5]}` : (dataHoraApi ?? '');
  }

  /** Execução (%) das receitas do planejamento do ano corrente, para o cartão do Dashboard. */
  carregarPlanejamento(): void {
    const ano = new Date().getFullYear();
    this.planejamentoAno.set(ano);
    this.planejamentoService.listar().subscribe({
      next: (lista) => {
        const atual = lista.find((p) => p.ano === ano);
        if (!atual) {
          this.planejamentoExecucao.set(null);
          return;
        }
        this.planejamentoService.listarItens(atual.id).subscribe({
          next: (itens) => {
            const receitas = itens.filter((i) => i.tipo === 'RECEITA');
            const previsto = receitas.reduce((soma, i) => soma + Number(i.valorPrevisto || 0), 0);
            const realizado = receitas.reduce((soma, i) => soma + Number(i.valorRealizado || 0), 0);
            this.planejamentoExecucao.set(previsto > 0 ? (realizado / previsto) * 100 : 0);
          },
          error: () => this.planejamentoExecucao.set(null),
        });
      },
      error: () => this.planejamentoExecucao.set(null),
    });
  }

  /** Totais de reservas e investimentos (saldos atuais) para os cartões do Dashboard. */
  carregarReservas(): void {
    this.reservaService.listar().subscribe({
      next: (contas) => {
        this.reservasTotal.set(contas.filter((c) => c.tipo === 'RESERVA')
          .reduce((soma, c) => soma + Number(c.saldoAtual || 0), 0));
        this.investimentosTotal.set(contas.filter((c) => c.tipo === 'INVESTIMENTO')
          .reduce((soma, c) => soma + Number(c.saldoAtual || 0), 0));
      },
      error: () => { this.reservasTotal.set(0); this.investimentosTotal.set(0); },
    });
  }

  /** Resumo simples do patrimônio (itens e valor total) para o cartão do Dashboard. */
  carregarPatrimonio(): void {
    this.patrimonioService.listar().subscribe({
      next: (bens) => {
        this.patrimonioItens.set(bens.reduce((soma, b) => soma + Number(b.quantidade || 0), 0));
        this.patrimonioValor.set(bens.reduce(
          (soma, b) => soma + (b.valorTotal !== undefined && b.valorTotal !== null
            ? Number(b.valorTotal)
            : Number(b.quantidade || 0) * Number(b.valorUnitario || 0)), 0));
      },
      error: () => { this.patrimonioItens.set(0); this.patrimonioValor.set(0); },
    });
  }

  /** Lembretes: contas vencidas, vencendo hoje e vencendo em até 5 dias — somente as ainda não pagas. */
  carregarLembreteVencimento(): void {
    this.despesaService.vencendoHoje().subscribe({
      next: (lista) => this.contasVencendoHoje.set(lista),
      error: () => this.contasVencendoHoje.set([]),
    });
    this.despesaService.vencidas().subscribe({
      next: (lista) => this.despesasVencidas.set(lista),
      error: () => this.despesasVencidas.set([]),
    });
    this.despesaService.vencendoEmAte5Dias().subscribe({
      next: (lista) => this.despesasVencendoEm5Dias.set(lista),
      error: () => this.despesasVencendoEm5Dias.set([]),
    });
    this.despesaService.espacoComprovantes().subscribe({
      next: (espaco) => this.espacoComprovantes.set(espaco),
      error: () => this.espacoComprovantes.set(null),
    });
  }

  /** Bytes em formato legível (KB/MB/GB). */
  formatarBytes(bytes: number): string {
    if (!bytes || bytes <= 0) return '0 B';
    const unidades = ['B', 'KB', 'MB', 'GB', 'TB'];
    const i = Math.min(unidades.length - 1, Math.floor(Math.log(bytes) / Math.log(1024)));
    const valor = bytes / Math.pow(1024, i);
    return `${valor.toLocaleString('pt-BR', { maximumFractionDigits: 1 })} ${unidades[i]}`;
  }

  /** Dias que faltam para vencer (vencimento futuro próximo). */
  diasParaVencer(dataVencimento?: string | null): number {
    if (!dataVencimento) return 0;
    const venc = new Date(`${dataVencimento.substring(0, 10)}T00:00:00`);
    const hoje = new Date();
    hoje.setHours(0, 0, 0, 0);
    const diff = venc.getTime() - hoje.getTime();
    return isNaN(diff) ? 0 : Math.max(0, Math.floor(diff / 86_400_000));
  }

  /** Dias em atraso de uma conta vencida (vencimento até ontem). */
  diasEmAtraso(dataVencimento?: string | null): number {
    if (!dataVencimento) return 0;
    const venc = new Date(`${dataVencimento.substring(0, 10)}T00:00:00`);
    const hoje = new Date();
    hoje.setHours(0, 0, 0, 0);
    const diff = hoje.getTime() - venc.getTime();
    return isNaN(diff) ? 0 : Math.max(0, Math.floor(diff / 86_400_000));
  }

  limparPeriodo(): void {
    this.inicio = '';
    this.fim = '';
    this.carregar();
  }

  /** Gera e baixa o PDF de dízimos e ofertas por membro no período filtrado. */
  baixarRelatorioPdf(): void {
    this.erro.set('');
    this.gerandoPdf.set(true);
    this.relatorioService.gerarRelatorioDizimosOfertasPdf(
      this.inicio || undefined,
      this.fim || undefined,
    ).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        const periodo = this.inicio && this.fim ? `_${this.inicio}_${this.fim}` : '';
        a.href = url;
        a.download = `relatorio-dizimos-ofertas${periodo}.pdf`;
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

  entradasPorTipo(): { tipo: TipoOferta; valor: number }[] {
    const r = this.resumo();
    if (!r) return [];
    return TIPOS_OFERTA
      .map((t) => ({ tipo: t.valor, valor: r.ofertasPorTipo[t.valor] ?? 0 }))
      .filter((x) => x.valor > 0)
      .sort((a, b) => b.valor - a.valor);
  }

  maiorOfertaPorTipo(): number {
    return Math.max(0, ...this.entradasPorTipo().map((x) => x.valor));
  }

  percentual(valor: number): number {
    const maior = this.maiorOfertaPorTipo();
    return maior > 0 ? Math.round((valor / maior) * 100) : 0;
  }

  /** Card sendo arrastado pelo punho ⠿ (reordenação visual temporária, sem salvar). */
  private cardArrastado: HTMLElement | null = null;

  aoIniciarArrasto(event: DragEvent): void {
    const handle = (event.target as HTMLElement).closest?.('.card-handle');
    const card = handle?.closest('.card') as HTMLElement | null;
    if (!card) return;
    this.cardArrastado = card;
    card.classList.add('card-arrastando');
    if (event.dataTransfer) {
      event.dataTransfer.effectAllowed = 'move';
      try {
        event.dataTransfer.setData('text/plain', 'card');
        event.dataTransfer.setDragImage(card, 20, 20);
      } catch {
        /* drag image é opcional */
      }
    }
  }

  aoPassarSobre(event: DragEvent): void {
    if (!this.cardArrastado) return;
    const alvo = this.cardDestino(event);
    if (alvo) event.preventDefault();
  }

  aoSoltar(event: DragEvent): void {
    const card = this.cardArrastado;
    if (!card) return;
    event.preventDefault();
    const alvo = this.cardDestino(event);
    if (alvo) {
      const rect = alvo.getBoundingClientRect();
      const depois = event.clientY > rect.top + rect.height / 2;
      alvo.parentElement?.insertBefore(card, depois ? alvo.nextSibling : alvo);
    }
    this.aoTerminarArrasto();
  }

  aoTerminarArrasto(): void {
    this.cardArrastado?.classList.remove('card-arrastando');
    document.querySelectorAll('.card-destino-arrasto').forEach((el) => el.classList.remove('card-destino-arrasto'));
    this.cardArrastado = null;
  }

  /** Card sob o cursor (na mesma grade/seção do card arrastado), com destaque visual. */
  private cardDestino(event: DragEvent): HTMLElement | null {
    document.querySelectorAll('.card-destino-arrasto').forEach((el) => el.classList.remove('card-destino-arrasto'));
    const alvo = (event.target as HTMLElement).closest?.('.card') as HTMLElement | null;
    if (!this.cardArrastado || !alvo || alvo === this.cardArrastado) return null;
    if (alvo.parentElement !== this.cardArrastado.parentElement) return null;
    alvo.classList.add('card-destino-arrasto');
    return alvo;
  }

  alternarVisibilidade(): void {
    this.valoresVisiveis.update((v) => !v);
  }

  /** Verdadeiro quando a pagina foi carregada via recarga (F5 / Ctrl+R), nao pela primeira navegacao. */
  private ehRecargaDaPagina(): boolean {
    try {
      const nav = performance.getEntriesByType?.('navigation')?.[0] as PerformanceNavigationTiming | undefined;
      return nav?.type === 'reload';
    } catch {
      return false;
    }
  }

  /** Valor em R$ formatado, ou máscara enquanto os valores estiverem ocultos. */
  moeda(valor: number): string {
    if (!this.valoresVisiveis()) {
      return 'R$ ••••••';
    }
    return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(valor ?? 0);
  }

  /** Percentual formatado (sem o sinal %), ou máscara enquanto oculto. */
  percentualMascarado(valor: number | null): string {
    if (!this.valoresVisiveis() || valor === null) {
      return '••';
    }
    return String(Math.round(valor));
  }

  /** 70% das entradas no período selecionado (arredondado para centavos). */
  valorSetentaPorCento(): number {
    const entradas = this.resumo()?.entradas ?? 0;
    return Math.round(entradas * 0.7 * 100) / 100;
  }

  /** 30% restantes das entradas, para que 70% + 30% fechem exatamente o total de entradas. */
  valorTrintaPorCento(): number {
    const entradas = this.resumo()?.entradas ?? 0;
    return Math.round((entradas - this.valorSetentaPorCento()) * 100) / 100;
  }

  /** Despesas não pagas do período: total do card menos as pagas usadas nos cálculos. */
  despesasNaoPagas(): number {
    const r = this.resumo();
    if (!r) return 0;
    return Math.max(0, Math.round((r.totalDespesas - r.totalDespesasPagas) * 100) / 100);
  }

  /** Valor para investimento: o Valor para Despesas 30% menos as despesas pagas do período. */
  valorParaInvestimento(): number {
    const despesas = this.resumo()?.totalDespesasPagas ?? 0;
    return Math.round((this.valorTrintaPorCento() - despesas) * 100) / 100;
  }
}
