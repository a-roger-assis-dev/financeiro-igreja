package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.MovimentacaoReservaJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.MovimentacaoReservaJpaRepository;
import com.igreja.financeiro.adapter.out.persistence.repository.ReservaInvestimentoJpaRepository;
import com.igreja.financeiro.domain.model.MovimentacaoReserva;
import com.igreja.financeiro.domain.model.TipoMovimentacao;
import com.igreja.financeiro.domain.port.out.MovimentacaoReservaRepositoryPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
public class MovimentacaoReservaPersistenceAdapter implements MovimentacaoReservaRepositoryPort {

    private final MovimentacaoReservaJpaRepository repository;
    private final ReservaInvestimentoJpaRepository contaRepository;

    public MovimentacaoReservaPersistenceAdapter(MovimentacaoReservaJpaRepository repository,
                                                  ReservaInvestimentoJpaRepository contaRepository) {
        this.repository = repository;
        this.contaRepository = contaRepository;
    }

    @Override
    public MovimentacaoReserva save(MovimentacaoReserva movimentacao) {
        MovimentacaoReservaJpaEntity entity = movimentacao.getId() == null
                ? new MovimentacaoReservaJpaEntity()
                : repository.findById(movimentacao.getId()).orElseGet(MovimentacaoReservaJpaEntity::new);
        entity.setConta(contaRepository.getReferenceById(movimentacao.getContaId()));
        entity.setTipo(movimentacao.getTipo());
        entity.setValor(movimentacao.getValor());
        entity.setData(movimentacao.getData());
        entity.setObservacao(movimentacao.getObservacao());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<MovimentacaoReserva> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<MovimentacaoReserva> findByContaId(Long contaId) {
        return repository.findByContaIdOrderByDataDescIdDesc(contaId).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByContaId(Long contaId) {
        repository.deleteByContaId(contaId);
    }

    @Override
    public BigDecimal somarPorConta(Long contaId, TipoMovimentacao tipo) {
        return contaId == null ? BigDecimal.ZERO : repository.somarPorConta(contaId, tipo);
    }

    private MovimentacaoReserva toDomain(MovimentacaoReservaJpaEntity e) {
        MovimentacaoReserva m = new MovimentacaoReserva(e.getId(), e.getConta().getId(),
                e.getTipo(), e.getValor(), e.getData(), e.getObservacao());
        m.setCriadoEm(e.getCriadoEm());
        return m;
    }
}
