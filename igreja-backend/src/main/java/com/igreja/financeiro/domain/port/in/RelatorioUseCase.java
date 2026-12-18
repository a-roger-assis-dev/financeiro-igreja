package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.ConsultaMembro;
import com.igreja.financeiro.domain.model.DetalheDespesa;
import com.igreja.financeiro.domain.model.DetalheOferta;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.model.TipoOfertaResumo;
import com.igreja.financeiro.domain.model.RelatorioMembro;

import java.time.LocalDate;
import java.util.List;

public interface RelatorioUseCase {
    /** Dízimos e ofertas agrupados por membro no período (ordenado por nome; anônimas por último). */
    List<RelatorioMembro> gerarDizimosOfertasPorMembro(LocalDate inicio, LocalDate fim);

    /** Ofertas detalhadas lançamento a lançamento no período, agrupadas por tipo/destino. */
    List<DetalheOferta> detalharOfertas(LocalDate inicio, LocalDate fim, TipoOferta tipo, Long membroId, Long campanhaId, Boolean semCampanha, FormaPagamento formaPagamento);

    /** Todos os membros cadastrados, ordenados por nome, para o relatório de membros. */
    List<Membro> listarMembrosParaRelatorio();

    /** Despesas detalhadas lançamento a lançamento no período, agrupadas por categoria. */
    List<DetalheDespesa> detalharDespesas(LocalDate inicio, LocalDate fim, Boolean paga, FormaPagamento formaPagamento);

    /** Somente dízimos, agrupados por dizimista (nome), no período e, opcionalmente, por membro. */
    List<RelatorioMembro> gerarDizimosPorMembro(LocalDate inicio, LocalDate fim, Long membroId, FormaPagamento formaPagamento);

    /** Tudo que está vinculado ao membro no período: dízimos, ofertas e despesas vinculadas a ele. */
    ConsultaMembro consultarPorMembro(Long membroId, LocalDate inicio, LocalDate fim);

    /** Histórico de todos os membros no período (só quem tem movimento), ordenado por nome. */
    List<ConsultaMembro> consultarTodosMembros(LocalDate inicio, LocalDate fim);

    /** Relatório por tipo de oferta: total de ofertas do tipo e despesas vinculadas a ele no período. */
    List<TipoOfertaResumo> gerarRelatorioTiposOferta(LocalDate inicio, LocalDate fim);
}
