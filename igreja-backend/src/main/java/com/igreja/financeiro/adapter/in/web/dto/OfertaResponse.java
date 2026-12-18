package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Oferta;
import com.igreja.financeiro.domain.model.TipoOferta;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OfertaResponse(Long id, Long membroId, String membroNome, TipoOferta tipo, BigDecimal valor,
                             FormaPagamento formaPagamento, LocalDate data, String observacao,
                             Long campanhaId, String campanhaNome, boolean contabilizarDashboard,
                             boolean temComprovante, String comprovanteNome, String comprovanteTipo,
                             Long comprovanteTamanho) {
    public static OfertaResponse from(Oferta o, String membroNome) {
        return from(o, membroNome, null);
    }

    public static OfertaResponse from(Oferta o, String membroNome, String campanhaNome) {
        return new OfertaResponse(o.getId(), o.getMembroId(), membroNome, o.getTipo(), o.getValor(),
                o.getFormaPagamento(), o.getData(), o.getObservacao(), o.getCampanhaId(), campanhaNome,
                o.isContabilizarDashboard(), o.temComprovante(), o.getComprovanteNome(),
                o.getComprovanteTipo(), o.getComprovanteTamanho());
    }
}
