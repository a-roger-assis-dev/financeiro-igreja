package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.MembroPaginaResponse;
import com.igreja.financeiro.adapter.in.web.dto.MembroRequest;
import com.igreja.financeiro.adapter.in.web.dto.MembroResponse;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.port.in.MembroUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/membros")
public class MembroController {

    private final MembroUseCase useCase;

    public MembroController(MembroUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MembroResponse cadastrar(@Valid @RequestBody MembroRequest request) {
        return MembroResponse.from(useCase.cadastrar(toModel(request)));
    }

    @PutMapping("/{id}")
    public MembroResponse atualizar(@PathVariable Long id, @Valid @RequestBody MembroRequest request) {
        return MembroResponse.from(useCase.atualizar(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }

    @GetMapping("/{id}")
    public MembroResponse buscarPorId(@PathVariable Long id) {
        return MembroResponse.from(useCase.buscarPorId(id));
    }

    @GetMapping
    public List<MembroResponse> listar(@RequestParam(required = false) String busca) {
        return useCase.listar(busca).stream().map(MembroResponse::from).toList();
    }

    @GetMapping("/paginado")
    public MembroPaginaResponse listarPaginado(@RequestParam(required = false) String busca,
                                               @RequestParam(defaultValue = "0") int pagina,
                                               @RequestParam(defaultValue = "10") int tamanho) {
        return MembroPaginaResponse.from(useCase.listarPaginado(busca, pagina, tamanho));
    }

    private Membro toModel(MembroRequest r) {
        Membro membro = new Membro(null, r.nome(), r.email(), r.cpf(), r.telefone());
        membro.setDataNascimento(r.dataNascimento());
        membro.setDataCasamento(r.dataCasamento());
        membro.setCargo(r.cargo());
        return membro;
    }
}
