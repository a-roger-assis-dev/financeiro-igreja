package com.igreja.financeiro.domain.model;

/** Aporte e rendimento somam; resgate e taxa diminuem o saldo. */
public enum TipoMovimentacao {
    APORTE("Aporte", true),
    RENDIMENTO("Rendimento", true),
    RESGATE("Resgate", false),
    TAXA("Taxa/Encargo", false);

    private final String descricao;
    private final boolean entrada;

    TipoMovimentacao(String descricao, boolean entrada) {
        this.descricao = descricao;
        this.entrada = entrada;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isEntrada() {
        return entrada;
    }
}
