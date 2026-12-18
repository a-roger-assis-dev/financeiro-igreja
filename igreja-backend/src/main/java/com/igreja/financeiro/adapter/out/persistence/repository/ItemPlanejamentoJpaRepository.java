package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.ItemPlanejamentoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemPlanejamentoJpaRepository extends JpaRepository<ItemPlanejamentoJpaEntity, Long> {
    List<ItemPlanejamentoJpaEntity> findByPlanejamentoId(Long planejamentoId);
    void deleteByPlanejamentoId(Long planejamentoId);
}
