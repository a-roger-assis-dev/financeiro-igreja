package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.DepartamentoJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.entity.MembroJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.DepartamentoJpaRepository;
import com.igreja.financeiro.adapter.out.persistence.repository.MembroJpaRepository;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.Departamento;
import com.igreja.financeiro.domain.model.DepartamentoResponsavel;
import com.igreja.financeiro.domain.port.out.DepartamentoRepositoryPort;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class DepartamentoPersistenceAdapter implements DepartamentoRepositoryPort {

    private final DepartamentoJpaRepository repository;
    private final MembroJpaRepository membroRepository;

    public DepartamentoPersistenceAdapter(DepartamentoJpaRepository repository,
                                          MembroJpaRepository membroRepository) {
        this.repository = repository;
        this.membroRepository = membroRepository;
    }

    @Override
    public Departamento save(Departamento departamento) {
        DepartamentoJpaEntity entity = departamento.getId() == null
                ? new DepartamentoJpaEntity()
                : repository.findById(departamento.getId()).orElseGet(DepartamentoJpaEntity::new);
        List<MembroJpaEntity> responsaveis = new ArrayList<>();
        for (DepartamentoResponsavel r : departamento.getResponsaveis()) {
            MembroJpaEntity membro = membroRepository.findById(r.id())
                    .orElseThrow(() -> new NegocioException("Responsável deve ser um membro cadastrado"));
            responsaveis.add(membro);
        }
        entity.setNome(departamento.getNome());
        entity.setResponsaveis(responsaveis);
        entity.setTipoOferta(departamento.getTipoOferta());
        entity.setDescricao(departamento.getDescricao());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<Departamento> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Departamento> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "nome")).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.findById(id).ifPresent(repository::delete);
    }

    private Departamento toDomain(DepartamentoJpaEntity e) {
        List<DepartamentoResponsavel> responsaveis = e.getResponsaveis().stream()
                .map(m -> new DepartamentoResponsavel(m.getId(), m.getNome()))
                .toList();
        Departamento departamento = new Departamento(e.getId(), e.getNome(), responsaveis,
                e.getTipoOferta(), e.getDescricao());
        departamento.setCriadoEm(e.getCriadoEm());
        return departamento;
    }
}
