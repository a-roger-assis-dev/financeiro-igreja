package com.igreja.financeiro.adapter.out.pdf;

import com.igreja.financeiro.domain.model.ConsultaMembro;
import com.igreja.financeiro.domain.model.DetalheOferta;
import com.igreja.financeiro.domain.model.Dizimo;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.CategoriaReceitaOrcamento;
import com.igreja.financeiro.domain.model.DetalheDespesa;
import com.igreja.financeiro.domain.model.Campanha;
import com.igreja.financeiro.domain.model.CategoriaPatrimonio;
import com.igreja.financeiro.domain.model.ItemPlanejamento;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.PlanejamentoOrcamento;
import com.igreja.financeiro.domain.model.Recibo;
import com.igreja.financeiro.domain.model.TipoOfertaResumo;
import com.igreja.financeiro.domain.model.TipoItemOrcamento;
import com.igreja.financeiro.domain.model.MovimentacaoReserva;
import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.TipoMovimentacao;
import com.igreja.financeiro.domain.model.TipoReservaInvestimento;
import com.igreja.financeiro.domain.model.Patrimonio;
import com.igreja.financeiro.domain.model.SituacaoPatrimonio;
import com.igreja.financeiro.domain.model.RelatorioMembro;
import com.igreja.financeiro.domain.model.TipoOferta;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RelatorioPdfAdapterTest {

    @Test
    void geraPdfValidoComLogoETabela() {
        RelatorioMembro linha = new RelatorioMembro(1L, "Maria Oliveira");
        linha.adicionarDizimo(new BigDecimal("200.00"));
        linha.adicionarDizimo(new BigDecimal("100.00"));
        linha.adicionarOferta(new BigDecimal("50.00"));

        var detalhe = new DetalheOferta(LocalDate.of(2026, 12, 6), TipoOferta.MISSIONARIA,
                "Maria Oliveira", "Membro", FormaPagamento.PIX, new BigDecimal("50.00"), "Família Silva", "Construção do templo");
        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioDizimosOfertas(
                List.of(linha), List.of(detalhe), LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertTrue(pdf.length > 5000, "PDF deve conter a logo e a tabela");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }

    @Test
    void geraPdfMesmoSemLinhas() {
        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioDizimosOfertas(
                List.of(), List.of(), null, null);
        assertEquals("%PDF", new String(pdf, 0, 4));
    }
    @Test
    void geraPdfRelatorioMembrosComLogo() {
        Membro membro = new Membro(1L, "Maria Oliveira", "maria@email.com", "52998224725", "(11) 99999-0001");
        membro.setDataNascimento(LocalDate.of(1990, 5, 20));

        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioMembros(List.of(membro));

        assertTrue(pdf.length > 5000, "PDF deve conter a logo e a tabela de membros");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }
    @Test
    void geraPdfMembrosComDestaqueAniversarioUltimaSemana() {
        Membro recente = new Membro(1L, "Maria Oliveira", "maria@email.com", "52998224725", "(11) 99999-0001");
        recente.setDataNascimento(LocalDate.now().minusDays(3).withYear(1990));
        Membro antigo = new Membro(2L, "Jose Santos", "jose@email.com", "39053344705", "(11) 98888-0002");
        antigo.setDataNascimento(LocalDate.now().minusMonths(2).withYear(1985));
        // Aniversário de casamento na última semana também deve destacar a linha
        Membro casamentoRecente = new Membro(3L, "Ana Casamento", "ana.cas@email.com", "11144477735", "(11) 97777-0003");
        casamentoRecente.setDataNascimento(LocalDate.of(1992, 3, 10));
        casamentoRecente.setDataCasamento(LocalDate.now().minusDays(2).withYear(2015));

        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioMembros(List.of(recente, antigo, casamentoRecente));

        assertTrue(pdf.length > 5000, "PDF deve gerar com o destaque de aniversário na última semana");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }

    @Test
    void geraPdfRelatorioDespesasComLogo() {
        var detalhe = new DetalheDespesa(LocalDate.of(2026, 12, 2), "Conta de energia",
                CategoriaDespesa.ENERGIA, FormaPagamento.PIX, new BigDecimal("150.00"), "Dezembro",
                LocalDate.of(2026, 12, 10), false, null, "Maria Oliveira", "Membro");

        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioDespesas(
                List.of(detalhe), LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), Boolean.FALSE);

        assertTrue(pdf.length > 5000, "PDF deve conter a logo e as tabelas de despesas");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }

    @Test
    void relatorioDespesasDestacaVencidaSomenteQuandoNaoPagaEVencida() throws Exception {
        var vencida = new DetalheDespesa(LocalDate.now().minusDays(10), "Conta de água",
                CategoriaDespesa.AGUA, FormaPagamento.PIX, new BigDecimal("80.00"), "Referente a novembro",
                LocalDate.now().minusDays(3), false, null, null, null);
        var paga = new DetalheDespesa(LocalDate.now().minusDays(20), "Internet",
                CategoriaDespesa.OUTRAS, FormaPagamento.PIX, new BigDecimal("120.00"), null,
                LocalDate.now().minusDays(15), true, LocalDate.now().minusDays(15), null, null);

        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioDespesas(List.of(vencida, paga),
                LocalDate.now().minusMonths(1), LocalDate.now(), Boolean.FALSE);

        var reader = new com.lowagie.text.pdf.PdfReader(pdf);
        String texto = new com.lowagie.text.pdf.parser.PdfTextExtractor(reader).getTextFromPage(1);
        reader.close();

        assertTrue(texto.contains("VENCIDA"), "Conta não paga e vencida deve destacar VENCIDA na observação");
        assertEquals(1, contarOcorrencias(texto, "VENCIDA"),
                "Conta paga (mesmo com vencimento no passado) não recebe o destaque");
    }

    private static int contarOcorrencias(String texto, String alvo) {
        int total = 0;
        int indice = texto.indexOf(alvo);
        while (indice >= 0) {
            total++;
            indice = texto.indexOf(alvo, indice + alvo.length());
        }
        return total;
    }

    @Test
    void geraPdfSomenteDizimosComLogo() {
        RelatorioMembro linha = new RelatorioMembro(1L, "Maria Oliveira");
        // dois dízimos do mesmo membro: um por linha no PDF, sem somar (Primeiro/Segundo Dízimo)
        linha.adicionarDizimo(new BigDecimal("200.00"), LocalDate.of(2026, 12, 4), FormaPagamento.PIX);
        linha.adicionarDizimo(new BigDecimal("100.00"), LocalDate.of(2026, 12, 8), FormaPagamento.DINHEIRO);

        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioDizimos(
                List.of(linha), LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertTrue(pdf.length > 5000, "PDF deve conter a logo e a tabela de dizimistas");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }
    @Test
    void geraPdfRelatorioPatrimonioComLogo() {
        Patrimonio bem = new Patrimonio(1L, "Teclado", CategoriaPatrimonio.INSTRUMENTOS_MUSICAIS, 2,
                new BigDecimal("3000.00"), LocalDate.of(2026, 1, 10), SituacaoPatrimonio.BOM,
                "Templo", "Ministerio de louvor", "PAT-001", null);

        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioPatrimonio(List.of(bem));

        assertTrue(pdf.length > 5000, "PDF deve conter a logo e a relacao de bens");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }
    @Test
    void geraPdfRelatorioReservasInvestimentosComLogo() {
        ReservaInvestimento conta = new ReservaInvestimento(1L, "Reserva emergencia",
                TipoReservaInvestimento.RESERVA, "Banco X", new BigDecimal("1000.00"),
                LocalDate.of(2026, 1, 1), true, null);
        conta.setTotalAportes(new BigDecimal("500.00"));
        conta.setTotalRendimentos(new BigDecimal("50.00"));
        conta.setTotalResgates(new BigDecimal("200.00"));
        var mov = new MovimentacaoReserva(1L, 1L, TipoMovimentacao.APORTE,
                new BigDecimal("500.00"), LocalDate.of(2026, 2, 1), "Aporte mensal");

        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioReservasInvestimentos(
                List.of(conta), List.of(mov));

        assertTrue(pdf.length > 5000, "PDF deve conter a logo, saldos e extrato");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }
    @Test
    void geraPdfRelatorioPlanejamentoComLogo() {
        var planejamento = new PlanejamentoOrcamento(1L, 2026, "Orcamento 2026", null);
        var item = new ItemPlanejamento(1L, 1L, TipoItemOrcamento.RECEITA, CategoriaReceitaOrcamento.DIZIMOS,
                null, "Dizimos dos membros", new BigDecimal("10000.00"), null, null);
        item.setValorRealizado(new BigDecimal("2500.00"));

        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioPlanejamento(planejamento, List.of(item));

        assertTrue(pdf.length > 5000, "PDF deve conter a logo e o previsto x realizado");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }
    @Test
    void geraPdfSomenteOfertasComLogo() {
        var detalhe = new DetalheOferta(LocalDate.of(2026, 12, 6), TipoOferta.MISSIONARIA,
                "Maria Oliveira", "Membro", FormaPagamento.PIX, new BigDecimal("80.00"), null, "Construção do templo");

        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioOfertas(
                List.of(detalhe), LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), null);

        assertTrue(pdf.length > 5000, "PDF deve conter a logo, resumo por destino e detalhe");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }
    @Test
    void geraPdfCampanhasEIndividualComLogo() {
        Campanha campanha = new Campanha(1L, "Construcao do templo", null, new BigDecimal("50000.00"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), null);
        campanha.setTotalArrecadado(new BigDecimal("12500.00"));
        var detalhe = new DetalheOferta(LocalDate.of(2026, 12, 6), TipoOferta.MISSIONARIA,
                "Maria Oliveira", "Membro", FormaPagamento.PIX, new BigDecimal("80.00"), null, campanha.getNome());

        byte[] todas = new RelatorioPdfAdapter().gerarRelatorioCampanhas(List.of(campanha));
        assertEquals("%PDF", new String(todas, 0, 4));
        assertTrue(todas.length > 5000);

        byte[] individual = new RelatorioPdfAdapter().gerarRelatorioCampanha(campanha, List.of(detalhe));
        assertEquals("%PDF", new String(individual, 0, 4));
        assertTrue(individual.length > 5000);
    }
    @Test
    void geraPdfConsultaPorMembroComLogo() {
        Membro maria = new Membro(1L, "Maria Oliveira", "m@email.com", "52998224725", "11999990001");
        var dizimo = new Dizimo(1L, 1L, new BigDecimal("200.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 1), null);
        var oferta = new DetalheOferta(LocalDate.of(2026, 12, 6), TipoOferta.MISSIONARIA,
                "Maria Oliveira", "Membro", FormaPagamento.PIX, new BigDecimal("80.00"), null, null);
        var despesa = new DetalheDespesa(LocalDate.of(2026, 12, 4), "Internet",
                CategoriaDespesa.OUTRAS, FormaPagamento.PIX, new BigDecimal("99.90"), null,
                LocalDate.of(2026, 12, 4), true, LocalDate.of(2026, 12, 4), "Maria Oliveira", "Membro");

        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioConsultaMembro(
                new ConsultaMembro(maria, List.of(dizimo), List.of(oferta), List.of(despesa), LocalDate.of(2026,12,1), LocalDate.of(2026, 12,31)));

        assertTrue(pdf.length > 5000, "PDF deve conter a logo, o resumo e os tres detalhes");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }
    @Test
    void geraPdfConsultaHistoricoDeTodosOsMembrosComLogo() {
        Membro maria = new Membro(1L, "Maria Oliveira", "m@email.com", "52998224725", "11999990001");
        Membro ana = new Membro(2L, "Ana Souza", "a@email.com", "39053344705", "11988880002");
        var dizimoMaria = new Dizimo(1L, 1L, new BigDecimal("200.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 1), null);
        var dizimoAna = new Dizimo(2L, 2L, new BigDecimal("50.00"), FormaPagamento.DINHEIRO, LocalDate.of(2026, 12, 9), null);
        var oferta = new DetalheOferta(LocalDate.of(2026, 12, 6), TipoOferta.MISSIONARIA,
                "Maria Oliveira", "Membro", FormaPagamento.PIX, new BigDecimal("80.00"), null, null);
        var despesa = new DetalheDespesa(LocalDate.of(2026, 12, 4), "Internet",
                CategoriaDespesa.OUTRAS, FormaPagamento.PIX, new BigDecimal("99.90"), null,
                LocalDate.of(2026, 12, 4), true, LocalDate.of(2026, 12, 4), "Maria Oliveira", "Membro");

        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioConsultaTodosMembros(
                List.of(new ConsultaMembro(ana, List.of(dizimoAna), List.of(), List.of(), null, null),
                        new ConsultaMembro(maria, List.of(dizimoMaria), List.of(oferta), List.of(despesa), null, null)),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertTrue(pdf.length > 5000, "PDF deve conter a logo, o resumo por membro e os detalhes");
        assertEquals("%PDF", new String(pdf, 0, 4));

        byte[] vazio = new RelatorioPdfAdapter().gerarRelatorioConsultaTodosMembros(
                List.of(), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
        assertEquals("%PDF", new String(vazio, 0, 4));
        assertTrue(vazio.length > 1000, "PDF vazio deve conter a logo e o titulo");
    }
    @Test
    void geraPdfDemonstrativoFechamentoComLogoECores() {
        ReservaInvestimento investimento = new ReservaInvestimento(1L, "CDB Banco X",
                TipoReservaInvestimento.INVESTIMENTO, "Banco X", new BigDecimal("1000.00"),
                LocalDate.of(2026, 1, 1), true, null);
        var demonstrativo = new com.igreja.financeiro.domain.model.DemonstrativoFechamento(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                new BigDecimal("1000.00"), new BigDecimal("600.00"), new BigDecimal("400.00"),
                new BigDecimal("700.00"), new BigDecimal("300.00"), new BigDecimal("700.00"),
                new BigDecimal("120.00"), new BigDecimal("180.00"), new BigDecimal("300.00"),
                List.of(investimento));

        byte[] pdf = new RelatorioPdfAdapter().gerarDemonstrativoFechamento(demonstrativo);

        assertTrue(pdf.length > 5000, "PDF deve conter logo, tabela colorida e investimentos");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }
    @Test
    void geraPdfDoReciboDePagamentoComLogo() {
        Recibo recibo = new Recibo(1L, new BigDecimal("150.00"), "cento e cinquenta reais",
                "Compra de material de limpeza", LocalDate.of(2026, 12, 15),
                "Maria Oliveira", "12.345.678-9", "529.982.247-25");

        byte[] pdf = new RelatorioPdfAdapter().gerarRecibo(recibo);

        assertTrue(pdf.length > 5000, "PDF do recibo deve conter a logo e o formulario");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }
    @Test
    void geraPdfRelatorioPorTipoDeOfertaComLogo() {
        var detalheOferta = new DetalheOferta(LocalDate.of(2026, 12, 6), TipoOferta.MISSIONARIA,
                "Maria Oliveira", "Membro", FormaPagamento.PIX, new BigDecimal("200.00"), null, null);
        var detalheDespesa = new DetalheDespesa(LocalDate.of(2026, 12, 10), "Material de limpeza",
                CategoriaDespesa.LIMPEZA_TEMPLO, FormaPagamento.PIX, new BigDecimal("80.00"), null,
                LocalDate.of(2026, 12, 10), true, LocalDate.of(2026, 12, 10), null, null);
        var resumo = new TipoOfertaResumo(TipoOferta.MISSIONARIA,
                new BigDecimal("200.00"), 1, new BigDecimal("200.00"), BigDecimal.ZERO,
                new BigDecimal("80.00"), 1, List.of(detalheOferta), List.of(detalheDespesa));

        byte[] pdf = new RelatorioPdfAdapter().gerarRelatorioTiposOferta(
                List.of(resumo), LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertTrue(pdf.length > 5000, "PDF deve conter a logo, o resumo por tipo e os detalhes");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }
}
