package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.Recibo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReciboResponse(Long id, BigDecimal valor, String valorExtenso, String referenteA,
                             LocalDate data, String nome, String rg, String cpf) {
    public static ReciboResponse from(Recibo r) {
        return new ReciboResponse(r.getId(), r.getValor(), r.getValorExtenso(), r.getReferenteA(),
                r.getData(), r.getNome(), r.getRg(), r.getCpf());
    }
}
