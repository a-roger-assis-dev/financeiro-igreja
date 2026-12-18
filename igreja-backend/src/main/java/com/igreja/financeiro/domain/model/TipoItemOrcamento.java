package com.igreja.financeiro.domain.model;

public enum TipoItemOrcamento {
    RECEITA("Receita"),
    DESPESA("Despesa");

    private final String descricao;

    TipoItemOrcamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
