package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.Campanha;

import java.util.List;
import java.util.Optional;

public interface CampanhaRepositoryPort {
    Campanha save(Campanha campanha);
    Optional<Campanha> findById(Long id);
    List<Campanha> findAll();
    void deleteById(Long id);
}
