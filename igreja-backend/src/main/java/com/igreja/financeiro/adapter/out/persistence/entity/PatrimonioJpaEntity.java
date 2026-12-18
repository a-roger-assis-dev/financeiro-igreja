package com.igreja.financeiro.adapter.out.persistence.entity;

import com.igreja.financeiro.domain.model.CategoriaPatrimonio;
import com.igreja.financeiro.domain.model.SituacaoPatrimonio;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "patrimonio")
public class PatrimonioJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private CategoriaPatrimonio categoria;

    @Column(nullable = false)
    private int quantidade = 1;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorUnitario = BigDecimal.ZERO;

    private LocalDate dataAquisicao;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private SituacaoPatrimonio situacao = SituacaoPatrimonio.BOM;

    @Column(length = 150)
    private String localizacao;

    @Column(length = 150)
    private String responsavel;

    @Column(length = 50)
    private String numeroPatrimonio;

    private String observacao;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public CategoriaPatrimonio getCategoria() { return categoria; }
    public void setCategoria(CategoriaPatrimonio categoria) { this.categoria = categoria; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    public BigDecimal getValorUnitario() { return valorUnitario; }
    public void setValorUnitario(BigDecimal valorUnitario) { this.valorUnitario = valorUnitario; }
    public LocalDate getDataAquisicao() { return dataAquisicao; }
    public void setDataAquisicao(LocalDate dataAquisicao) { this.dataAquisicao = dataAquisicao; }
    public SituacaoPatrimonio getSituacao() { return situacao; }
    public void setSituacao(SituacaoPatrimonio situacao) { this.situacao = situacao; }
    public String getLocalizacao() { return localizacao; }
    public void setLocalizacao(String localizacao) { this.localizacao = localizacao; }
    public String getResponsavel() { return responsavel; }
    public void setResponsavel(String responsavel) { this.responsavel = responsavel; }
    public String getNumeroPatrimonio() { return numeroPatrimonio; }
    public void setNumeroPatrimonio(String numeroPatrimonio) { this.numeroPatrimonio = numeroPatrimonio; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
