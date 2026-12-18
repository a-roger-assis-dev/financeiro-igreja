package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.CargoMembro;
import com.igreja.financeiro.domain.model.FechamentoMes;
import com.igreja.financeiro.domain.port.in.FechamentoUseCase;
import com.igreja.financeiro.domain.port.out.FechamentoRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class FechamentoService implements FechamentoUseCase {

    private final FechamentoRepositoryPort fechamentoRepository;
    /** Usado para conferir que quem fecha é pastor ou tesoureiro (null nos testes antigos). */
    private final MembroRepositoryPort membroRepository;

    public FechamentoService(FechamentoRepositoryPort fechamentoRepository) {
        this(fechamentoRepository, null);
    }

    public FechamentoService(FechamentoRepositoryPort fechamentoRepository, MembroRepositoryPort membroRepository) {
        this.fechamentoRepository = fechamentoRepository;
        this.membroRepository = membroRepository;
    }

    @Override
    public FechamentoMes fechar(FechamentoMes fechamento) {
        if (fechamento.getMes() < 1 || fechamento.getMes() > 12) {
            throw new NegocioException("Mês inválido: informe um mês de 1 a 12");
        }
        if (fechamento.getAno() < 2000 || fechamento.getAno() > 2100) {
            throw new NegocioException("Ano inválido para o fechamento");
        }
        if (fechamento.getFechadoPor() == null || fechamento.getFechadoPor().isBlank()) {
            throw new NegocioException("Selecione quem está fechando o mês");
        }
        fechamento.setFechadoPor(fechamento.getFechadoPor().trim());
        // Somente pastor ou tesoureiro pode fechar o mês (conferido contra a lista de membros).
        if (membroRepository != null && !ehPastorOuTesoureiro(fechamento.getFechadoPor())) {
            throw new NegocioException("Somente pastor ou tesoureiro pode fechar o mês");
        }
        if (fechamentoRepository.existsByAnoMes(fechamento.getAno(), fechamento.getMes())) {
            throw new NegocioException(
                    "O mês " + String.format("%02d/%d", fechamento.getMes(), fechamento.getAno()) + " já está fechado");
        }
        fechamento.setId(null);
        fechamento.setFechadoEm(LocalDateTime.now());
        return fechamentoRepository.save(fechamento);
    }

    /** Verdadeiro se o nome é de um membro cadastrado como pastor ou tesoureiro. */
    private boolean ehPastorOuTesoureiro(String nome) {
        return membroRepository.findAll(null).stream()
                .anyMatch(m -> m.getNome() != null
                        && m.getNome().trim().equalsIgnoreCase(nome)
                        && (m.getCargo() == CargoMembro.PASTOR || m.getCargo() == CargoMembro.TESOUREIRO));
    }

    @Override
    public FechamentoMes buscarPorId(Long id) {
        return fechamentoRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Fechamento", id));
    }

    @Override
    public Optional<FechamentoMes> buscarPorCompetencia(int ano, int mes) {
        return fechamentoRepository.findByAnoMes(ano, mes);
    }

    @Override
    public List<FechamentoMes> listar() {
        return fechamentoRepository.findAll();
    }
}
