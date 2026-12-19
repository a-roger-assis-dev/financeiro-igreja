package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.DepartamentoRequest;
import com.igreja.financeiro.adapter.in.web.dto.DepartamentoResponse;
import com.igreja.financeiro.domain.model.Departamento;
import com.igreja.financeiro.domain.model.DepartamentoResponsavel;
import com.igreja.financeiro.domain.port.in.DepartamentoUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departamentos")
public class DepartamentoController {

    private final DepartamentoUseCase useCase;

    public DepartamentoController(DepartamentoUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartamentoResponse cadastrar(@Valid @RequestBody DepartamentoRequest request) {
        return DepartamentoResponse.from(useCase.cadastrar(toModel(request)));
    }

    @PutMapping("/{id}")
    public DepartamentoResponse atualizar(@PathVariable Long id, @Valid @RequestBody DepartamentoRequest request) {
        return DepartamentoResponse.from(useCase.atualizar(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }

    @GetMapping("/{id}")
    public DepartamentoResponse buscarPorId(@PathVariable Long id) {
        return DepartamentoResponse.from(useCase.buscarPorId(id));
    }

    @GetMapping
    public List<DepartamentoResponse> listar() {
        return useCase.listar().stream().map(DepartamentoResponse::from).toList();
    }

    private Departamento toModel(DepartamentoRequest r) {
        List<DepartamentoResponsavel> responsaveis = r.responsaveisIds() == null
                ? List.of()
                : r.responsaveisIds().stream()
                        .map(id -> new DepartamentoResponsavel(id, null))
                        .toList();
        return new Departamento(null, r.nome(), responsaveis, r.tipoOferta(), r.descricao());
    }
}
