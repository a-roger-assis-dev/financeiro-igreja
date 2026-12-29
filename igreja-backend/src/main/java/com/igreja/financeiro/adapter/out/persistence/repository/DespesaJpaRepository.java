package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.DespesaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface DespesaJpaRepository extends JpaRepository<DespesaJpaEntity, Long>, JpaSpecificationExecutor<DespesaJpaEntity> {

    @Query("select coalesce(sum(d.valor), 0) from DespesaJpaEntity d where (:inicio is null or d.data >= :inicio) and (:fim is null or d.data <= :fim)")
    BigDecimal somar(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("select coalesce(sum(d.valor), 0) from DespesaJpaEntity d where d.paga = true and (:inicio is null or d.data >= :inicio) and (:fim is null or d.data <= :fim)")
    BigDecimal somarPagas(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    List<DespesaJpaEntity> findByDataVencimentoOrderByDescricaoAsc(LocalDate dataVencimento);

    List<DespesaJpaEntity> findByDataVencimentoLessThanAndPagaFalseOrderByDataVencimentoAscDescricaoAsc(LocalDate dataVencimento);

    List<DespesaJpaEntity> findByDataVencimentoGreaterThanAndDataVencimentoLessThanEqualAndPagaFalseOrderByDataVencimentoAscDescricaoAsc(LocalDate apos, LocalDate ate);
}
