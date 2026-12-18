package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.EntidadeAuditoria;
import com.igreja.financeiro.domain.model.HistoricoAlteracao;
import com.igreja.financeiro.domain.model.Pagina;

import java.time.LocalDate;
import java.util.List;

/** Consulta da auditoria de alterações. */
public interface HistoricoUseCase {

    List<HistoricoAlteracao> listar(EntidadeAuditoria entidade, Long registroId,
                                    LocalDate inicio, LocalDate fim);

    Pagina<HistoricoAlteracao> listarPaginado(EntidadeAuditoria entidade, Long registroId,
                                              LocalDate inicio, LocalDate fim, int pagina, int tamanho);
}
