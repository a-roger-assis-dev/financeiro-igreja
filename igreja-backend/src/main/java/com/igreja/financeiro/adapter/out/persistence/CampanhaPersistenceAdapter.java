package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.CampanhaJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.CampanhaJpaRepository;
import com.igreja.financeiro.domain.model.Campanha;
import com.igreja.financeiro.domain.port.out.CampanhaRepositoryPort;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CampanhaPersistenceAdapter implements CampanhaRepositoryPort {

    private final CampanhaJpaRepository repository;

    public CampanhaPersistenceAdapter(CampanhaJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Campanha save(Campanha campanha) {
        CampanhaJpaEntity entity = campanha.getId() == null
                ? new CampanhaJpaEntity()
                : repository.findById(campanha.getId()).orElseGet(CampanhaJpaEntity::new);
        entity.setNome(campanha.getNome());
        entity.setDescricao(campanha.getDescricao());
        entity.setMeta(campanha.getMeta());
        entity.setDataInicio(campanha.getDataInicio());
        entity.setDataFim(campanha.getDataFim());
        entity.setObservacao(campanha.getObservacao());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<Campanha> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Campanha> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "dataInicio", "id"))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    private Campanha toDomain(CampanhaJpaEntity e) {
        Campanha campanha = new Campanha(e.getId(), e.getNome(), e.getDescricao(), e.getMeta(),
                e.getDataInicio(), e.getDataFim(), e.getObservacao());
        campanha.setCriadoEm(e.getCriadoEm());
        return campanha;
    }
}
