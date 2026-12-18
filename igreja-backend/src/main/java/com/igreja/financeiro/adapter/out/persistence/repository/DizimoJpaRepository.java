package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.DizimoJpaEntity;
import com.igreja.financeiro.domain.model.FormaPagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface DizimoJpaRepository extends JpaRepository<DizimoJpaEntity, Long>, JpaSpecificationExecutor<DizimoJpaEntity> {

    @Query("select coalesce(sum(d.valor), 0) from DizimoJpaEntity d where (:inicio is null or d.data >= :inicio) and (:fim is null or d.data <= :fim)")
    BigDecimal somar(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("select d.formaPagamento, coalesce(sum(d.valor), 0) from DizimoJpaEntity d where (:inicio is null or d.data >= :inicio) and (:fim is null or d.data <= :fim) group by d.formaPagamento")
    List<Object[]> somarPorFormaPagamento(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
