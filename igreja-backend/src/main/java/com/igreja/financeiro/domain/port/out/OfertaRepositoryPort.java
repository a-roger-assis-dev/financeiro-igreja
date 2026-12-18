package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Oferta;
import com.igreja.financeiro.domain.model.TipoOferta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface OfertaRepositoryPort {
    Oferta save(Oferta oferta);
    Optional<Oferta> findById(Long id);
    List<Oferta> findAll(LocalDate inicio, LocalDate fim, Long membroId, TipoOferta tipo, Long campanhaId, Boolean semCampanha, FormaPagamento formaPagamento);
    void deleteById(Long id);
    BigDecimal somar(LocalDate inicio, LocalDate fim);
    Map<TipoOferta, BigDecimal> somarPorTipo(LocalDate inicio, LocalDate fim);
    Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate inicio, LocalDate fim);
    BigDecimal somarPorCampanha(Long campanhaId);
    /** Somas somente das ofertas marcadas para contabilizar no Dashboard (usadas no resumo). */
    BigDecimal somarContabilizaveis(LocalDate inicio, LocalDate fim);
    Map<FormaPagamento, BigDecimal> somarPorFormaPagamentoContabilizaveis(LocalDate inicio, LocalDate fim);
    List<Oferta> findByCampanhaId(Long campanhaId);
}
