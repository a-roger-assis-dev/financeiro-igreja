package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.CargoMembro;
import com.igreja.financeiro.domain.model.Membro;

import java.time.LocalDate;

public record MembroResponse(Long id, String nome, String email, String cpf, String telefone,
                             LocalDate dataNascimento, LocalDate dataCasamento, CargoMembro cargo) {
    public static MembroResponse from(Membro m) {
        return new MembroResponse(m.getId(), m.getNome(), m.getEmail(), m.getCpf(), m.getTelefone(),
                m.getDataNascimento(), m.getDataCasamento(), m.getCargo());
    }
}
