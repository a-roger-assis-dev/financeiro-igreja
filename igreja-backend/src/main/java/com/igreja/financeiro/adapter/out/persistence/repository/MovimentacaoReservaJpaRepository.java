package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.MovimentacaoReservaJpaEntity;
import com.igreja.financeiro.domain.model.TipoMovimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface MovimentacaoReservaJpaRepository extends JpaRepository<MovimentacaoReservaJpaEntity, Long> {

    List<MovimentacaoReservaJpaEntity> findByContaIdOrderByDataDescIdDesc(Long contaId);

    void deleteByContaId(Long contaId);

    @Query("select coalesce(sum(m.valor), 0) from MovimentacaoReservaJpaEntity m where m.conta.id = :contaId and m.tipo = :tipo")
    BigDecimal somarPorConta(@Param("contaId") Long contaId, @Param("tipo") TipoMovimentacao tipo);
}
