package com.igreja.financeiro.infrastructure.config;

import com.igreja.financeiro.domain.port.in.AutenticacaoUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Na subida do sistema: garante os acessos de Pastor/Tesoureiro (senha inicial padrão, troca obrigatória). */
@Component
public class BootstrapAcessoInitializer implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(BootstrapAcessoInitializer.class);

    private final AutenticacaoUseCase autenticacao;

    public BootstrapAcessoInitializer(AutenticacaoUseCase autenticacao) {
        this.autenticacao = autenticacao;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            autenticacao.garantirAcessosAutorizados();
        } catch (Exception e) {
            LOG.warn("Não foi possível garantir os acessos de Pastor/Tesoureiro na subida: {}", e.getMessage());
        }
    }
}
