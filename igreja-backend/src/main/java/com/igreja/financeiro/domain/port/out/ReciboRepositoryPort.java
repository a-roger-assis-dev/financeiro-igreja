package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.Recibo;

import java.util.List;
import java.util.Optional;

public interface ReciboRepositoryPort {
    Recibo save(Recibo recibo);
    Optional<Recibo> findById(Long id);
    List<Recibo> findAll();
    void deleteById(Long id);
}
