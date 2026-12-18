package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.ItemPlanejamento;

import java.util.List;
import java.util.Optional;

public interface ItemPlanejamentoRepositoryPort {
    ItemPlanejamento save(ItemPlanejamento item);
    Optional<ItemPlanejamento> findById(Long id);
    List<ItemPlanejamento> findByPlanejamentoId(Long planejamentoId);
    void deleteById(Long id);
    void deleteByPlanejamentoId(Long planejamentoId);
}
