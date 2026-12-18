package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.model.Dizimo;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.port.out.ArmazenamentoComprovantePort;
import com.igreja.financeiro.domain.port.out.DizimoRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DizimoServiceTest {

    @Test
    void listarOrdenaPorDataCrescenteDepoisNome() {
        MembroRepo membros = new MembroRepo();
        DizimoRepo dizimos = new DizimoRepo(List.of(
                new Dizimo(1L, 2L, new BigDecimal("10.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 8), null),
                new Dizimo(2L, 1L, new BigDecimal("10.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 8), null),
                new Dizimo(3L, 1L, new BigDecimal("10.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 1), null)));
        var service = new DizimoService(dizimos, membros, new StorageFake());

        List<Dizimo> lista = service.listar(null, null, null, null);

        // 01/12 primeiro; na mesma data (08/12), Ana (dízimo 1) antes de Maria (dízimo 2)
        assertEquals(List.of(3L, 1L, 2L), lista.stream().map(Dizimo::getId).toList());
    }

    @Test
    void listarPaginadoFatiasNaOrdemDaListaTotal() {
        MembroRepo membros = new MembroRepo();
        DizimoRepo dizimos = new DizimoRepo(List.of(
                new Dizimo(1L, 2L, new BigDecimal("10.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 8), null),
                new Dizimo(2L, 1L, new BigDecimal("20.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 8), null),
                new Dizimo(3L, 1L, new BigDecimal("30.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 1), null),
                new Dizimo(4L, 2L, new BigDecimal("40.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 2), null),
                new Dizimo(5L, 1L, new BigDecimal("50.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 3), null)));
        var service = new DizimoService(dizimos, membros, new StorageFake());

        var pagina0 = service.listarPaginado(null, null, null, null, 0, 2);
        assertEquals(List.of(3L, 4L), pagina0.conteudo().stream().map(Dizimo::getId).toList());
        assertEquals(0, pagina0.pagina());
        assertEquals(5, pagina0.totalElementos());
        assertEquals(3, pagina0.totalPaginas());

        var pagina1 = service.listarPaginado(null, null, null, null, 1, 2);
        assertEquals(List.of(5L, 1L), pagina1.conteudo().stream().map(Dizimo::getId).toList());

        var ultima = service.listarPaginado(null, null, null, null, 2, 2);
        assertEquals(List.of(2L), ultima.conteudo().stream().map(Dizimo::getId).toList());

        // página além do fim volta para a última válida (mesma regra da paginação de membros)
        var alemDoFim = service.listarPaginado(null, null, null, null, 99, 2);
        assertEquals(2, alemDoFim.pagina());
        assertEquals(List.of(2L), alemDoFim.conteudo().stream().map(Dizimo::getId).toList());

        assertThrows(NegocioException.class, () -> service.listarPaginado(null, null, null, null, -1, 2));
        assertThrows(NegocioException.class, () -> service.listarPaginado(null, null, null, null, 0, 0));
    }

    @Test
    void anexaEBuscaComprovanteERejeitaTipoInvalido() {
        DizimoRepo dizimos = new DizimoRepo(List.of(
                new Dizimo(1L, 1L, new BigDecimal("10.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 1), null)));
        var service = new DizimoService(dizimos, new MembroRepo(), new StorageFake());

        Dizimo salvo = service.anexarComprovante(1L, "comprovante.png", "image/png", new byte[]{1, 2, 3});

        assertTrue(salvo.temComprovante());
        assertEquals("image/png", salvo.getComprovanteTipo());
        assertEquals(3L, salvo.getComprovanteTamanho());
        assertArrayEquals(new byte[]{1, 2, 3}, service.buscarComprovante(1L).orElseThrow().conteudo());
        assertThrows(NegocioException.class,
                () -> service.anexarComprovante(1L, "video.mp4", "video/mp4", new byte[]{1}));
    }

    @Test
    void anexaImagemGrandeComprimidaParaJpegMenor() throws Exception {
        DizimoRepo dizimos = new DizimoRepo(List.of(
                new Dizimo(1L, 1L, new BigDecimal("10.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 1), null)));
        var service = new DizimoService(dizimos, new MembroRepo(), new StorageFake());

        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(2400, 1800, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = img.createGraphics();
        for (int x = 0; x < 2400; x += 40) {
            g.setColor(new java.awt.Color(x % 256, (x * 2) % 256, (x * 3) % 256));
            g.fillRect(x, 0, 40, 1800);
        }
        g.dispose();
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(img, "png", baos);
        byte[] pngOriginal = baos.toByteArray();

        Dizimo salvo = service.anexarComprovante(1L, "print.png", "image/png", pngOriginal);

        assertEquals("image/jpeg", salvo.getComprovanteTipo());
        assertTrue(salvo.getComprovanteNome().endsWith(".jpg"), salvo.getComprovanteNome());
        byte[] salvoBytes = service.buscarComprovante(1L).orElseThrow().conteudo();
        java.awt.image.BufferedImage lido = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(salvoBytes));
        assertEquals(1600, Math.max(lido.getWidth(), lido.getHeight()));
        assertTrue(salvoBytes.length < pngOriginal.length, "comprimido deve ser menor que o original");
    }

    static class StorageFake implements ArmazenamentoComprovantePort {
        private final Map<String, byte[]> arquivos = new HashMap<>();
        public String salvar(String categoria, Long entidadeId, String nomeOriginal, byte[] conteudo) {
            String caminho = categoria + "/" + entidadeId + "/" + nomeOriginal;
            arquivos.put(caminho, conteudo);
            return caminho;
        }
        public byte[] ler(String caminhoRelativo) { return arquivos.get(caminhoRelativo); }
        public void excluir(String caminhoRelativo) {
            if (caminhoRelativo != null) arquivos.remove(caminhoRelativo);
        }
        public com.igreja.financeiro.domain.model.EspacoComprovantes espaco() {
            long bytes = arquivos.values().stream().mapToLong(b -> b.length).sum();
            return new com.igreja.financeiro.domain.model.EspacoComprovantes(bytes, arquivos.size(), 0, 0);
        }
    }

    static class MembroRepo implements MembroRepositoryPort {
        public Membro save(Membro m) { return m; }
        public Optional<Membro> findById(Long id) {
            return findAll(null).stream().filter(m -> m.getId().equals(id)).findFirst();
        }
        public List<Membro> findAll(String busca) {
            return List.of(
                    new Membro(1L, "Maria Oliveira", "m@email.com", "52998224725", "11999990001"),
                    new Membro(2L, "Ana Souza", "a@email.com", "39053344705", "11988880002"));
        }
        public void deleteById(Long id) { }
        public boolean existsByCpf(String cpf) { return false; }
        public boolean existsByEmail(String email) { return false; }
        public long count() { return 2; }
    }

    static class DizimoRepo implements DizimoRepositoryPort {
        private final List<Dizimo> dados;
        DizimoRepo(List<Dizimo> dados) { this.dados = dados; }
        public Dizimo save(Dizimo d) { return d; }
        public Optional<Dizimo> findById(Long id) {
            return dados.stream().filter(d -> d.getId().equals(id)).findFirst();
        }
        public List<Dizimo> findAll(LocalDate i, LocalDate f, Long membroId, FormaPagamento formaPagamento) { return dados; }
        public void deleteById(Long id) { }
        public BigDecimal somar(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
        public Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate i, LocalDate f) { return Map.of(); }
    }
}
