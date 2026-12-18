package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.CategoriaReceitaOrcamento;
import com.igreja.financeiro.domain.model.ItemPlanejamento;
import com.igreja.financeiro.domain.model.TipoItemOrcamento;

import java.math.BigDecimal;

public record ItemPlanejamentoResponse(
        Long id,
        Long planejamentoId,
        TipoItemOrcamento tipo,
        CategoriaReceitaOrcamento categoriaReceita,
        CategoriaDespesa categoriaDespesa,
        String descricao,
        BigDecimal valorPrevisto,
        BigDecimal valorRealizado,
        BigDecimal valorRealizadoInformado,
        BigDecimal saldo,
        BigDecimal percentualExecucao,
        String observacao
) {
    public static ItemPlanejamentoResponse from(ItemPlanejamento item) {
        return new ItemPlanejamentoResponse(item.getId(), item.getPlanejamentoId(), item.getTipo(),
                item.getCategoriaReceita(), item.getCategoriaDespesa(), item.getDescricao(),
                item.getValorPrevisto(), item.getValorRealizado(), item.getValorRealizadoInformado(),
                item.saldo(), item.percentualExecucao(), item.getObservacao());
    }
}
