package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.Dizimo;
import com.igreja.financeiro.domain.model.FormaPagamento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DizimoResponse(Long id, Long membroId, String membroNome, BigDecimal valor,
                             FormaPagamento formaPagamento, LocalDate data, String observacao,
                             boolean temComprovante, String comprovanteNome, String comprovanteTipo,
                             Long comprovanteTamanho) {
    public static DizimoResponse from(Dizimo d, String membroNome) {
        return new DizimoResponse(d.getId(), d.getMembroId(), membroNome, d.getValor(),
                d.getFormaPagamento(), d.getData(), d.getObservacao(),
                d.temComprovante(), d.getComprovanteNome(), d.getComprovanteTipo(), d.getComprovanteTamanho());
    }
}
