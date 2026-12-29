export type FormaPagamento = 'PIX' | 'DINHEIRO';

export type TipoOferta =
  | 'MISSIONARIA'
  | 'ESCOLA_BIBLICA_DOMINICAL'
  | 'ASSISTENCIA_SOCIAL'
  | 'USO_INTERNO_CONGREGACAO'
  | 'ALCADA'
  | 'ESPECIAL';

export type CategoriaDespesa =
  | 'ENERGIA'
  | 'AGUA'
  | 'ALUGUEL'
  | 'MANUTENCAO_PREDIAL'
  | 'MATERIAIS'
  | 'SALARIO_ENCARGOS'
  | 'ASSISTENCIA_SOCIAL'
  | 'DIVULGACAO'
  | 'COMBUSTIVEL'
  | 'LIMPEZA_TEMPLO'
  | 'MONITORAMENTO_SEGURANCA'
  | 'AJUDA_DE_CUSTO'
  | 'ALIMENTACAO'
  | 'OUTRAS';

export type CargoMembro =
  | 'PASTOR'
  | 'PRESBITERO'
  | 'EVANGELISTA'
  | 'DIACONO'
  | 'COOPERADOR'
  | 'LIDER_DEPARTAMENTO'
  | 'TESOUREIRO'
  | 'SECRETARIO'
  | 'SUPERINTENDENTE'
  | 'MEMBRO';

export const CARGOS_MEMBRO: { valor: CargoMembro; rotulo: string }[] = [
  { valor: 'PASTOR', rotulo: 'Pastor' },
  { valor: 'PRESBITERO', rotulo: 'Presbítero' },
  { valor: 'EVANGELISTA', rotulo: 'Evangelista' },
  { valor: 'DIACONO', rotulo: 'Diácono' },
  { valor: 'COOPERADOR', rotulo: 'Cooperador' },
  { valor: 'LIDER_DEPARTAMENTO', rotulo: 'Líder de Departamento' },
  { valor: 'TESOUREIRO', rotulo: 'Tesoureiro' },
  { valor: 'SECRETARIO', rotulo: 'Secretário(a)' },
  { valor: 'SUPERINTENDENTE', rotulo: 'Superintendente' },
  { valor: 'MEMBRO', rotulo: 'Membro' },
];

export const rotuloCargoMembro = (cargo?: CargoMembro | null): string =>
  CARGOS_MEMBRO.find((c) => c.valor === cargo)?.rotulo ?? 'Membro';

export interface Membro {
  id: number;
  nome: string;
  email: string;
  cpf: string;
  telefone: string;
  /** Data de nascimento/aniversário (ISO yyyy-MM-dd); pode ser null em cadastros antigos. */
  dataNascimento?: string | null;
  /** Data de casamento (ISO yyyy-MM-dd); pode ser null em cadastros antigos. */
  dataCasamento?: string | null;
  cargo?: CargoMembro | null;
}

/** Configuração global de exibição dos aniversários (nascimento e casamento) no dashboard. */
export interface ConfiguracaoAniversariosDashboard {
  exibirAniversariosDashboard: boolean;
}

/** Resposta paginada de membros (GET /api/membros/paginado). */
export interface PaginaMembros {
  conteudo: Membro[];
  pagina: number;
  tamanho: number;
  totalElementos: number;
  totalPaginas: number;
}

export interface MembroRequest {
  nome: string;
  email: string;
  cpf: string;
  telefone: string;
  /** Opcional: null quando o aniversário não é informado. */
  dataNascimento: string | null;
  /** Opcional: null quando o membro não é casado. */
  dataCasamento: string | null;
  cargo: CargoMembro;
}

export interface Dizimo {
  id: number;
  membroId: number;
  membroNome?: string;
  valor: number;
  formaPagamento: FormaPagamento;
  data: string;
  observacao?: string;
  temComprovante?: boolean;
  comprovanteNome?: string | null;
  comprovanteTipo?: string | null;
  comprovanteTamanho?: number | null;
}

/** Resposta paginada de dízimos (GET /api/dizimos/paginado); totalValor = soma de todos os filtrados. */
export interface PaginaDizimos {
  conteudo: Dizimo[];
  pagina: number;
  tamanho: number;
  totalElementos: number;
  totalPaginas: number;
  totalValor: number;
}

export interface Oferta {
  id: number;
  membroId?: number | null;
  membroNome?: string;
  tipo: TipoOferta;
  valor: number;
  formaPagamento: FormaPagamento;
  data: string;
  observacao?: string;
  campanhaId?: number | null;
  campanhaNome?: string;
  /** false = nao entra nos totais do Dashboard (padrao true) */
  contabilizarDashboard?: boolean;
  temComprovante?: boolean;
  comprovanteNome?: string | null;
  comprovanteTipo?: string | null;
  comprovanteTamanho?: number | null;
}

