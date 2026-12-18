package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.ReservaInvestimentoJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.ReservaInvestimentoJpaRepository;
import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.TipoReservaInvestimento;
import com.igreja.financeiro.domain.port.out.ReservaInvestimentoRepositoryPort;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class ReservaInvestimentoPersistenceAdapter implements ReservaInvestimentoRepositoryPort {

    private final ReservaInvestimentoJpaRepository repository;

    public ReservaInvestimentoPersistenceAdapter(ReservaInvestimentoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public ReservaInvestimento save(ReservaInvestimento conta) {
        ReservaInvestimentoJpaEntity entity = conta.getId() == null
                ? new ReservaInvestimentoJpaEntity()
                : repository.findById(conta.getId()).orElseGet(ReservaInvestimentoJpaEntity::new);
        entity.setNome(conta.getNome());
        entity.setTipo(conta.getTipo());
        entity.setInstituicao(conta.getInstituicao());
        entity.setSaldoInicial(conta.getSaldoInicial());
        entity.setDataAbertura(conta.getDataAbertura());
        entity.setAtivo(conta.isAtivo());
        entity.setObservacao(conta.getObservacao());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<ReservaInvestimento> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<ReservaInvestimento> findAll(String busca, TipoReservaInvestimento tipo) {
        Specification<ReservaInvestimentoJpaEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (tipo != null) predicates.add(cb.equal(root.get("tipo"), tipo));
            if (busca != null && !busca.isBlank()) {
                String termo = "%" + busca.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("nome")), termo),
                        cb.like(cb.lower(root.get("instituicao")), termo)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return repository.findAll(spec, Sort.by(Sort.Direction.ASC, "tipo", "nome"))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    private ReservaInvestimento toDomain(ReservaInvestimentoJpaEntity e) {
        ReservaInvestimento conta = new ReservaInvestimento(e.getId(), e.getNome(), e.getTipo(),
                e.getInstituicao(), e.getSaldoInicial(), e.getDataAbertura(), e.isAtivo(), e.getObservacao());
        conta.setCriadoEm(e.getCriadoEm());
        return conta;
    }
}
