package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.FechamentoRequest;
import com.igreja.financeiro.adapter.in.web.dto.FechamentoResponse;
import com.igreja.financeiro.domain.model.FechamentoMes;
import com.igreja.financeiro.domain.port.in.FechamentoUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fechamentos")
public class FechamentoController {

    private final FechamentoUseCase useCase;

    public FechamentoController(FechamentoUseCase useCase) {
        this.useCase = useCase;
    }

    /** Fecha o mês/ano: a partir daí, lançamentos do período não podem ser incluídos/editados/excluídos. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FechamentoResponse fechar(@Valid @RequestBody FechamentoRequest request) {
        FechamentoMes fechamento = new FechamentoMes(null, request.ano(), request.mes(), request.fechadoPor(), null);
        return FechamentoResponse.from(useCase.fechar(fechamento));
    }

    @GetMapping("/{id}")
    public FechamentoResponse buscarPorId(@PathVariable Long id) {
        return FechamentoResponse.from(useCase.buscarPorId(id));
    }

    /** Histórico de fechamentos (quem fechou, data e hora), do mais recente para o mais antigo. */
    @GetMapping
    public List<FechamentoResponse> listar() {
        return useCase.listar().stream().map(FechamentoResponse::from).toList();
    }
}
