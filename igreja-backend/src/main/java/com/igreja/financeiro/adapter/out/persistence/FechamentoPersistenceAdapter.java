package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.FechamentoJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.FechamentoJpaRepository;
import com.igreja.financeiro.domain.model.FechamentoMes;
import com.igreja.financeiro.domain.port.out.FechamentoRepositoryPort;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class FechamentoPersistenceAdapter implements FechamentoRepositoryPort {

    private final FechamentoJpaRepository repository;

    public FechamentoPersistenceAdapter(FechamentoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public FechamentoMes save(FechamentoMes fechamento) {
        FechamentoJpaEntity entity = fechamento.getId() == null
                ? new FechamentoJpaEntity()
                : repository.findById(fechamento.getId()).orElseGet(FechamentoJpaEntity::new);
        entity.setAno(fechamento.getAno());
        entity.setMes(fechamento.getMes());
        entity.setFechadoPor(fechamento.getFechadoPor());
        entity.setFechadoEm(fechamento.getFechadoEm());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<FechamentoMes> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<FechamentoMes> findByAnoMes(int ano, int mes) {
        return repository.findByAnoAndMes(ano, mes).map(this::toDomain);
    }

    @Override
    public boolean existsByAnoMes(int ano, int mes) {
        return repository.existsByAnoAndMes(ano, mes);
    }

    @Override
    public List<FechamentoMes> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "ano", "mes"))
                .stream().map(this::toDomain).toList();
    }

    private FechamentoMes toDomain(FechamentoJpaEntity e) {
        return new FechamentoMes(e.getId(), e.getAno(), e.getMes(), e.getFechadoPor(), e.getFechadoEm());
    }
}
