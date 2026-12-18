package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.FechamentoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FechamentoJpaRepository extends JpaRepository<FechamentoJpaEntity, Long> {
    Optional<FechamentoJpaEntity> findByAnoAndMes(int ano, int mes);
    boolean existsByAnoAndMes(int ano, int mes);
}
