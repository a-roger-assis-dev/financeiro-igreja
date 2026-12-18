package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.Despesa;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Pagina;

import java.time.LocalDate;
import java.util.List;

public interface DespesaUseCase {
    Despesa cadastrar(Despesa despesa);
    Despesa atualizar(Long id, Despesa despesa);
    void excluir(Long id);
    Despesa buscarPorId(Long id);
    List<Despesa> listar(LocalDate inicio, LocalDate fim, CategoriaDespesa categoria, Boolean paga, FormaPagamento formaPagamento);
    /** Mesma listagem filtrada, paginada (pagina 0-based), igual à paginação de dízimos. */
    Pagina<Despesa> listarPaginado(LocalDate inicio, LocalDate fim, CategoriaDespesa categoria, Boolean paga, FormaPagamento formaPagamento, int pagina, int tamanho);

    /** Contas que vencem hoje e ainda não foram pagas, para o lembrete do Dashboard. */
    List<Despesa> listarVencendoHoje();

    /** Contas vencidas e ainda não pagas, para o lembrete do Dashboard. */
    List<Despesa> listarVencidas();

    /** Contas não pagas vencendo de amanhã até 5 dias (inclusive), para o lembrete do Dashboard. */
    List<Despesa> listarVencendoEmAte5Dias();
}
