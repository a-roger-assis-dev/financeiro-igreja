package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.ConfiguracaoSistema;

public record ConfiguracaoAniversariosDashboardResponse(boolean exibirAniversariosDashboard) {

    public static ConfiguracaoAniversariosDashboardResponse from(ConfiguracaoSistema configuracao) {
        return new ConfiguracaoAniversariosDashboardResponse(configuracao.exibirAniversariosDashboard());
    }
}
