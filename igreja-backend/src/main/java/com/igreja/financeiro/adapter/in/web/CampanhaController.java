package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.CampanhaRequest;
import com.igreja.financeiro.adapter.in.web.dto.CampanhaResponse;
import com.igreja.financeiro.domain.model.Campanha;
import com.igreja.financeiro.domain.port.in.CampanhaUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campanhas")
public class CampanhaController {

    private final CampanhaUseCase useCase;

    public CampanhaController(CampanhaUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampanhaResponse cadastrar(@Valid @RequestBody CampanhaRequest request) {
        return CampanhaResponse.from(useCase.cadastrar(toModel(request)));
    }

    @PutMapping("/{id}")
    public CampanhaResponse atualizar(@PathVariable Long id, @Valid @RequestBody CampanhaRequest request) {
        return CampanhaResponse.from(useCase.atualizar(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }

    @GetMapping("/{id}")
    public CampanhaResponse buscarPorId(@PathVariable Long id) {
        return CampanhaResponse.from(useCase.buscarPorId(id));
    }

    @GetMapping
    public List<CampanhaResponse> listar() {
        return useCase.listar().stream().map(CampanhaResponse::from).toList();
    }

    private Campanha toModel(CampanhaRequest r) {
        return new Campanha(null, r.nome(), r.descricao(), r.meta(), r.dataInicio(), r.dataFim(), r.observacao());
    }
}
