package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.TipoReservaInvestimento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReservaInvestimentoRequest(
        @NotBlank(message = "Nome é obrigatório") String nome,
        @NotNull(message = "Tipo é obrigatório (Reserva ou Investimento)") TipoReservaInvestimento tipo,
        String instituicao,
        @NotNull(message = "Saldo inicial é obrigatório") @PositiveOrZero(message = "Saldo inicial não pode ser negativo") BigDecimal saldoInicial,
        LocalDate dataAbertura,
        Boolean ativo,
        String observacao
) {
}
