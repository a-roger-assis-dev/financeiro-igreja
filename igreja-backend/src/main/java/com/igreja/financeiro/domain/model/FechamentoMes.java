package com.igreja.financeiro.domain.model;

import java.time.LocalDateTime;

/**
 * Fechamento de um mês/ano: a partir dele, nenhum lançamento do período pode ser
 * incluído, editado ou excluído. Guarda quem fechou e quando (histórico).
 */
public class FechamentoMes {

    private Long id;
    private int ano;
    private int mes;
    private String fechadoPor;
    private LocalDateTime fechadoEm;

    public FechamentoMes() {
    }

    public FechamentoMes(Long id, int ano, int mes, String fechadoPor, LocalDateTime fechadoEm) {
        this.id = id;
        this.ano = ano;
        this.mes = mes;
        this.fechadoPor = fechadoPor;
        this.fechadoEm = fechadoEm;
    }

    public Long getId() { return id; }
    public int getAno() { return ano; }
    public int getMes() { return mes; }
    public String getFechadoPor() { return fechadoPor; }
    public LocalDateTime getFechadoEm() { return fechadoEm; }

    public void setId(Long id) { this.id = id; }
    public void setAno(int ano) { this.ano = ano; }
    public void setMes(int mes) { this.mes = mes; }
    public void setFechadoPor(String fechadoPor) { this.fechadoPor = fechadoPor; }
    public void setFechadoEm(LocalDateTime fechadoEm) { this.fechadoEm = fechadoEm; }
}
