package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Campanha de arrecadação com meta (construção, missões, instrumentos etc.). */
public class Campanha {

    private Long id;
    private String nome;
    private String descricao;
    private BigDecimal meta = BigDecimal.ZERO;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private String observacao;
    private LocalDateTime criadoEm = LocalDateTime.now();

    // Calculado pelo serviço somando as ofertas vinculadas
    private BigDecimal totalArrecadado = BigDecimal.ZERO;

    public Campanha() {
    }

    public Campanha(Long id, String nome, String descricao, BigDecimal meta,
                    LocalDate dataInicio, LocalDate dataFim, String observacao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.meta = meta;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.observacao = observacao;
    }

    public BigDecimal percentual() {
        if (meta == null || meta.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return totalArrecadado.multiply(BigDecimal.valueOf(100))
                .divide(meta, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal falta() {
        BigDecimal m = meta == null ? BigDecimal.ZERO : meta;
        BigDecimal falta = m.subtract(totalArrecadado);
        return falta.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : falta;
    }

    public StatusCampanha status(LocalDate hoje) {
        if (meta != null && totalArrecadado.compareTo(meta) >= 0) {
            return StatusCampanha.CONCLUIDA;
        }
        if (dataInicio != null && hoje.isBefore(dataInicio)) {
            return StatusCampanha.NAO_INICIADA;
        }
        if (dataFim != null && hoje.isAfter(dataFim)) {
            return StatusCampanha.ENCERRADA;
        }
        return StatusCampanha.ATIVA;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public BigDecimal getMeta() { return meta; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public String getObservacao() { return observacao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public BigDecimal getTotalArrecadado() { return totalArrecadado; }

    public void setId(Long id) { this.id = id; }
    public void setNome(String nome) { this.nome = nome; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setMeta(BigDecimal meta) { this.meta = meta; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    public void setTotalArrecadado(BigDecimal totalArrecadado) { this.totalArrecadado = totalArrecadado; }
}
