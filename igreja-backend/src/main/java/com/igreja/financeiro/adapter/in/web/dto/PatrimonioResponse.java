package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.CategoriaPatrimonio;
import com.igreja.financeiro.domain.model.Patrimonio;
import com.igreja.financeiro.domain.model.SituacaoPatrimonio;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PatrimonioResponse(
        Long id,
        String descricao,
        CategoriaPatrimonio categoria,
        int quantidade,
        BigDecimal valorUnitario,
        BigDecimal valorTotal,
        LocalDate dataAquisicao,
        SituacaoPatrimonio situacao,
        String localizacao,
        String responsavel,
        String numeroPatrimonio,
        String observacao
) {
    public static PatrimonioResponse from(Patrimonio p) {
        return new PatrimonioResponse(p.getId(), p.getDescricao(), p.getCategoria(), p.getQuantidade(),
                p.getValorUnitario(), p.valorTotal(), p.getDataAquisicao(), p.getSituacao(),
                p.getLocalizacao(), p.getResponsavel(), p.getNumeroPatrimonio(), p.getObservacao());
    }
}
