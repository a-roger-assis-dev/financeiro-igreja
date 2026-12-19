package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.Departamento;

import java.util.List;

public interface DepartamentoUseCase {
    Departamento cadastrar(Departamento departamento);
    Departamento atualizar(Long id, Departamento departamento);
    void excluir(Long id);
    Departamento buscarPorId(Long id);
    List<Departamento> listar();
}
