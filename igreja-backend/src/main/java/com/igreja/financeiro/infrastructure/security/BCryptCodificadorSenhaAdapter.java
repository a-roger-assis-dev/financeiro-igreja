package com.igreja.financeiro.infrastructure.security;

import com.igreja.financeiro.domain.port.out.CodificadorSenhaPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/** Adapter de infraestrutura: senhas guardadas somente como hash BCrypt. */
@Component
public class BCryptCodificadorSenhaAdapter implements CodificadorSenhaPort {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String codificar(String senhaPura) {
        return encoder.encode(senhaPura);
    }

    @Override
    public boolean corresponde(String senhaPura, String senhaHash) {
        return senhaPura != null && senhaHash != null && encoder.matches(senhaPura, senhaHash);
    }
}
