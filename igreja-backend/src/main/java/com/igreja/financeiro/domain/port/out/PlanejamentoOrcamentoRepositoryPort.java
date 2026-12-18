package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.PlanejamentoOrcamento;

import java.util.List;
import java.util.Optional;

public interface PlanejamentoOrcamentoRepositoryPort {
    PlanejamentoOrcamento save(PlanejamentoOrcamento planejamento);
    Optional<PlanejamentoOrcamento> findById(Long id);
    List<PlanejamentoOrcamento> findAll();
    void deleteById(Long id);
}
