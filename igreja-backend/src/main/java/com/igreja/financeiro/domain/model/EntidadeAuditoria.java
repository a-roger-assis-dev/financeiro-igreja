package com.igreja.financeiro.domain.model;

/** Registros financeiros que têm auditoria de alterações. */
public enum EntidadeAuditoria {

    DIZIMO("Dízimo"),
    OFERTA("Oferta"),
    DESPESA("Despesa");

    private final String descricao;

    EntidadeAuditoria(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
