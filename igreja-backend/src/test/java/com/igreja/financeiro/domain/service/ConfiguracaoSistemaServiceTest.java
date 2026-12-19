package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.model.ConfiguracaoSistema;
import com.igreja.financeiro.domain.port.out.ConfiguracaoSistemaRepositoryPort;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfiguracaoSistemaServiceTest {

    static class FakeRepo implements ConfiguracaoSistemaRepositoryPort {
        ConfiguracaoSistema atual = new ConfiguracaoSistema(true);

        public ConfiguracaoSistema obter() { return atual; }

        public void salvar(ConfiguracaoSistema configuracao) { atual = configuracao; }
    }

    @Test
    void padraoExibeAniversariosNoDashboard() {
        var service = new ConfiguracaoSistemaService(new FakeRepo());
        assertTrue(service.consultar().exibirAniversariosDashboard());
    }

    @Test
    void atualizaConfiguracaoGlobalParaOcultarEExibirTodos() {
        var service = new ConfiguracaoSistemaService(new FakeRepo());

        assertFalse(service.atualizarExibicaoAniversariosDashboard(false).exibirAniversariosDashboard());
        assertFalse(service.consultar().exibirAniversariosDashboard());

        assertTrue(service.atualizarExibicaoAniversariosDashboard(true).exibirAniversariosDashboard());
        assertTrue(service.consultar().exibirAniversariosDashboard());
    }
}
