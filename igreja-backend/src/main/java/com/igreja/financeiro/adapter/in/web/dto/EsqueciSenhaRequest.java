package com.igreja.financeiro.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record EsqueciSenhaRequest(
        @NotBlank(message = "Informe o e-mail") String email
) {
}
