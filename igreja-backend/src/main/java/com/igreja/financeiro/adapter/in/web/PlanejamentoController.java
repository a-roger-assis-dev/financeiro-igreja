package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.ItemPlanejamentoRequest;
import com.igreja.financeiro.adapter.in.web.dto.ItemPlanejamentoResponse;
import com.igreja.financeiro.adapter.in.web.dto.PlanejamentoOrcamentoRequest;
import com.igreja.financeiro.adapter.in.web.dto.PlanejamentoOrcamentoResponse;
import com.igreja.financeiro.domain.model.ItemPlanejamento;
import com.igreja.financeiro.domain.model.PlanejamentoOrcamento;
import com.igreja.financeiro.domain.port.in.PlanejamentoUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/planejamento")
public class PlanejamentoController {

    private final PlanejamentoUseCase useCase;

    public PlanejamentoController(PlanejamentoUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlanejamentoOrcamentoResponse cadastrar(@Valid @RequestBody PlanejamentoOrcamentoRequest request) {
        return PlanejamentoOrcamentoResponse.from(useCase.cadastrar(toModel(request)));
    }

    @PutMapping("/{id}")
    public PlanejamentoOrcamentoResponse atualizar(@PathVariable Long id,
                                                   @Valid @RequestBody PlanejamentoOrcamentoRequest request) {
        return PlanejamentoOrcamentoResponse.from(useCase.atualizar(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }

    @GetMapping("/{id}")
    public PlanejamentoOrcamentoResponse buscarPorId(@PathVariable Long id) {
        return PlanejamentoOrcamentoResponse.from(useCase.buscarPorId(id));
    }

    @GetMapping
    public List<PlanejamentoOrcamentoResponse> listar() {
        return useCase.listar().stream().map(PlanejamentoOrcamentoResponse::from).toList();
    }

    @PostMapping("/{planejamentoId}/itens")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemPlanejamentoResponse cadastrarItem(@PathVariable Long planejamentoId,
                                                  @Valid @RequestBody ItemPlanejamentoRequest request) {
        return ItemPlanejamentoResponse.from(useCase.cadastrarItem(planejamentoId, toModel(planejamentoId, request)));
    }

    @PutMapping("/{planejamentoId}/itens/{itemId}")
    public ItemPlanejamentoResponse atualizarItem(@PathVariable Long planejamentoId, @PathVariable Long itemId,
                                                  @Valid @RequestBody ItemPlanejamentoRequest request) {
        return ItemPlanejamentoResponse.from(useCase.atualizarItem(planejamentoId, itemId, toModel(planejamentoId, request)));
    }

    @DeleteMapping("/{planejamentoId}/itens/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirItem(@PathVariable Long planejamentoId, @PathVariable Long itemId) {
        useCase.excluirItem(planejamentoId, itemId);
    }

    @GetMapping("/{planejamentoId}/itens")
    public List<ItemPlanejamentoResponse> listarItens(@PathVariable Long planejamentoId) {
        return useCase.listarItens(planejamentoId).stream().map(ItemPlanejamentoResponse::from).toList();
    }

    private PlanejamentoOrcamento toModel(PlanejamentoOrcamentoRequest r) {
        return new PlanejamentoOrcamento(null, r.ano(), r.nome(), r.observacao());
    }

    private ItemPlanejamento toModel(Long planejamentoId, ItemPlanejamentoRequest r) {
        return new ItemPlanejamento(null, planejamentoId, r.tipo(), r.categoriaReceita(), r.categoriaDespesa(),
                r.descricao(), r.valorPrevisto(), r.valorRealizadoInformado(), r.observacao());
    }
}
