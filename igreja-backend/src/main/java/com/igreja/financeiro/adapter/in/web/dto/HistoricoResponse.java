package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.HistoricoAlteracao;

import java.time.LocalDateTime;

/** Linha da auditoria para a tela (rótulos já em português). */
public record HistoricoResponse(
        Long id,
        String entidade,
        String entidadeDescricao,
        Long registroId,
        String acao,
        String acaoDescricao,
        String campo,
        String campoDescricao,
        String valorAntigo,
        String valorNovo,
        String usuarioNome,
        String usuarioEmail,
        LocalDateTime dataHora) {

    public static HistoricoResponse from(HistoricoAlteracao h) {
        return new HistoricoResponse(
                h.id(),
                h.entidade().name(),
                h.entidade().getDescricao(),
                h.registroId(),
                h.acao().name(),
                h.acao().getDescricao(),
                h.campo(),
                h.campo() == null ? null : rotulo(h.campo()),
                h.valorAntigo(),
                h.valorNovo(),
                h.usuarioNome(),
                h.usuarioEmail(),
                h.dataHora());
    }

    /** Rótulo amigável do campo alterado (mesmos rótulos usados na gravação). */
    private static String rotulo(String campo) {
        return switch (campo) {
            case "membroId" -> "Membro";
            case "valor" -> "Valor";
            case "formaPagamento" -> "Forma de pagamento";
            case "data" -> "Data";
            case "observacao" -> "Observação";
            case "tipo" -> "Tipo";
            case "campanhaId" -> "Campanha";
            case "contabilizarDashboard" -> "Contabilizar no dashboard";
            case "descricao" -> "Descrição";
            case "categoria" -> "Categoria";
            case "dataVencimento" -> "Vencimento";
            case "paga" -> "Pago";
            case "dataPagamento" -> "Data do pagamento";
            case "reciboId" -> "Recibo";
            case "tipoOfertaUtilizada" -> "Oferta utilizada";
            case "comprovante" -> "Comprovante";
            default -> campo;
        };
    }
}
