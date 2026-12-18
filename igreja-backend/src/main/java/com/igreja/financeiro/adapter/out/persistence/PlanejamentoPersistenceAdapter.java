package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.PlanejamentoOrcamentoJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.PlanejamentoOrcamentoJpaRepository;
import com.igreja.financeiro.domain.model.PlanejamentoOrcamento;
import com.igreja.financeiro.domain.port.out.PlanejamentoOrcamentoRepositoryPort;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PlanejamentoPersistenceAdapter implements PlanejamentoOrcamentoRepositoryPort {

    private final PlanejamentoOrcamentoJpaRepository repository;

    public PlanejamentoPersistenceAdapter(PlanejamentoOrcamentoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public PlanejamentoOrcamento save(PlanejamentoOrcamento planejamento) {
        PlanejamentoOrcamentoJpaEntity entity = planejamento.getId() == null
                ? new PlanejamentoOrcamentoJpaEntity()
                : repository.findById(planejamento.getId()).orElseGet(PlanejamentoOrcamentoJpaEntity::new);
        entity.setAno(planejamento.getAno());
        entity.setNome(planejamento.getNome());
        entity.setObservacao(planejamento.getObservacao());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<PlanejamentoOrcamento> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<PlanejamentoOrcamento> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "ano", "id"))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    private PlanejamentoOrcamento toDomain(PlanejamentoOrcamentoJpaEntity e) {
        PlanejamentoOrcamento p = new PlanejamentoOrcamento(e.getId(), e.getAno(), e.getNome(), e.getObservacao());
        p.setCriadoEm(e.getCriadoEm());
        return p;
    }
}
