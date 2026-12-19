package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.Departamento;

import java.util.List;
import java.util.Optional;

public interface DepartamentoRepositoryPort {
    Departamento save(Departamento departamento);
    Optional<Departamento> findById(Long id);
    List<Departamento> findAll();
    void deleteById(Long id);
}
