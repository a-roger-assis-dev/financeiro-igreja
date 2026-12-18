package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.HistoricoAlteracaoJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.HistoricoAlteracaoJpaRepository;
import com.igreja.financeiro.domain.model.EntidadeAuditoria;
import com.igreja.financeiro.domain.model.HistoricoAlteracao;
import com.igreja.financeiro.domain.port.out.HistoricoAlteracaoRepositoryPort;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class HistoricoAlteracaoPersistenceAdapter implements HistoricoAlteracaoRepositoryPort {

    private final HistoricoAlteracaoJpaRepository repository;

    public HistoricoAlteracaoPersistenceAdapter(HistoricoAlteracaoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public HistoricoAlteracao salvar(HistoricoAlteracao historico) {
        return toDomain(repository.save(toEntity(historico)));
    }

    @Override
    public List<HistoricoAlteracao> buscar(EntidadeAuditoria entidade, Long registroId,
                                           LocalDate inicio, LocalDate fim) {
        Specification<HistoricoAlteracaoJpaEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (entidade != null) predicates.add(cb.equal(root.get("entidade"), entidade));
            if (registroId != null) predicates.add(cb.equal(root.get("registroId"), registroId));
            // Data/hora no dia inteiro: de 00:00 do início até 23:59:59 do fim.
            if (inicio != null) predicates.add(cb.greaterThanOrEqualTo(root.get("dataHora"), inicio.atStartOfDay()));
            if (fim != null) predicates.add(cb.lessThan(root.get("dataHora"), fim.plusDays(1).atStartOfDay()));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return repository.findAll(spec, Sort.by(Sort.Direction.DESC, "dataHora", "id"))
                .stream().map(this::toDomain).toList();
    }

    private HistoricoAlteracaoJpaEntity toEntity(HistoricoAlteracao h) {
        HistoricoAlteracaoJpaEntity e = new HistoricoAlteracaoJpaEntity();
        e.setId(h.id());
        e.setEntidade(h.entidade());
        e.setRegistroId(h.registroId());
        e.setAcao(h.acao());
        e.setCampo(h.campo());
        e.setValorAntigo(h.valorAntigo());
        e.setValorNovo(h.valorNovo());
        e.setUsuarioNome(h.usuarioNome());
        e.setUsuarioEmail(h.usuarioEmail());
        e.setDataHora(h.dataHora());
        return e;
    }

    private HistoricoAlteracao toDomain(HistoricoAlteracaoJpaEntity e) {
        return new HistoricoAlteracao(e.getId(), e.getEntidade(), e.getRegistroId(), e.getAcao(),
                e.getCampo(), e.getValorAntigo(), e.getValorNovo(),
                e.getUsuarioNome(), e.getUsuarioEmail(), e.getDataHora());
    }
}
