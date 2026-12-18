package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.CategoriaPatrimonio;
import com.igreja.financeiro.domain.model.SituacaoPatrimonio;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PatrimonioRequest(
        @NotBlank(message = "Descrição do bem é obrigatória") String descricao,
        @NotNull(message = "Categoria é obrigatória") CategoriaPatrimonio categoria,
        @NotNull(message = "Quantidade é obrigatória") @Positive(message = "Quantidade deve ser pelo menos 1") Integer quantidade,
        @NotNull(message = "Valor unitário é obrigatório") @PositiveOrZero(message = "Valor unitário não pode ser negativo") BigDecimal valorUnitario,
        LocalDate dataAquisicao,
        @NotNull(message = "Situação é obrigatória") SituacaoPatrimonio situacao,
        String localizacao,
        String responsavel,
        String numeroPatrimonio,
        String observacao
) {
}
