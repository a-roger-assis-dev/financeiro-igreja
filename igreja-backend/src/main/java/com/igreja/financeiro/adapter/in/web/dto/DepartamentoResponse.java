package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.Departamento;
import com.igreja.financeiro.domain.model.TipoOferta;

import java.time.LocalDateTime;
import java.util.List;

public record DepartamentoResponse(
        Long id,
        String nome,
        List<DepartamentoResponsavelResponse> responsaveis,
        TipoOferta tipoOferta,
        String descricao,
        LocalDateTime criadoEm
) {
    public record DepartamentoResponsavelResponse(Long id, String nome) {
    }

    public static DepartamentoResponse from(Departamento d) {
        List<DepartamentoResponsavelResponse> responsaveis = d.getResponsaveis().stream()
                .map(r -> new DepartamentoResponsavelResponse(r.id(), r.nome()))
                .toList();
        return new DepartamentoResponse(d.getId(), d.getNome(), responsaveis, d.getTipoOferta(),
                d.getDescricao(), d.getCriadoEm());
    }
}
