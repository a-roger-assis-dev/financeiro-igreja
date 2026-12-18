package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Item do planejamento: receita ou despesa prevista para o ano.
 * O realizado é calculado dos lançamentos reais (dízimos/ofertas/despesas do ano),
 * salvo quando um valor realizado manual é informado.
 */
public class ItemPlanejamento {

    private Long id;
    private Long planejamentoId;
    private TipoItemOrcamento tipo;
    private CategoriaReceitaOrcamento categoriaReceita;
    private CategoriaDespesa categoriaDespesa;
    private String descricao;
    private BigDecimal valorPrevisto = BigDecimal.ZERO;
    private BigDecimal valorRealizadoInformado;
    private String observacao;
    private LocalDateTime criadoEm = LocalDateTime.now();

    // Calculado pelo serviço a partir dos lançamentos reais do ano
    private BigDecimal valorRealizado = BigDecimal.ZERO;

    public ItemPlanejamento() {
    }

    public ItemPlanejamento(Long id, Long planejamentoId, TipoItemOrcamento tipo,
                            CategoriaReceitaOrcamento categoriaReceita, CategoriaDespesa categoriaDespesa,
                            String descricao, BigDecimal valorPrevisto, BigDecimal valorRealizadoInformado,
                            String observacao) {
        this.id = id;
        this.planejamentoId = planejamentoId;
        this.tipo = tipo;
        this.categoriaReceita = categoriaReceita;
        this.categoriaDespesa = categoriaDespesa;
        this.descricao = descricao;
        this.valorPrevisto = valorPrevisto;
        this.valorRealizadoInformado = valorRealizadoInformado;
        this.observacao = observacao;
    }

    /** Saldo entre realizado e previsto (positivo = acima do previsto). */
    public BigDecimal saldo() {
        return valorRealizado.subtract(valorPrevisto == null ? BigDecimal.ZERO : valorPrevisto);
    }

    /** Percentual de execução (realizado / previsto * 100), 0 quando previsto é zero. */
    public BigDecimal percentualExecucao() {
        if (valorPrevisto == null || valorPrevisto.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return valorRealizado.multiply(BigDecimal.valueOf(100))
                .divide(valorPrevisto, 2, RoundingMode.HALF_UP);
    }

    public String rotuloCategoria() {
        if (tipo == TipoItemOrcamento.DESPESA) {
            return categoriaDespesa == null ? "—" : categoriaDespesa.getDescricao();
        }
        return categoriaReceita == null ? "—" : categoriaReceita.getDescricao();
    }

    public Long getId() { return id; }
    public Long getPlanejamentoId() { return planejamentoId; }
    public TipoItemOrcamento getTipo() { return tipo; }
    public CategoriaReceitaOrcamento getCategoriaReceita() { return categoriaReceita; }
    public CategoriaDespesa getCategoriaDespesa() { return categoriaDespesa; }
    public String getDescricao() { return descricao; }
    public BigDecimal getValorPrevisto() { return valorPrevisto; }
    public BigDecimal getValorRealizadoInformado() { return valorRealizadoInformado; }
    public String getObservacao() { return observacao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public BigDecimal getValorRealizado() { return valorRealizado; }

    public void setId(Long id) { this.id = id; }
    public void setPlanejamentoId(Long planejamentoId) { this.planejamentoId = planejamentoId; }
    public void setTipo(TipoItemOrcamento tipo) { this.tipo = tipo; }
    public void setCategoriaReceita(CategoriaReceitaOrcamento categoriaReceita) { this.categoriaReceita = categoriaReceita; }
    public void setCategoriaDespesa(CategoriaDespesa categoriaDespesa) { this.categoriaDespesa = categoriaDespesa; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setValorPrevisto(BigDecimal valorPrevisto) { this.valorPrevisto = valorPrevisto; }
    public void setValorRealizadoInformado(BigDecimal valorRealizadoInformado) { this.valorRealizadoInformado = valorRealizadoInformado; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    public void setValorRealizado(BigDecimal valorRealizado) { this.valorRealizado = valorRealizado; }
}
