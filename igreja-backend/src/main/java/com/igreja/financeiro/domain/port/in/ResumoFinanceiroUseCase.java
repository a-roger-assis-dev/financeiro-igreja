package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.ResumoFinanceiro;

import java.time.LocalDate;

public interface ResumoFinanceiroUseCase {
    ResumoFinanceiro resumir(LocalDate inicio, LocalDate fim);
}
