package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.model.ConfiguracaoSistema;
import com.igreja.financeiro.domain.port.in.ConfiguracaoSistemaUseCase;
import com.igreja.financeiro.domain.port.out.ConfiguracaoSistemaRepositoryPort;

public class ConfiguracaoSistemaService implements ConfiguracaoSistemaUseCase {

    private final ConfiguracaoSistemaRepositoryPort repositoryPort;

    public ConfiguracaoSistemaService(ConfiguracaoSistemaRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public ConfiguracaoSistema consultar() {
        return repositoryPort.obter();
    }

    @Override
    public ConfiguracaoSistema atualizarExibicaoAniversariosDashboard(boolean exibir) {
        ConfiguracaoSistema configuracao = new ConfiguracaoSistema(exibir);
        repositoryPort.salvar(configuracao);
        return repositoryPort.obter();
    }
}
