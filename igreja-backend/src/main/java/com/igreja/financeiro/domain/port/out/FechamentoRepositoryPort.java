package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.FechamentoMes;

import java.util.List;
import java.util.Optional;

public interface FechamentoRepositoryPort {
    FechamentoMes save(FechamentoMes fechamento);
    Optional<FechamentoMes> findById(Long id);
    Optional<FechamentoMes> findByAnoMes(int ano, int mes);
    boolean existsByAnoMes(int ano, int mes);
    List<FechamentoMes> findAll();
}
