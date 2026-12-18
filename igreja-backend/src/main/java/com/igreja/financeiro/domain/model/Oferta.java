package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Oferta {

    private Long id;
    private Long membroId; // null = oferta anônima / visitante
    private TipoOferta tipo;
    private BigDecimal valor;
    private FormaPagamento formaPagamento;
    private LocalDate data;
    private String observacao;
    private Long campanhaId; // null = oferta sem campanha vinculada
    private boolean contabilizarDashboard = true; // false = nao entra nos totais do Dashboard
    private String comprovanteNome;
    private String comprovanteTipo;
    private String comprovanteCaminho;
    private Long comprovanteTamanho;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Oferta() {
    }

    public Oferta(Long id, Long membroId, TipoOferta tipo, BigDecimal valor,
                  FormaPagamento formaPagamento, LocalDate data, String observacao) {
        this.id = id;
        this.membroId = membroId;
        this.tipo = tipo;
        this.valor = valor;
        this.formaPagamento = formaPagamento;
        this.data = data;
        this.observacao = observacao;
    }

    public Long getId() { return id; }
    public Long getMembroId() { return membroId; }
    public TipoOferta getTipo() { return tipo; }
    public BigDecimal getValor() { return valor; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public LocalDate getData() { return data; }
    public String getObservacao() { return observacao; }
    public Long getCampanhaId() { return campanhaId; }
    public boolean isContabilizarDashboard() { return contabilizarDashboard; }
    public String getComprovanteNome() { return comprovanteNome; }
    public String getComprovanteTipo() { return comprovanteTipo; }
    public String getComprovanteCaminho() { return comprovanteCaminho; }
    public Long getComprovanteTamanho() { return comprovanteTamanho; }
    public boolean temComprovante() { return comprovanteCaminho != null && !comprovanteCaminho.isBlank(); }
    public LocalDateTime getCriadoEm() { return criadoEm; }

    public void setId(Long id) { this.id = id; }
    public void setMembroId(Long membroId) { this.membroId = membroId; }
    public void setTipo(TipoOferta tipo) { this.tipo = tipo; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public void setFormaPagamento(FormaPagamento formaPagamento) { this.formaPagamento = formaPagamento; }
    public void setData(LocalDate data) { this.data = data; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public void setCampanhaId(Long campanhaId) { this.campanhaId = campanhaId; }
    public void setContabilizarDashboard(boolean contabilizarDashboard) { this.contabilizarDashboard = contabilizarDashboard; }
    public void setComprovanteNome(String comprovanteNome) { this.comprovanteNome = comprovanteNome; }
    public void setComprovanteTipo(String comprovanteTipo) { this.comprovanteTipo = comprovanteTipo; }
    public void setComprovanteCaminho(String comprovanteCaminho) { this.comprovanteCaminho = comprovanteCaminho; }
    public void setComprovanteTamanho(Long comprovanteTamanho) { this.comprovanteTamanho = comprovanteTamanho; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
