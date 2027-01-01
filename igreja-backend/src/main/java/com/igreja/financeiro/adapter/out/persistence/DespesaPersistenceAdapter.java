package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.DespesaJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.DespesaJpaRepository;
import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.Despesa;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.port.out.DespesaRepositoryPort;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class DespesaPersistenceAdapter implements DespesaRepositoryPort {

    private final DespesaJpaRepository repository;

    public DespesaPersistenceAdapter(DespesaJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Despesa save(Despesa despesa) {
        DespesaJpaEntity entity = despesa.getId() == null
                ? new DespesaJpaEntity()
                : repository.findById(despesa.getId()).orElseGet(DespesaJpaEntity::new);
        entity.setDescricao(despesa.getDescricao());
        entity.setCategoria(despesa.getCategoria());
        entity.setValor(despesa.getValor());
        entity.setFormaPagamento(despesa.getFormaPagamento());
        entity.setData(despesa.getData());
        entity.setObservacao(despesa.getObservacao());
        entity.setDataVencimento(despesa.getDataVencimento());
        entity.setPaga(despesa.isPaga());
        entity.setDataPagamento(despesa.getDataPagamento());
        entity.setMembroId(despesa.getMembroId());
        entity.setReciboId(despesa.getReciboId());
        entity.setTipoOfertaUtilizada(despesa.getTipoOfertaUtilizada());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<Despesa> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Despesa> findAll(LocalDate inicio, LocalDate fim, CategoriaDespesa categoria, Boolean paga, FormaPagamento formaPagamento) {
        Specification<DespesaJpaEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            // O período da consulta de despesas incide sobre a data de vencimento.
            if (inicio != null) predicates.add(cb.greaterThanOrEqualTo(root.get("dataVencimento"), inicio));
            if (fim != null) predicates.add(cb.lessThanOrEqualTo(root.get("dataVencimento"), fim));
            if (categoria != null) predicates.add(cb.equal(root.get("categoria"), categoria));
            if (paga != null) predicates.add(cb.equal(root.get("paga"), paga));
            if (formaPagamento != null) predicates.add(cb.equal(root.get("formaPagamento"), formaPagamento));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return repository.findAll(spec, Sort.by(Sort.Direction.DESC, "dataVencimento", "id"))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<Despesa> findByDataVencimento(LocalDate dataVencimento) {
        return repository.findByDataVencimentoOrderByDescricaoAsc(dataVencimento)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<Despesa> findVencidasNaoPagasAntesDe(LocalDate data) {
        return repository.findByDataVencimentoLessThanAndPagaFalseOrderByDataVencimentoAscDescricaoAsc(data)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<Despesa> findNaoPagasVencendoEntre(LocalDate apos, LocalDate ate) {
        return repository.findByDataVencimentoGreaterThanAndDataVencimentoLessThanEqualAndPagaFalseOrderByDataVencimentoAscDescricaoAsc(apos, ate)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public BigDecimal somar(LocalDate inicio, LocalDate fim) {
        return repository.somar(inicio, fim);
    }

    @Override
    public BigDecimal somarPagas(LocalDate inicio, LocalDate fim) {
        return repository.somarPagas(inicio, fim);
    }

    private Despesa toDomain(DespesaJpaEntity e) {
        Despesa d = new Despesa(e.getId(), e.getDescricao(), e.getCategoria(), e.getValor(),
                e.getFormaPagamento(), e.getData(), e.getObservacao(),
                e.getDataVencimento(), e.isPaga(), e.getDataPagamento(), e.getMembroId(), e.getReciboId(), e.getTipoOfertaUtilizada());
        d.setCriadoEm(e.getCriadoEm());
        return d;
    }
}
