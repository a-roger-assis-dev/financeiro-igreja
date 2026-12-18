package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Despesa {

    private Long id;
    private String descricao;
    private CategoriaDespesa categoria;
    private BigDecimal valor;
    private FormaPagamento formaPagamento;
    private LocalDate data;
    private String observacao;
    private LocalDate dataVencimento;
    private boolean paga;
    private LocalDate dataPagamento;
    /** Membro vinculado à despesa (opcional; null quando a despesa não está atrelada a ninguém). */
    private Long membroId;
    /** Recibo de pagamento vinculado à despesa (opcional; null quando sem recibo associado). */
    private Long reciboId;
    /** Tipo da oferta utilizada para pagar esta despesa (opcional; null quando não informada). */
    private TipoOferta tipoOfertaUtilizada;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Despesa() {
    }

    public Despesa(Long id, String descricao, CategoriaDespesa categoria, BigDecimal valor,
                   FormaPagamento formaPagamento, LocalDate data, String observacao) {
        this(id, descricao, categoria, valor, formaPagamento, data, observacao, null, false, null);
    }

    public Despesa(Long id, String descricao, CategoriaDespesa categoria, BigDecimal valor,
                   FormaPagamento formaPagamento, LocalDate data, String observacao,
                   LocalDate dataVencimento, boolean paga, LocalDate dataPagamento) {
        this(id, descricao, categoria, valor, formaPagamento, data, observacao,
                dataVencimento, paga, dataPagamento, null);
    }

    public Despesa(Long id, String descricao, CategoriaDespesa categoria, BigDecimal valor,
                   FormaPagamento formaPagamento, LocalDate data, String observacao,
                   LocalDate dataVencimento, boolean paga, LocalDate dataPagamento, Long membroId) {
        this(id, descricao, categoria, valor, formaPagamento, data, observacao,
                dataVencimento, paga, dataPagamento, membroId, null);
    }

    public Despesa(Long id, String descricao, CategoriaDespesa categoria, BigDecimal valor,
                   FormaPagamento formaPagamento, LocalDate data, String observacao,
                   LocalDate dataVencimento, boolean paga, LocalDate dataPagamento, Long membroId, Long reciboId) {
        this(id, descricao, categoria, valor, formaPagamento, data, observacao,
                dataVencimento, paga, dataPagamento, membroId, reciboId, null);
    }

    public Despesa(Long id, String descricao, CategoriaDespesa categoria, BigDecimal valor,
                   FormaPagamento formaPagamento, LocalDate data, String observacao,
                   LocalDate dataVencimento, boolean paga, LocalDate dataPagamento, Long membroId, Long reciboId,
                   TipoOferta tipoOfertaUtilizada) {
        this.id = id;
        this.descricao = descricao;
        this.categoria = categoria;
        this.valor = valor;
        this.formaPagamento = formaPagamento;
        this.data = data;
        this.observacao = observacao;
        this.dataVencimento = dataVencimento;
        this.paga = paga;
        this.dataPagamento = dataPagamento;
        this.membroId = membroId;
        this.reciboId = reciboId;
        this.tipoOfertaUtilizada = tipoOfertaUtilizada;
    }

    public Long getId() { return id; }
    public String getDescricao() { return descricao; }
    public CategoriaDespesa getCategoria() { return categoria; }
    public BigDecimal getValor() { return valor; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public LocalDate getData() { return data; }
    public String getObservacao() { return observacao; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public boolean isPaga() { return paga; }
    public LocalDate getDataPagamento() { return dataPagamento; }
    public Long getMembroId() { return membroId; }
    public Long getReciboId() { return reciboId; }
    public TipoOferta getTipoOfertaUtilizada() { return tipoOfertaUtilizada; }
    public LocalDateTime getCriadoEm() { return criadoEm; }

    public void setId(Long id) { this.id = id; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setCategoria(CategoriaDespesa categoria) { this.categoria = categoria; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public void setFormaPagamento(FormaPagamento formaPagamento) { this.formaPagamento = formaPagamento; }
    public void setData(LocalDate data) { this.data = data; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public void setDataVencimento(LocalDate dataVencimento) { this.dataVencimento = dataVencimento; }
    public void setPaga(boolean paga) { this.paga = paga; }
    public void setDataPagamento(LocalDate dataPagamento) { this.dataPagamento = dataPagamento; }
    public void setMembroId(Long membroId) { this.membroId = membroId; }
    public void setReciboId(Long reciboId) { this.reciboId = reciboId; }
    public void setTipoOfertaUtilizada(TipoOferta tipoOfertaUtilizada) { this.tipoOfertaUtilizada = tipoOfertaUtilizada; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
