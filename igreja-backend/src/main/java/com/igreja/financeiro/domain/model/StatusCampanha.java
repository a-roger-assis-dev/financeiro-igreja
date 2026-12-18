package com.igreja.financeiro.domain.model;

public enum StatusCampanha {
    NAO_INICIADA("Não iniciada"),
    ATIVA("Ativa"),
    CONCLUIDA("Concluída"),
    ENCERRADA("Encerrada");

    private final String descricao;

    StatusCampanha(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
