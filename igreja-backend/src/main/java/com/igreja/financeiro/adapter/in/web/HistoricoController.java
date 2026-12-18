package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.HistoricoPaginaResponse;
import com.igreja.financeiro.adapter.in.web.dto.HistoricoResponse;
import com.igreja.financeiro.domain.model.EntidadeAuditoria;
import com.igreja.financeiro.domain.port.in.HistoricoUseCase;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** Consulta da auditoria: toda alteração em dízimos, ofertas e despesas. */
@RestController
@RequestMapping("/api/historico")
public class HistoricoController {

    private final HistoricoUseCase useCase;

    public HistoricoController(HistoricoUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    public List<HistoricoResponse> listar(
            @RequestParam(required = false) EntidadeAuditoria entidade,
            @RequestParam(required = false) Long registroId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return useCase.listar(entidade, registroId, inicio, fim).stream()
                .map(HistoricoResponse::from)
                .toList();
    }

    /** Lista paginada da auditoria (15 registros por página na tela). */
    @GetMapping("/paginado")
    public HistoricoPaginaResponse listarPaginado(
            @RequestParam(required = false) EntidadeAuditoria entidade,
            @RequestParam(required = false) Long registroId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "15") int tamanho) {
        return HistoricoPaginaResponse.from(useCase.listarPaginado(entidade, registroId, inicio, fim, pagina, tamanho));
    }
}
