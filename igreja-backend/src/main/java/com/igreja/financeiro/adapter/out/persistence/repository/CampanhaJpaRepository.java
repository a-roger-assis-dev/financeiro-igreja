package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.CampanhaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampanhaJpaRepository extends JpaRepository<CampanhaJpaEntity, Long> {
}
