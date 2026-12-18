package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.Dizimo;
import com.igreja.financeiro.domain.model.FormaPagamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DizimoRepositoryPort {
    Dizimo save(Dizimo dizimo);
    Optional<Dizimo> findById(Long id);
    List<Dizimo> findAll(LocalDate inicio, LocalDate fim, Long membroId, FormaPagamento formaPagamento);
    void deleteById(Long id);
    BigDecimal somar(LocalDate inicio, LocalDate fim);
    Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate inicio, LocalDate fim);
}
