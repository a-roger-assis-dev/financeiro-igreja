package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.Recibo;
import com.igreja.financeiro.domain.port.in.ReciboUseCase;
import com.igreja.financeiro.domain.port.out.FechamentoRepositoryPort;
import com.igreja.financeiro.domain.port.out.ReciboRepositoryPort;
import com.igreja.financeiro.domain.util.FechamentoValidator;

import java.math.BigDecimal;
import java.util.List;

public class ReciboService implements ReciboUseCase {

    private final ReciboRepositoryPort reciboRepository;
    /** Trava do mês fechado (null nos testes antigos). */
    private final FechamentoRepositoryPort fechamentos;

    public ReciboService(ReciboRepositoryPort reciboRepository) {
        this(reciboRepository, null);
    }

    public ReciboService(ReciboRepositoryPort reciboRepository, FechamentoRepositoryPort fechamentos) {
        this.reciboRepository = reciboRepository;
        this.fechamentos = fechamentos;
    }

    @Override
    public Recibo cadastrar(Recibo recibo) {
        validar(recibo);
        recibo.setId(null);
        return reciboRepository.save(recibo);
    }

    @Override
    public Recibo atualizar(Long id, Recibo recibo) {
        Recibo existente = buscarPorId(id);
        FechamentoValidator.garantirMesAberto(fechamentos, existente.getData());
        validar(recibo);
        existente.setValor(recibo.getValor());
        existente.setValorExtenso(recibo.getValorExtenso());
        existente.setReferenteA(recibo.getReferenteA());
        existente.setData(recibo.getData());
        existente.setNome(recibo.getNome());
        existente.setRg(recibo.getRg());
        existente.setCpf(recibo.getCpf());
        return reciboRepository.save(existente);
    }

    @Override
    public void excluir(Long id) {
        Recibo existente = buscarPorId(id);
        FechamentoValidator.garantirMesAberto(fechamentos, existente.getData());
        reciboRepository.deleteById(id);
    }

    @Override
    public Recibo buscarPorId(Long id) {
        return reciboRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Recibo", id));
    }

    @Override
    public List<Recibo> listar() {
        return reciboRepository.findAll();
    }

    private void validar(Recibo recibo) {
        if (recibo.getValor() == null || recibo.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegocioException("Valor do recibo deve ser maior que zero");
        }
        if (recibo.getNome() == null || recibo.getNome().isBlank()) {
            throw new NegocioException("Nome do recebedor é obrigatório");
        }
        if (recibo.getData() == null) {
            throw new NegocioException("Data do recibo é obrigatória");
        }
        FechamentoValidator.garantirMesAberto(fechamentos, recibo.getData());
    }
}
