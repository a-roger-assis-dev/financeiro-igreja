package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.CargoMembro;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record MembroRequest(
        @NotBlank(message = "Nome é obrigatório") String nome,
        String email, // opcional; desabilitado no formulario (cadastro e edicao)
        String cpf, // opcional na inserção; não editável após o cadastro
        String telefone, // opcional; desabilitado no formulario (cadastro e edicao)
        @NotNull(message = "Data de nascimento (aniversário) é obrigatória") LocalDate dataNascimento,
        LocalDate dataCasamento, // opcional: membro pode não ser casado
        CargoMembro cargo
) {
}
