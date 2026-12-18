package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resumo de um tipo de oferta no período: total das ofertas do tipo (com PIX x Dinheiro)
 * e as despesas vinculadas a esse tipo (tipoOfertaUtilizada da despesa).
 */
public record TipoOfertaResumo(
        TipoOferta tipo,
        BigDecimal totalOfertas,
        long quantidadeOfertas,
        BigDecimal totalOfertasPix,
        BigDecimal totalOfertasDinheiro,
        BigDecimal totalDespesasVinculadas,
        long quantidadeDespesasVinculadas,
        List<DetalheOferta> ofertas,
        List<DetalheDespesa> despesasVinculadas
) {
    /** Saldo do tipo no período: ofertas recebidas menos despesas pagas com esse tipo. */
    public BigDecimal saldo() {
        return totalOfertas.subtract(totalDespesasVinculadas);
    }
}
