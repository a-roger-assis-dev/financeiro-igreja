package com.igreja.financeiro.domain.model;

public enum TipoReservaInvestimento {
    RESERVA("Reserva"),
    INVESTIMENTO("Investimento");

    private final String descricao;

    TipoReservaInvestimento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
