package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.Pagina;

import java.util.List;

public interface MembroUseCase {
    Membro cadastrar(Membro membro);
    Membro atualizar(Long id, Membro membro);
    void excluir(Long id);
    Membro buscarPorId(Long id);
    List<Membro> listar(String busca);
    Pagina<Membro> listarPaginado(String busca, int pagina, int tamanho);
}
