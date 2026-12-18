package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.TipoOferta;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OfertaRequest(
        Long membroId,
        @NotNull(message = "Tipo da oferta é obrigatório") TipoOferta tipo,
        @NotNull(message = "Valor é obrigatório") @Positive(message = "Valor deve ser maior que zero") BigDecimal valor,
        @NotNull(message = "Forma de pagamento é obrigatória") FormaPagamento formaPagamento,
        @NotNull(message = "Data é obrigatória") LocalDate data,
        String observacao,
        Long campanhaId,
        Boolean contabilizarDashboard
) {
}
