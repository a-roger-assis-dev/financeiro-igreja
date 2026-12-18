package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.TipoMovimentacao;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimentacaoReservaRequest(
        @NotNull(message = "Tipo da movimentação é obrigatório") TipoMovimentacao tipo,
        @NotNull(message = "Valor é obrigatório") @Positive(message = "Valor deve ser maior que zero") BigDecimal valor,
        @NotNull(message = "Data é obrigatória") LocalDate data,
        String observacao
) {
}
