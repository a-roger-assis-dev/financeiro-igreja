package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.Recibo;

import java.util.List;

public interface ReciboUseCase {
    Recibo cadastrar(Recibo recibo);
    Recibo atualizar(Long id, Recibo recibo);
    void excluir(Long id);
    Recibo buscarPorId(Long id);
    List<Recibo> listar();
}
