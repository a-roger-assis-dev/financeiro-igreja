package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.OfertaJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.CampanhaJpaRepository;
import com.igreja.financeiro.adapter.out.persistence.repository.MembroJpaRepository;
import com.igreja.financeiro.adapter.out.persistence.repository.OfertaJpaRepository;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Oferta;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.port.out.OfertaRepositoryPort;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class OfertaPersistenceAdapter implements OfertaRepositoryPort {

    private final OfertaJpaRepository repository;
    private final MembroJpaRepository membroRepository;
    private final CampanhaJpaRepository campanhaRepository;

    public OfertaPersistenceAdapter(OfertaJpaRepository repository, MembroJpaRepository membroRepository,
                                    CampanhaJpaRepository campanhaRepository) {
        this.repository = repository;
        this.membroRepository = membroRepository;
        this.campanhaRepository = campanhaRepository;
    }

    @Override
    public Oferta save(Oferta oferta) {
        OfertaJpaEntity entity = oferta.getId() == null
                ? new OfertaJpaEntity()
                : repository.findById(oferta.getId()).orElseGet(OfertaJpaEntity::new);
        entity.setMembro(oferta.getMembroId() == null ? null
                : membroRepository.getReferenceById(oferta.getMembroId()));
        entity.setTipo(oferta.getTipo());
        entity.setValor(oferta.getValor());
        entity.setFormaPagamento(oferta.getFormaPagamento());
        entity.setData(oferta.getData());
        entity.setObservacao(oferta.getObservacao());
        entity.setCampanha(oferta.getCampanhaId() == null ? null
                : campanhaRepository.getReferenceById(oferta.getCampanhaId()));
        entity.setContabilizarDashboard(oferta.isContabilizarDashboard());
        entity.setComprovanteNome(oferta.getComprovanteNome());
        entity.setComprovanteTipo(oferta.getComprovanteTipo());
        entity.setComprovanteCaminho(oferta.getComprovanteCaminho());
        entity.setComprovanteTamanho(oferta.getComprovanteTamanho());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<Oferta> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Oferta> findAll(LocalDate inicio, LocalDate fim, Long membroId, TipoOferta tipo,
                            Long campanhaId, Boolean semCampanha, FormaPagamento formaPagamento) {
        Specification<OfertaJpaEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (inicio != null) predicates.add(cb.greaterThanOrEqualTo(root.get("data"), inicio));
            if (fim != null) predicates.add(cb.lessThanOrEqualTo(root.get("data"), fim));
            if (membroId != null) predicates.add(cb.equal(root.get("membro").get("id"), membroId));
            if (tipo != null) predicates.add(cb.equal(root.get("tipo"), tipo));
            if (formaPagamento != null) predicates.add(cb.equal(root.get("formaPagamento"), formaPagamento));
            if (Boolean.TRUE.equals(semCampanha)) {
                predicates.add(cb.isNull(root.get("campanha")));
            } else if (campanhaId != null) {
                predicates.add(cb.equal(root.get("campanha").get("id"), campanhaId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return repository.findAll(spec, Sort.by(Sort.Direction.DESC, "data", "id"))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public BigDecimal somar(LocalDate inicio, LocalDate fim) {
        return repository.somar(inicio, fim);
    }

    @Override
    public Map<TipoOferta, BigDecimal> somarPorTipo(LocalDate inicio, LocalDate fim) {
        Map<TipoOferta, BigDecimal> mapa = new EnumMap<>(TipoOferta.class);
        repository.somarPorTipo(inicio, fim).forEach(linha ->
                mapa.put((TipoOferta) linha[0], (BigDecimal) linha[1]));
        return mapa;
    }

    @Override
    public Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate inicio, LocalDate fim) {
        Map<FormaPagamento, BigDecimal> mapa = new EnumMap<>(FormaPagamento.class);
        repository.somarPorFormaPagamento(inicio, fim).forEach(linha ->
                mapa.put((FormaPagamento) linha[0], (BigDecimal) linha[1]));
        return mapa;
    }

    @Override
    public BigDecimal somarPorCampanha(Long campanhaId) {
        return campanhaId == null ? BigDecimal.ZERO : repository.somarPorCampanha(campanhaId);
    }

    @Override
    public List<Oferta> findByCampanhaId(Long campanhaId) {
        return repository.findByCampanhaIdOrderByDataAscIdAsc(campanhaId).stream().map(this::toDomain).toList();
    }

    @Override
    public BigDecimal somarContabilizaveis(LocalDate inicio, LocalDate fim) {
        return repository.somarContabilizaveis(inicio, fim);
    }

    @Override
    public Map<FormaPagamento, BigDecimal> somarPorFormaPagamentoContabilizaveis(LocalDate inicio, LocalDate fim) {
        Map<FormaPagamento, BigDecimal> mapa = new EnumMap<>(FormaPagamento.class);
        repository.somarPorFormaPagamentoContabilizaveis(inicio, fim).forEach(linha ->
                mapa.put((FormaPagamento) linha[0], (BigDecimal) linha[1]));
        return mapa;
    }

    private Oferta toDomain(OfertaJpaEntity e) {
        Oferta o = new Oferta(e.getId(), e.getMembro() == null ? null : e.getMembro().getId(),
                e.getTipo(), e.getValor(), e.getFormaPagamento(), e.getData(), e.getObservacao());
        o.setCampanhaId(e.getCampanha() == null ? null : e.getCampanha().getId());
        // Registros antigos (null na base) contam no dashboard por padrao
        o.setContabilizarDashboard(!Boolean.FALSE.equals(e.getContabilizarDashboard()));
        o.setComprovanteNome(e.getComprovanteNome());
        o.setComprovanteTipo(e.getComprovanteTipo());
        o.setComprovanteCaminho(e.getComprovanteCaminho());
        o.setComprovanteTamanho(e.getComprovanteTamanho());
        o.setCriadoEm(e.getCriadoEm());
        return o;
    }
}
