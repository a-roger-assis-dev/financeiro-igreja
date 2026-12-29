package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.model.AcaoAuditoria;
import com.igreja.financeiro.domain.model.CargoMembro;
import com.igreja.financeiro.domain.model.Dizimo;
import com.igreja.financeiro.domain.model.EntidadeAuditoria;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.HistoricoAlteracao;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.Oferta;
import com.igreja.financeiro.domain.model.Despesa;
import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.model.UsuarioAutenticado;
import com.igreja.financeiro.domain.port.out.ArmazenamentoComprovantePort;
import com.igreja.financeiro.domain.port.out.DizimoRepositoryPort;
import com.igreja.financeiro.domain.port.out.HistoricoAlteracaoRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.model.EspacoComprovantes;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AuditoriaServiceTest {

    private final UsuarioAutenticado usuario = new UsuarioAutenticado(
            17L, "Jorge Bernardino", "tesoureiro1@igreja.com.br", CargoMembro.TESOUREIRO, false);

    @Test
    void alteracaoGravaUmaLinhaPorCampoMudadoComValorAntigoENovo() {
        HistoricoFake historico = new HistoricoFake();
        AuditoriaService auditoria = new AuditoriaService(historico,
                () -> Optional.of(usuario), new MembroRepo());

        Map<String, Object> antes = new java.util.LinkedHashMap<>();
        antes.put("membroId", 2L);
        antes.put("valor", new BigDecimal("100.00"));
        antes.put("formaPagamento", FormaPagamento.PIX);
        antes.put("data", LocalDate.of(2026, 12, 1));
        Map<String, Object> depois = new java.util.LinkedHashMap<>();
        depois.put("membroId", 2L);
        depois.put("valor", new BigDecimal("150.50"));
        depois.put("formaPagamento", FormaPagamento.DINHEIRO);
        depois.put("data", LocalDate.of(2026, 12, 1));

        auditoria.registrarAlteracao(EntidadeAuditoria.DIZIMO, 10L, antes, depois);

        // Só os campos que mudaram: valor, forma de pagamento (data e membro iguais)
        assertEquals(2, historico.linhas.size());
        HistoricoAlteracao valor = historico.porCampo("valor");
        assertEquals(AcaoAuditoria.ALTERAR, valor.acao());
        assertEquals(EntidadeAuditoria.DIZIMO, valor.entidade());
        assertEquals(10L, valor.registroId());
        assertTrue(valor.valorAntigo().contains("100,00"), "antigo: " + valor.valorAntigo());
        assertTrue(valor.valorNovo().contains("150,50"), "novo: " + valor.valorNovo());
        assertEquals("Jorge Bernardino", valor.usuarioNome());
        assertEquals("tesoureiro1@igreja.com.br", valor.usuarioEmail());
        assertNotNull(valor.dataHora());

        HistoricoAlteracao forma = historico.porCampo("formaPagamento");
        assertEquals("PIX", forma.valorAntigo());
        assertEquals("DINHEIRO", forma.valorNovo());
    }

    @Test
    void criacaoGravaResumoComNomeDoMembroEVazioAntigo() {
        HistoricoFake historico = new HistoricoFake();
        AuditoriaService auditoria = new AuditoriaService(historico,
                () -> Optional.of(usuario), new MembroRepo());

        Map<String, Object> novos = new java.util.LinkedHashMap<>();
        novos.put("membroId", 2L);
        novos.put("valor", new BigDecimal("80.00"));
        novos.put("formaPagamento", FormaPagamento.DINHEIRO);
        novos.put("data", LocalDate.of(2026, 12, 8));

        auditoria.registrarCriacao(EntidadeAuditoria.DIZIMO, 55L, novos);

        assertEquals(1, historico.linhas.size());
        HistoricoAlteracao linha = historico.linhas.get(0);
        assertEquals(AcaoAuditoria.CRIAR, linha.acao());
        assertNull(linha.valorAntigo(), "criação não tem valor antigo");
        assertNotNull(linha.valorNovo());
        assertTrue(linha.valorNovo().contains("Ana Souza"), "nome do membro: " + linha.valorNovo());
        assertTrue(linha.valorNovo().contains("80,00"), "valor: " + linha.valorNovo());
        assertTrue(linha.valorNovo().contains("DINHEIRO"), "forma: " + linha.valorNovo());
    }

    @Test
    void exclusaoGravaResumoNoValorAntigoEVazioNovo() {
        HistoricoFake historico = new HistoricoFake();
        AuditoriaService auditoria = new AuditoriaService(historico, () -> Optional.of(usuario));

        Map<String, Object> valores = new java.util.LinkedHashMap<>();
        valores.put("descricao", "Aluguel do templo");
        valores.put("valor", new BigDecimal("1200.00"));

        auditoria.registrarExclusao(EntidadeAuditoria.DESPESA, 7L, valores);

        assertEquals(1, historico.linhas.size());
        HistoricoAlteracao linha = historico.linhas.get(0);
        assertEquals(AcaoAuditoria.EXCLUIR, linha.acao());
        assertEquals(EntidadeAuditoria.DESPESA, linha.entidade());
        assertNotNull(linha.valorAntigo());
        assertTrue(linha.valorAntigo().contains("Aluguel do templo"));
        assertTrue(linha.valorAntigo().contains("1.200,00"), linha.valorAntigo());
        assertNull(linha.valorNovo(), "exclusão não tem valor novo");
    }

    @Test
    void semSessaoRegistraComoSistema() {
        HistoricoFake historico = new HistoricoFake();
        AuditoriaService auditoria = new AuditoriaService(historico, () -> Optional.empty());

        auditoria.registrarCriacao(EntidadeAuditoria.OFERTA, 3L, Map.of("valor", new BigDecimal("10.00")));

        assertEquals("Sistema", historico.linhas.get(0).usuarioNome());
        assertNull(historico.linhas.get(0).usuarioEmail());
    }

    @Test
    void comprovanteRegistraNomeAntigoENovo() {
        HistoricoFake historico = new HistoricoFake();
        AuditoriaService auditoria = new AuditoriaService(historico, () -> Optional.of(usuario));

        auditoria.registrarComprovante(EntidadeAuditoria.OFERTA, 9L,
                AcaoAuditoria.ANEXAR_COMPROVANTE, "antigo.pdf", "novo.pdf");
        auditoria.registrarComprovante(EntidadeAuditoria.OFERTA, 9L,
                AcaoAuditoria.REMOVER_COMPROVANTE, "novo.pdf", null);

        assertEquals(2, historico.linhas.size());
        assertEquals("antigo.pdf", historico.linhas.get(0).valorAntigo());
        assertEquals("novo.pdf", historico.linhas.get(0).valorNovo());
        assertEquals("novo.pdf", historico.linhas.get(1).valorAntigo());
        assertNull(historico.linhas.get(1).valorNovo());
    }

    @Test
    void dizimoServiceRegistraCriacaoAlteracaoEExclusao() {
        HistoricoFake historico = new HistoricoFake();
        AuditoriaService auditoria = new AuditoriaService(historico,
                () -> Optional.of(usuario), new MembroRepo());
        DizimoRepo dizimos = new DizimoRepo();
        var service = new DizimoService(dizimos, new MembroRepo(), new StorageFake(), null, auditoria);

        // Criação
        Dizimo criado = service.cadastrar(new Dizimo(null, 1L, new BigDecimal("100.00"),
                FormaPagamento.PIX, LocalDate.of(2026, 12, 10), null));
        assertEquals(AcaoAuditoria.CRIAR, historico.linhas.get(0).acao());

        // Alteração do valor: só a linha do campo "valor" muda
        service.atualizar(criado.getId(), new Dizimo(criado.getId(), 1L, new BigDecimal("130.00"),
                FormaPagamento.PIX, LocalDate.of(2026, 12, 10), null));
        HistoricoAlteracao alteracao = historico.porCampo("valor");
        assertEquals(AcaoAuditoria.ALTERAR, alteracao.acao());
        assertTrue(alteracao.valorAntigo().contains("100,00"), alteracao.valorAntigo());
        assertTrue(alteracao.valorNovo().contains("130,00"), alteracao.valorNovo());
        assertEquals("Jorge Bernardino", alteracao.usuarioNome());

        // Exclusão
        service.excluir(criado.getId());
        HistoricoAlteracao exclusao = historico.linhas.get(historico.linhas.size() - 1);
        assertEquals(AcaoAuditoria.EXCLUIR, exclusao.acao());
        assertEquals(EntidadeAuditoria.DIZIMO, exclusao.entidade());
    }

    @Test
    void ofertaEDespesaTambemRegistramAuditoria() {
        HistoricoFake historico = new HistoricoFake();
        AuditoriaService auditoria = new AuditoriaService(historico,
                () -> Optional.of(usuario), new MembroRepo());

        // Oferta: criação e alteração do tipo
        var ofertaRepo = new OfertaRepo();
        var ofertaService = new OfertaService(ofertaRepo, new MembroRepo(), null, new StorageFake(), null, auditoria);
        Oferta oferta = ofertaService.cadastrar(new Oferta(null, null, TipoOferta.ESPECIAL,
                new BigDecimal("50.00"), FormaPagamento.DINHEIRO, LocalDate.of(2026, 12, 5), null));
        assertEquals(EntidadeAuditoria.OFERTA, historico.linhas.get(0).entidade());

        ofertaService.atualizar(oferta.getId(), new Oferta(oferta.getId(), null, TipoOferta.MISSIONARIA,
                new BigDecimal("50.00"), FormaPagamento.DINHEIRO, LocalDate.of(2026, 12, 5), null));
        HistoricoAlteracao trocaTipo = historico.porCampo("tipo");
        assertEquals("ESPECIAL", trocaTipo.valorAntigo());
        assertEquals("MISSIONARIA", trocaTipo.valorNovo());

        // Despesa: criação e alteração da categoria
        var despesaRepo = new DespesaRepo();
        var despesaService = new DespesaService(despesaRepo, null, null, null, auditoria);
        Despesa despesa = despesaService.cadastrar(new Despesa(null, "Água", CategoriaDespesa.AGUA,
                new BigDecimal("90.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 5), null,
                LocalDate.of(2026, 12, 10), false, null));
        assertEquals(EntidadeAuditoria.DESPESA, historico.linhas.get(historico.linhas.size() - 1).entidade());

        despesaService.atualizar(despesa.getId(), new Despesa(despesa.getId(), "Água", CategoriaDespesa.ENERGIA,
                new BigDecimal("95.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 5), null,
                LocalDate.of(2026, 12, 10), false, null));
        HistoricoAlteracao trocaCategoria = historico.porCampo("categoria");
        assertEquals("AGUA", trocaCategoria.valorAntigo());
        assertEquals("ENERGIA", trocaCategoria.valorNovo());
        HistoricoAlteracao trocaValor = historico.porCampo("valor");
        assertTrue(trocaValor.valorAntigo().contains("90,00"), trocaValor.valorAntigo());
        assertTrue(trocaValor.valorNovo().contains("95,00"), trocaValor.valorNovo());
    }

    static class HistoricoFake implements HistoricoAlteracaoRepositoryPort {
        final List<HistoricoAlteracao> linhas = new ArrayList<>();

        @Override
        public HistoricoAlteracao salvar(HistoricoAlteracao h) {
            HistoricoAlteracao comId = new HistoricoAlteracao((long) (linhas.size() + 1),
                    h.entidade(), h.registroId(), h.acao(), h.campo(),
                    h.valorAntigo(), h.valorNovo(), h.usuarioNome(), h.usuarioEmail(), h.dataHora());
            linhas.add(comId);
            return comId;
        }

        @Override
        public List<HistoricoAlteracao> buscar(EntidadeAuditoria entidade, Long registroId,
                                               LocalDate inicio, LocalDate fim) {
            return linhas;
        }

        HistoricoAlteracao porCampo(String campo) {
            return linhas.stream()
                    .filter(l -> campo.equals(l.campo()))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("nenhuma linha para o campo " + campo));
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

    static class StorageFake implements ArmazenamentoComprovantePort {
        public String salvar(String categoria, Long entidadeId, String nomeOriginal, byte[] conteudo) {
            return categoria + "/" + entidadeId + "/" + nomeOriginal;
        }
        public byte[] ler(String caminhoRelativo) { return new byte[0]; }
        public void excluir(String caminhoRelativo) { }
        public EspacoComprovantes espaco() { return new EspacoComprovantes(0, 0, 0, 0); }
    }

    static class DizimoRepo implements DizimoRepositoryPort {
        private Dizimo unico;
        public Dizimo save(Dizimo d) {
            if (d.getId() == null) {
                d.setId(1L);
            }
            this.unico = d;
            return d;
        }
        public Optional<Dizimo> findById(Long id) { return Optional.ofNullable(unico); }
        public List<Dizimo> findAll(LocalDate i, LocalDate f, Long membroId, FormaPagamento formaPagamento) {
            return unico == null ? List.of() : List.of(unico);
        }
        public void deleteById(Long id) { unico = null; }
        public BigDecimal somar(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
        public Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate i, LocalDate f) { return Map.of(); }
    }

    static class OfertaRepo implements com.igreja.financeiro.domain.port.out.OfertaRepositoryPort {
        private Oferta unica;
        public Oferta save(Oferta o) {
            if (o.getId() == null) {
                o.setId(1L);
            }
            this.unica = o;
            return o;
        }
        public Optional<Oferta> findById(Long id) { return Optional.ofNullable(unica); }
        public List<Oferta> findAll(LocalDate i, LocalDate f, Long membroId, TipoOferta tipo,
                                    Long campanhaId, Boolean semCampanha, FormaPagamento formaPagamento) {
            return unica == null ? List.of() : List.of(unica);
        }
        public void deleteById(Long id) { unica = null; }
        public List<Oferta> findByCampanhaId(Long campanhaId) { return List.of(); }
        public BigDecimal somar(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
        public Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate i, LocalDate f) { return Map.of(); }
        public Map<TipoOferta, BigDecimal> somarPorTipo(LocalDate i, LocalDate f) { return Map.of(); }
        public BigDecimal somarPorCampanha(Long campanhaId) { return BigDecimal.ZERO; }
        public BigDecimal somarContabilizaveis(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
        public Map<FormaPagamento, BigDecimal> somarPorFormaPagamentoContabilizaveis(LocalDate i, LocalDate f) {
            return Map.of();
        }
    }

    static class DespesaRepo implements com.igreja.financeiro.domain.port.out.DespesaRepositoryPort {
        private Despesa unica;
        public Despesa save(Despesa d) {
            if (d.getId() == null) {
                d.setId(1L);
            }
            this.unica = d;
            return d;
        }
        public Optional<Despesa> findById(Long id) { return Optional.ofNullable(unica); }
        public List<Despesa> findAll(LocalDate i, LocalDate f, CategoriaDespesa categoria,
                                     Boolean paga, FormaPagamento formaPagamento) {
            return unica == null ? List.of() : List.of(unica);
        }
        public void deleteById(Long id) { unica = null; }
        public BigDecimal somar(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
        public BigDecimal somarPagas(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
        public List<Despesa> findByDataVencimento(LocalDate data) { return List.of(); }
        public List<Despesa> findVencidasNaoPagasAntesDe(LocalDate data) { return List.of(); }
        public List<Despesa> findNaoPagasVencendoEntre(LocalDate inicio, LocalDate fim) { return List.of(); }
    }
}
