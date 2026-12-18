package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.TipoReservaInvestimento;

import java.util.List;
import java.util.Optional;

public interface ReservaInvestimentoRepositoryPort {
    ReservaInvestimento save(ReservaInvestimento conta);
    Optional<ReservaInvestimento> findById(Long id);
    List<ReservaInvestimento> findAll(String busca, TipoReservaInvestimento tipo);
    void deleteById(Long id);
}
