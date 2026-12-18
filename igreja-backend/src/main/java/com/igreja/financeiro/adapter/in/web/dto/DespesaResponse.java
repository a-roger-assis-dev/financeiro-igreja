package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.Despesa;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.TipoOferta;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DespesaResponse(Long id, String descricao, CategoriaDespesa categoria, BigDecimal valor,
                              FormaPagamento formaPagamento, LocalDate data, String observacao,
                              LocalDate dataVencimento, boolean paga, LocalDate dataPagamento,
                              Long membroId, Long reciboId, TipoOferta tipoOfertaUtilizada) {
    public static DespesaResponse from(Despesa d) {
        return new DespesaResponse(d.getId(), d.getDescricao(), d.getCategoria(), d.getValor(),
                d.getFormaPagamento(), d.getData(), d.getObservacao(),
                d.getDataVencimento(), d.isPaga(), d.getDataPagamento(), d.getMembroId(), d.getReciboId(), d.getTipoOfertaUtilizada());
    }
}
