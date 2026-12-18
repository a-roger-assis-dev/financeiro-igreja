package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.PatrimonioRequest;
import com.igreja.financeiro.adapter.in.web.dto.PatrimonioResponse;
import com.igreja.financeiro.domain.model.CategoriaPatrimonio;
import com.igreja.financeiro.domain.model.Patrimonio;
import com.igreja.financeiro.domain.model.SituacaoPatrimonio;
import com.igreja.financeiro.domain.port.in.PatrimonioUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patrimonio")
public class PatrimonioController {

    private final PatrimonioUseCase useCase;

    public PatrimonioController(PatrimonioUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatrimonioResponse cadastrar(@Valid @RequestBody PatrimonioRequest request) {
        return PatrimonioResponse.from(useCase.cadastrar(toModel(request)));
    }

    @PutMapping("/{id}")
    public PatrimonioResponse atualizar(@PathVariable Long id, @Valid @RequestBody PatrimonioRequest request) {
        return PatrimonioResponse.from(useCase.atualizar(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }

    @GetMapping("/{id}")
    public PatrimonioResponse buscarPorId(@PathVariable Long id) {
        return PatrimonioResponse.from(useCase.buscarPorId(id));
    }

    @GetMapping
    public List<PatrimonioResponse> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) CategoriaPatrimonio categoria,
            @RequestParam(required = false) SituacaoPatrimonio situacao) {
        return useCase.listar(busca, categoria, situacao).stream().map(PatrimonioResponse::from).toList();
    }

    private Patrimonio toModel(PatrimonioRequest r) {
        return new Patrimonio(null, r.descricao(), r.categoria(),
                r.quantidade() == null ? 1 : r.quantidade(),
                r.valorUnitario(), r.dataAquisicao(), r.situacao(),
                r.localizacao(), r.responsavel(), r.numeroPatrimonio(), r.observacao());
    }
}
