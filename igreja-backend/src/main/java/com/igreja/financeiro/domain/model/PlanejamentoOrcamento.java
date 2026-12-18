package com.igreja.financeiro.domain.model;

import java.time.LocalDateTime;

/** Planejamento orçamentário anual da igreja. */
public class PlanejamentoOrcamento {

    private Long id;
    private int ano;
    private String nome;
    private String observacao;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public PlanejamentoOrcamento() {
    }

    public PlanejamentoOrcamento(Long id, int ano, String nome, String observacao) {
        this.id = id;
        this.ano = ano;
        this.nome = nome;
        this.observacao = observacao;
    }

    public Long getId() { return id; }
    public int getAno() { return ano; }
    public String getNome() { return nome; }
    public String getObservacao() { return observacao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }

    public void setId(Long id) { this.id = id; }
    public void setAno(int ano) { this.ano = ano; }
    public void setNome(String nome) { this.nome = nome; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