/** Espaço ocupado pelos comprovantes e uso do disco do servidor. */
export interface EspacoComprovantes {
  arquivosBytes: number;
  arquivosQuantidade: number;
  discoTotalBytes: number;
  discoLivreBytes: number;
  usoPercentual: number;
}

export interface Despesa {
  id: number;
  descricao: string;
  categoria: CategoriaDespesa;
  valor: number;
  formaPagamento: FormaPagamento;
  data: string;
  observacao?: string;
  /** Data de vencimento da conta (ISO yyyy-MM-dd); null em lançamentos antigos. */
  dataVencimento?: string | null;
  paga?: boolean;
  dataPagamento?: string | null;
  /** Membro vinculado à despesa — opcional; null quando não vinculado. */
  membroId?: number | null;
  /** Recibo de pagamento vinculado à despesa — opcional; null quando sem recibo associado. */
  reciboId?: number | null;
  /** Tipo da oferta utilizada para pagar a despesa — opcional; null quando não informado. */
  tipoOfertaUtilizada?: TipoOferta | null;
}

/** Recibo de pagamento/reembolso (formulário do recibo em papel). */
export interface Recibo {
  id: number;
  valor: number;
  valorExtenso?: string | null;
  referenteA?: string | null;
  data: string;
  nome: string;
  rg?: string | null;
  cpf?: string | null;
}

/** Fechamento de um mês/ano: trava lançamentos do período; guarda quem fechou e quando. */
export interface FechamentoMes {
  id: number;
  ano: number;
  mes: number;
  fechadoPor: string;
  fechadoEm: string;
}

/** Resposta paginada de ofertas (GET /api/ofertas/paginado); totalValor = soma de todas as filtradas. */
export interface PaginaOfertas {
  conteudo: Oferta[];
  pagina: number;
  tamanho: number;
  totalElementos: number;
  totalPaginas: number;
  totalValor: number;
}

/** Resposta paginada de despesas (GET /api/despesas/paginado); totalValor = soma de todas as filtradas. */
export interface PaginaDespesas {
  conteudo: Despesa[];
  pagina: number;
  tamanho: number;
  totalElementos: number;
  totalPaginas: number;
  totalValor: number;
}

export type CategoriaPatrimonio =
  | 'MOBILIARIO'
  | 'EQUIPAMENTOS'
  | 'AUDIO_VIDEO'
  | 'INSTRUMENTOS_MUSICAIS'
  | 'INFORMATICA'
  | 'COZINHA'
  | 'VEICULO'
  | 'IMOVEL'
  | 'RESERVAS'
  | 'INVESTIMENTOS'
  | 'OUTROS';

export type SituacaoPatrimonio = 'BOM' | 'REGULAR' | 'RUIM' | 'EM_MANUTENCAO' | 'BAIXADO';

export interface Patrimonio {
  id: number;
  descricao: string;
  categoria: CategoriaPatrimonio;
  quantidade: number;
  valorUnitario: number;
  valorTotal: number;
  dataAquisicao?: string | null;
  situacao: SituacaoPatrimonio;
  localizacao?: string;
  responsavel?: string;
  numeroPatrimonio?: string;
  observacao?: string;
}

export const CATEGORIAS_PATRIMONIO: { valor: CategoriaPatrimonio; rotulo: string }[] = [
  { valor: 'MOBILIARIO', rotulo: 'Mobiliário' },
  { valor: 'EQUIPAMENTOS', rotulo: 'Equipamentos' },
  { valor: 'AUDIO_VIDEO', rotulo: 'Áudio e Vídeo' },
  { valor: 'INSTRUMENTOS_MUSICAIS', rotulo: 'Instrumentos Musicais' },
  { valor: 'INFORMATICA', rotulo: 'Informática' },
  { valor: 'COZINHA', rotulo: 'Cozinha' },
  { valor: 'VEICULO', rotulo: 'Veículo' },
  { valor: 'IMOVEL', rotulo: 'Imóvel' },
  { valor: 'RESERVAS', rotulo: 'Reservas' },
  { valor: 'INVESTIMENTOS', rotulo: 'Investimentos' },
  { valor: 'OUTROS', rotulo: 'Outros' },
];

export const SITUACOES_PATRIMONIO: { valor: SituacaoPatrimonio; rotulo: string }[] = [
  { valor: 'BOM', rotulo: 'Bom' },
  { valor: 'REGULAR', rotulo: 'Regular' },
  { valor: 'RUIM', rotulo: 'Ruim' },
  { valor: 'EM_MANUTENCAO', rotulo: 'Em manutenção' },
  { valor: 'BAIXADO', rotulo: 'Baixado' },
];

