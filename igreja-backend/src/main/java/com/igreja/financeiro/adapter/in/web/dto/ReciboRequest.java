package com.igreja.financeiro.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReciboRequest(
        @NotNull(message = "Valor é obrigatório") @Positive(message = "Valor deve ser maior que zero") BigDecimal valor,
        String valorExtenso,
        String referenteA,
        @NotNull(message = "Data é obrigatória") LocalDate data,
        @NotBlank(message = "Nome do recebedor é obrigatório") String nome,
        String rg,
        String cpf
) {
}
