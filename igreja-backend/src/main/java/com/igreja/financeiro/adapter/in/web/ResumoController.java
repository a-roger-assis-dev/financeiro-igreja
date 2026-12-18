package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.ResumoFinanceiroResponse;
import com.igreja.financeiro.domain.port.in.ResumoFinanceiroUseCase;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/resumo")
public class ResumoController {

    private final ResumoFinanceiroUseCase useCase;

    public ResumoController(ResumoFinanceiroUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    public ResumoFinanceiroResponse resumir(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResumoFinanceiroResponse.from(useCase.resumir(inicio, fim));
    }
}
