package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.Despesa;
import com.igreja.financeiro.domain.model.FormaPagamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DespesaRepositoryPort {
    Despesa save(Despesa despesa);
    Optional<Despesa> findById(Long id);
    List<Despesa> findAll(LocalDate inicio, LocalDate fim, CategoriaDespesa categoria, Boolean paga, FormaPagamento formaPagamento);
    /** Despesas cuja data de vencimento é exatamente o dia informado (para o lembrete do Dashboard). */
    List<Despesa> findByDataVencimento(LocalDate dataVencimento);

    /** Despesas vencidas e ainda não pagas antes do dia informado (para o lembrete do Dashboard). */
    List<Despesa> findVencidasNaoPagasAntesDe(LocalDate data);

    /** Despesas não pagas com vencimento depois de {@code apos} e até {@code ate} (inclusive), para o lembrete de até 5 dias. */
    List<Despesa> findNaoPagasVencendoEntre(LocalDate apos, LocalDate ate);
    void deleteById(Long id);
    /** Soma de todas as despesas do período (pelo campo data), pagas ou não. */
    BigDecimal somar(LocalDate inicio, LocalDate fim);
    /** Soma somente das despesas pagas do período (pelo campo data), usada nas bases de cálculo do Dashboard. */
    BigDecimal somarPagas(LocalDate inicio, LocalDate fim);
}
