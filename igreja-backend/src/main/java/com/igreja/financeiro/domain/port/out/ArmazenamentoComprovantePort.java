package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.EspacoComprovantes;

/** Porta de saída para guardar/ler/apagar arquivos de comprovantes em disco. */
public interface ArmazenamentoComprovantePort {

    /** Salva o arquivo em {@code categoria/entidadeId/...} e retorna o caminho relativo salvo. */
    String salvar(String categoria, Long entidadeId, String nomeOriginal, byte[] conteudo);

    byte[] ler(String caminhoRelativo);

    void excluir(String caminhoRelativo);

    /** Tamanho total/qtd dos arquivos de comprovantes e espaço do disco. */
    EspacoComprovantes espaco();
}
