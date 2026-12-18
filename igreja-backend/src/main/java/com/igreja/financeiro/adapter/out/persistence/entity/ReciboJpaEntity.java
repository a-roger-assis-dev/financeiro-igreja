package com.igreja.financeiro.adapter.out.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "recibos")
public class ReciboJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    private String valorExtenso;

    private String referenteA;

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 30)
    private String rg;

    @Column(length = 20)
    private String cpf;

    private LocalDateTime criadoEm = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public String getValorExtenso() { return valorExtenso; }
    public void setValorExtenso(String valorExtenso) { this.valorExtenso = valorExtenso; }
    public String getReferenteA() { return referenteA; }
    public void setReferenteA(String referenteA) { this.referenteA = referenteA; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getRg() { return rg; }
    public void setRg(String rg) { this.rg = rg; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
