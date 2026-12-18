package com.igreja.financeiro.domain.model;

/** Conteúdo de um comprovante (PDF ou imagem) anexado a um lançamento. */
public record ComprovanteArquivo(byte[] conteudo, String nome, String tipo) {
}
