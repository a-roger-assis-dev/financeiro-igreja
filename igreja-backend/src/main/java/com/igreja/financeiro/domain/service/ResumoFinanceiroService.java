package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.ResumoFinanceiro;
import com.igreja.financeiro.domain.port.in.ResumoFinanceiroUseCase;
import com.igreja.financeiro.domain.port.out.DespesaRepositoryPort;
import com.igreja.financeiro.domain.port.out.DizimoRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.port.out.OfertaRepositoryPort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

public class ResumoFinanceiroService implements ResumoFinanceiroUseCase {

    private final DizimoRepositoryPort dizimoRepository;
    private final OfertaRepositoryPort ofertaRepository;
    private final DespesaRepositoryPort despesaRepository;
    private final MembroRepositoryPort membroRepository;

    public ResumoFinanceiroService(DizimoRepositoryPort dizimoRepository,
                                   OfertaRepositoryPort ofertaRepository,
                                   DespesaRepositoryPort despesaRepository,
                                   MembroRepositoryPort membroRepository) {
        this.dizimoRepository = dizimoRepository;
        this.ofertaRepository = ofertaRepository;
        this.despesaRepository = despesaRepository;
        this.membroRepository = membroRepository;
    }

    @Override
    public ResumoFinanceiro resumir(LocalDate inicio, LocalDate fim) {
        BigDecimal totalDizimos = nz(dizimoRepository.somar(inicio, fim));
        // Dashboard: apenas ofertas marcadas para contabilizar entram nos totais
        // (entradas, saldo e por forma de pagamento); o detalhamento por tipo
        // mostra todas as ofertas do período, com ou sem a marcação.
        BigDecimal totalOfertas = nz(ofertaRepository.somarContabilizaveis(inicio, fim));
        // Dashboard usa a data de pagamento nas despesas: as pagas entram pelo
        // dataPagamento (saldo e valor para investimento consideram somente as pagas);
        // as não pagas, sem data de pagamento, entram no card pelo vencimento.
        BigDecimal totalDespesas = nz(despesaRepository.somar(inicio, fim));
        BigDecimal totalDespesasPagas = nz(despesaRepository.somarPagas(inicio, fim));
        BigDecimal entradas = totalDizimos.add(totalOfertas);

        Map<FormaPagamento, BigDecimal> dizimosPorForma = new EnumMap<>(FormaPagamento.class);
        dizimoRepository.somarPorFormaPagamento(inicio, fim)
                .forEach((forma, valor) -> dizimosPorForma.merge(forma, nz(valor), BigDecimal::add));
        Map<FormaPagamento, BigDecimal> ofertasPorForma = new EnumMap<>(FormaPagamento.class);
        ofertaRepository.somarPorFormaPagamentoContabilizaveis(inicio, fim)
                .forEach((forma, valor) -> ofertasPorForma.merge(forma, nz(valor), BigDecimal::add));

        Map<FormaPagamento, BigDecimal> porForma = new EnumMap<>(FormaPagamento.class);
        dizimosPorForma.forEach((forma, valor) -> porForma.merge(forma, valor, BigDecimal::add));
        ofertasPorForma.forEach((forma, valor) -> porForma.merge(forma, valor, BigDecimal::add));

        return new ResumoFinanceiro(totalDizimos, totalOfertas, totalDespesas, totalDespesasPagas,
                entradas, entradas.subtract(totalDespesasPagas), ofertaRepository.somarPorTipo(inicio, fim),
                porForma, dizimosPorForma, ofertasPorForma, membroRepository.count());
    }

    private BigDecimal nz(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
