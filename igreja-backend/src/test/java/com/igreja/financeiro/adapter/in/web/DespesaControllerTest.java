package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.Despesa;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Pagina;
import com.igreja.financeiro.domain.port.in.DespesaUseCase;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DespesaControllerTest {

    private Despesa despesa(Long id, String descricao, String valor, boolean paga) {
        return new Despesa(id, descricao, CategoriaDespesa.ENERGIA, new BigDecimal(valor),
                FormaPagamento.PIX, LocalDate.now(), null, LocalDate.now(), paga,
                paga ? LocalDate.now() : null);
    }

    @Test
    void totalValorRespeitaFiltroDePaga() {
        DespesaUseCase useCase = mock(DespesaUseCase.class);
        Despesa paga = despesa(1L, "Energia", "100.00", true);
        Despesa naoPaga = despesa(2L, "Agua", "50.00", false);
        var controller = new DespesaController(useCase);

        when(useCase.listarPaginado(null, null, null, false, null, 0, 10))
                .thenReturn(new Pagina<>(List.of(naoPaga), 0, 10, 1, 1));
        when(useCase.listar(null, null, null, false, null)).thenReturn(List.of(naoPaga));
        var naoPagas = controller.listarPaginado(null, null, null, false, null, 0, 10);
        assertEquals(1, naoPagas.conteudo().size());
        assertEquals(new BigDecimal("50.00"), naoPagas.totalValor());

        when(useCase.listarPaginado(null, null, null, true, null, 0, 10))
                .thenReturn(new Pagina<>(List.of(paga), 0, 10, 1, 1));
        when(useCase.listar(null, null, null, true, null)).thenReturn(List.of(paga));
        var pagas = controller.listarPaginado(null, null, null, true, null, 0, 10);
        assertEquals(1, pagas.conteudo().size());
        assertEquals(new BigDecimal("100.00"), pagas.totalValor());

        when(useCase.listarPaginado(null, null, null, null, null, 0, 10))
                .thenReturn(new Pagina<>(List.of(paga, naoPaga), 0, 10, 2, 1));
        when(useCase.listar(null, null, null, null, null)).thenReturn(List.of(paga, naoPaga));
        var todas = controller.listarPaginado(null, null, null, null, null, 0, 10);
        assertEquals(2, todas.conteudo().size());
        assertEquals(new BigDecimal("150.00"), todas.totalValor());
    }
}
