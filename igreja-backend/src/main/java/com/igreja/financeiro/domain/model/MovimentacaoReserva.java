package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Movimentação de uma conta de reserva/investimento. Valor sempre positivo; o sinal vem do tipo. */
public class MovimentacaoReserva {

    private Long id;
    private Long contaId;
    private TipoMovimentacao tipo;
    private BigDecimal valor;
    private LocalDate data;
    private String observacao;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public MovimentacaoReserva() {
    }

    public MovimentacaoReserva(Long id, Long contaId, TipoMovimentacao tipo, BigDecimal valor,
                               LocalDate data, String observacao) {
        this.id = id;
        this.contaId = contaId;
        this.tipo = tipo;
        this.valor = valor;
        this.data = data;
        this.observacao = observacao;
    }

    /** Valor com sinal: positivo para aportes/rendimentos, negativo para resgates/taxas. */
    public BigDecimal valorComSinal() {
        if (valor == null) {
            return BigDecimal.ZERO;
        }
        return tipo != null && tipo.isEntrada() ? valor : valor.negate();
    }

    public Long getId() { return id; }
    public Long getContaId() { return contaId; }
    public TipoMovimentacao getTipo() { return tipo; }
    public BigDecimal getValor() { return valor; }
    public LocalDate getData() { return data; }
    public String getObservacao() { return observacao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }

    public void setId(Long id) { this.id = id; }
    public void setContaId(Long contaId) { this.contaId = contaId; }
    public void setTipo(TipoMovimentacao tipo) { this.tipo = tipo; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public void setData(LocalDate data) { this.data = data; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
