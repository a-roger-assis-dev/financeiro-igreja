package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.CategoriaReceitaOrcamento;
import com.igreja.financeiro.domain.model.TipoItemOrcamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ItemPlanejamentoRequest(
        @NotNull(message = "Tipo é obrigatório (Receita ou Despesa)") TipoItemOrcamento tipo,
        CategoriaReceitaOrcamento categoriaReceita,
        CategoriaDespesa categoriaDespesa,
        @NotBlank(message = "Descrição é obrigatória") String descricao,
        @NotNull(message = "Valor previsto é obrigatório") @PositiveOrZero(message = "Valor previsto não pode ser negativo") BigDecimal valorPrevisto,
        @PositiveOrZero(message = "Valor realizado não pode ser negativo") BigDecimal valorRealizadoInformado,
        String observacao
) {
}
