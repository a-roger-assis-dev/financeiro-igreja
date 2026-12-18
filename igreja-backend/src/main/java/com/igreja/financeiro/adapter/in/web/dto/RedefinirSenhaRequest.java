package com.igreja.financeiro.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RedefinirSenhaRequest(
        @NotNull(message = "Selecione o usuário") Long membroId,
        @NotBlank(message = "Informe a nova senha") @Size(min = 6, message = "A nova senha deve ter pelo menos 6 caracteres") String novaSenha
) {
}
