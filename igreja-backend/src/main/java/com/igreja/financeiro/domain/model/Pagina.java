package com.igreja.financeiro.domain.model;

import java.util.List;

/** Resultado paginado (pagina 0-based) de uma listagem do domínio. */
public record Pagina<T>(List<T> conteudo, int pagina, int tamanho, long totalElementos, int totalPaginas) {
}