export const rotuloCategoriaPatrimonio = (categoria: CategoriaPatrimonio): string =>
  CATEGORIAS_PATRIMONIO.find((c) => c.valor === categoria)?.rotulo ?? categoria;

export const rotuloSituacaoPatrimonio = (situacao: SituacaoPatrimonio): string =>
  SITUACOES_PATRIMONIO.find((s) => s.valor === situacao)?.rotulo ?? situacao;

export type TipoReservaInvestimento = 'RESERVA' | 'INVESTIMENTO';

export type TipoMovimentacao = 'APORTE' | 'RENDIMENTO' | 'RESGATE' | 'TAXA';

export interface ReservaInvestimento {
  id: number;
  nome: string;
  tipo: TipoReservaInvestimento;
  instituicao?: string;
  saldoInicial: number;
  totalAportes: number;
  totalResgates: number;
  totalRendimentos: number;
  totalTaxas: number;
  saldoAtual: number;
  dataAbertura?: string | null;
  ativo: boolean;
  observacao?: string;
}

export interface MovimentacaoReserva {
  id: number;
  contaId: number;
  contaNome?: string;
  tipo: TipoMovimentacao;
  valor: number;
  valorComSinal: number;
  data: string;
  observacao?: string;
}

export const TIPOS_RESERVA_INVESTIMENTO: { valor: TipoReservaInvestimento; rotulo: string }[] = [
  { valor: 'RESERVA', rotulo: 'Reserva' },
  { valor: 'INVESTIMENTO', rotulo: 'Investimento' },
];

export const TIPOS_MOVIMENTACAO: { valor: TipoMovimentacao; rotulo: string }[] = [
  { valor: 'APORTE', rotulo: 'Aporte' },
  { valor: 'RENDIMENTO', rotulo: 'Rendimento' },
  { valor: 'RESGATE', rotulo: 'Resgate' },
  { valor: 'TAXA', rotulo: 'Taxa/Encargo' },
];

export const rotuloTipoReserva = (tipo: TipoReservaInvestimento): string =>
  tipo === 'RESERVA' ? 'Reserva' : 'Investimento';

export const rotuloTipoMovimentacao = (tipo: TipoMovimentacao): string =>
  TIPOS_MOVIMENTACAO.find((t) => t.valor === tipo)?.rotulo ?? tipo;

export type TipoItemOrcamento = 'RECEITA' | 'DESPESA';

export type CategoriaReceitaOrcamento = 'DIZIMOS' | 'OFERTAS' | 'OUTRAS_RECEITAS';

export interface PlanejamentoOrcamento {
  id: number;
  ano: number;
  nome: string;
  observacao?: string;
}

export interface ItemPlanejamento {
  id: number;
  planejamentoId: number;
  tipo: TipoItemOrcamento;
  categoriaReceita?: CategoriaReceitaOrcamento | null;
  categoriaDespesa?: CategoriaDespesa | null;
  descricao: string;
  valorPrevisto: number;
  valorRealizado: number;
  valorRealizadoInformado?: number | null;
  saldo: number;
  percentualExecucao: number;
  observacao?: string;
}

export const TIPOS_ITEM_ORCAMENTO: { valor: TipoItemOrcamento; rotulo: string }[] = [
  { valor: 'RECEITA', rotulo: 'Receita' },
  { valor: 'DESPESA', rotulo: 'Despesa' },
];

export const CATEGORIAS_RECEITA_ORCAMENTO: { valor: CategoriaReceitaOrcamento; rotulo: string }[] = [
  { valor: 'DIZIMOS', rotulo: 'Dízimos' },
  { valor: 'OFERTAS', rotulo: 'Ofertas' },
  { valor: 'OUTRAS_RECEITAS', rotulo: 'Outras Receitas' },
];

export const rotuloCategoriaReceitaOrcamento = (categoria?: CategoriaReceitaOrcamento | null): string =>
  categoria ? (CATEGORIAS_RECEITA_ORCAMENTO.find((c) => c.valor === categoria)?.rotulo ?? categoria) : '—';

export type StatusCampanha = 'NAO_INICIADA' | 'ATIVA' | 'CONCLUIDA' | 'ENCERRADA';

export interface Campanha {
  id: number;
  nome: string;
  descricao?: string;
  meta: number;
  totalArrecadado: number;
  percentual: number;
  falta: number;
  status: StatusCampanha;
  dataInicio: string;
  dataFim: string;
  observacao?: string;
}

export const rotuloStatusCampanha = (status: StatusCampanha): string => {
  switch (status) {
    case 'ATIVA': return 'Ativa';
    case 'CONCLUIDA': return 'Concluída';
    case 'ENCERRADA': return 'Encerrada';
    default: return 'Não iniciada';
  }
};

