package com.igreja.financeiro.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CampanhaRequest(
        @NotBlank(message = "Nome da campanha é obrigatório") String nome,
        String descricao,
        @NotNull(message = "Meta é obrigatória") @Positive(message = "Meta deve ser maior que zero") BigDecimal meta,
        @NotNull(message = "Data de início é obrigatória") LocalDate dataInicio,
        @NotNull(message = "Data de fim é obrigatória") LocalDate dataFim,
        String observacao
) {
}
