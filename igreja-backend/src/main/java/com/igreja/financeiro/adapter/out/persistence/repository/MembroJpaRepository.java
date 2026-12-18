package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.MembroJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MembroJpaRepository extends JpaRepository<MembroJpaEntity, Long>, JpaSpecificationExecutor<MembroJpaEntity> {
    boolean existsByCpf(String cpf);
    boolean existsByEmailIgnoreCase(String email);
    java.util.Optional<MembroJpaEntity> findByEmailIgnoreCase(String email);
}
