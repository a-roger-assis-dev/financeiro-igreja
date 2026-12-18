package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.ComprovanteArquivo;
import com.igreja.financeiro.domain.model.Dizimo;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Pagina;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DizimoUseCase {
    Dizimo cadastrar(Dizimo dizimo);
    Dizimo atualizar(Long id, Dizimo dizimo);
    void excluir(Long id);
    Dizimo buscarPorId(Long id);
    List<Dizimo> listar(LocalDate inicio, LocalDate fim, Long membroId, FormaPagamento formaPagamento);
    /** Mesma listagem filtrada/ordenada, paginada (pagina 0-based), igual à paginação de membros. */
    Pagina<Dizimo> listarPaginado(LocalDate inicio, LocalDate fim, Long membroId, FormaPagamento formaPagamento, int pagina, int tamanho);
    Dizimo anexarComprovante(Long id, String nomeOriginal, String tipo, byte[] conteudo);
    void removerComprovante(Long id);
    Optional<ComprovanteArquivo> buscarComprovante(Long id);
}
