package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.EntidadeAuditoria;
import com.igreja.financeiro.domain.model.HistoricoAlteracao;

import java.time.LocalDate;
import java.util.List;

/** Gravação e consulta da auditoria de alterações (dízimos, ofertas e despesas). */
public interface HistoricoAlteracaoRepositoryPort {

    HistoricoAlteracao salvar(HistoricoAlteracao historico);

    /** Mais recente primeiro. Filtros opcionais (null = ignora). */
    List<HistoricoAlteracao> buscar(EntidadeAuditoria entidade, Long registroId,
                                    LocalDate inicio, LocalDate fim);
}
