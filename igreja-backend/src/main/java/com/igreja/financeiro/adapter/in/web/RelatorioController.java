package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.domain.model.CategoriaPatrimonio;
import com.igreja.financeiro.domain.model.DetalheDespesa;
import com.igreja.financeiro.domain.model.DetalheOferta;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.Campanha;
import com.igreja.financeiro.domain.model.ConsultaMembro;
import com.igreja.financeiro.domain.model.DemonstrativoFechamento;
import com.igreja.financeiro.domain.model.ItemPlanejamento;
import com.igreja.financeiro.domain.model.MovimentacaoReserva;
import com.igreja.financeiro.domain.model.Patrimonio;
import com.igreja.financeiro.domain.model.PlanejamentoOrcamento;
import com.igreja.financeiro.domain.model.RelatorioMembro;
import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.SituacaoPatrimonio;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.model.TipoOfertaResumo;
import com.igreja.financeiro.domain.model.TipoReservaInvestimento;
import com.igreja.financeiro.domain.port.in.CampanhaUseCase;
import com.igreja.financeiro.domain.port.in.DemonstrativoFechamentoUseCase;
import com.igreja.financeiro.domain.port.in.MembroUseCase;
import com.igreja.financeiro.domain.port.in.OfertaUseCase;
import com.igreja.financeiro.domain.port.in.PatrimonioUseCase;
import com.igreja.financeiro.domain.port.in.PlanejamentoUseCase;
import com.igreja.financeiro.domain.port.in.ReservaInvestimentoUseCase;
import com.igreja.financeiro.domain.port.in.RelatorioUseCase;
import com.igreja.financeiro.domain.port.out.GeradorRelatorioPdfPort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioUseCase relatorioUseCase;
    private final PatrimonioUseCase patrimonioUseCase;
    private final ReservaInvestimentoUseCase reservaInvestimentoUseCase;
    private final PlanejamentoUseCase planejamentoUseCase;
    private final CampanhaUseCase campanhaUseCase;
    private final OfertaUseCase ofertaUseCase;
    private final MembroUseCase membroUseCase;
    private final DemonstrativoFechamentoUseCase demonstrativoFechamentoUseCase;
    private final GeradorRelatorioPdfPort geradorPdf;

    public RelatorioController(RelatorioUseCase relatorioUseCase, PatrimonioUseCase patrimonioUseCase,
                               ReservaInvestimentoUseCase reservaInvestimentoUseCase,
                               PlanejamentoUseCase planejamentoUseCase,
                               CampanhaUseCase campanhaUseCase, OfertaUseCase ofertaUseCase,
                               MembroUseCase membroUseCase,
                               DemonstrativoFechamentoUseCase demonstrativoFechamentoUseCase,
                               GeradorRelatorioPdfPort geradorPdf) {
        this.relatorioUseCase = relatorioUseCase;
        this.patrimonioUseCase = patrimonioUseCase;
        this.reservaInvestimentoUseCase = reservaInvestimentoUseCase;
        this.planejamentoUseCase = planejamentoUseCase;
        this.campanhaUseCase = campanhaUseCase;
        this.ofertaUseCase = ofertaUseCase;
        this.membroUseCase = membroUseCase;
        this.demonstrativoFechamentoUseCase = demonstrativoFechamentoUseCase;
        this.geradorPdf = geradorPdf;
    }

    /** PDF de dízimos e ofertas por membro no período (?inicio=&fim= opcionais). */
    @GetMapping("/dizimos-ofertas/pdf")
    public ResponseEntity<byte[]> gerarPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        List<RelatorioMembro> linhas = relatorioUseCase.gerarDizimosOfertasPorMembro(inicio, fim);
        List<DetalheOferta> detalhesOfertas = relatorioUseCase.detalharOfertas(inicio, fim, null, null, null, null, null);
        byte[] pdf = geradorPdf.gerarRelatorioDizimosOfertas(linhas, detalhesOfertas, inicio, fim);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-dizimos-ofertas.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** PDF com a relação de membros cadastrados (logo + nome Assembleia de Deus PSV). */
    @GetMapping("/membros/pdf")
    public ResponseEntity<byte[]> gerarPdfMembros() {
        List<Membro> membros = relatorioUseCase.listarMembrosParaRelatorio();
        byte[] pdf = geradorPdf.gerarRelatorioMembros(membros);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-membros.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** PDF de despesas no período: totais por categoria + detalhe (logo + Assembleia de Deus PSV). */
    @GetMapping("/despesas/pdf")
    public ResponseEntity<byte[]> gerarPdfDespesas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) Boolean paga,
            @RequestParam(required = false) FormaPagamento formaPagamento) {
        List<DetalheDespesa> despesas = relatorioUseCase.detalharDespesas(inicio, fim, paga, formaPagamento);
        byte[] pdf = geradorPdf.gerarRelatorioDespesas(despesas, inicio, fim, paga);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-despesas.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** PDF somente de dízimos por dizimista no período (logo + Assembleia de Deus PSV). */
    @GetMapping("/dizimos/pdf")
    public ResponseEntity<byte[]> gerarPdfDizimos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) Long membroId,
            @RequestParam(required = false) FormaPagamento formaPagamento) {
        List<RelatorioMembro> linhas = relatorioUseCase.gerarDizimosPorMembro(inicio, fim, membroId, formaPagamento);
        byte[] pdf = geradorPdf.gerarRelatorioDizimos(linhas, inicio, fim);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-dizimos.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** PDF do patrimônio (logo + Assembleia de Deus PSV), com os mesmos filtros da tela. */
    @GetMapping("/patrimonio/pdf")
    public ResponseEntity<byte[]> gerarPdfPatrimonio(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) CategoriaPatrimonio categoria,
            @RequestParam(required = false) SituacaoPatrimonio situacao) {
        List<Patrimonio> bens = patrimonioUseCase.listar(busca, categoria, situacao);
        byte[] pdf = geradorPdf.gerarRelatorioPatrimonio(bens);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-patrimonio.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** PDF de reservas e investimentos: saldos por tipo/conta + extrato (logo + Assembleia de Deus PSV). */
    @GetMapping("/reservas-investimentos/pdf")
    public ResponseEntity<byte[]> gerarPdfReservasInvestimentos(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) TipoReservaInvestimento tipo) {
        List<ReservaInvestimento> contas = reservaInvestimentoUseCase.listar(busca, tipo);
        List<MovimentacaoReserva> movimentos = contas.stream()
                .flatMap(conta -> reservaInvestimentoUseCase.listarMovimentacoes(conta.getId()).stream())
                .toList();
        byte[] pdf = geradorPdf.gerarRelatorioReservasInvestimentos(contas, movimentos);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-reservas-investimentos.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** PDF do planejamento orçamentário: previsto x realizado por item (logo + Assembleia de Deus PSV). */
    @GetMapping("/planejamento/{planejamentoId}/pdf")
    public ResponseEntity<byte[]> gerarPdfPlanejamento(@PathVariable Long planejamentoId) {
        PlanejamentoOrcamento planejamento = planejamentoUseCase.buscarPorId(planejamentoId);
        List<ItemPlanejamento> itens = planejamentoUseCase.listarItens(planejamentoId);
        byte[] pdf = geradorPdf.gerarRelatorioPlanejamento(planejamento, itens);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-planejamento-orcamentario.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** PDF somente de ofertas, com os filtros da tela de Ofertas (período, tipo e membro). */
    @GetMapping("/ofertas/pdf")
    public ResponseEntity<byte[]> gerarPdfOfertas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) TipoOferta tipo,
            @RequestParam(required = false) Long membroId,
            @RequestParam(required = false) Long campanhaId,
            @RequestParam(required = false) Boolean semCampanha,
            @RequestParam(required = false) FormaPagamento formaPagamento) {
        List<DetalheOferta> ofertas = relatorioUseCase.detalharOfertas(inicio, fim, tipo, membroId, campanhaId, semCampanha, formaPagamento);
        byte[] pdf = geradorPdf.gerarRelatorioOfertas(ofertas, inicio, fim, tipo);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-ofertas.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** PDF da consulta histórico do membro: tudo vinculado a ele no período (?inicio=&fim= opcionais). */
    @GetMapping("/membros/{membroId}/consulta/pdf")
    public ResponseEntity<byte[]> gerarPdfConsultaMembro(
            @PathVariable Long membroId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        ConsultaMembro consulta = relatorioUseCase.consultarPorMembro(membroId, inicio, fim);
        byte[] pdf = geradorPdf.gerarRelatorioConsultaMembro(consulta);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("consulta-membro-" + membroId + ".pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** PDF da consulta histórico de todos os membros no período (?inicio=&fim= opcionais). */
    @GetMapping("/membros/consulta/pdf")
    public ResponseEntity<byte[]> gerarPdfConsultaTodosMembros(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        List<ConsultaMembro> consultas = relatorioUseCase.consultarTodosMembros(inicio, fim);
        byte[] pdf = geradorPdf.gerarRelatorioConsultaTodosMembros(consultas, inicio, fim);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("consulta-historico-todos-os-membros.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** PDF do relatório por tipo de oferta: total de ofertas e despesas vinculadas a cada tipo. */
    @GetMapping("/tipos-oferta/pdf")
    public ResponseEntity<byte[]> gerarPdfTiposOferta(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        List<TipoOfertaResumo> resumo = relatorioUseCase.gerarRelatorioTiposOferta(inicio, fim);
        byte[] pdf = geradorPdf.gerarRelatorioTiposOferta(resumo, inicio, fim);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-tipos-oferta.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** Demonstrativo de Fechamento (entradas, PIX/Dinheiro, 70%/30%, despesas e investimentos). */
    @GetMapping("/fechamento/pdf")
    public ResponseEntity<byte[]> gerarPdfDemonstrativoFechamento(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        DemonstrativoFechamento demonstrativo = demonstrativoFechamentoUseCase.gerar(inicio, fim);
        byte[] pdf = geradorPdf.gerarDemonstrativoFechamento(demonstrativo);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("demonstrativo-fechamento.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** PDF de todas as campanhas: meta x arrecadado (logo + Assembleia de Deus PSV). */
    @GetMapping("/campanhas/pdf")
    public ResponseEntity<byte[]> gerarPdfCampanhas() {
        List<Campanha> campanhas = campanhaUseCase.listar();
        byte[] pdf = geradorPdf.gerarRelatorioCampanhas(campanhas);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-campanhas.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    /** PDF de uma campanha: progresso da meta + ofertas recebidas em detalhe. */
    @GetMapping("/campanhas/{campanhaId}/pdf")
    public ResponseEntity<byte[]> gerarPdfCampanha(@PathVariable Long campanhaId) {
        Campanha campanha = campanhaUseCase.buscarPorId(campanhaId);
        List<DetalheOferta> ofertas = ofertaUseCase.listarPorCampanha(campanhaId).stream()
                .map(oferta -> {
                    String nome = oferta.getMembroId() == null ? "Anônima / visitante"
                            : membroUseCase.buscarPorId(oferta.getMembroId()).getNome();
                    String cargo = null;
                    if (oferta.getMembroId() != null) {
                        var cargoMembro = membroUseCase.buscarPorId(oferta.getMembroId()).getCargo();
                        cargo = cargoMembro == null ? null : cargoMembro.getDescricao();
                    }
                    return new DetalheOferta(oferta.getData(), oferta.getTipo(), nome, cargo,
                            oferta.getFormaPagamento(), oferta.getValor(), oferta.getObservacao(),
                            campanha.getNome());
                })
                .toList();
        byte[] pdf = geradorPdf.gerarRelatorioCampanha(campanha, ofertas);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-campanha.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}
