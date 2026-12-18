package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.MovimentacaoReserva;
import com.igreja.financeiro.domain.model.TipoMovimentacao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MovimentacaoReservaRepositoryPort {
    MovimentacaoReserva save(MovimentacaoReserva movimentacao);
    Optional<MovimentacaoReserva> findById(Long id);
    List<MovimentacaoReserva> findByContaId(Long contaId);
    void deleteById(Long id);
    void deleteByContaId(Long contaId);
    BigDecimal somarPorConta(Long contaId, TipoMovimentacao tipo);
}
