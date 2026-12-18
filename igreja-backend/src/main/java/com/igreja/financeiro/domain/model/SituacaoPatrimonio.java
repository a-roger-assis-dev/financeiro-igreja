package com.igreja.financeiro.domain.model;

public enum SituacaoPatrimonio {
    BOM("Bom"),
    REGULAR("Regular"),
    RUIM("Ruim"),
    EM_MANUTENCAO("Em manutenção"),
    BAIXADO("Baixado");

    private final String descricao;

    SituacaoPatrimonio(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
