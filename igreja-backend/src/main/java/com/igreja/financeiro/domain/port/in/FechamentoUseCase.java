package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.FechamentoMes;

import java.util.List;
import java.util.Optional;

public interface FechamentoUseCase {
    FechamentoMes fechar(FechamentoMes fechamento);
    FechamentoMes buscarPorId(Long id);
    Optional<FechamentoMes> buscarPorCompetencia(int ano, int mes);
    List<FechamentoMes> listar();
}
