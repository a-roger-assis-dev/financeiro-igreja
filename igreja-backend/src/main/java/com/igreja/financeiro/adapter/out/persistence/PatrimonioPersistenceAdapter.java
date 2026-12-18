package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.PatrimonioJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.PatrimonioJpaRepository;
import com.igreja.financeiro.domain.model.CategoriaPatrimonio;
import com.igreja.financeiro.domain.model.Patrimonio;
import com.igreja.financeiro.domain.model.SituacaoPatrimonio;
import com.igreja.financeiro.domain.port.out.PatrimonioRepositoryPort;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class PatrimonioPersistenceAdapter implements PatrimonioRepositoryPort {

    private final PatrimonioJpaRepository repository;

    public PatrimonioPersistenceAdapter(PatrimonioJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Patrimonio save(Patrimonio patrimonio) {
        PatrimonioJpaEntity entity = patrimonio.getId() == null
                ? new PatrimonioJpaEntity()
                : repository.findById(patrimonio.getId()).orElseGet(PatrimonioJpaEntity::new);
        entity.setDescricao(patrimonio.getDescricao());
        entity.setCategoria(patrimonio.getCategoria());
        entity.setQuantidade(patrimonio.getQuantidade());
        entity.setValorUnitario(patrimonio.getValorUnitario());
        entity.setDataAquisicao(patrimonio.getDataAquisicao());
        entity.setSituacao(patrimonio.getSituacao());
        entity.setLocalizacao(patrimonio.getLocalizacao());
        entity.setResponsavel(patrimonio.getResponsavel());
        entity.setNumeroPatrimonio(patrimonio.getNumeroPatrimonio());
        entity.setObservacao(patrimonio.getObservacao());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<Patrimonio> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Patrimonio> findAll(String busca, CategoriaPatrimonio categoria, SituacaoPatrimonio situacao) {
        Specification<PatrimonioJpaEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (categoria != null) predicates.add(cb.equal(root.get("categoria"), categoria));
            if (situacao != null) predicates.add(cb.equal(root.get("situacao"), situacao));
            if (busca != null && !busca.isBlank()) {
                String termo = "%" + busca.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("descricao")), termo),
                        cb.like(cb.lower(root.get("localizacao")), termo),
                        cb.like(cb.lower(root.get("responsavel")), termo),
                        cb.like(cb.lower(root.get("numeroPatrimonio")), termo)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return repository.findAll(spec, Sort.by(Sort.Direction.ASC, "categoria", "descricao"))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsByNumeroPatrimonioIgnoreCase(String numeroPatrimonio) {
        return repository.existsByNumeroPatrimonioIgnoreCase(numeroPatrimonio);
    }

    private Patrimonio toDomain(PatrimonioJpaEntity e) {
        Patrimonio p = new Patrimonio(e.getId(), e.getDescricao(), e.getCategoria(), e.getQuantidade(),
                e.getValorUnitario(), e.getDataAquisicao(), e.getSituacao(),
                e.getLocalizacao(), e.getResponsavel(), e.getNumeroPatrimonio(), e.getObservacao());
        p.setCriadoEm(e.getCriadoEm());
        return p;
    }
}
