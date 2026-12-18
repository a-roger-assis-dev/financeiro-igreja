package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.CategoriaPatrimonio;
import com.igreja.financeiro.domain.model.Patrimonio;
import com.igreja.financeiro.domain.model.SituacaoPatrimonio;

import java.util.List;

public interface PatrimonioUseCase {
    Patrimonio cadastrar(Patrimonio patrimonio);
    Patrimonio atualizar(Long id, Patrimonio patrimonio);
    void excluir(Long id);
    Patrimonio buscarPorId(Long id);
    List<Patrimonio> listar(String busca, CategoriaPatrimonio categoria, SituacaoPatrimonio situacao);
}
