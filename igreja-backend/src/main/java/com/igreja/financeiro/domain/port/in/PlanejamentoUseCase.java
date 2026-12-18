package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.ItemPlanejamento;
import com.igreja.financeiro.domain.model.PlanejamentoOrcamento;

import java.util.List;

public interface PlanejamentoUseCase {
    PlanejamentoOrcamento cadastrar(PlanejamentoOrcamento planejamento);
    PlanejamentoOrcamento atualizar(Long id, PlanejamentoOrcamento planejamento);
    void excluir(Long id);
    PlanejamentoOrcamento buscarPorId(Long id);
    List<PlanejamentoOrcamento> listar();

    ItemPlanejamento cadastrarItem(Long planejamentoId, ItemPlanejamento item);
    ItemPlanejamento atualizarItem(Long planejamentoId, Long itemId, ItemPlanejamento item);
    void excluirItem(Long planejamentoId, Long itemId);
    List<ItemPlanejamento> listarItens(Long planejamentoId);
}
