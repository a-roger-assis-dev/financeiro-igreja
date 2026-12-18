package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.FormaPagamento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DizimoRequest(
        @NotNull(message = "Membro é obrigatório") Long membroId,
        @NotNull(message = "Valor é obrigatório") @Positive(message = "Valor deve ser maior que zero") BigDecimal valor,
        @NotNull(message = "Forma de pagamento é obrigatória") FormaPagamento formaPagamento,
        @NotNull(message = "Data é obrigatória") LocalDate data,
        String observacao
) {
}
