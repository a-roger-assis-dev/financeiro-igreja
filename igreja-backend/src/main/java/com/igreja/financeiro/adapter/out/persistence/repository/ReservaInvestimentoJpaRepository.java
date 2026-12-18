package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.ReservaInvestimentoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ReservaInvestimentoJpaRepository extends JpaRepository<ReservaInvestimentoJpaEntity, Long>, JpaSpecificationExecutor<ReservaInvestimentoJpaEntity> {
}
