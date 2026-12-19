package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.ConfiguracaoSistema;

public interface ConfiguracaoSistemaRepositoryPort {

    /** Retorna a configuração persistida; se ainda não existir, retorna o padrão (aniversários exibidos). */
    ConfiguracaoSistema obter();

    void salvar(ConfiguracaoSistema configuracao);
}
