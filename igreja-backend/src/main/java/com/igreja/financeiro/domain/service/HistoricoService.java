package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.EntidadeAuditoria;
import com.igreja.financeiro.domain.model.HistoricoAlteracao;
import com.igreja.financeiro.domain.model.Pagina;
import com.igreja.financeiro.domain.port.in.HistoricoUseCase;
import com.igreja.financeiro.domain.port.out.HistoricoAlteracaoRepositoryPort;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Consulta da auditoria de alterações (mais recente primeiro). */
public class HistoricoService implements HistoricoUseCase {

    private final HistoricoAlteracaoRepositoryPort historico;

    public HistoricoService(HistoricoAlteracaoRepositoryPort historico) {
        this.historico = historico;
    }

    @Override
    public List<HistoricoAlteracao> listar(EntidadeAuditoria entidade, Long registroId,
                                           LocalDate inicio, LocalDate fim) {
        return historico.buscar(entidade, registroId, inicio, fim);
    }

    @Override
    public Pagina<HistoricoAlteracao> listarPaginado(EntidadeAuditoria entidade, Long registroId,
                                                     LocalDate inicio, LocalDate fim, int pagina, int tamanho) {
        if (pagina < 0) {
            throw new NegocioException("Número da página não pode ser negativo");
        }
        if (tamanho <= 0) {
            throw new NegocioException("Tamanho da página deve ser positivo");
        }
        List<HistoricoAlteracao> todos = listar(entidade, registroId, inicio, fim);
        long total = todos.size();
        int totalPaginas = total == 0 ? 0 : (int) Math.ceil((double) total / tamanho);
        // Página além do fim volta para a última válida (mesmo comportamento das demais listagens).
        int paginaEfetiva = totalPaginas == 0 ? 0 : Math.min(pagina, totalPaginas - 1);
        int inicioPagina = Math.min(paginaEfetiva * tamanho, todos.size());
        int fimPagina = Math.min(inicioPagina + tamanho, todos.size());
        return new Pagina<>(new ArrayList<>(todos.subList(inicioPagina, fimPagina)),
                paginaEfetiva, tamanho, total, totalPaginas);
    }
}
