package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Linha detalhada de uma despesa no relatório: data, descrição, categoria/destino,
 * forma de pagamento, valor e observação.
 */
public record DetalheDespesa(
        LocalDate data,
        String descricao,
        CategoriaDespesa categoria,
        FormaPagamento formaPagamento,
        BigDecimal valor,
        String observacao,
        LocalDate dataVencimento,
        boolean paga,
        LocalDate dataPagamento,
        /** Membro vinculado à despesa (opcional; null = despesa sem membro). */
        String membroNome,
        String cargo
) {
}
