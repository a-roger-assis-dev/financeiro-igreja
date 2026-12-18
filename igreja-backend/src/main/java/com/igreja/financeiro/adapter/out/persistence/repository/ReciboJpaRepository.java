package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.ReciboJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReciboJpaRepository extends JpaRepository<ReciboJpaEntity, Long> {
}
