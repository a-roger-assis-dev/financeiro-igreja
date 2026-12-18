package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.ComprovanteArquivo;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Oferta;
import com.igreja.financeiro.domain.model.Pagina;
import com.igreja.financeiro.domain.model.TipoOferta;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OfertaUseCase {
    Oferta cadastrar(Oferta oferta);
    Oferta atualizar(Long id, Oferta oferta);
    void excluir(Long id);
    Oferta buscarPorId(Long id);
    List<Oferta> listar(LocalDate inicio, LocalDate fim, Long membroId, TipoOferta tipo, Long campanhaId, Boolean semCampanha, FormaPagamento formaPagamento);
    /** Mesma listagem filtrada, paginada (pagina 0-based), igual à paginação de dízimos. */
    Pagina<Oferta> listarPaginado(LocalDate inicio, LocalDate fim, Long membroId, TipoOferta tipo, Long campanhaId, Boolean semCampanha, FormaPagamento formaPagamento, int pagina, int tamanho);
    List<Oferta> listarPorCampanha(Long campanhaId);
    Oferta anexarComprovante(Long id, String nomeOriginal, String tipo, byte[] conteudo);
    void removerComprovante(Long id);
    Optional<ComprovanteArquivo> buscarComprovante(Long id);
}
