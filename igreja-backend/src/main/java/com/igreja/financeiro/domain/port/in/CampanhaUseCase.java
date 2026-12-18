package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.Campanha;

import java.util.List;

public interface CampanhaUseCase {
    Campanha cadastrar(Campanha campanha);
    Campanha atualizar(Long id, Campanha campanha);
    void excluir(Long id);
    Campanha buscarPorId(Long id);
    List<Campanha> listar();
}
