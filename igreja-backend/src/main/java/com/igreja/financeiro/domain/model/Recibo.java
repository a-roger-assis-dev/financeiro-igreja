package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Recibo de reembolso da igreja (quem recebeu por serviço prestado ou compra de produtos):
 * valor, valor por extenso, referente a, nome/RG/CPF do recebedor e data (Mauá, dia de mês de ano).
 */
public class Recibo {

    private Long id;
    private BigDecimal valor;
    private String valorExtenso;
    private String referenteA;
    private LocalDate data;
    private String nome;
    private String rg;
    private String cpf;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Recibo() {
    }

    public Recibo(Long id, BigDecimal valor, String valorExtenso, String referenteA, LocalDate data,
                  String nome, String rg, String cpf) {
        this.id = id;
        this.valor = valor;
        this.valorExtenso = valorExtenso;
        this.referenteA = referenteA;
        this.data = data;
        this.nome = nome;
        this.rg = rg;
        this.cpf = cpf;
    }

    public Long getId() { return id; }
    public BigDecimal getValor() { return valor; }
    public String getValorExtenso() { return valorExtenso; }
    public String getReferenteA() { return referenteA; }
    public LocalDate getData() { return data; }
    public String getNome() { return nome; }
    public String getRg() { return rg; }
    public String getCpf() { return cpf; }
    public LocalDateTime getCriadoEm() { return criadoEm; }

    public void setId(Long id) { this.id = id; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public void setValorExtenso(String valorExtenso) { this.valorExtenso = valorExtenso; }
    public void setReferenteA(String referenteA) { this.referenteA = referenteA; }
    public void setData(LocalDate data) { this.data = data; }
    public void setNome(String nome) { this.nome = nome; }
    public void setRg(String rg) { this.rg = rg; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
