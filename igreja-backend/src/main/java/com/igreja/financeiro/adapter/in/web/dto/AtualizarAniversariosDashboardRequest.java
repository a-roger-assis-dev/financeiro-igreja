package com.igreja.financeiro.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;

public record AtualizarAniversariosDashboardRequest(
        @NotNull(message = "Informe se os aniversários devem aparecer no dashboard")
        Boolean exibirAniversariosDashboard
) {
}
