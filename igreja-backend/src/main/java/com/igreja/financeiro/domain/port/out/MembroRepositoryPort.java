package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.Membro;

import java.util.List;
import java.util.Optional;

public interface MembroRepositoryPort {
    Membro save(Membro membro);
    Optional<Membro> findById(Long id);
    List<Membro> findAll(String busca);
    void deleteById(Long id);
    boolean existsByCpf(String cpf);
    boolean existsByEmail(String email);
    default Optional<Membro> findByEmailIgnoreCase(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return findAll(email.trim()).stream()
                .filter(m -> m.getEmail() != null && m.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
    }
    long count();
}
