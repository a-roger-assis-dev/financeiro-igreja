package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.AcaoAuditoria;
import com.igreja.financeiro.domain.model.EntidadeAuditoria;
import com.igreja.financeiro.domain.model.HistoricoAlteracao;
import com.igreja.financeiro.domain.port.out.HistoricoAlteracaoRepositoryPort;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HistoricoServiceTest {

    static class FakeRepo implements HistoricoAlteracaoRepositoryPort {
        List<HistoricoAlteracao> dados = new ArrayList<>();
        EntidadeAuditoria ultimaEntidade;
        Long ultimoRegistroId;
        LocalDate ultimoInicio;
        LocalDate ultimoFim;

        public HistoricoAlteracao salvar(HistoricoAlteracao h) {
            dados.add(h);
            return h;
        }

        public List<HistoricoAlteracao> buscar(EntidadeAuditoria entidade, Long registroId,
                                               LocalDate inicio, LocalDate fim) {
            ultimaEntidade = entidade;
            ultimoRegistroId = registroId;
            ultimoInicio = inicio;
            ultimoFim = fim;
            return dados;
        }
    }

    private HistoricoAlteracao linha(long id) {
        return new HistoricoAlteracao(id, EntidadeAuditoria.DIZIMO, 10L, AcaoAuditoria.CRIAR,
                null, null, "resumo", "Pastor", "pastor@igreja.local", LocalDateTime.now());
    }

    @Test
    void listarPaginadoFatiaDe15PorPaginaESegueFiltros() {
        var repo = new FakeRepo();
        for (long i = 1; i <= 35; i++) {
            repo.dados.add(linha(i));
        }
        var service = new HistoricoService(repo);
        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        var pagina0 = service.listarPaginado(EntidadeAuditoria.DIZIMO, 10L, inicio, fim, 0, 15);
        assertEquals(15, pagina0.conteudo().size());
        assertEquals(0, pagina0.pagina());
        assertEquals(15, pagina0.tamanho());
        assertEquals(35, pagina0.totalElementos());
        assertEquals(3, pagina0.totalPaginas());
        assertEquals(1L, pagina0.conteudo().get(0).id());
        assertEquals(EntidadeAuditoria.DIZIMO, repo.ultimaEntidade);
        assertEquals(10L, repo.ultimoRegistroId);
        assertEquals(inicio, repo.ultimoInicio);
        assertEquals(fim, repo.ultimoFim);

        var pagina2 = service.listarPaginado(null, null, null, null, 2, 15);
        assertEquals(5, pagina2.conteudo().size());
        assertEquals(2, pagina2.pagina());
        assertEquals(31L, pagina2.conteudo().get(0).id());

        // Página além do fim volta para a última válida.
        var alemDoFim = service.listarPaginado(null, null, null, null, 99, 15);
        assertEquals(2, alemDoFim.pagina());
        assertEquals(5, alemDoFim.conteudo().size());
    }

    @Test
    void listarPaginadoVazioETamanhosInvalidos() {
        var service = new HistoricoService(new FakeRepo());

        var vazia = service.listarPaginado(null, null, null, null, 0, 15);
        assertTrue(vazia.conteudo().isEmpty());
        assertEquals(0, vazia.pagina());
        assertEquals(0, vazia.totalElementos());
        assertEquals(0, vazia.totalPaginas());

        assertThrows(NegocioException.class,
                () -> service.listarPaginado(null, null, null, null, -1, 15));
        assertThrows(NegocioException.class,
                () -> service.listarPaginado(null, null, null, null, 0, 0));
    }
}
