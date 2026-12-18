package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.MovimentacaoReserva;
import com.igreja.financeiro.domain.model.TipoMovimentacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimentacaoReservaResponse(
        Long id,
        Long contaId,
        String contaNome,
        TipoMovimentacao tipo,
        BigDecimal valor,
        BigDecimal valorComSinal,
        LocalDate data,
        String observacao
) {
    public static MovimentacaoReservaResponse from(MovimentacaoReserva m, String contaNome) {
        return new MovimentacaoReservaResponse(m.getId(), m.getContaId(), contaNome, m.getTipo(),
                m.getValor(), m.valorComSinal(), m.getData(), m.getObservacao());
    }
}
