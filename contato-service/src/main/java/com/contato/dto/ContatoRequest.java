package com.contato.dto;

/**
 * DTO que representa um contato com nome e telefone.
 * Utiliza record (Java 14+) para imutabilidade e concisao.
 */
public record ContatoRequest(
        String nome,
        String telefone
) {
}
