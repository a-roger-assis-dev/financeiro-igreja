package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.Despesa;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Recibo;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.port.out.DespesaRepositoryPort;
import com.igreja.financeiro.domain.port.out.ReciboRepositoryPort;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class DespesaServiceTest {

    static class FakeRepo implements DespesaRepositoryPort {
        List<Despesa> dados = new ArrayList<>();
        public Despesa save(Despesa d) { dados.add(d); return d; }
        public Optional<Despesa> findById(Long id) { return dados.stream().filter(d -> id.equals(d.getId())).findFirst(); }
        public List<Despesa> findAll(LocalDate i, LocalDate f, CategoriaDespesa c, Boolean paga, FormaPagamento formaPagamento) { return dados.stream().filter(d -> paga == null || paga == d.isPaga()).toList(); }
        public List<Despesa> findByDataVencimento(LocalDate dataVencimento) {
            return dados.stream().filter(d -> dataVencimento.equals(d.getDataVencimento())).toList();
        }
        public List<Despesa> findVencidasNaoPagasAntesDe(LocalDate data) {
            return dados.stream()
                    .filter(d -> d.getDataVencimento() != null && d.getDataVencimento().isBefore(data) && !d.isPaga())
                    .toList();
        }
        public List<Despesa> findNaoPagasVencendoEntre(LocalDate apos, LocalDate ate) {
            return dados.stream()
                    .filter(d -> d.getDataVencimento() != null && !d.isPaga()
                            && d.getDataVencimento().isAfter(apos) && !d.getDataVencimento().isAfter(ate))
                    .sorted(Comparator.comparing(Despesa::getDataVencimento))
                    .toList();
        }
        public void deleteById(Long id) { dados.removeIf(d -> id.equals(d.getId())); }
        public BigDecimal somar(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
        public BigDecimal somarPagas(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
    }

    private Despesa despesa(String descricao, LocalDate vencimento, boolean paga) {
        Despesa d = new Despesa(null, descricao, CategoriaDespesa.ENERGIA,
                new BigDecimal("100.00"), FormaPagamento.PIX, LocalDate.now(), null,
                vencimento, paga, null);
        return d;
    }

    static class ReciboFake implements ReciboRepositoryPort {
        public Recibo save(Recibo r) { return r; }
        public Optional<Recibo> findById(Long id) {
            return id.equals(7L)
                    ? Optional.of(new Recibo(7L, new BigDecimal("100.00"), null, null, LocalDate.now(), "Maria", null, null))
                    : Optional.empty();
        }
        public List<Recibo> findAll() { return List.of(); }
        public void deleteById(Long id) { }
    }

    @Test
    void vinculaReciboExistenteERejeitaInexistente() {
        var service = new DespesaService(new FakeRepo(), null, new ReciboFake());

        Despesa comRecibo = despesa("Compra de material", LocalDate.now(), true);
        comRecibo.setReciboId(7L);
        assertEquals(7L, service.cadastrar(comRecibo).getReciboId());

        Despesa semRecibo = despesa("Sem recibo", LocalDate.now(), true);
        assertNull(service.cadastrar(semRecibo).getReciboId());

        Despesa reciboInexistente = despesa("Recibo que nao existe", LocalDate.now(), true);
        reciboInexistente.setReciboId(999L);
        assertThrows(NegocioException.class, () -> service.cadastrar(reciboInexistente));
    }

    @Test
    void registraTipoDaOfertaUtilizada() {
        var service = new DespesaService(new FakeRepo());

        Despesa comTipo = despesa("Compra paga com oferta missionaria", LocalDate.now(), true);
        comTipo.setTipoOfertaUtilizada(TipoOferta.MISSIONARIA);
        assertEquals(TipoOferta.MISSIONARIA, service.cadastrar(comTipo).getTipoOfertaUtilizada());

        Despesa semTipo = despesa("Sem tipo de oferta", LocalDate.now(), true);
        assertNull(service.cadastrar(semTipo).getTipoOfertaUtilizada());
    }

    @Test
    void listarPaginadoFatiasNaOrdemDaLista() {
        var repo = new FakeRepo();
        repo.save(despesa("Despesa um", LocalDate.now(), false));
        repo.save(despesa("Despesa dois", LocalDate.now(), false));
        repo.save(despesa("Despesa tres", LocalDate.now(), false));
        var service = new DespesaService(repo);

        var pagina0 = service.listarPaginado(null, null, null, null, null, 0, 2);
        assertEquals(List.of("Despesa um", "Despesa dois"),
                pagina0.conteudo().stream().map(Despesa::getDescricao).toList());
        assertEquals(3, pagina0.totalElementos());
        assertEquals(2, pagina0.totalPaginas());

        var ultima = service.listarPaginado(null, null, null, null, null, 1, 2);
        assertEquals(List.of("Despesa tres"), ultima.conteudo().stream().map(Despesa::getDescricao).toList());

        var alemDoFim = service.listarPaginado(null, null, null, null, null, 99, 2);
        assertEquals(1, alemDoFim.pagina());

        assertThrows(NegocioException.class,
                () -> service.listarPaginado(null, null, null, null, null, -1, 2));
        assertThrows(NegocioException.class,
                () -> service.listarPaginado(null, null, null, null, null, 0, 0));
    }

    @Test
    void vencendoHojeSomenteNaoPagasDeHoje() {
        var repo = new FakeRepo();
        repo.save(despesa("Conta de luz", LocalDate.now(), false));
        repo.save(despesa("Conta de agua", LocalDate.now(), true)); // paga: fora do lembrete
        repo.save(despesa("Aluguel", LocalDate.now().plusDays(1), false));
        var service = new DespesaService(repo);

        List<Despesa> hoje = service.listarVencendoHoje();

        assertEquals(1, hoje.size());
        assertEquals("Conta de luz", hoje.get(0).getDescricao());
        assertFalse(hoje.get(0).isPaga());
    }

    @Test
    void rejeitaDespesaSemDataVencimento() {
        var service = new DespesaService(new FakeRepo());
        assertThrows(NegocioException.class,
                () -> service.cadastrar(despesa("Conta de luz", null, false)));
    }

    @Test
    void despesaPagaSemDataPagamentoAssumeHojeENaoPagaLimpaData() {
        var service = new DespesaService(new FakeRepo());

        Despesa paga = service.cadastrar(despesa("Conta de luz", LocalDate.now(), true));
        assertEquals(LocalDate.now(), paga.getDataPagamento());

        Despesa naoPaga = despesa("Conta de agua", LocalDate.now(), false);
        naoPaga.setDataPagamento(LocalDate.now());
        service.cadastrar(naoPaga);
        assertNull(naoPaga.getDataPagamento());
    }
    @Test
    void vencidasSomenteNaoPagasComVencimentoPassado() {
        var repo = new FakeRepo();
        repo.save(despesa("Luz vencida nao paga", LocalDate.now().minusDays(3), false));
        repo.save(despesa("Agua vencida ja paga", LocalDate.now().minusDays(2), true));
        repo.save(despesa("Aluguel vence hoje", LocalDate.now(), false));
        repo.save(despesa("Internet futura", LocalDate.now().plusDays(5), false));
        var service = new DespesaService(repo);

        List<Despesa> vencidas = service.listarVencidas();

        assertEquals(1, vencidas.size());
        assertEquals("Luz vencida nao paga", vencidas.get(0).getDescricao());
    }

    @Test
    void vencendoEmAte5DiasSomenteNaoPagasDeAmanhaAte5Dias() {
        var repo = new FakeRepo();
        repo.save(despesa("Vence em 5 dias", LocalDate.now().plusDays(5), false));
        repo.save(despesa("Vence amanha", LocalDate.now().plusDays(1), false));
        repo.save(despesa("Vence hoje", LocalDate.now(), false)); // hoje tem lembrete proprio
        repo.save(despesa("Vencida", LocalDate.now().minusDays(1), false)); // vencida tem lembrete proprio
        repo.save(despesa("Em 6 dias", LocalDate.now().plusDays(6), false)); // fora da janela
        repo.save(despesa("Paga em 3 dias", LocalDate.now().plusDays(3), true)); // paga: fora
        var service = new DespesaService(repo);

        List<Despesa> proximas = service.listarVencendoEmAte5Dias();

        assertEquals(List.of("Vence amanha", "Vence em 5 dias"),
                proximas.stream().map(Despesa::getDescricao).toList());
    }
}
