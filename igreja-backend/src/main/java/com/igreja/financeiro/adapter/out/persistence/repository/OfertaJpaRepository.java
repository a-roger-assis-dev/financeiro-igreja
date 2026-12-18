package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.OfertaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface OfertaJpaRepository extends JpaRepository<OfertaJpaEntity, Long>, JpaSpecificationExecutor<OfertaJpaEntity> {

    @Query("select coalesce(sum(o.valor), 0) from OfertaJpaEntity o where (:inicio is null or o.data >= :inicio) and (:fim is null or o.data <= :fim)")
    BigDecimal somar(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("select o.tipo, coalesce(sum(o.valor), 0) from OfertaJpaEntity o where (:inicio is null or o.data >= :inicio) and (:fim is null or o.data <= :fim) group by o.tipo")
    List<Object[]> somarPorTipo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("select o.formaPagamento, coalesce(sum(o.valor), 0) from OfertaJpaEntity o where (:inicio is null or o.data >= :inicio) and (:fim is null or o.data <= :fim) group by o.formaPagamento")
    List<Object[]> somarPorFormaPagamento(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("select coalesce(sum(o.valor), 0) from OfertaJpaEntity o where o.campanha.id = :campanhaId")
    BigDecimal somarPorCampanha(@Param("campanhaId") Long campanhaId);

    List<OfertaJpaEntity> findByCampanhaIdOrderByDataAscIdAsc(Long campanhaId);

    @Query("select coalesce(sum(o.valor), 0) from OfertaJpaEntity o where (:inicio is null or o.data >= :inicio) and (:fim is null or o.data <= :fim) and (o.contabilizarDashboard is null or o.contabilizarDashboard = true)")
    BigDecimal somarContabilizaveis(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("select o.formaPagamento, coalesce(sum(o.valor), 0) from OfertaJpaEntity o where (:inicio is null or o.data >= :inicio) and (:fim is null or o.data <= :fim) and (o.contabilizarDashboard is null or o.contabilizarDashboard = true) group by o.formaPagamento")
    List<Object[]> somarPorFormaPagamentoContabilizaveis(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
