package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.MembroJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.MembroJpaRepository;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.util.CpfValidator;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class MembroPersistenceAdapter implements MembroRepositoryPort {

    private final MembroJpaRepository repository;

    public MembroPersistenceAdapter(MembroJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Membro save(Membro membro) {
        MembroJpaEntity entity = membro.getId() == null
                ? new MembroJpaEntity()
                : repository.findById(membro.getId()).orElseGet(MembroJpaEntity::new);
        entity.setNome(membro.getNome());
        entity.setEmail(normalizarOpcional(membro.getEmail()));
        String cpfDigitos = CpfValidator.apenasDigitos(membro.getCpf());
        entity.setCpf(cpfDigitos.isEmpty() ? null : cpfDigitos);
        entity.setTelefone(membro.getTelefone());
        entity.setDataNascimento(membro.getDataNascimento());
        entity.setDataCasamento(membro.getDataCasamento());
        entity.setCargo(membro.getCargo());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<Membro> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Membro> findAll(String busca) {
        Specification<MembroJpaEntity> spec = (root, query, cb) -> {
            if (busca == null || busca.isBlank()) {
                return cb.conjunction();
            }
            String termo = "%" + busca.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("nome")), termo),
                    cb.like(cb.lower(root.get("email")), termo),
                    cb.like(root.get("cpf"), termo.replaceAll("\\D", "").isEmpty() ? termo : "%" + busca.replaceAll("\\D", "") + "%"));
        };
        return repository.findAll(spec, Sort.by(Sort.Direction.ASC, "nome")).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public Optional<Membro> findByEmailIgnoreCase(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return repository.findByEmailIgnoreCase(email.trim()).map(this::toDomain);
    }

    @Override
    public boolean existsByCpf(String cpf) {
        String digitos = CpfValidator.apenasDigitos(cpf);
        return !digitos.isEmpty() && repository.existsByCpf(digitos);
    }

    @Override
    public boolean existsByEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return repository.existsByEmailIgnoreCase(email.trim());
    }

    /** E-mail/CPF opcionais são gravados como NULL (não string vazia) para não colidir no índice UNIQUE. */
    private static String normalizarOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    @Override
    public long count() {
        return repository.count();
    }

    private Membro toDomain(MembroJpaEntity e) {
        Membro membro = new Membro(e.getId(), e.getNome(), e.getEmail(), e.getCpf(), e.getTelefone(),
                e.getDataNascimento(), e.getCriadoEm());
        membro.setDataCasamento(e.getDataCasamento());
        // Registros antigos (sem cargo na base) aparecem como Membro
        membro.setCargo(e.getCargo() == null
                ? com.igreja.financeiro.domain.model.CargoMembro.MEMBRO : e.getCargo());
        return membro;
    }
}
