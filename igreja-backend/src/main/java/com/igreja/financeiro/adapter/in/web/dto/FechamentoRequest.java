package com.igreja.financeiro.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record FechamentoRequest(
        @NotNull(message = "Ano é obrigatório") Integer ano,
        @NotNull(message = "Mês é obrigatório") Integer mes,
        @NotBlank(message = "Informe quem está fechando o mês") String fechadoPor
) {
}
