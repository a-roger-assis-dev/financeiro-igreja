package com.igreja.financeiro.domain.util;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.port.out.FechamentoRepositoryPort;

import java.time.LocalDate;

/** Trava do fechamento do mês: lançamento em mês fechado não pode ser incluído, editado nem excluído. */
public final class FechamentoValidator {

    private FechamentoValidator() {
    }

    public static void garantirMesAberto(FechamentoRepositoryPort fechamentos, LocalDate data) {
        if (fechamentos == null || data == null) {
            return;
        }
        if (fechamentos.existsByAnoMes(data.getYear(), data.getMonthValue())) {
            throw new NegocioException(
                    "O mês " + String.format("%02d/%d", data.getMonthValue(), data.getYear())
                            + " já está fechado e não aceita novos lançamentos, edições ou exclusões");
        }
    }
}
