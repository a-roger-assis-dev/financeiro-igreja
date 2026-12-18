package com.igreja.financeiro.adapter.in.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PlanejamentoOrcamentoRequest(
        @NotNull(message = "Ano é obrigatório") @Min(2000) @Max(2100) Integer ano,
        @NotBlank(message = "Nome é obrigatório") String nome,
        String observacao
) {
}
