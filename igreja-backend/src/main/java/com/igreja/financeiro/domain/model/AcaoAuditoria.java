package com.igreja.financeiro.domain.model;

/** Ação praticada sobre o registro financeiro, registrada na auditoria. */
public enum AcaoAuditoria {

    CRIAR("Criação"),
    ALTERAR("Alteração"),
    EXCLUIR("Exclusão"),
    ANEXAR_COMPROVANTE("Anexou comprovante"),
    REMOVER_COMPROVANTE("Removeu comprovante");

    private final String descricao;

    AcaoAuditoria(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
