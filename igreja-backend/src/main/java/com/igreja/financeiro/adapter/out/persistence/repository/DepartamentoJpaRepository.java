package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.DepartamentoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartamentoJpaRepository extends JpaRepository<DepartamentoJpaEntity, Long> {
}
