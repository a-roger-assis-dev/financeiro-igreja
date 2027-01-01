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

    /**
     * Total de despesas do período para o Dashboard/Fechamento:
     * pagas pela data de pagamento; não pagas (sem data de pagamento) pela data de vencimento.
     */
    @Query("select coalesce(sum(d.valor), 0) from DespesaJpaEntity d where " +
           "((d.paga = true and (:inicio is null or d.dataPagamento >= :inicio) and (:fim is null or d.dataPagamento <= :fim)) " +
           "or (d.paga = false and (:inicio is null or d.dataVencimento >= :inicio) and (:fim is null or d.dataVencimento <= :fim)))")
    BigDecimal somar(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    /** Despesas pagas do período computadas pela data de pagamento. */
    @Query("select coalesce(sum(d.valor), 0) from DespesaJpaEntity d where d.paga = true and (:inicio is null or d.dataPagamento >= :inicio) and (:fim is null or d.dataPagamento <= :fim)")
    BigDecimal somarPagas(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    List<DespesaJpaEntity> findByDataVencimentoOrderByDescricaoAsc(LocalDate dataVencimento);

    List<DespesaJpaEntity> findByDataVencimentoLessThanAndPagaFalseOrderByDataVencimentoAscDescricaoAsc(LocalDate dataVencimento);

    List<DespesaJpaEntity> findByDataVencimentoGreaterThanAndDataVencimentoLessThanEqualAndPagaFalseOrderByDataVencimentoAscDescricaoAsc(LocalDate apos, LocalDate ate);
}
