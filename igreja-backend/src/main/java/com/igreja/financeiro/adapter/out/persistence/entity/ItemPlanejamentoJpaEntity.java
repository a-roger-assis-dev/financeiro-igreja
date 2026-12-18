package com.igreja.financeiro.adapter.out.persistence.entity;

import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.CategoriaReceitaOrcamento;
import com.igreja.financeiro.domain.model.TipoItemOrcamento;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "itens_planejamento_orcamento")
public class ItemPlanejamentoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "planejamento_id", nullable = false)
    private PlanejamentoOrcamentoJpaEntity planejamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoItemOrcamento tipo;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private CategoriaReceitaOrcamento categoriaReceita;

    @Enumerated(EnumType.STRING)
    @Column(length = 40)
    private CategoriaDespesa categoriaDespesa;

    @Column(nullable = false, length = 200)
    private String descricao;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal valorPrevisto = BigDecimal.ZERO;

    @Column(precision = 14, scale = 2)
    private BigDecimal valorRealizadoInformado;

    private String observacao;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public PlanejamentoOrcamentoJpaEntity getPlanejamento() { return planejamento; }
    public void setPlanejamento(PlanejamentoOrcamentoJpaEntity planejamento) { this.planejamento = planejamento; }
    public TipoItemOrcamento getTipo() { return tipo; }
    public void setTipo(TipoItemOrcamento tipo) { this.tipo = tipo; }
    public CategoriaReceitaOrcamento getCategoriaReceita() { return categoriaReceita; }
    public void setCategoriaReceita(CategoriaReceitaOrcamento categoriaReceita) { this.categoriaReceita = categoriaReceita; }
    public CategoriaDespesa getCategoriaDespesa() { return categoriaDespesa; }
    public void setCategoriaDespesa(CategoriaDespesa categoriaDespesa) { this.categoriaDespesa = categoriaDespesa; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public BigDecimal getValorPrevisto() { return valorPrevisto; }
    public void setValorPrevisto(BigDecimal valorPrevisto) { this.valorPrevisto = valorPrevisto; }
    public BigDecimal getValorRealizadoInformado() { return valorRealizadoInformado; }
    public void setValorRealizadoInformado(BigDecimal valorRealizadoInformado) { this.valorRealizadoInformado = valorRealizadoInformado; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
