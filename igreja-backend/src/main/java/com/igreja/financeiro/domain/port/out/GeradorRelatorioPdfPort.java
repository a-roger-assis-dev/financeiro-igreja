package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.DemonstrativoFechamento;
import com.igreja.financeiro.domain.model.DetalheDespesa;
import com.igreja.financeiro.domain.model.DetalheOferta;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.MovimentacaoReserva;
import com.igreja.financeiro.domain.model.Patrimonio;
import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.Campanha;
import com.igreja.financeiro.domain.model.ConsultaMembro;
import com.igreja.financeiro.domain.model.ItemPlanejamento;
import com.igreja.financeiro.domain.model.PlanejamentoOrcamento;
import com.igreja.financeiro.domain.model.Recibo;
import com.igreja.financeiro.domain.model.RelatorioMembro;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.model.TipoOfertaResumo;

import java.time.LocalDate;
import java.util.List;

/** Porta de saída para a geração do PDF do relatório (implementada por um adapter). */
public interface GeradorRelatorioPdfPort {
    byte[] gerarRelatorioDizimosOfertas(List<RelatorioMembro> linhas,
                                        List<DetalheOferta> detalhesOfertas,
                                        LocalDate inicio, LocalDate fim);

    /** PDF com a relação de membros cadastrados (logo + nome da igreja). */
    byte[] gerarRelatorioMembros(List<Membro> membros);

    /** PDF de despesas no período: totais por categoria + detalhe por lançamento. */
    byte[] gerarRelatorioDespesas(List<DetalheDespesa> despesas, LocalDate inicio, LocalDate fim, Boolean paga);

    /** PDF somente de dízimos por dizimista no período (logo + nome da igreja). */
    byte[] gerarRelatorioDizimos(List<RelatorioMembro> linhas, LocalDate inicio, LocalDate fim);

    /** PDF do patrimônio: totais por categoria + relação de bens (logo + nome da igreja). */
    byte[] gerarRelatorioPatrimonio(List<Patrimonio> bens);

    /** PDF de reservas e investimentos: saldos por tipo/conta + extrato de movimentações. */
    byte[] gerarRelatorioReservasInvestimentos(List<ReservaInvestimento> contas,
                                               List<MovimentacaoReserva> movimentos);

    /** PDF do planejamento orçamentário: previsto x realizado por item (logo + nome da igreja). */
    byte[] gerarRelatorioPlanejamento(PlanejamentoOrcamento planejamento, List<ItemPlanejamento> itens);

    /** PDF somente de ofertas no periodo/filtros: resumo por destino + detalhe (logo + nome da igreja). */
    byte[] gerarRelatorioOfertas(List<DetalheOferta> ofertas, LocalDate inicio, LocalDate fim, TipoOferta tipo);

    /** PDF de todas as campanhas: meta x arrecadado por campanha (logo + nome da igreja). */
    byte[] gerarRelatorioCampanhas(List<Campanha> campanhas);

    /** PDF de uma campanha: meta, arrecadado e ofertas recebidas em detalhe. */
    byte[] gerarRelatorioCampanha(Campanha campanha, List<DetalheOferta> ofertas);

    /** PDF da consulta por membro: dízimos, ofertas e despesas vinculadas a ele. */
    byte[] gerarRelatorioConsultaMembro(ConsultaMembro consulta);

    /** PDF da consulta histórico de todos os membros no período (resumo por membro + detalhes). */
    byte[] gerarRelatorioConsultaTodosMembros(List<ConsultaMembro> consultas, LocalDate inicio, LocalDate fim);

    /** PDF do recibo de pagamento/reembolso, idêntico ao modelo em papel (logo + nome da igreja). */
    byte[] gerarRecibo(Recibo recibo);

    /** PDF do relatório por tipo de oferta: total de ofertas e despesas vinculadas a cada tipo. */
    byte[] gerarRelatorioTiposOferta(List<TipoOfertaResumo> resumo, LocalDate inicio, LocalDate fim);

    /** PDF do Demonstrativo de Fechamento: entradas, PIX/Dinheiro, 70%/30%, despesas e investimentos. */
    byte[] gerarDemonstrativoFechamento(DemonstrativoFechamento demonstrativo);
}
