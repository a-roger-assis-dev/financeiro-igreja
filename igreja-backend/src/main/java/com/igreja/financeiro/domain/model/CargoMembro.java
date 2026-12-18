package com.igreja.financeiro.domain.model;

public enum CargoMembro {
    PASTOR("Pastor"),
    PRESBITERO("Presbítero"),
    EVANGELISTA("Evangelista"),
    DIACONO("Diácono"),
    COOPERADOR("Cooperador"),
    LIDER_DEPARTAMENTO("Líder de Departamento"),
    TESOUREIRO("Tesoureiro"),
    SECRETARIO("Secretário(a)"),
    SUPERINTENDENTE("Superintendente"),
    MEMBRO("Membro");

    private final String descricao;

    CargoMembro(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
