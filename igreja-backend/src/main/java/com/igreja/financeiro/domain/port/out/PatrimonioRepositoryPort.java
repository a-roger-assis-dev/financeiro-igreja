package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.CategoriaPatrimonio;
import com.igreja.financeiro.domain.model.Patrimonio;
import com.igreja.financeiro.domain.model.SituacaoPatrimonio;

import java.util.List;
import java.util.Optional;

public interface PatrimonioRepositoryPort {
    Patrimonio save(Patrimonio patrimonio);
    Optional<Patrimonio> findById(Long id);
    List<Patrimonio> findAll(String busca, CategoriaPatrimonio categoria, SituacaoPatrimonio situacao);
    void deleteById(Long id);
    boolean existsByNumeroPatrimonioIgnoreCase(String numeroPatrimonio);
}
