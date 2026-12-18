package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Linha detalhada de uma oferta no relatório: permite saber o destino/tipo da oferta
 * (missionária, EBD, assistência social, alçada), quem ofertou, forma, valor e observação.
 */
public record DetalheOferta(
        LocalDate data,
        TipoOferta tipo,
        String membroNome,
        String cargo,
        FormaPagamento formaPagamento,
        BigDecimal valor,
        String observacao,
        String campanhaNome
) {
}
