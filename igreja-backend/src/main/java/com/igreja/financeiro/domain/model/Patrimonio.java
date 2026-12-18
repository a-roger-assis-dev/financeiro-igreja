package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Bem do patrimônio da igreja (móveis, equipamentos, instrumentos, imóveis etc.). */
public class Patrimonio {

    private Long id;
    private String descricao;
    private CategoriaPatrimonio categoria;
    private int quantidade = 1;
    private BigDecimal valorUnitario = BigDecimal.ZERO;
    private LocalDate dataAquisicao;
    private SituacaoPatrimonio situacao = SituacaoPatrimonio.BOM;
    private String localizacao;
    private String responsavel;
    private String numeroPatrimonio;
    private String observacao;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Patrimonio() {
    }

    public Patrimonio(Long id, String descricao, CategoriaPatrimonio categoria, int quantidade,
                      BigDecimal valorUnitario, LocalDate dataAquisicao, SituacaoPatrimonio situacao,
                      String localizacao, String responsavel, String numeroPatrimonio, String observacao) {
        this.id = id;
        this.descricao = descricao;
        this.categoria = categoria;
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
        this.dataAquisicao = dataAquisicao;
        this.situacao = situacao;
        this.localizacao = localizacao;
        this.responsavel = responsavel;
        this.numeroPatrimonio = numeroPatrimonio;
        this.observacao = observacao;
    }

    public BigDecimal valorTotal() {
        BigDecimal unitario = valorUnitario == null ? BigDecimal.ZERO : valorUnitario;
        return unitario.multiply(BigDecimal.valueOf(Math.max(0, quantidade)));
    }

    public Long getId() { return id; }
    public String getDescricao() { return descricao; }
    public CategoriaPatrimonio getCategoria() { return categoria; }
    public int getQuantidade() { return quantidade; }
    public BigDecimal getValorUnitario() { return valorUnitario; }
    public LocalDate getDataAquisicao() { return dataAquisicao; }
    public SituacaoPatrimonio getSituacao() { return situacao; }
    public String getLocalizacao() { return localizacao; }
    public String getResponsavel() { return responsavel; }
    public String getNumeroPatrimonio() { return numeroPatrimonio; }
    public String getObservacao() { return observacao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }

    public void setId(Long id) { this.id = id; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setCategoria(CategoriaPatrimonio categoria) { this.categoria = categoria; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    public void setValorUnitario(BigDecimal valorUnitario) { this.valorUnitario = valorUnitario; }
    public void setDataAquisicao(LocalDate dataAquisicao) { this.dataAquisicao = dataAquisicao; }
    public void setSituacao(SituacaoPatrimonio situacao) { this.situacao = situacao; }
    public void setLocalizacao(String localizacao) { this.localizacao = localizacao; }
    public void setResponsavel(String responsavel) { this.responsavel = responsavel; }
    public void setNumeroPatrimonio(String numeroPatrimonio) { this.numeroPatrimonio = numeroPatrimonio; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
