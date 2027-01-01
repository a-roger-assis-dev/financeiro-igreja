package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.DespesaJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.DespesaJpaRepository;
import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.FormaPagamento;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class DespesaResumoDatasJpaTest {

    @Autowired
    private DespesaJpaRepository repository;

    private DespesaJpaEntity despesa(String descricao, String valor, LocalDate data,
                                     LocalDate vencimento, boolean paga, LocalDate pagamento) {
        DespesaJpaEntity e = new DespesaJpaEntity();
        e.setDescricao(descricao);
        e.setCategoria(CategoriaDespesa.OUTRAS);
        e.setValor(new BigDecimal(valor));
        e.setFormaPagamento(FormaPagamento.PIX);
        e.setData(data);
        e.setDataVencimento(vencimento);
        e.setPaga(paga);
        e.setDataPagamento(pagamento);
        return repository.save(e);
    }

    @Test
    void dashboardUsaDataDePagamentoNasDespesasPagasEVencimentoNasNaoPagas() {
        // Paga em janeiro, apesar de cadastrada em dezembro: conta em janeiro.
        despesa("Paga em janeiro", "100.00", LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 15), true, LocalDate.of(2027, 1, 5));
        // Cadastrada em janeiro, mas paga em dezembro: fica fora de janeiro.
        despesa("Paga em dezembro", "50.00", LocalDate.of(2027, 1, 2),
                LocalDate.of(2027, 1, 10), true, LocalDate.of(2026, 12, 28));
        // Não paga vencendo em janeiro: entra no card de janeiro, mas não no total pago.
        despesa("Nao paga vence em janeiro", "30.00", LocalDate.of(2026, 12, 20),
                LocalDate.of(2027, 1, 15), false, null);
        // Não paga vencida em dezembro: fora de janeiro.
        despesa("Nao paga venceu em dezembro", "20.00", LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 25), false, null);

        LocalDate inicio = LocalDate.of(2027, 1, 1);
        LocalDate fim = LocalDate.of(2027, 1, 31);

        assertEquals(new BigDecimal("100.00"), repository.somarPagas(inicio, fim));
        assertEquals(new BigDecimal("130.00"), repository.somar(inicio, fim));

        // Sem período: todas as despesas (pagas + não pagas) e todas as pagas.
        assertEquals(new BigDecimal("150.00"), repository.somarPagas(null, null));
        assertEquals(new BigDecimal("200.00"), repository.somar(null, null));
    }
}
