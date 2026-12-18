package com.igreja.financeiro.domain.port.out;

/** Codificação/verificação de senhas (BCrypt no adapter de infraestrutura). */
public interface CodificadorSenhaPort {
    String codificar(String senhaPura);
    boolean corresponde(String senhaPura, String senhaHash);
}
