package com.igreja.financeiro.adapter.out.persistence.entity;

import com.igreja.financeiro.domain.model.FormaPagamento;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "dizimos")
public class DizimoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "membro_id", nullable = false)
    private MembroJpaEntity membro;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FormaPagamento formaPagamento;

    @Column(nullable = false)
    private LocalDate data;

    private String observacao;

    private String comprovanteNome;
    private String comprovanteTipo;
    private String comprovanteCaminho;
    private Long comprovanteTamanho;

    private LocalDateTime criadoEm = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public MembroJpaEntity getMembro() { return membro; }
    public void setMembro(MembroJpaEntity membro) { this.membro = membro; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(FormaPagamento formaPagamento) { this.formaPagamento = formaPagamento; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public String getComprovanteNome() { return comprovanteNome; }
    public void setComprovanteNome(String comprovanteNome) { this.comprovanteNome = comprovanteNome; }
    public String getComprovanteTipo() { return comprovanteTipo; }
    public void setComprovanteTipo(String comprovanteTipo) { this.comprovanteTipo = comprovanteTipo; }
    public String getComprovanteCaminho() { return comprovanteCaminho; }
    public void setComprovanteCaminho(String comprovanteCaminho) { this.comprovanteCaminho = comprovanteCaminho; }
    public Long getComprovanteTamanho() { return comprovanteTamanho; }
    public void setComprovanteTamanho(Long comprovanteTamanho) { this.comprovanteTamanho = comprovanteTamanho; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
