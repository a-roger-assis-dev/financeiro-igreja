package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.TipoOferta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DespesaRequest(
        @NotBlank(message = "Descrição é obrigatória") String descricao,
        @NotNull(message = "Categoria é obrigatória") CategoriaDespesa categoria,
        @NotNull(message = "Valor é obrigatório") @Positive(message = "Valor deve ser maior que zero") BigDecimal valor,
        @NotNull(message = "Forma de pagamento é obrigatória") FormaPagamento formaPagamento,
        @NotNull(message = "Data é obrigatória") LocalDate data,
        String observacao,
        @NotNull(message = "Data de vencimento é obrigatória") LocalDate dataVencimento,
        boolean paga,
        LocalDate dataPagamento,
        /** Membro vinculado à despesa — opcional (null = despesa sem membro). */
        Long membroId,
        /** Recibo de pagamento vinculado à despesa — opcional (null = sem recibo associado). */
        Long reciboId,
        /** Tipo da oferta utilizada para pagar a despesa — opcional (null = não informada). */
        TipoOferta tipoOfertaUtilizada
) {
}
