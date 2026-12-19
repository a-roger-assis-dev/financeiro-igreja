package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.DemonstrativoFechamento;

import java.time.LocalDate;

public interface DemonstrativoFechamentoUseCase {
    /** Monta o demonstrativo de fechamento do período com os mesmos números do Dashboard. */
    DemonstrativoFechamento gerar(LocalDate inicio, LocalDate fim);
}
