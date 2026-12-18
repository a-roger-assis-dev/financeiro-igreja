package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.MovimentacaoReserva;
import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.TipoMovimentacao;
import com.igreja.financeiro.domain.model.TipoReservaInvestimento;
import com.igreja.financeiro.domain.port.in.ReservaInvestimentoUseCase;
import com.igreja.financeiro.domain.port.out.MovimentacaoReservaRepositoryPort;
import com.igreja.financeiro.domain.port.out.FechamentoRepositoryPort;
import com.igreja.financeiro.domain.port.out.ReservaInvestimentoRepositoryPort;
import com.igreja.financeiro.domain.util.FechamentoValidator;

import java.math.BigDecimal;
import java.util.List;

public class ReservaInvestimentoService implements ReservaInvestimentoUseCase {

    private final ReservaInvestimentoRepositoryPort contaRepository;
    private final MovimentacaoReservaRepositoryPort movimentacaoRepository;
    /** Trava do mês fechado nas movimentações (null nos testes antigos). */
    private final FechamentoRepositoryPort fechamentos;

    public ReservaInvestimentoService(ReservaInvestimentoRepositoryPort contaRepository,
                                      MovimentacaoReservaRepositoryPort movimentacaoRepository) {
        this(contaRepository, movimentacaoRepository, null);
    }

    public ReservaInvestimentoService(ReservaInvestimentoRepositoryPort contaRepository,
                                      MovimentacaoReservaRepositoryPort movimentacaoRepository,
                                      FechamentoRepositoryPort fechamentos) {
        this.contaRepository = contaRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.fechamentos = fechamentos;
    }

    @Override
    public ReservaInvestimento cadastrar(ReservaInvestimento conta) {
        validarConta(conta);
        conta.setId(null);
        return preencherSaldo(contaRepository.save(conta));
    }

    @Override
    public ReservaInvestimento atualizar(Long id, ReservaInvestimento conta) {
        ReservaInvestimento existente = contaRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Conta de reserva/investimento", id));
        validarConta(conta);
        existente.setNome(conta.getNome());
        existente.setTipo(conta.getTipo());
        existente.setInstituicao(conta.getInstituicao());
        existente.setSaldoInicial(conta.getSaldoInicial());
        existente.setDataAbertura(conta.getDataAbertura());
        existente.setAtivo(conta.isAtivo());
        existente.setObservacao(conta.getObservacao());
        return preencherSaldo(contaRepository.save(existente));
    }

    @Override
    public void excluir(Long id) {
        buscarPorId(id);
        movimentacaoRepository.deleteByContaId(id);
        contaRepository.deleteById(id);
    }

    @Override
    public ReservaInvestimento buscarPorId(Long id) {
        ReservaInvestimento conta = contaRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Conta de reserva/investimento", id));
        return preencherSaldo(conta);
    }

    @Override
    public List<ReservaInvestimento> listar(String busca, TipoReservaInvestimento tipo) {
        return contaRepository.findAll(busca, tipo).stream().map(this::preencherSaldo).toList();
    }

    @Override
    public MovimentacaoReserva lancarMovimentacao(Long contaId, MovimentacaoReserva movimentacao) {
        ReservaInvestimento conta = buscarPorId(contaId);
        if (!conta.isAtivo()) {
            throw new NegocioException("Conta inativa não aceita movimentações");
        }
        validarMovimentacao(movimentacao);
        if (!movimentacao.getTipo().isEntrada()
                && movimentacao.getValor().compareTo(conta.saldoAtual()) > 0) {
            throw new NegocioException("Saldo insuficiente para " + movimentacao.getTipo().getDescricao().toLowerCase());
        }
        movimentacao.setId(null);
        movimentacao.setContaId(contaId);
        return movimentacaoRepository.save(movimentacao);
    }

    @Override
    public void excluirMovimentacao(Long contaId, Long movimentacaoId) {
        buscarPorId(contaId);
        MovimentacaoReserva movimentacao = movimentacaoRepository.findById(movimentacaoId)
                .orElseThrow(() -> new NaoEncontradoException("Movimentação", movimentacaoId));
        if (!contaId.equals(movimentacao.getContaId())) {
            throw new NegocioException("Movimentação não pertence a esta conta");
        }
        FechamentoValidator.garantirMesAberto(fechamentos, movimentacao.getData());
        movimentacaoRepository.deleteById(movimentacaoId);
    }

    @Override
    public List<MovimentacaoReserva> listarMovimentacoes(Long contaId) {
        buscarPorId(contaId);
        return movimentacaoRepository.findByContaId(contaId);
    }

    private ReservaInvestimento preencherSaldo(ReservaInvestimento conta) {
        conta.setTotalAportes(nz(movimentacaoRepository.somarPorConta(conta.getId(), TipoMovimentacao.APORTE)));
        conta.setTotalResgates(nz(movimentacaoRepository.somarPorConta(conta.getId(), TipoMovimentacao.RESGATE)));
        conta.setTotalRendimentos(nz(movimentacaoRepository.somarPorConta(conta.getId(), TipoMovimentacao.RENDIMENTO)));
        conta.setTotalTaxas(nz(movimentacaoRepository.somarPorConta(conta.getId(), TipoMovimentacao.TAXA)));
        return conta;
    }

    private BigDecimal nz(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private void validarConta(ReservaInvestimento conta) {
        if (conta.getNome() == null || conta.getNome().isBlank()) {
            throw new NegocioException("Nome da reserva/investimento é obrigatório");
        }
        if (conta.getTipo() == null) {
            throw new NegocioException("Tipo (reserva ou investimento) é obrigatório");
        }
        if (conta.getSaldoInicial() == null || conta.getSaldoInicial().compareTo(BigDecimal.ZERO) < 0) {
            throw new NegocioException("Saldo inicial é obrigatório e não pode ser negativo");
        }
    }

    private void validarMovimentacao(MovimentacaoReserva movimentacao) {
        if (movimentacao.getTipo() == null) {
            throw new NegocioException("Tipo da movimentação é obrigatório");
        }
        if (movimentacao.getValor() == null || movimentacao.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegocioException("Valor da movimentação deve ser maior que zero");
        }
        if (movimentacao.getData() == null) {
            throw new NegocioException("Data da movimentação é obrigatória");
        }
        FechamentoValidator.garantirMesAberto(fechamentos, movimentacao.getData());
    }
}
