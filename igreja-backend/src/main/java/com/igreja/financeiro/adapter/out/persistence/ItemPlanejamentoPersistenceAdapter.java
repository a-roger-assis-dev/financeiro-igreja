package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.ItemPlanejamentoJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.ItemPlanejamentoJpaRepository;
import com.igreja.financeiro.adapter.out.persistence.repository.PlanejamentoOrcamentoJpaRepository;
import com.igreja.financeiro.domain.model.ItemPlanejamento;
import com.igreja.financeiro.domain.port.out.ItemPlanejamentoRepositoryPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class ItemPlanejamentoPersistenceAdapter implements ItemPlanejamentoRepositoryPort {

    private final ItemPlanejamentoJpaRepository repository;
    private final PlanejamentoOrcamentoJpaRepository planejamentoRepository;

    public ItemPlanejamentoPersistenceAdapter(ItemPlanejamentoJpaRepository repository,
                                              PlanejamentoOrcamentoJpaRepository planejamentoRepository) {
        this.repository = repository;
        this.planejamentoRepository = planejamentoRepository;
    }

    @Override
    public ItemPlanejamento save(ItemPlanejamento item) {
        ItemPlanejamentoJpaEntity entity = item.getId() == null
                ? new ItemPlanejamentoJpaEntity()
                : repository.findById(item.getId()).orElseGet(ItemPlanejamentoJpaEntity::new);
        entity.setPlanejamento(planejamentoRepository.getReferenceById(item.getPlanejamentoId()));
        entity.setTipo(item.getTipo());
        entity.setCategoriaReceita(item.getCategoriaReceita());
        entity.setCategoriaDespesa(item.getCategoriaDespesa());
        entity.setDescricao(item.getDescricao());
        entity.setValorPrevisto(item.getValorPrevisto());
        entity.setValorRealizadoInformado(item.getValorRealizadoInformado());
        entity.setObservacao(item.getObservacao());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<ItemPlanejamento> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<ItemPlanejamento> findByPlanejamentoId(Long planejamentoId) {
        return repository.findByPlanejamentoId(planejamentoId).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByPlanejamentoId(Long planejamentoId) {
        repository.deleteByPlanejamentoId(planejamentoId);
    }

    private ItemPlanejamento toDomain(ItemPlanejamentoJpaEntity e) {
        ItemPlanejamento item = new ItemPlanejamento(e.getId(), e.getPlanejamento().getId(), e.getTipo(),
                e.getCategoriaReceita(), e.getCategoriaDespesa(), e.getDescricao(),
                e.getValorPrevisto(), e.getValorRealizadoInformado(), e.getObservacao());
        item.setCriadoEm(e.getCriadoEm());
        return item;
    }
}
