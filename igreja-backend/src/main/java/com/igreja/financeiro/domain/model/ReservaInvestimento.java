package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Conta de reserva ou aplicação/investimento da igreja, com saldo calculado pelas movimentações. */
public class ReservaInvestimento {

    private Long id;
    private String nome;
    private TipoReservaInvestimento tipo;
    private String instituicao;
    private BigDecimal saldoInicial = BigDecimal.ZERO;
    private LocalDate dataAbertura;
    private boolean ativo = true;
    private String observacao;
    private LocalDateTime criadoEm = LocalDateTime.now();

    // Totais calculados a partir das movimentações (preenchidos pelo serviço)
    private BigDecimal totalAportes = BigDecimal.ZERO;
    private BigDecimal totalResgates = BigDecimal.ZERO;
    private BigDecimal totalRendimentos = BigDecimal.ZERO;
    private BigDecimal totalTaxas = BigDecimal.ZERO;

    public ReservaInvestimento() {
    }

    public ReservaInvestimento(Long id, String nome, TipoReservaInvestimento tipo, String instituicao,
                               BigDecimal saldoInicial, LocalDate dataAbertura, boolean ativo, String observacao) {
        this.id = id;
        this.nome = nome;
        this.tipo = tipo;
        this.instituicao = instituicao;
        this.saldoInicial = saldoInicial;
        this.dataAbertura = dataAbertura;
        this.ativo = ativo;
        this.observacao = observacao;
    }

    public BigDecimal saldoAtual() {
        BigDecimal saldo = saldoInicial == null ? BigDecimal.ZERO : saldoInicial;
        return saldo.add(totalAportes).add(totalRendimentos)
                .subtract(totalResgates).subtract(totalTaxas);
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public TipoReservaInvestimento getTipo() { return tipo; }
    public String getInstituicao() { return instituicao; }
    public BigDecimal getSaldoInicial() { return saldoInicial; }
    public LocalDate getDataAbertura() { return dataAbertura; }
    public boolean isAtivo() { return ativo; }
    public String getObservacao() { return observacao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public BigDecimal getTotalAportes() { return totalAportes; }
    public BigDecimal getTotalResgates() { return totalResgates; }
    public BigDecimal getTotalRendimentos() { return totalRendimentos; }
    public BigDecimal getTotalTaxas() { return totalTaxas; }

    public void setId(Long id) { this.id = id; }
    public void setNome(String nome) { this.nome = nome; }
    public void setTipo(TipoReservaInvestimento tipo) { this.tipo = tipo; }
    public void setInstituicao(String instituicao) { this.instituicao = instituicao; }
    public void setSaldoInicial(BigDecimal saldoInicial) { this.saldoInicial = saldoInicial; }
    public void setDataAbertura(LocalDate dataAbertura) { this.dataAbertura = dataAbertura; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    public void setTotalAportes(BigDecimal totalAportes) { this.totalAportes = totalAportes; }
    public void setTotalResgates(BigDecimal totalResgates) { this.totalResgates = totalResgates; }
    public void setTotalRendimentos(BigDecimal totalRendimentos) { this.totalRendimentos = totalRendimentos; }
    public void setTotalTaxas(BigDecimal totalTaxas) { this.totalTaxas = totalTaxas; }
}
