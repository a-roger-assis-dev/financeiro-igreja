package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.MovimentacaoReservaRequest;
import com.igreja.financeiro.adapter.in.web.dto.MovimentacaoReservaResponse;
import com.igreja.financeiro.adapter.in.web.dto.ReservaInvestimentoRequest;
import com.igreja.financeiro.adapter.in.web.dto.ReservaInvestimentoResponse;
import com.igreja.financeiro.domain.model.MovimentacaoReserva;
import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.TipoReservaInvestimento;
import com.igreja.financeiro.domain.port.in.ReservaInvestimentoUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas-investimentos")
public class ReservaInvestimentoController {

    private final ReservaInvestimentoUseCase useCase;

    public ReservaInvestimentoController(ReservaInvestimentoUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaInvestimentoResponse cadastrar(@Valid @RequestBody ReservaInvestimentoRequest request) {
        return ReservaInvestimentoResponse.from(useCase.cadastrar(toModel(request)));
    }

    @PutMapping("/{id}")
    public ReservaInvestimentoResponse atualizar(@PathVariable Long id,
                                                 @Valid @RequestBody ReservaInvestimentoRequest request) {
        return ReservaInvestimentoResponse.from(useCase.atualizar(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }

    @GetMapping("/{id}")
    public ReservaInvestimentoResponse buscarPorId(@PathVariable Long id) {
        return ReservaInvestimentoResponse.from(useCase.buscarPorId(id));
    }

    @GetMapping
    public List<ReservaInvestimentoResponse> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) TipoReservaInvestimento tipo) {
        return useCase.listar(busca, tipo).stream().map(ReservaInvestimentoResponse::from).toList();
    }

    @PostMapping("/{contaId}/movimentacoes")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimentacaoReservaResponse lancar(@PathVariable Long contaId,
                                              @Valid @RequestBody MovimentacaoReservaRequest request) {
        MovimentacaoReserva movimentacao = new MovimentacaoReserva(null, contaId, request.tipo(),
                request.valor(), request.data(), request.observacao());
        MovimentacaoReserva salva = useCase.lancarMovimentacao(contaId, movimentacao);
        return MovimentacaoReservaResponse.from(salva, useCase.buscarPorId(contaId).getNome());
    }

    @GetMapping("/{contaId}/movimentacoes")
    public List<MovimentacaoReservaResponse> listarMovimentacoes(@PathVariable Long contaId) {
        String contaNome = useCase.buscarPorId(contaId).getNome();
        return useCase.listarMovimentacoes(contaId).stream()
                .map(m -> MovimentacaoReservaResponse.from(m, contaNome)).toList();
    }

    @DeleteMapping("/{contaId}/movimentacoes/{movimentacaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirMovimentacao(@PathVariable Long contaId, @PathVariable Long movimentacaoId) {
        useCase.excluirMovimentacao(contaId, movimentacaoId);
    }

    private ReservaInvestimento toModel(ReservaInvestimentoRequest r) {
        boolean ativo = r.ativo() == null || r.ativo();
        return new ReservaInvestimento(null, r.nome(), r.tipo(), r.instituicao(),
                r.saldoInicial(), r.dataAbertura(), ativo, r.observacao());
    }
}
