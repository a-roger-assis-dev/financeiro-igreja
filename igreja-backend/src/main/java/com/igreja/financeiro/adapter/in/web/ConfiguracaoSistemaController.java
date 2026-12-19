package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.AtualizarAniversariosDashboardRequest;
import com.igreja.financeiro.adapter.in.web.dto.ConfiguracaoAniversariosDashboardResponse;
import com.igreja.financeiro.domain.port.in.ConfiguracaoSistemaUseCase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/configuracoes")
public class ConfiguracaoSistemaController {

    private final ConfiguracaoSistemaUseCase useCase;

    public ConfiguracaoSistemaController(ConfiguracaoSistemaUseCase useCase) {
        this.useCase = useCase;
    }

    /** Configuração global de exibição dos aniversários (nascimento e casamento) no dashboard. */
    @GetMapping("/aniversarios-dashboard")
    public ConfiguracaoAniversariosDashboardResponse consultarAniversariosDashboard() {
        return ConfiguracaoAniversariosDashboardResponse.from(useCase.consultar());
    }

    @PutMapping("/aniversarios-dashboard")
    public ConfiguracaoAniversariosDashboardResponse atualizarAniversariosDashboard(
            @Valid @RequestBody AtualizarAniversariosDashboardRequest request) {
        return ConfiguracaoAniversariosDashboardResponse.from(
                useCase.atualizarExibicaoAniversariosDashboard(request.exibirAniversariosDashboard()));
    }
}
