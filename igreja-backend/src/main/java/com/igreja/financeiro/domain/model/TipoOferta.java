package com.igreja.financeiro.domain.model;

public enum TipoOferta {
    MISSIONARIA("Oferta Missionária"),
    ESCOLA_BIBLICA_DOMINICAL("Escola Bíblica Dominical"),
    ASSISTENCIA_SOCIAL("Assistência Social"),
    USO_INTERNO_CONGREGACAO("Uso Interno Congregação"),
    ALCADA("Oferta destinada SEDE"),
    ESPECIAL("Oferta Especial");

    private final String descricao;

    TipoOferta(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
