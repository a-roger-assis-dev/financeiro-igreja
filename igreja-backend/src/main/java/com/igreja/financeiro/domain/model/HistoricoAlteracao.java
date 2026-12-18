package com.igreja.financeiro.domain.model;

import java.time.LocalDateTime;

/**
 * Linha da auditoria: o que mudou em dízimos, ofertas e despesas,
 * quando, quem fez e os valores antigo e novo do campo alterado.
 */
public record HistoricoAlteracao(
        Long id,
        EntidadeAuditoria entidade,
        Long registroId,
        AcaoAuditoria acao,
        String campo,
        String valorAntigo,
        String valorNovo,
        String usuarioNome,
        String usuarioEmail,
        LocalDateTime dataHora) {
}
