package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.ConfiguracaoSistema;

public interface ConfiguracaoSistemaUseCase {

    ConfiguracaoSistema consultar();

    /** Configuração global: true exibe todos os aniversários (nascimento e casamento) no dashboard; false oculta todos. */
    ConfiguracaoSistema atualizarExibicaoAniversariosDashboard(boolean exibir);
}
