package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.ConfiguracaoSistemaJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.ConfiguracaoSistemaJpaRepository;
import com.igreja.financeiro.domain.model.ConfiguracaoSistema;
import com.igreja.financeiro.domain.port.out.ConfiguracaoSistemaRepositoryPort;
import org.springframework.stereotype.Component;

@Component
public class ConfiguracaoSistemaPersistenceAdapter implements ConfiguracaoSistemaRepositoryPort {

    private static final long ID_UNICO = 1L;

    private final ConfiguracaoSistemaJpaRepository repository;

    public ConfiguracaoSistemaPersistenceAdapter(ConfiguracaoSistemaJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public ConfiguracaoSistema obter() {
        return repository.findById(ID_UNICO)
                .map(e -> new ConfiguracaoSistema(e.getExibirAniversariosDashboard() == null
                        || e.getExibirAniversariosDashboard()))
                .orElse(new ConfiguracaoSistema(true));
    }

    @Override
    public void salvar(ConfiguracaoSistema configuracao) {
        ConfiguracaoSistemaJpaEntity entity = repository.findById(ID_UNICO).orElseGet(() -> {
            ConfiguracaoSistemaJpaEntity nova = new ConfiguracaoSistemaJpaEntity();
            nova.setId(ID_UNICO);
            return nova;
        });
        entity.setExibirAniversariosDashboard(configuracao.exibirAniversariosDashboard());
        repository.save(entity);
    }
}
