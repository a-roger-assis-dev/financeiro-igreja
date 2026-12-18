package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.ReciboJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.ReciboJpaRepository;
import com.igreja.financeiro.domain.model.Recibo;
import com.igreja.financeiro.domain.port.out.ReciboRepositoryPort;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ReciboPersistenceAdapter implements ReciboRepositoryPort {

    private final ReciboJpaRepository repository;

    public ReciboPersistenceAdapter(ReciboJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Recibo save(Recibo recibo) {
        ReciboJpaEntity entity = recibo.getId() == null
                ? new ReciboJpaEntity()
                : repository.findById(recibo.getId()).orElseGet(ReciboJpaEntity::new);
        entity.setValor(recibo.getValor());
        entity.setValorExtenso(recibo.getValorExtenso());
        entity.setReferenteA(recibo.getReferenteA());
        entity.setData(recibo.getData());
        entity.setNome(recibo.getNome());
        entity.setRg(recibo.getRg());
        entity.setCpf(recibo.getCpf());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<Recibo> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Recibo> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "data", "id"))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    private Recibo toDomain(ReciboJpaEntity e) {
        Recibo recibo = new Recibo(e.getId(), e.getValor(), e.getValorExtenso(), e.getReferenteA(),
                e.getData(), e.getNome(), e.getRg(), e.getCpf());
        recibo.setCriadoEm(e.getCriadoEm());
        return recibo;
    }
}
