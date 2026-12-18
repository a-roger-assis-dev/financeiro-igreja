package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.DizimoJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.DizimoJpaRepository;
import com.igreja.financeiro.adapter.out.persistence.repository.MembroJpaRepository;
import com.igreja.financeiro.domain.model.Dizimo;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.port.out.DizimoRepositoryPort;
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
public class DizimoPersistenceAdapter implements DizimoRepositoryPort {

    private final DizimoJpaRepository repository;
    private final MembroJpaRepository membroRepository;

    public DizimoPersistenceAdapter(DizimoJpaRepository repository, MembroJpaRepository membroRepository) {
        this.repository = repository;
        this.membroRepository = membroRepository;
    }

    @Override
    public Dizimo save(Dizimo dizimo) {
        DizimoJpaEntity entity = dizimo.getId() == null
                ? new DizimoJpaEntity()
                : repository.findById(dizimo.getId()).orElseGet(DizimoJpaEntity::new);
        entity.setMembro(membroRepository.getReferenceById(dizimo.getMembroId()));
        entity.setValor(dizimo.getValor());
        entity.setFormaPagamento(dizimo.getFormaPagamento());
        entity.setData(dizimo.getData());
        entity.setObservacao(dizimo.getObservacao());
        entity.setComprovanteNome(dizimo.getComprovanteNome());
        entity.setComprovanteTipo(dizimo.getComprovanteTipo());
        entity.setComprovanteCaminho(dizimo.getComprovanteCaminho());
        entity.setComprovanteTamanho(dizimo.getComprovanteTamanho());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<Dizimo> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Dizimo> findAll(LocalDate inicio, LocalDate fim, Long membroId, FormaPagamento formaPagamento) {
        Specification<DizimoJpaEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (inicio != null) predicates.add(cb.greaterThanOrEqualTo(root.get("data"), inicio));
            if (fim != null) predicates.add(cb.lessThanOrEqualTo(root.get("data"), fim));
            if (membroId != null) predicates.add(cb.equal(root.get("membro").get("id"), membroId));
            if (formaPagamento != null) predicates.add(cb.equal(root.get("formaPagamento"), formaPagamento));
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
    public Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate inicio, LocalDate fim) {
        Map<FormaPagamento, BigDecimal> mapa = new EnumMap<>(FormaPagamento.class);
        repository.somarPorFormaPagamento(inicio, fim).forEach(linha ->
                mapa.put((FormaPagamento) linha[0], (BigDecimal) linha[1]));
        return mapa;
    }

    private Dizimo toDomain(DizimoJpaEntity e) {
        Dizimo d = new Dizimo(e.getId(), e.getMembro().getId(), e.getValor(),
                e.getFormaPagamento(), e.getData(), e.getObservacao());
        d.setComprovanteNome(e.getComprovanteNome());
        d.setComprovanteTipo(e.getComprovanteTipo());
        d.setComprovanteCaminho(e.getComprovanteCaminho());
        d.setComprovanteTamanho(e.getComprovanteTamanho());
        d.setCriadoEm(e.getCriadoEm());
        return d;
    }
}
