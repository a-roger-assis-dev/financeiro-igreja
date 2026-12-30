package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.DespesaPaginaResponse;
import com.igreja.financeiro.adapter.in.web.dto.DespesaRequest;
import com.igreja.financeiro.adapter.in.web.dto.DespesaResponse;
import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.Despesa;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.port.in.DespesaUseCase;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/despesas")
public class DespesaController {

    private final DespesaUseCase useCase;

    public DespesaController(DespesaUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DespesaResponse cadastrar(@Valid @RequestBody DespesaRequest request) {
        return DespesaResponse.from(useCase.cadastrar(toModel(request)));
    }

    @PutMapping("/{id}")
    public DespesaResponse atualizar(@PathVariable Long id, @Valid @RequestBody DespesaRequest request) {
        return DespesaResponse.from(useCase.atualizar(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }

    /** Contas com vencimento hoje ainda não pagas — lembrete do Dashboard. */
    @GetMapping("/vencendo-hoje")
    public List<DespesaResponse> listarVencendoHoje() {
        return useCase.listarVencendoHoje().stream().map(DespesaResponse::from).toList();
    }

    /** Contas vencidas e ainda não pagas — lembrete do Dashboard. */
    @GetMapping("/vencidas")
    public List<DespesaResponse> listarVencidas() {
        return useCase.listarVencidas().stream().map(DespesaResponse::from).toList();
    }

    /** Contas não pagas vencendo de amanhã até 5 dias — lembrete do Dashboard. */
    @GetMapping("/vencendo-em-ate-5-dias")
    public List<DespesaResponse> listarVencendoEmAte5Dias() {
        return useCase.listarVencendoEmAte5Dias().stream().map(DespesaResponse::from).toList();
    }

    @GetMapping("/{id}")
    public DespesaResponse buscarPorId(@PathVariable Long id) {
        return DespesaResponse.from(useCase.buscarPorId(id));
    }

    @GetMapping
    public List<DespesaResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) CategoriaDespesa categoria,
            @RequestParam(required = false) Boolean paga,
            @RequestParam(required = false) FormaPagamento formaPagamento) {
        return useCase.listar(inicio, fim, categoria, paga, formaPagamento).stream().map(DespesaResponse::from).toList();
    }

    /** Lista paginada (10 por página na tela), igual à de dízimos; totalValor = soma de todas as filtradas (incluindo o filtro paga). */
    @GetMapping("/paginado")
    public DespesaPaginaResponse listarPaginado(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) CategoriaDespesa categoria,
            @RequestParam(required = false) Boolean paga,
            @RequestParam(required = false) FormaPagamento formaPagamento,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho) {
        var paginaDespesas = useCase.listarPaginado(inicio, fim, categoria, paga, formaPagamento, pagina, tamanho);
        BigDecimal totalValor = useCase.listar(inicio, fim, categoria, paga, formaPagamento).stream()
                .map(d -> d.getValor() == null ? BigDecimal.ZERO : d.getValor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return DespesaPaginaResponse.from(paginaDespesas, totalValor);
    }

    private Despesa toModel(DespesaRequest r) {
        return new Despesa(null, r.descricao(), r.categoria(), r.valor(), r.formaPagamento(), r.data(),
                r.observacao(), r.dataVencimento(), r.paga(), r.dataPagamento(), r.membroId(), r.reciboId(), r.tipoOfertaUtilizada());
    }
}
