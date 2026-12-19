package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.TipoOferta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record DepartamentoRequest(
        @NotBlank(message = "Nome do departamento é obrigatório") String nome,
        @NotEmpty(message = "Informe ao menos um responsável") List<Long> responsaveisIds,
        TipoOferta tipoOferta, // opcional: tipo de oferta vinculado ao departamento
        String descricao
) {
}
