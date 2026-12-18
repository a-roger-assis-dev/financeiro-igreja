package com.igreja.financeiro.adapter.out.storage;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.EspacoComprovantes;
import com.igreja.financeiro.domain.port.out.ArmazenamentoComprovantePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

/** Adapter de disco: grava os comprovantes em {@code app.comprovantes.dir} (uploads/comprovantes). */
@Component
public class ComprovanteStorageAdapter implements ArmazenamentoComprovantePort {

    private final Path base;

    public ComprovanteStorageAdapter(@Value("${app.comprovantes.dir:./uploads/comprovantes}") String diretorio) {
        this.base = Path.of(diretorio).toAbsolutePath().normalize();
    }

    @Override
    public String salvar(String categoria, Long entidadeId, String nomeOriginal, byte[] conteudo) {
        String nomeSeguro = sanitizar(nomeOriginal);
        Path pasta = base.resolve(categoria).resolve(String.valueOf(entidadeId)).normalize();
        Path destino = pasta.resolve(UUID.randomUUID() + "_" + nomeSeguro).normalize();
        if (!destino.startsWith(base)) {
            throw new NegocioException("Nome de arquivo inválido para o comprovante");
        }
        try {
            Files.createDirectories(pasta);
            Files.write(destino, conteudo);
            return base.relativize(destino).toString();
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao salvar o comprovante", e);
        }
    }

    @Override
    public byte[] ler(String caminhoRelativo) {
        Path arquivo = resolver(caminhoRelativo);
        try {
            return Files.readAllBytes(arquivo);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao ler o comprovante", e);
        }
    }

    @Override
    public void excluir(String caminhoRelativo) {
        if (caminhoRelativo == null) {
            return;
        }
        try {
            Files.deleteIfExists(resolver(caminhoRelativo));
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao apagar o comprovante", e);
        }
    }

    @Override
    public EspacoComprovantes espaco() {
        try {
            Files.createDirectories(base);
            AtomicLong bytes = new AtomicLong();
            AtomicLong quantidade = new AtomicLong();
            try (Stream<Path> stream = Files.walk(base)) {
                stream.filter(Files::isRegularFile).forEach(arquivo -> {
                    try {
                        bytes.addAndGet(Files.size(arquivo));
                        quantidade.incrementAndGet();
                    } catch (IOException ignored) {
                        // arquivo some durante a medição: ignora
                    }
                });
            }
            FileStore disco = Files.getFileStore(base);
            return new EspacoComprovantes(bytes.get(), quantidade.get(), disco.getTotalSpace(), disco.getUsableSpace());
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao medir o espaço dos comprovantes", e);
        }
    }

    private Path resolver(String caminhoRelativo) {
        Path arquivo = base.resolve(caminhoRelativo).normalize();
        if (!arquivo.startsWith(base)) {
            throw new NegocioException("Caminho de comprovante inválido");
        }
        return arquivo;
    }

    private String sanitizar(String nomeOriginal) {
        String nome = nomeOriginal == null ? "comprovante" : nomeOriginal.replace('\\', '/');
        nome = nome.substring(nome.lastIndexOf('/') + 1);
        nome = nome.replaceAll("[^A-Za-z0-9._-]", "_");
        return nome.isBlank() ? "comprovante" : nome;
    }
}