export interface ResumoFinanceiro {
  totalDizimos: number;
  totalOfertas: number;
  /** Todas as despesas do período (pagas e não pagas), exibidas no card. */
  totalDespesas: number;
  /** Somente despesas pagas do período, usadas nas bases de cálculo do dashboard. */
  totalDespesasPagas: number;
  entradas: number;
  saldo: number;
  ofertasPorTipo: Partial<Record<TipoOferta, number>>;
  entradasPorFormaPagamento: Partial<Record<FormaPagamento, number>>;
  dizimosPorFormaPagamento: Partial<Record<FormaPagamento, number>>;
  ofertasPorFormaPagamento: Partial<Record<FormaPagamento, number>>;
  totalMembros: number;
}

export const TIPOS_OFERTA: { valor: TipoOferta; rotulo: string }[] = [
  { valor: 'MISSIONARIA', rotulo: 'Oferta Missionária' },
  { valor: 'ESCOLA_BIBLICA_DOMINICAL', rotulo: 'Escola Bíblica Dominical' },
  { valor: 'ASSISTENCIA_SOCIAL', rotulo: 'Assistência Social' },
  { valor: 'USO_INTERNO_CONGREGACAO', rotulo: 'Uso Interno Congregação' },
  { valor: 'ALCADA', rotulo: 'Oferta destinada SEDE' },
  { valor: 'ESPECIAL', rotulo: 'Oferta Especial' },
];

export const CATEGORIAS_DESPESA: { valor: CategoriaDespesa; rotulo: string }[] = [
  { valor: 'ENERGIA', rotulo: 'Energia' },
  { valor: 'AGUA', rotulo: 'Água' },
  { valor: 'ALUGUEL', rotulo: 'Aluguel' },
  { valor: 'MANUTENCAO_PREDIAL', rotulo: 'Manutenção Predial' },
  { valor: 'MATERIAIS', rotulo: 'Materiais' },
  { valor: 'SALARIO_ENCARGOS', rotulo: 'Salário e Encargos' },
  { valor: 'ASSISTENCIA_SOCIAL', rotulo: 'Assistência Social' },
  { valor: 'DIVULGACAO', rotulo: 'Divulgação' },
  { valor: 'COMBUSTIVEL', rotulo: 'Combustível' },
  { valor: 'LIMPEZA_TEMPLO', rotulo: 'Limpeza Templo' },
  { valor: 'MONITORAMENTO_SEGURANCA', rotulo: 'Monitoramento e Segurança' },
  { valor: 'AJUDA_DE_CUSTO', rotulo: 'Ajuda de Custo' },
  { valor: 'ALIMENTACAO', rotulo: 'Alimentação' },
  { valor: 'OUTRAS', rotulo: 'Outras' },
];

export const FORMAS_PAGAMENTO: { valor: FormaPagamento; rotulo: string }[] = [
  { valor: 'PIX', rotulo: 'PIX' },
  { valor: 'DINHEIRO', rotulo: 'Dinheiro' },
];

export const rotuloTipoOferta = (tipo: TipoOferta): string =>
  TIPOS_OFERTA.find((t) => t.valor === tipo)?.rotulo ?? tipo;

export const rotuloCategoriaDespesa = (categoria: CategoriaDespesa): string =>
  CATEGORIAS_DESPESA.find((c) => c.valor === categoria)?.rotulo ?? categoria;

export const rotuloFormaPagamento = (forma: FormaPagamento): string =>
  forma === 'PIX' ? 'PIX' : 'Dinheiro';

/** Usuário logado (Pastor ou Tesoureiro); trocarSenhaObrigatorio = senha inicial/redefinida ainda não trocada. */
export interface UsuarioAutenticado {
  membroId: number;
  nome: string;
  email: string;
  cargo: CargoMembro;
  cargoDescricao?: string | null;
  trocarSenhaObrigatorio: boolean;
}

/** Departamento da igreja; pode ter vários responsáveis, todos membros cadastrados. */
export interface DepartamentoResponsavel {
  id: number;
  nome: string;
}

export interface Departamento {
  id: number;
  nome: string;
  responsaveis: DepartamentoResponsavel[];
  tipoOferta?: TipoOferta | null;
  descricao?: string | null;
  criadoEm?: string | null;
}

export interface DepartamentoRequest {
  nome: string;
  responsaveisIds: number[];
  tipoOferta?: TipoOferta | null;
  descricao?: string | null;
}

export interface MensagemSimples {
  mensagem: string;
}

/** Mensagem amigável a partir do erro da API. */
export function mensagemErro(err: unknown): string {
  const e = err as { error?: { erro?: string; mensagens?: string[] } };
  if (e?.error?.mensagens?.length) return e.error.mensagens.join(' • ');
  if (e?.error?.erro) return e.error.erro;
  return 'Não foi possível concluir a operação. Verifique se o backend está em execução (porta 8080).';
}

export const hojeIso = (): string => new Date().toISOString().substring(0, 10);
