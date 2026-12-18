package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Linha do relatório de dízimos e ofertas agrupada por membro (membroId null = anônima/visitante). */
public class RelatorioMembro {

    private final Long membroId;
    private final String membroNome;
    private final CargoMembro cargo;
    private long quantidadeDizimos;
    private BigDecimal totalDizimos = BigDecimal.ZERO;
    private long quantidadeOfertas;
    private BigDecimal totalOfertas = BigDecimal.ZERO;
    private LocalDate ultimoDizimo;
    /** Datas de entrega de todos os dízimos desta linha, em ordem crescente. */
    private final List<LocalDate> datasDizimos = new ArrayList<>();
    /** Lançamentos individuais de dízimo desta linha (sem soma entre eles), na ordem em que foram adicionados. */
    private final List<LancamentoDizimo> lancamentosDizimos = new ArrayList<>();

    /** Um lançamento individual de dízimo: valor, data de entrega e modalidade. */
    public record LancamentoDizimo(BigDecimal valor, LocalDate data, FormaPagamento formaPagamento) {
    }
    private BigDecimal totalDizimosPix = BigDecimal.ZERO;
    private BigDecimal totalDizimosDinheiro = BigDecimal.ZERO;
    private final Set<FormaPagamento> formasDizimos = EnumSet.noneOf(FormaPagamento.class);
    private final Set<FormaPagamento> formasOfertas = EnumSet.noneOf(FormaPagamento.class);

    public RelatorioMembro(Long membroId, String membroNome) {
        this(membroId, membroNome, null);
    }

    public RelatorioMembro(Long membroId, String membroNome, CargoMembro cargo) {
        this.membroId = membroId;
        this.membroNome = membroNome;
        this.cargo = cargo;
    }

    public void adicionarDizimo(BigDecimal valor) {
        adicionarDizimo(valor, null);
    }

    public void adicionarDizimo(BigDecimal valor, LocalDate data) {
        adicionarDizimo(valor, data, null);
    }

    public void adicionarDizimo(BigDecimal valor, LocalDate data, FormaPagamento formaPagamento) {
        quantidadeDizimos++;
        totalDizimos = totalDizimos.add(valor);
        if (data != null && (ultimoDizimo == null || data.isAfter(ultimoDizimo))) {
            ultimoDizimo = data;
        }
        if (data != null) {
            datasDizimos.add(data);
        }
        lancamentosDizimos.add(new LancamentoDizimo(valor, data, formaPagamento));
        if (formaPagamento == FormaPagamento.PIX) {
            totalDizimosPix = totalDizimosPix.add(valor);
            formasDizimos.add(formaPagamento);
        } else if (formaPagamento == FormaPagamento.DINHEIRO) {
            totalDizimosDinheiro = totalDizimosDinheiro.add(valor);
            formasDizimos.add(formaPagamento);
        }
    }

    public void adicionarOferta(BigDecimal valor) {
        adicionarOferta(valor, null);
    }

    public void adicionarOferta(BigDecimal valor, FormaPagamento formaPagamento) {
        quantidadeOfertas++;
        totalOfertas = totalOfertas.add(valor);
        if (formaPagamento != null) {
            formasOfertas.add(formaPagamento);
        }
    }

    /** Moedas dos dízimos desta linha: "PIX", "Dinheiro", "PIX + Dinheiro" ou "—" se nenhuma informada. */
    public String getMoedasDizimosDescricao() {
        return descreverMoedas(formasDizimos);
    }

    /** Moedas de dízimos + ofertas desta linha (para o relatório combinado). */
    public String getMoedasDescricao() {
        Set<FormaPagamento> todas = EnumSet.noneOf(FormaPagamento.class);
        todas.addAll(formasDizimos);
        todas.addAll(formasOfertas);
        return descreverMoedas(todas);
    }

    private String descreverMoedas(Set<FormaPagamento> formas) {
        if (formas.isEmpty()) {
            return "—";
        }
        return formas.stream()
                .sorted()
                .map(f -> f == FormaPagamento.DINHEIRO ? "Dinheiro" : "PIX")
                .collect(Collectors.joining(" + "));
    }

    public BigDecimal totalGeral() {
        return totalDizimos.add(totalOfertas);
    }

    public Long getMembroId() { return membroId; }
    public String getMembroNome() { return membroNome; }
    public CargoMembro getCargo() { return cargo; }

    /** Identificação no ministério (cargo) formatada para relatório; "—" quando não houver (ex.: anônima). */
    public String getCargoDescricao() {
        return cargo == null ? "—" : cargo.getDescricao();
    }
    public LocalDate getUltimoDizimo() { return ultimoDizimo; }

    /** Datas de entrega dos dízimos em ordem crescente (primeiro, segundo, ...). */
    public List<LocalDate> getDatasDizimos() {
        List<LocalDate> ordenadas = new ArrayList<>(datasDizimos);
        Collections.sort(ordenadas);
        return ordenadas;
    }

    /**
     * Lançamentos individuais de dízimo em ordem crescente de entrega
     * (empate de data mantém a ordem de inserção). Cada dízimo fica separado,
     * sem somar valores do mesmo membro.
     */
    public List<LancamentoDizimo> getLancamentosDizimos() {
        List<LancamentoDizimo> ordenados = new ArrayList<>(lancamentosDizimos);
        ordenados.sort(java.util.Comparator.comparing(LancamentoDizimo::data,
                java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())));
        return ordenados;
    }
    /** Totais de dízimos separados por modalidade (para o relatório especificar PIX x Dinheiro). */
    public BigDecimal getTotalDizimosPix() { return totalDizimosPix; }
    public BigDecimal getTotalDizimosDinheiro() { return totalDizimosDinheiro; }

    public long getQuantidadeDizimos() { return quantidadeDizimos; }
    public BigDecimal getTotalDizimos() { return totalDizimos; }
    public long getQuantidadeOfertas() { return quantidadeOfertas; }
    public BigDecimal getTotalOfertas() { return totalOfertas; }
}
