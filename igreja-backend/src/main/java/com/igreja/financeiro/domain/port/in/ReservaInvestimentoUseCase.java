package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.MovimentacaoReserva;
import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.TipoReservaInvestimento;

import java.util.List;

public interface ReservaInvestimentoUseCase {
    ReservaInvestimento cadastrar(ReservaInvestimento conta);
    ReservaInvestimento atualizar(Long id, ReservaInvestimento conta);
    void excluir(Long id);
    ReservaInvestimento buscarPorId(Long id);
    List<ReservaInvestimento> listar(String busca, TipoReservaInvestimento tipo);

    MovimentacaoReserva lancarMovimentacao(Long contaId, MovimentacaoReserva movimentacao);
    void excluirMovimentacao(Long contaId, Long movimentacaoId);
    List<MovimentacaoReserva> listarMovimentacoes(Long contaId);
}
