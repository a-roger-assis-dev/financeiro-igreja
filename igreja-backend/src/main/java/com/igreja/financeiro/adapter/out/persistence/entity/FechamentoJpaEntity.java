package com.igreja.financeiro.adapter.out.persistence.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "fechamentos_mes", uniqueConstraints = @UniqueConstraint(columnNames = {"ano", "mes"}))
public class FechamentoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int ano;

    @Column(nullable = false)
    private int mes;

    @Column(nullable = false, length = 150)
    private String fechadoPor;

    @Column(nullable = false)
    private LocalDateTime fechadoEm;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getAno() { return ano; }
    public void setAno(int ano) { this.ano = ano; }
    public int getMes() { return mes; }
    public void setMes(int mes) { this.mes = mes; }
    public String getFechadoPor() { return fechadoPor; }
    public void setFechadoPor(String fechadoPor) { this.fechadoPor = fechadoPor; }
    public LocalDateTime getFechadoEm() { return fechadoEm; }
    public void setFechadoEm(LocalDateTime fechadoEm) { this.fechadoEm = fechadoEm; }
}
