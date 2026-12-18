package com.igreja.financeiro.adapter.out.persistence.entity;

import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.TipoOferta;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "despesas")
public class DespesaJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private CategoriaDespesa categoria;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FormaPagamento formaPagamento;

    @Column(nullable = false)
    private LocalDate data;

    private String observacao;

    private LocalDate dataVencimento;

    @Column(nullable = false)
    private boolean paga = false;

    private LocalDate dataPagamento;

    /** Membro vinculado (opcional). Apenas o id, sem relação JPA — igual ao padrão das demais telas. */
    @Column(name = "membro_id")
    private Long membroId;

    /** Recibo de pagamento vinculado à despesa (opcional). Apenas o id, sem relação JPA. */
    @Column(name = "recibo_id")
    private Long reciboId;

    /** Tipo da oferta utilizada para pagar a despesa (opcional). */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_oferta_utilizada", length = 40)
    private TipoOferta tipoOfertaUtilizada;

    private LocalDateTime criadoEm = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public CategoriaDespesa getCategoria() { return categoria; }
    public void setCategoria(CategoriaDespesa categoria) { this.categoria = categoria; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(FormaPagamento formaPagamento) { this.formaPagamento = formaPagamento; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public void setDataVencimento(LocalDate dataVencimento) { this.dataVencimento = dataVencimento; }
    public boolean isPaga() { return paga; }
    public void setPaga(boolean paga) { this.paga = paga; }
    public LocalDate getDataPagamento() { return dataPagamento; }
    public void setDataPagamento(LocalDate dataPagamento) { this.dataPagamento = dataPagamento; }
    public Long getMembroId() { return membroId; }
    public void setMembroId(Long membroId) { this.membroId = membroId; }
    public Long getReciboId() { return reciboId; }
    public void setReciboId(Long reciboId) { this.reciboId = reciboId; }
    public TipoOferta getTipoOfertaUtilizada() { return tipoOfertaUtilizada; }
    public void setTipoOfertaUtilizada(TipoOferta tipoOfertaUtilizada) { this.tipoOfertaUtilizada = tipoOfertaUtilizada; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
