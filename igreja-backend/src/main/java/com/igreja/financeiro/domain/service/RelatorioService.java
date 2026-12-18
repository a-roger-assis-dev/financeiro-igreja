package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.ConsultaMembro;
import com.igreja.financeiro.domain.model.Despesa;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.DetalheDespesa;
import com.igreja.financeiro.domain.model.DetalheOferta;
import com.igreja.financeiro.domain.model.Dizimo;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.Oferta;
import com.igreja.financeiro.domain.model.RelatorioMembro;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.model.TipoOfertaResumo;
import com.igreja.financeiro.domain.port.in.RelatorioUseCase;
import com.igreja.financeiro.domain.port.out.CampanhaRepositoryPort;
import com.igreja.financeiro.domain.port.out.DespesaRepositoryPort;
import com.igreja.financeiro.domain.port.out.DizimoRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.port.out.OfertaRepositoryPort;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RelatorioService implements RelatorioUseCase {

    /** Trava da consulta histórico: período pesquisável de no máximo 30 dias (fim - início). */
    private static final long MAX_DIAS_PERIODO_CONSULTA = 30;

    private final DizimoRepositoryPort dizimoRepository;
    private final OfertaRepositoryPort ofertaRepository;
    private final MembroRepositoryPort membroRepository;
    private final DespesaRepositoryPort despesaRepository;
    private final CampanhaRepositoryPort campanhaRepository;

    public RelatorioService(DizimoRepositoryPort dizimoRepository,
                            OfertaRepositoryPort ofertaRepository,
                            MembroRepositoryPort membroRepository,
                            DespesaRepositoryPort despesaRepository,
                            CampanhaRepositoryPort campanhaRepository) {
        this.dizimoRepository = dizimoRepository;
        this.ofertaRepository = ofertaRepository;
        this.membroRepository = membroRepository;
        this.despesaRepository = despesaRepository;
        this.campanhaRepository = campanhaRepository;
    }

    @Override
    public List<RelatorioMembro> gerarDizimosOfertasPorMembro(LocalDate inicio, LocalDate fim) {
        Map<Long, RelatorioMembro> porMembro = new LinkedHashMap<>();

        for (Dizimo dizimo : dizimoRepository.findAll(inicio, fim, null, null)) {
            linha(porMembro, dizimo.getMembroId()).adicionarDizimo(dizimo.getValor(), dizimo.getData(), dizimo.getFormaPagamento());
        }
        for (Oferta oferta : ofertaRepository.findAll(inicio, fim, null, null, null, null, null)) {
            linha(porMembro, oferta.getMembroId()).adicionarOferta(oferta.getValor(), oferta.getFormaPagamento());
        }

        List<RelatorioMembro> linhas = new ArrayList<>(porMembro.values());
        linhas.sort(Comparator
                .comparing((RelatorioMembro r) -> r.getMembroId() == null)
                .thenComparing(RelatorioMembro::getMembroNome, String.CASE_INSENSITIVE_ORDER));
        return linhas;
    }

    @Override
    public List<DetalheOferta> detalharOfertas(LocalDate inicio, LocalDate fim, TipoOferta tipo, Long membroId,
                                            Long campanhaId, Boolean semCampanha,
                                            FormaPagamento formaPagamento) {
        List<DetalheOferta> detalhes = new ArrayList<>();
        for (Oferta oferta : ofertaRepository.findAll(inicio, fim, membroId, tipo, campanhaId, semCampanha, formaPagamento)) {
            detalhes.add(new DetalheOferta(
                    oferta.getData(),
                    oferta.getTipo(),
                    nomeDoMembro(oferta.getMembroId()),
                    cargoDoMembro(oferta.getMembroId()),
                    oferta.getFormaPagamento(),
                    oferta.getValor(),
                    oferta.getObservacao(),
                    nomeDaCampanha(oferta.getCampanhaId())));
        }
        // Agrupado por destino/tipo (ordem do enum), depois por data e membro.
        detalhes.sort(Comparator
                .comparing(DetalheOferta::tipo)
                .thenComparing(DetalheOferta::data)
                .thenComparing(DetalheOferta::membroNome, String.CASE_INSENSITIVE_ORDER));
        return detalhes;
    }

    @Override
    public List<Membro> listarMembrosParaRelatorio() {
        // Relatorio de membros nao exibe os placeholders "A cadastrar ..." (cadastros provisorios)
        List<Membro> membros = new ArrayList<>(membroRepository.findAll(null).stream()
                .filter(m -> m.getNome() == null || !m.getNome().trim().toLowerCase().startsWith("a cadastrar"))
                .toList());
        membros.sort(Comparator.comparing(Membro::getNome,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        return membros;
    }

    @Override
    public List<DetalheDespesa> detalharDespesas(LocalDate inicio, LocalDate fim, Boolean paga,
                                                 FormaPagamento formaPagamento) {
        List<DetalheDespesa> detalhes = new ArrayList<>();
        for (Despesa despesa : despesaRepository.findAll(inicio, fim, null, paga, formaPagamento)) {
            detalhes.add(new DetalheDespesa(
                    despesa.getData(),
                    despesa.getDescricao(),
                    despesa.getCategoria(),
                    despesa.getFormaPagamento(),
                    despesa.getValor(),
                    despesa.getObservacao(),
                    despesa.getDataVencimento(),
                    despesa.isPaga(),
                    despesa.getDataPagamento(),
                    despesa.getMembroId() == null ? null : nomeDoMembro(despesa.getMembroId()),
                    despesa.getMembroId() == null ? null : cargoDoMembro(despesa.getMembroId())));
        }
        // Agrupado por categoria (ordem do enum), depois por data e descrição.
        detalhes.sort(Comparator
                .comparing(DetalheDespesa::categoria)
                .thenComparing(DetalheDespesa::data)
                .thenComparing(DetalheDespesa::descricao, String.CASE_INSENSITIVE_ORDER));
        return detalhes;
    }

    /** Trava de datas da consulta histórico: início <= fim e amplitude de no máximo 30 dias. */
    private void validarPeriodoConsulta(LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null) {
            if (fim.isBefore(inicio)) {
                throw new NegocioException("A data inicial não pode ser maior que a data final");
            }
            long dias = java.time.temporal.ChronoUnit.DAYS.between(inicio, fim);
            if (dias > MAX_DIAS_PERIODO_CONSULTA) {
                throw new NegocioException(
                        "Período máximo de " + MAX_DIAS_PERIODO_CONSULTA + " dias por consulta (de "
                                + inicio + " até " + fim + " são " + dias + " dias)");
            }
        }
    }

    @Override
    public ConsultaMembro consultarPorMembro(Long membroId, LocalDate inicio, LocalDate fim) {
        validarPeriodoConsulta(inicio, fim);
        Membro membro = membroRepository.findById(membroId)
                .orElseThrow(() -> new NaoEncontradoException("Membro", membroId));

        List<Dizimo> dizimos = new ArrayList<>(dizimoRepository.findAll(inicio, fim, membroId, null));
        dizimos.sort(Comparator.comparing(Dizimo::getData, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Dizimo::getId, Comparator.nullsLast(Comparator.naturalOrder())));

        // Reaproveita o detalhe de ofertas já existente (com cargo, campanha etc.), restrito ao membro.
        List<DetalheOferta> ofertas = detalharOfertas(inicio, fim, null, membroId, null, null, null);
        ofertas.sort(Comparator.comparing(DetalheOferta::data, Comparator.nullsLast(Comparator.naturalOrder())));

        // Despesas: só entram as vinculadas a este membro (membroId preenchido no lançamento).
        List<DetalheDespesa> despesas = despesaRepository.findAll(inicio, fim, null, null, null).stream()
                .filter(despesa -> membroId.equals(despesa.getMembroId()))
                .map(despesa -> new DetalheDespesa(
                        despesa.getData(),
                        despesa.getDescricao(),
                        despesa.getCategoria(),
                        despesa.getFormaPagamento(),
                        despesa.getValor(),
                        despesa.getObservacao(),
                        despesa.getDataVencimento(),
                        despesa.isPaga(),
                        despesa.getDataPagamento(),
                        nomeDoMembro(despesa.getMembroId()),
                        cargoDoMembro(despesa.getMembroId())))
                .sorted(Comparator.comparing(DetalheDespesa::data, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(DetalheDespesa::descricao, String.CASE_INSENSITIVE_ORDER))
                .toList();

        return new ConsultaMembro(membro, dizimos, ofertas, despesas, inicio, fim);
    }

    @Override
    public List<ConsultaMembro> consultarTodosMembros(LocalDate inicio, LocalDate fim) {
        validarPeriodoConsulta(inicio, fim);
        Map<Long, Membro> membrosPorId = new HashMap<>();
        for (Membro membro : membroRepository.findAll(null)) {
            if (membro.getId() != null) {
                membrosPorId.put(membro.getId(), membro);
            }
        }

        Map<Long, List<Dizimo>> dizimosPorMembro = new HashMap<>();
        for (Dizimo dizimo : dizimoRepository.findAll(inicio, fim, null, null)) {
            if (dizimo.getMembroId() != null) {
                dizimosPorMembro.computeIfAbsent(dizimo.getMembroId(), id -> new ArrayList<>()).add(dizimo);
            }
        }

        Map<Long, List<DetalheOferta>> ofertasPorMembro = new HashMap<>();
        for (Oferta oferta : ofertaRepository.findAll(inicio, fim, null, null, null, null, null)) {
            if (oferta.getMembroId() != null) {
                ofertasPorMembro.computeIfAbsent(oferta.getMembroId(), id -> new ArrayList<>()).add(new DetalheOferta(
                        oferta.getData(),
                        oferta.getTipo(),
                        nomeDoMembro(oferta.getMembroId()),
                        cargoDoMembro(oferta.getMembroId()),
                        oferta.getFormaPagamento(),
                        oferta.getValor(),
                        oferta.getObservacao(),
                        nomeDaCampanha(oferta.getCampanhaId())));
            }
        }

        Map<Long, List<DetalheDespesa>> despesasPorMembro = new HashMap<>();
        for (Despesa despesa : despesaRepository.findAll(inicio, fim, null, null, null)) {
            if (despesa.getMembroId() != null) {
                despesasPorMembro.computeIfAbsent(despesa.getMembroId(), id -> new ArrayList<>()).add(new DetalheDespesa(
                        despesa.getData(),
                        despesa.getDescricao(),
                        despesa.getCategoria(),
                        despesa.getFormaPagamento(),
                        despesa.getValor(),
                        despesa.getObservacao(),
                        despesa.getDataVencimento(),
                        despesa.isPaga(),
                        despesa.getDataPagamento(),
                        nomeDoMembro(despesa.getMembroId()),
                        cargoDoMembro(despesa.getMembroId())));
            }
        }

        // Só entram membros com ao menos um lançamento vinculado no período.
        Set<Long> idsComMovimento = new HashSet<>();
        idsComMovimento.addAll(dizimosPorMembro.keySet());
        idsComMovimento.addAll(ofertasPorMembro.keySet());
        idsComMovimento.addAll(despesasPorMembro.keySet());

        List<ConsultaMembro> consultas = new ArrayList<>();
        for (Long membroId : idsComMovimento) {
            List<Dizimo> dizimos = new ArrayList<>(dizimosPorMembro.getOrDefault(membroId, List.of()));
            dizimos.sort(Comparator.comparing(Dizimo::getData, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(Dizimo::getId, Comparator.nullsLast(Comparator.naturalOrder())));

            List<DetalheOferta> ofertas = ofertasPorMembro.getOrDefault(membroId, List.of());
            ofertas = new ArrayList<>(ofertas);
            ofertas.sort(Comparator.comparing(DetalheOferta::data, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(DetalheOferta::tipo));

            List<DetalheDespesa> despesas = new ArrayList<>(despesasPorMembro.getOrDefault(membroId, List.of()));
            despesas.sort(Comparator.comparing(DetalheDespesa::data, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(DetalheDespesa::descricao, String.CASE_INSENSITIVE_ORDER));

            Membro membro = membrosPorId.get(membroId);
            if (membro == null) {
                membro = new Membro(membroId, "Membro #" + membroId, null, null, null);
            }
            consultas.add(new ConsultaMembro(membro, dizimos, ofertas, despesas, inicio, fim));
        }
        consultas.sort(Comparator.comparing(c -> c.membro().getNome(), String.CASE_INSENSITIVE_ORDER));
        return consultas;
    }

    @Override
    public List<TipoOfertaResumo> gerarRelatorioTiposOferta(LocalDate inicio, LocalDate fim) {
        List<DetalheOferta> todasOfertas = detalharOfertas(inicio, fim, null, null, null, null, null);

        Map<TipoOferta, List<DetalheDespesa>> despesasPorTipo = new HashMap<>();
        for (Despesa despesa : despesaRepository.findAll(inicio, fim, null, null, null)) {
            if (despesa.getTipoOfertaUtilizada() != null) {
                despesasPorTipo.computeIfAbsent(despesa.getTipoOfertaUtilizada(), t -> new ArrayList<>())
                        .add(new DetalheDespesa(
                                despesa.getData(),
                                despesa.getDescricao(),
                                despesa.getCategoria(),
                                despesa.getFormaPagamento(),
                                despesa.getValor(),
                                despesa.getObservacao(),
                                despesa.getDataVencimento(),
                                despesa.isPaga(),
                                despesa.getDataPagamento(),
                                despesa.getMembroId() == null ? null : nomeDoMembro(despesa.getMembroId()),
                                despesa.getMembroId() == null ? null : cargoDoMembro(despesa.getMembroId())));
            }
        }

        List<TipoOfertaResumo> resumo = new ArrayList<>();
        for (TipoOferta tipo : TipoOferta.values()) {
            List<DetalheOferta> ofertas = todasOfertas.stream()
                    .filter(o -> o.tipo() == tipo)
                    .toList();
            List<DetalheDespesa> despesas = new ArrayList<>(despesasPorTipo.getOrDefault(tipo, List.of()));
            despesas.sort(Comparator.comparing(DetalheDespesa::data, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(DetalheDespesa::descricao, String.CASE_INSENSITIVE_ORDER));

            java.math.BigDecimal totalPix = somarOfertasTipo(ofertas, FormaPagamento.PIX);
            java.math.BigDecimal totalDinheiro = somarOfertasTipo(ofertas, FormaPagamento.DINHEIRO);
            java.math.BigDecimal totalDespesas = despesas.stream()
                    .map(d -> d.valor() == null ? java.math.BigDecimal.ZERO : d.valor())
                    .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

            resumo.add(new TipoOfertaResumo(
                    tipo,
                    totalPix.add(totalDinheiro),
                    ofertas.size(),
                    totalPix,
                    totalDinheiro,
                    totalDespesas,
                    despesas.size(),
                    ofertas,
                    despesas));
        }
        return resumo;
    }

    private java.math.BigDecimal somarOfertasTipo(List<DetalheOferta> ofertas, FormaPagamento forma) {
        return ofertas.stream()
                .filter(o -> o.formaPagamento() == forma)
                .map(o -> o.valor() == null ? java.math.BigDecimal.ZERO : o.valor())
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }

    @Override
    public List<RelatorioMembro> gerarDizimosPorMembro(LocalDate inicio, LocalDate fim, Long membroId,
                                                       FormaPagamento formaPagamento) {
        Map<Long, RelatorioMembro> porMembro = new LinkedHashMap<>();
        for (Dizimo dizimo : dizimoRepository.findAll(inicio, fim, membroId, formaPagamento)) {
            linha(porMembro, dizimo.getMembroId()).adicionarDizimo(dizimo.getValor(), dizimo.getData(), dizimo.getFormaPagamento());
        }
        List<RelatorioMembro> linhas = porMembro.values().stream()
                .filter(linha -> membroId == null || membroId.equals(linha.getMembroId()))
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        // PDF somente de dízimos: data do último dízimo crescente; mesma data, nome A-Z.
        linhas.sort(Comparator
                .comparing(RelatorioMembro::getUltimoDizimo, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(RelatorioMembro::getMembroNome, String.CASE_INSENSITIVE_ORDER));
        return linhas;
    }

    private RelatorioMembro linha(Map<Long, RelatorioMembro> mapa, Long membroId) {
        // LinkedHashMap aceita chave null (ofertas anônimas/visitantes).
        return mapa.computeIfAbsent(membroId, id -> {
            if (id == null) {
                return new RelatorioMembro(null, "Anônima / visitante", null);
            }
            var membro = membroRepository.findById(id);
            return new RelatorioMembro(
                    id,
                    membro.map(Membro::getNome).orElse("Membro #" + id),
                    membro.map(Membro::getCargo).orElse(null));
        });
    }

    private String nomeDaCampanha(Long campanhaId) {
        if (campanhaId == null) {
            return null;
        }
        return campanhaRepository.findById(campanhaId)
                .map(c -> c.getNome())
                .orElse("Campanha #" + campanhaId);
    }

    private String cargoDoMembro(Long membroId) {
        if (membroId == null) {
            return null;
        }
        return membroRepository.findById(membroId)
                .map(m -> m.getCargo() == null ? null : m.getCargo().getDescricao())
                .orElse(null);
    }

    private String nomeDoMembro(Long membroId) {
        if (membroId == null) {
            return "Anônima / visitante";
        }
        return membroRepository.findById(membroId)
                .map(m -> m.getNome())
                .orElse("Membro #" + membroId);
    }
}
