package com.igreja.financeiro.domain.model;

public enum CategoriaReceitaOrcamento {
    DIZIMOS("Dízimos"),
    OFERTAS("Ofertas"),
    OUTRAS_RECEITAS("Outras Receitas");

    private final String descricao;

    CategoriaReceitaOrcamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
