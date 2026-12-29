package com.igreja.financeiro.adapter.out.pdf;

import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.Campanha;
import com.igreja.financeiro.domain.model.ConsultaMembro;
import com.igreja.financeiro.domain.model.Dizimo;
import com.igreja.financeiro.domain.model.CategoriaPatrimonio;
import com.igreja.financeiro.domain.model.DemonstrativoFechamento;
import com.igreja.financeiro.domain.model.DetalheDespesa;
import com.igreja.financeiro.domain.model.DetalheOferta;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.ItemPlanejamento;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.MovimentacaoReserva;
import com.igreja.financeiro.domain.model.PlanejamentoOrcamento;
import com.igreja.financeiro.domain.model.TipoItemOrcamento;
import com.igreja.financeiro.domain.model.Patrimonio;
import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.TipoReservaInvestimento;
import com.igreja.financeiro.domain.model.Recibo;
import com.igreja.financeiro.domain.model.RelatorioMembro;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.model.TipoOfertaResumo;
import com.igreja.financeiro.domain.port.out.GeradorRelatorioPdfPort;
import com.lowagie.text.Document;
import com.lowagie.text.Chunk;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** Adapter de saída: gera o PDF do relatório (OpenPDF) com o logotipo da igreja. */
@Component
public class RelatorioPdfAdapter implements GeradorRelatorioPdfPort {

    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private static final Font FONTE_TITULO = new Font(Font.HELVETICA, 16, Font.BOLD);
    private static final Font FONTE_SUBTITULO = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
    private static final Font FONTE_CABECALHO = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
    private static final Font FONTE_NORMAL = new Font(Font.HELVETICA, 9, Font.NORMAL);
    private static final Font FONTE_DESTAQUE = new Font(Font.HELVETICA, 9, Font.BOLD);
    private static final Font FONTE_TOTAL = new Font(Font.HELVETICA, 9, Font.BOLD);
    private static final Font FONTE_RESUMO = new Font(Font.HELVETICA, 11, Font.BOLD);
    private static final Font FONTE_SECAO = new Font(Font.HELVETICA, 13, Font.BOLD);
    /** Conta não paga e vencida: "VENCIDA" em vermelho no campo Observação. */
    private static final Font FONTE_VENCIDA = new Font(Font.HELVETICA, 9, Font.BOLD, Color.RED);

    private static final Color COR_CABECALHO = new Color(0x1F, 0x29, 0x37);
    private static final Color COR_TOTAL = new Color(0xDB, 0xEA, 0xFE);
    private static final Color COR_DESTAQUE_ANIVERSARIO = new Color(0xD1, 0xFA, 0xE5);

    // Cores do Demonstrativo de Fechamento (mesma lógica visual da planilha da igreja)
    private static final Color COR_FECHAMENTO_VERDE = new Color(0x92, 0xD0, 0x50);
    private static final Color COR_FECHAMENTO_AZUL = new Color(0x5B, 0x9B, 0xD5);
    private static final Color COR_FECHAMENTO_ROSA = new Color(0xF4, 0x9C, 0xB0);
    private static final Color COR_FECHAMENTO_AMARELO = new Color(0xFF, 0xD9, 0x66);

    @Override
    public byte[] gerarRelatorioDizimosOfertas(List<RelatorioMembro> linhas,
                                               List<DetalheOferta> detalhesOfertas,
                                               LocalDate inicio, LocalDate fim) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            adicionarTitulo(document, inicio, fim);
            adicionarTabela(document, linhas);
            adicionarDetalheOfertas(document, detalhesOfertas);
            adicionarOfertasPorCampanha(document, detalhesOfertas);
            adicionarResumo(document, linhas);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF: " + e.getMessage(), e);
        }
    }

    @Override
    public byte[] gerarRelatorioMembros(List<Membro> membros) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            adicionarTituloMembros(document, membros.size());
            adicionarTabelaMembros(document, membros);

            Paragraph total = new Paragraph(
                    "Total de membros cadastrados: " + membros.size(), FONTE_RESUMO);
            total.setSpacingBefore(14);
            document.add(total);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF de membros: " + e.getMessage(), e);
        }
    }

    private void adicionarTituloMembros(Document document, int totalMembros) {
        Paragraph igreja = new Paragraph("ASSEMBLEIA DE DEUS PSV", FONTE_TITULO);
        igreja.setAlignment(Element.ALIGN_CENTER);
        igreja.setSpacingBefore(10);
        igreja.setSpacingAfter(4);
        document.add(igreja);

        Paragraph titulo = new Paragraph("Relatório de Membros", FONTE_SECAO);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(4);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph(
                "Total de membros: " + totalMembros
                        + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT), FONTE_SUBTITULO);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(14);
        document.add(subtitulo);
    }

    private void adicionarTabelaMembros(Document document, List<Membro> membros) {
        PdfPTable tabela = new PdfPTable(new float[]{1.35f, 0.9f, 1.2f, 1.15f, 1f, 1.15f, 1.15f, 0.8f});
        tabela.setWidthPercentage(100);

        String[] colunas = {"Nome", "Cargo", "E-mail", "CPF", "Telefone", "Aniversário", "Casamento", "Idade"};
        for (int i = 0; i < colunas.length; i++) {
            // "Aniversário"/"Casamento" usam fonte menor para caber na coluna sem quebrar
            Font fonte = ("Aniversário".equals(colunas[i]) || "Casamento".equals(colunas[i]))
                    ? new Font(Font.HELVETICA, 8, Font.BOLD, Color.WHITE) : FONTE_CABECALHO;
            tabela.addCell(cabecalho(colunas[i], fonte));
        }

        if (membros == null || membros.isEmpty()) {
            PdfPCell vazia = new PdfPCell(new Phrase("Nenhum membro cadastrado.", FONTE_NORMAL));
            vazia.setColspan(8);
            vazia.setPadding(6);
            tabela.addCell(vazia);
        } else {
            int aniversariantesUltimaSemana = 0;
            for (Membro membro : membros) {
                boolean destaqueNascimento = aniversariouNaUltimaSemana(membro.getDataNascimento());
                boolean destaqueCasamento = aniversariouNaUltimaSemana(membro.getDataCasamento());
                boolean destaque = destaqueNascimento || destaqueCasamento;
                if (destaque) {
                    aniversariantesUltimaSemana++;
                }
                Font fonte = destaque ? FONTE_DESTAQUE : FONTE_NORMAL;
                String aniversario = membro.getDataNascimento() == null
                        ? "—" : membro.getDataNascimento().format(DATA_FMT) + (destaqueNascimento ? " *" : "");
                String casamento = membro.getDataCasamento() == null
                        ? "—" : membro.getDataCasamento().format(DATA_FMT) + (destaqueCasamento ? " *" : "");
                List<PdfPCell> linha = List.of(
                        celula(valorOuTraco(membro.getNome()), Element.ALIGN_LEFT, fonte),
                        celula(membro.getCargo() == null ? "Membro" : membro.getCargo().getDescricao(),
                                Element.ALIGN_LEFT, fonte),
                        celula(valorOuTraco(membro.getEmail()), Element.ALIGN_LEFT, fonte),
                        celula(formatarCpf(membro.getCpf()), Element.ALIGN_CENTER, fonte),
                        celula(valorOuTraco(membro.getTelefone()), Element.ALIGN_CENTER, fonte),
                        celula(aniversario, Element.ALIGN_CENTER, fonte),
                        celula(casamento, Element.ALIGN_CENTER, fonte),
                        celula(idade(membro), Element.ALIGN_CENTER, fonte));
                for (PdfPCell celula : linha) {
                    if (destaque) {
                        celula.setBackgroundColor(COR_DESTAQUE_ANIVERSARIO);
                    }
                    tabela.addCell(celula);
                }
            }
            document.add(tabela);
            if (aniversariantesUltimaSemana > 0) {
                Paragraph legenda = new Paragraph(
                        "* Aniversário (nascimento ou casamento) na última semana: " + aniversariantesUltimaSemana
                                + " membro(s) destacado(s) nesta relação.",
                        FONTE_SUBTITULO);
                legenda.setSpacingBefore(8);
                document.add(legenda);
            }
            return;
        }

        document.add(tabela);
    }

    /** Verdadeiro se o aniversário (nascimento ou casamento) caiu nos últimos 7 dias, incluindo hoje. */
    private boolean aniversariouNaUltimaSemana(LocalDate dataAniversario) {
        if (dataAniversario == null) {
            return false;
        }
        LocalDate hoje = LocalDate.now();
        LocalDate desteAno;
        try {
            desteAno = hoje.withMonth(dataAniversario.getMonthValue())
                    .withDayOfMonth(dataAniversario.getDayOfMonth());
        } catch (java.time.DateTimeException e) {
            // 29/02 em ano não bissexto é comemorado em 28/02
            desteAno = hoje.withMonth(2).withDayOfMonth(28);
        }
        LocalDate ultimoAniversario = desteAno.isAfter(hoje) ? desteAno.minusYears(1) : desteAno;
        return !ultimoAniversario.isBefore(hoje.minusDays(7));
    }

    private String idade(Membro membro) {
        if (membro.getDataNascimento() == null) {
            return "—";
        }
        return Period.between(membro.getDataNascimento(), LocalDate.now()).getYears() + " anos";
    }

    private String formatarCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            return "—";
        }
        String digitos = cpf.replaceAll("\\D", "");
        if (digitos.length() == 11) {
            return digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "."
                    + digitos.substring(6, 9) + "-" + digitos.substring(9);
        }
        return cpf;
    }

    private String valorOuTraco(String valor) {
        return valor == null || valor.isBlank() ? "—" : valor;
    }

    @Override
    public byte[] gerarRelatorioDespesas(List<DetalheDespesa> despesas, LocalDate inicio, LocalDate fim, Boolean paga) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            adicionarTituloDespesas(document, despesas, inicio, fim, paga);
            adicionarResumoDespesasPorCategoria(document, despesas);
            adicionarDetalheDespesas(document, despesas);

            BigDecimal total = despesas.stream().map(DetalheDespesa::valor)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Paragraph totalParagraph = new Paragraph(
                    "Total de despesas: " + moeda(total)
                            + " (" + despesas.size() + " lançamento(s))", FONTE_RESUMO);
            totalParagraph.setSpacingBefore(14);
            document.add(totalParagraph);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF de despesas: " + e.getMessage(), e);
        }
    }

    private void adicionarTituloDespesas(Document document, List<DetalheDespesa> despesas,
                                         LocalDate inicio, LocalDate fim, Boolean paga) {
        Paragraph igreja = new Paragraph("ASSEMBLEIA DE DEUS PSV", FONTE_TITULO);
        igreja.setAlignment(Element.ALIGN_CENTER);
        igreja.setSpacingBefore(10);
        igreja.setSpacingAfter(4);
        document.add(igreja);

        Paragraph titulo = new Paragraph("Relatório de Despesas", FONTE_SECAO);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(4);
        document.add(titulo);

        String periodo = (inicio == null && fim == null)
                ? "Período: todo o período"
                : "Período: " + (inicio == null ? "…" : inicio.format(DATA_FMT))
                        + " a " + (fim == null ? "…" : fim.format(DATA_FMT));
        String situacao = paga == null ? "" : (paga ? "   |   Situação: Pagas" : "   |   Situação: Não pagas");
        Paragraph subtitulo = new Paragraph(
                periodo + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT)
                        + "   |   Lançamentos: " + despesas.size() + situacao, FONTE_SUBTITULO);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(14);
        document.add(subtitulo);
    }

    private Map<CategoriaDespesa, List<DetalheDespesa>> agruparDespesasPorCategoria(List<DetalheDespesa> despesas) {
        Map<CategoriaDespesa, List<DetalheDespesa>> porCategoria = new EnumMap<>(CategoriaDespesa.class);
        if (despesas != null) {
            for (DetalheDespesa despesa : despesas) {
                porCategoria.computeIfAbsent(despesa.categoria(), c -> new java.util.ArrayList<>()).add(despesa);
            }
        }
        return porCategoria;
    }

    private void adicionarResumoDespesasPorCategoria(Document document, List<DetalheDespesa> despesas) {
        Paragraph titulo = new Paragraph("Despesas por Categoria", FONTE_SECAO);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        PdfPTable tabela = new PdfPTable(new float[]{3.4f, 1.6f, 1.2f, 2f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Categoria", "Moeda", "Qtd. Despesas", "Total"}) {
            tabela.addCell(cabecalho(coluna));
        }

        Map<CategoriaDespesa, List<DetalheDespesa>> porCategoria = agruparDespesasPorCategoria(despesas);
        BigDecimal totalGeral = BigDecimal.ZERO;
        long totalQtd = 0;

        if (porCategoria.isEmpty()) {
            PdfPCell vazia = new PdfPCell(new Phrase("Nenhuma despesa no período.", FONTE_NORMAL));
            vazia.setColspan(4);
            vazia.setPadding(6);
            tabela.addCell(vazia);
        }

        for (CategoriaDespesa categoria : CategoriaDespesa.values()) {
            List<DetalheDespesa> grupo = porCategoria.get(categoria);
            if (grupo == null || grupo.isEmpty()) {
                continue;
            }
            BigDecimal subtotal = grupo.stream().map(DetalheDespesa::valor)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            tabela.addCell(celula(categoria.getDescricao(), Element.ALIGN_LEFT, FONTE_NORMAL));
            tabela.addCell(celula(moedasDescricao(grupo.stream().map(DetalheDespesa::formaPagamento).toList()),
                    Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(String.valueOf(grupo.size()), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(subtotal), Element.ALIGN_RIGHT, FONTE_NORMAL));
            totalGeral = totalGeral.add(subtotal);
            totalQtd += grupo.size();
        }

        tabela.addCell(total("Totais", Element.ALIGN_LEFT));
        tabela.addCell(total("", Element.ALIGN_LEFT));
        tabela.addCell(total(String.valueOf(totalQtd), Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(totalGeral), Element.ALIGN_RIGHT));

        document.add(tabela);
    }

    /** Detalhe despesa a despesa, agrupado por categoria, com subtotal por categoria. */
    private void adicionarDetalheDespesas(Document document, List<DetalheDespesa> despesas) {
        Paragraph titulo = new Paragraph("Detalhe das Despesas", FONTE_SECAO);
        titulo.setSpacingBefore(18);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        if (despesas == null || despesas.isEmpty()) {
            document.add(new Paragraph("Nenhuma despesa no período.", FONTE_NORMAL));
            return;
        }

        PdfPTable tabela = new PdfPTable(new float[]{1.05f, 1.35f, 1.1f, 0.95f, 1.05f, 0.85f, 1.15f, 1.1f, 1.3f});
        tabela.setWidthPercentage(100);
        String[] colunasDespesas = {"Data", "Descrição", "Categoria", "Forma", "Vencimento", "Situação", "Membro", "Valor", "Observação"};
        for (String coluna : colunasDespesas) {
            // "Vencimento"/"Situação" em fonte menor para não quebrarem na coluna
            Font fonte = ("Vencimento".equals(coluna) || "Situação".equals(coluna))
                    ? new Font(Font.HELVETICA, 8, Font.BOLD, Color.WHITE) : FONTE_CABECALHO;
            tabela.addCell(cabecalho(coluna, fonte));
        }

        Map<CategoriaDespesa, List<DetalheDespesa>> porCategoria = agruparDespesasPorCategoria(despesas);
        for (CategoriaDespesa categoria : CategoriaDespesa.values()) {
            List<DetalheDespesa> grupo = porCategoria.get(categoria);
            if (grupo == null || grupo.isEmpty()) {
                continue;
            }
            BigDecimal subtotal = BigDecimal.ZERO;
            for (DetalheDespesa despesa : grupo) {
                tabela.addCell(celula(despesa.data() == null ? "—" : despesa.data().format(DATA_FMT),
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(valorOuTraco(despesa.descricao()), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(categoria.getDescricao(), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(
                        despesa.formaPagamento() == FormaPagamento.DINHEIRO ? "Dinheiro" : "PIX",
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(
                        despesa.dataVencimento() == null ? "—" : despesa.dataVencimento().format(DATA_FMT),
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(despesa.paga() ? "Paga" : "Não paga", Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(valorOuTraco(nomeComCargo(despesa.membroNome(), despesa.cargo())), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(moeda(despesa.valor()), Element.ALIGN_RIGHT, FONTE_NORMAL));
                tabela.addCell(celulaObservacaoDespesa(despesa));
                subtotal = subtotal.add(despesa.valor() == null ? BigDecimal.ZERO : despesa.valor());
            }
            PdfPCell rotuloSubtotal = total(
                    "Subtotal — " + categoria.getDescricao() + " (" + grupo.size() + " despesa(s))",
                    Element.ALIGN_RIGHT);
            rotuloSubtotal.setColspan(7);
            tabela.addCell(rotuloSubtotal);
            tabela.addCell(total(moeda(subtotal), Element.ALIGN_RIGHT));
            tabela.addCell(total("", Element.ALIGN_LEFT));
        }

        document.add(tabela);
    }

    @Override
    public byte[] gerarRelatorioDizimos(List<RelatorioMembro> linhas, LocalDate inicio, LocalDate fim) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            adicionarTituloDizimos(document, linhas, inicio, fim);
            adicionarTabelaDizimos(document, linhas);

            BigDecimal total = linhas.stream().map(RelatorioMembro::getTotalDizimos)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            long quantidade = linhas.stream().mapToLong(RelatorioMembro::getQuantidadeDizimos).sum();
            Paragraph totalParagraph = new Paragraph(
                    "Total de dízimos: " + moeda(total)
                            + " (" + quantidade + " lançamento(s), " + linhas.size() + " dizimista(s))",
                    FONTE_RESUMO);
            totalParagraph.setSpacingBefore(14);
            document.add(totalParagraph);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF de dízimos: " + e.getMessage(), e);
        }
    }

    private void adicionarTituloDizimos(Document document, List<RelatorioMembro> linhas,
                                        LocalDate inicio, LocalDate fim) {
        Paragraph igreja = new Paragraph("ASSEMBLEIA DE DEUS PSV", FONTE_TITULO);
        igreja.setAlignment(Element.ALIGN_CENTER);
        igreja.setSpacingBefore(10);
        igreja.setSpacingAfter(4);
        document.add(igreja);

        Paragraph titulo = new Paragraph("Relatório de Dízimos", FONTE_SECAO);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(4);
        document.add(titulo);

        String periodo = (inicio == null && fim == null)
                ? "Período: todo o período"
                : "Período: " + (inicio == null ? "…" : inicio.format(DATA_FMT))
                        + " a " + (fim == null ? "…" : fim.format(DATA_FMT));
        Paragraph subtitulo = new Paragraph(
                periodo + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT)
                        + "   |   Dizimistas: " + linhas.size(), FONTE_SUBTITULO);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(14);
        document.add(subtitulo);
    }

    /** Rótulo ordinal do dízimo do membro no período: Primeiro, Segundo, ... Décimo, 11º, ... */
    private String ordinalDizimo(int indice) {
        String[] ordinais = {"Primeiro", "Segundo", "Terceiro", "Quarto", "Quinto",
                "Sexto", "Sétimo", "Oitavo", "Nono", "Décimo"};
        return indice < ordinais.length ? ordinais[indice] : (indice + 1) + "º";
    }

    /**
     * Data de entrega de UM lançamento na coluna "Data Entrega Dizimo": com um único dízimo
     * do membro no período, só a data; com vários, a data seguida do rótulo entre parênteses
     * em ordem crescente (ex.: "04/12/2026 (Primeiro Dízimo)").
     */
    private String dataEntregaFormatada(RelatorioMembro.LancamentoDizimo lancamento, int indice, int totalDoMembro) {
        String data = lancamento.data() == null ? "—" : lancamento.data().format(DATA_FMT);
        if (totalDoMembro <= 1) {
            return data;
        }
        return data + " (" + ordinalDizimo(indice) + " Dízimo)";
    }

    /** Linha individual do PDF somente de dízimos: um lançamento de dízimo, sem somar os do membro. */
    private record LinhaDizimoIndividual(RelatorioMembro membro,
                                         RelatorioMembro.LancamentoDizimo lancamento,
                                         int indiceDoMembro, int totalDoMembro) {
    }

    /**
     * Somente dízimos: uma linha por lançamento de dízimo (nunca soma os dízimos do mesmo membro).
     * Ordenação global por data de entrega; na coluna de data, o dízimo vem rotulado
     * (Primeiro Dízimo, Segundo Dízimo, ...) quando o membro entregou mais de um no período.
     * O valor de cada linha aparece apenas na coluna da sua modalidade (PIX ou Dinheiro).
     */
    private void adicionarTabelaDizimos(Document document, List<RelatorioMembro> linhas) {
        PdfPTable tabela = new PdfPTable(new float[]{1.25f, 2.35f, 2.4f, 1.45f, 1.45f});
        tabela.setWidthPercentage(100);

        for (String coluna : new String[]{"Ident. no Ministério", "Dizimista", "Data Entrega Dizimo", "PIX", "Dinheiro"}) {
            tabela.addCell(cabecalho(coluna));
        }

        BigDecimal somaPix = BigDecimal.ZERO;
        BigDecimal somaDinheiro = BigDecimal.ZERO;

        List<LinhaDizimoIndividual> itens = new ArrayList<>();
        if (linhas != null) {
            for (RelatorioMembro linha : linhas) {
                List<RelatorioMembro.LancamentoDizimo> lancamentos = linha.getLancamentosDizimos();
                for (int i = 0; i < lancamentos.size(); i++) {
                    itens.add(new LinhaDizimoIndividual(linha, lancamentos.get(i), i, lancamentos.size()));
                }
            }
        }
        itens.sort(Comparator
                .comparing((LinhaDizimoIndividual item) -> item.lancamento().data(),
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(item -> item.membro().getMembroNome(), String.CASE_INSENSITIVE_ORDER)
                .thenComparingInt(LinhaDizimoIndividual::indiceDoMembro));

        if (itens.isEmpty()) {
            PdfPCell vazia = new PdfPCell(new Phrase("Nenhum dízimo no período.", FONTE_NORMAL));
            vazia.setColspan(5);
            vazia.setPadding(6);
            tabela.addCell(vazia);
        } else {
            for (LinhaDizimoIndividual item : itens) {
                RelatorioMembro linha = item.membro();
                RelatorioMembro.LancamentoDizimo lancamento = item.lancamento();
                BigDecimal valor = lancamento.valor() == null ? BigDecimal.ZERO : lancamento.valor();
                boolean isPix = lancamento.formaPagamento() == FormaPagamento.PIX;
                boolean isDinheiro = lancamento.formaPagamento() == FormaPagamento.DINHEIRO;
                tabela.addCell(celula(linha.getCargoDescricao(), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(valorOuTraco(linha.getMembroNome()), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(dataEntregaFormatada(lancamento, item.indiceDoMembro(), item.totalDoMembro()),
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(isPix ? moeda(valor) : "—", Element.ALIGN_RIGHT, FONTE_NORMAL));
                tabela.addCell(celula(isDinheiro ? moeda(valor) : "—", Element.ALIGN_RIGHT, FONTE_NORMAL));
                if (isPix) {
                    somaPix = somaPix.add(valor);
                } else if (isDinheiro) {
                    somaDinheiro = somaDinheiro.add(valor);
                }
            }
        }

        tabela.addCell(total("", Element.ALIGN_LEFT));
        tabela.addCell(total("Totais", Element.ALIGN_LEFT));
        tabela.addCell(total("", Element.ALIGN_LEFT));
        tabela.addCell(total(moeda(somaPix), Element.ALIGN_RIGHT));
        tabela.addCell(total(moeda(somaDinheiro), Element.ALIGN_RIGHT));

        document.add(tabela);
    }

    @Override
    public byte[] gerarRelatorioPatrimonio(List<Patrimonio> bens) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            adicionarTituloPatrimonio(document, bens);
            adicionarResumoPatrimonioPorCategoria(document, bens);
            adicionarDetalhePatrimonio(document, bens);

            long totalItens = bens.stream().mapToLong(Patrimonio::getQuantidade).sum();
            BigDecimal totalValor = bens.stream().map(Patrimonio::valorTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Paragraph totalParagraph = new Paragraph(
                    "Total do patrimônio: " + moeda(totalValor)
                            + " (" + totalItens + " item(ns) em " + bens.size() + " bem(ns))", FONTE_RESUMO);
            totalParagraph.setSpacingBefore(14);
            document.add(totalParagraph);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF de patrimônio: " + e.getMessage(), e);
        }
    }

    private void adicionarTituloPatrimonio(Document document, List<Patrimonio> bens) {
        Paragraph igreja = new Paragraph("ASSEMBLEIA DE DEUS PSV", FONTE_TITULO);
        igreja.setAlignment(Element.ALIGN_CENTER);
        igreja.setSpacingBefore(10);
        igreja.setSpacingAfter(4);
        document.add(igreja);

        Paragraph titulo = new Paragraph("Relatório de Patrimônio", FONTE_SECAO);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(4);
        document.add(titulo);

        long totalItens = bens.stream().mapToLong(Patrimonio::getQuantidade).sum();
        Paragraph subtitulo = new Paragraph(
                "Total de itens: " + totalItens
                        + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT), FONTE_SUBTITULO);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(14);
        document.add(subtitulo);
    }

    private Map<CategoriaPatrimonio, List<Patrimonio>> agruparPatrimonioPorCategoria(List<Patrimonio> bens) {
        Map<CategoriaPatrimonio, List<Patrimonio>> porCategoria = new EnumMap<>(CategoriaPatrimonio.class);
        if (bens != null) {
            for (Patrimonio bem : bens) {
                porCategoria.computeIfAbsent(bem.getCategoria(), c -> new java.util.ArrayList<>()).add(bem);
            }
        }
        return porCategoria;
    }

    private void adicionarResumoPatrimonioPorCategoria(Document document, List<Patrimonio> bens) {
        Paragraph titulo = new Paragraph("Patrimônio por Categoria", FONTE_SECAO);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        PdfPTable tabela = new PdfPTable(new float[]{4f, 1.2f, 2f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Categoria", "Qtd. Itens", "Valor Total"}) {
            tabela.addCell(cabecalho(coluna));
        }

        Map<CategoriaPatrimonio, List<Patrimonio>> porCategoria = agruparPatrimonioPorCategoria(bens);
        BigDecimal totalGeral = BigDecimal.ZERO;
        long totalQtd = 0;

        if (porCategoria.isEmpty()) {
            PdfPCell vazia = new PdfPCell(new Phrase("Nenhum bem cadastrado.", FONTE_NORMAL));
            vazia.setColspan(3);
            vazia.setPadding(6);
            tabela.addCell(vazia);
        }

        for (CategoriaPatrimonio categoria : CategoriaPatrimonio.values()) {
            List<Patrimonio> grupo = porCategoria.get(categoria);
            if (grupo == null || grupo.isEmpty()) {
                continue;
            }
            BigDecimal subtotal = grupo.stream().map(Patrimonio::valorTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            long qtd = grupo.stream().mapToLong(Patrimonio::getQuantidade).sum();
            tabela.addCell(celula(categoria.getDescricao(), Element.ALIGN_LEFT, FONTE_NORMAL));
            tabela.addCell(celula(String.valueOf(qtd), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(subtotal), Element.ALIGN_RIGHT, FONTE_NORMAL));
            totalGeral = totalGeral.add(subtotal);
            totalQtd += qtd;
        }

        tabela.addCell(total("Totais", Element.ALIGN_LEFT));
        tabela.addCell(total(String.valueOf(totalQtd), Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(totalGeral), Element.ALIGN_RIGHT));

        document.add(tabela);
    }

    /** Relação bem a bem, agrupada por categoria, com subtotal por categoria. */
    private void adicionarDetalhePatrimonio(Document document, List<Patrimonio> bens) {
        Paragraph titulo = new Paragraph("Relação de Bens", FONTE_SECAO);
        titulo.setSpacingBefore(18);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        if (bens == null || bens.isEmpty()) {
            document.add(new Paragraph("Nenhum bem cadastrado.", FONTE_NORMAL));
            return;
        }

        PdfPTable tabela = new PdfPTable(new float[]{2.3f, 1.4f, 0.65f, 1.3f, 1.3f, 1.05f, 1.3f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Patrimônio", "Categoria", "Qtd.", "Vlr. Unitário", "Vlr. Total", "Situação", "Localização"}) {
            tabela.addCell(cabecalho(coluna));
        }

        Map<CategoriaPatrimonio, List<Patrimonio>> porCategoria = agruparPatrimonioPorCategoria(bens);
        for (CategoriaPatrimonio categoria : CategoriaPatrimonio.values()) {
            List<Patrimonio> grupo = porCategoria.get(categoria);
            if (grupo == null || grupo.isEmpty()) {
                continue;
            }
            BigDecimal subtotal = BigDecimal.ZERO;
            for (Patrimonio bem : grupo) {
                String nome = valorOuTraco(bem.getDescricao());
                if (bem.getNumeroPatrimonio() != null && !bem.getNumeroPatrimonio().isBlank()) {
                    nome += " (#" + bem.getNumeroPatrimonio() + ")";
                }
                tabela.addCell(celula(nome, Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(categoria.getDescricao(), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(String.valueOf(bem.getQuantidade()), Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(moeda(bem.getValorUnitario()), Element.ALIGN_RIGHT, FONTE_NORMAL));
                tabela.addCell(celula(moeda(bem.valorTotal()), Element.ALIGN_RIGHT, FONTE_TOTAL));
                tabela.addCell(celula(bem.getSituacao() == null ? "—" : bem.getSituacao().getDescricao(),
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(valorOuTraco(bem.getLocalizacao()), Element.ALIGN_LEFT, FONTE_NORMAL));
                subtotal = subtotal.add(bem.valorTotal());
            }
            PdfPCell rotuloSubtotal = total(
                    "Subtotal — " + categoria.getDescricao() + " (" + grupo.size() + " bem(ns))",
                    Element.ALIGN_RIGHT);
            rotuloSubtotal.setColspan(4);
            tabela.addCell(rotuloSubtotal);
            tabela.addCell(total(moeda(subtotal), Element.ALIGN_RIGHT));
            tabela.addCell(total("", Element.ALIGN_CENTER));
            tabela.addCell(total("", Element.ALIGN_LEFT));
        }

        document.add(tabela);
    }

    @Override
    public byte[] gerarRelatorioReservasInvestimentos(List<ReservaInvestimento> contas,
                                                      List<MovimentacaoReserva> movimentos) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            adicionarTituloReservas(document, contas);
            adicionarResumoReservasPorTipo(document, contas);
            adicionarRelacaoContas(document, contas);
            adicionarExtratoReservas(document, contas, movimentos);

            BigDecimal total = contas.stream().map(ReservaInvestimento::saldoAtual)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Paragraph totalParagraph = new Paragraph(
                    "Saldo total em reservas e investimentos: " + moeda(total)
                            + " (" + contas.size() + " conta(s))", FONTE_RESUMO);
            totalParagraph.setSpacingBefore(14);
            document.add(totalParagraph);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF de reservas/investimentos: " + e.getMessage(), e);
        }
    }

    private void adicionarTituloReservas(Document document, List<ReservaInvestimento> contas) {
        Paragraph igreja = new Paragraph("ASSEMBLEIA DE DEUS PSV", FONTE_TITULO);
        igreja.setAlignment(Element.ALIGN_CENTER);
        igreja.setSpacingBefore(10);
        igreja.setSpacingAfter(4);
        document.add(igreja);

        Paragraph titulo = new Paragraph("Relatório de Reservas e Investimentos", FONTE_SECAO);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(4);
        document.add(titulo);

        BigDecimal total = contas.stream().map(ReservaInvestimento::saldoAtual)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Paragraph subtitulo = new Paragraph(
                "Saldo total: " + moeda(total) + "   |   Contas: " + contas.size()
                        + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT), FONTE_SUBTITULO);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(14);
        document.add(subtitulo);
    }

    private Map<TipoReservaInvestimento, List<ReservaInvestimento>> agruparContasPorTipo(List<ReservaInvestimento> contas) {
        Map<TipoReservaInvestimento, List<ReservaInvestimento>> porTipo = new EnumMap<>(TipoReservaInvestimento.class);
        if (contas != null) {
            for (ReservaInvestimento conta : contas) {
                porTipo.computeIfAbsent(conta.getTipo(), t -> new java.util.ArrayList<>()).add(conta);
            }
        }
        return porTipo;
    }

    private void adicionarResumoReservasPorTipo(Document document, List<ReservaInvestimento> contas) {
        Paragraph titulo = new Paragraph("Saldo por Tipo", FONTE_SECAO);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        PdfPTable tabela = new PdfPTable(new float[]{3f, 1.5f, 2.5f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Tipo", "Contas", "Saldo Total"}) {
            tabela.addCell(cabecalho(coluna));
        }

        Map<TipoReservaInvestimento, List<ReservaInvestimento>> porTipo = agruparContasPorTipo(contas);
        BigDecimal totalGeral = BigDecimal.ZERO;
        long totalContas = 0;

        if (porTipo.isEmpty()) {
            PdfPCell vazia = new PdfPCell(new Phrase("Nenhuma reserva/investimento cadastrado.", FONTE_NORMAL));
            vazia.setColspan(3);
            vazia.setPadding(6);
            tabela.addCell(vazia);
        }

        for (TipoReservaInvestimento tipo : TipoReservaInvestimento.values()) {
            List<ReservaInvestimento> grupo = porTipo.get(tipo);
            if (grupo == null || grupo.isEmpty()) {
                continue;
            }
            BigDecimal subtotal = grupo.stream().map(ReservaInvestimento::saldoAtual)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            tabela.addCell(celula(tipo.getDescricao() + "s", Element.ALIGN_LEFT, FONTE_NORMAL));
            tabela.addCell(celula(String.valueOf(grupo.size()), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(subtotal), Element.ALIGN_RIGHT, FONTE_NORMAL));
            totalGeral = totalGeral.add(subtotal);
            totalContas += grupo.size();
        }

        tabela.addCell(total("Totais", Element.ALIGN_LEFT));
        tabela.addCell(total(String.valueOf(totalContas), Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(totalGeral), Element.ALIGN_RIGHT));

        document.add(tabela);
    }

    private void adicionarRelacaoContas(Document document, List<ReservaInvestimento> contas) {
        Paragraph titulo = new Paragraph("Contas de Reserva e Investimento", FONTE_SECAO);
        titulo.setSpacingBefore(18);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        if (contas == null || contas.isEmpty()) {
            document.add(new Paragraph("Nenhuma reserva/investimento cadastrado.", FONTE_NORMAL));
            return;
        }

        PdfPTable tabela = new PdfPTable(new float[]{2.6f, 1.6f, 1.3f, 1.5f, 1.5f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Conta", "Instituição", "Saldo Inicial", "Movimentos (líquido)", "Saldo Atual"}) {
            tabela.addCell(cabecalho(coluna));
        }

        Map<TipoReservaInvestimento, List<ReservaInvestimento>> porTipo = agruparContasPorTipo(contas);
        for (TipoReservaInvestimento tipo : TipoReservaInvestimento.values()) {
            List<ReservaInvestimento> grupo = porTipo.get(tipo);
            if (grupo == null || grupo.isEmpty()) {
                continue;
            }
            BigDecimal subtotal = BigDecimal.ZERO;
            for (ReservaInvestimento conta : grupo) {
                BigDecimal inicial = conta.getSaldoInicial() == null ? BigDecimal.ZERO : conta.getSaldoInicial();
                BigDecimal liquido = conta.saldoAtual().subtract(inicial);
                tabela.addCell(celula(valorOuTraco(conta.getNome())
                        + (conta.isAtivo() ? "" : " (inativa)"), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(valorOuTraco(conta.getInstituicao()), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(moeda(inicial), Element.ALIGN_RIGHT, FONTE_NORMAL));
                tabela.addCell(celula(moedaComSinal(liquido), Element.ALIGN_RIGHT, FONTE_NORMAL));
                tabela.addCell(celula(moeda(conta.saldoAtual()), Element.ALIGN_RIGHT, FONTE_TOTAL));
                subtotal = subtotal.add(conta.saldoAtual());
            }
            PdfPCell rotuloSubtotal = total(
                    "Subtotal — " + tipo.getDescricao() + "s (" + grupo.size() + " conta(s))",
                    Element.ALIGN_RIGHT);
            rotuloSubtotal.setColspan(4);
            tabela.addCell(rotuloSubtotal);
            tabela.addCell(total(moeda(subtotal), Element.ALIGN_RIGHT));
        }

        document.add(tabela);
    }

    private void adicionarExtratoReservas(Document document, List<ReservaInvestimento> contas,
                                          List<MovimentacaoReserva> movimentos) {
        Paragraph titulo = new Paragraph("Extrato de Movimentações", FONTE_SECAO);
        titulo.setSpacingBefore(18);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        if (movimentos == null || movimentos.isEmpty()) {
            document.add(new Paragraph("Nenhuma movimentação registrada.", FONTE_NORMAL));
            return;
        }

        Map<Long, String> nomePorConta = new java.util.HashMap<>();
        for (ReservaInvestimento conta : contas) {
            nomePorConta.put(conta.getId(), conta.getNome());
        }
        Map<Long, List<MovimentacaoReserva>> porConta = new java.util.LinkedHashMap<>();
        for (MovimentacaoReserva m : movimentos) {
            porConta.computeIfAbsent(m.getContaId(), k -> new java.util.ArrayList<>()).add(m);
        }
        // contas na ordem em que foram informadas; movimentações por data crescente dentro de cada conta
        List<Long> ordemContas = new java.util.ArrayList<>();
        for (ReservaInvestimento conta : contas) {
            if (porConta.containsKey(conta.getId())) ordemContas.add(conta.getId());
        }
        for (Long contaId : porConta.keySet()) {
            if (!ordemContas.contains(contaId)) ordemContas.add(contaId);
        }

        PdfPTable tabela = new PdfPTable(new float[]{1.1f, 2.2f, 1.6f, 1.5f, 2.6f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Data", "Conta", "Tipo", "Valor", "Observação"}) {
            tabela.addCell(cabecalho(coluna));
        }

        for (Long contaId : ordemContas) {
            List<MovimentacaoReserva> grupo = new java.util.ArrayList<>(porConta.get(contaId));
            grupo.sort(java.util.Comparator.comparing(MovimentacaoReserva::getData,
                    java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder()))
                    .thenComparing(MovimentacaoReserva::getId,
                            java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())));
            String nomeConta = nomePorConta.getOrDefault(contaId, "Conta #" + contaId);
            for (MovimentacaoReserva m : grupo) {
                tabela.addCell(celula(m.getData() == null ? "—" : m.getData().format(DATA_FMT),
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(nomeConta, Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(m.getTipo() == null ? "—" : m.getTipo().getDescricao(),
                        Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(moedaComSinal(m.valorComSinal()), Element.ALIGN_RIGHT, FONTE_NORMAL));
                tabela.addCell(celula(valorOuTraco(m.getObservacao()), Element.ALIGN_LEFT, FONTE_NORMAL));
            }
        }

        document.add(tabela);
    }

    private String moedaComSinal(BigDecimal valor) {
        BigDecimal v = valor == null ? BigDecimal.ZERO : valor;
        String prefixo = v.signum() < 0 ? "- " : "+ ";
        return prefixo + moeda(v.abs());
    }

    @Override
    public byte[] gerarRelatorioPlanejamento(PlanejamentoOrcamento planejamento, List<ItemPlanejamento> itens) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            adicionarTituloPlanejamento(document, planejamento, itens);
            adicionarResumoPlanejamento(document, itens);
            adicionarDetalhePlanejamento(document, itens);

            BigDecimal saldoPrevisto = saldoPorTipo(itens, TipoItemOrcamento.RECEITA, true)
                    .subtract(saldoPorTipo(itens, TipoItemOrcamento.DESPESA, true));
            BigDecimal saldoRealizado = saldoPorTipo(itens, TipoItemOrcamento.RECEITA, false)
                    .subtract(saldoPorTipo(itens, TipoItemOrcamento.DESPESA, false));
            Paragraph saldos = new Paragraph(
                    "Saldo previsto (Receitas - Despesas): " + moeda(saldoPrevisto)
                            + "   |   Saldo realizado: " + moeda(saldoRealizado), FONTE_RESUMO);
            saldos.setSpacingBefore(14);
            document.add(saldos);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF de planejamento: " + e.getMessage(), e);
        }
    }

    private BigDecimal saldoPorTipo(List<ItemPlanejamento> itens, TipoItemOrcamento tipo, boolean previsto) {
        return itens.stream()
                .filter(item -> item.getTipo() == tipo)
                .map(item -> previsto ? item.getValorPrevisto() : item.getValorRealizado())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void adicionarTituloPlanejamento(Document document, PlanejamentoOrcamento planejamento,
                                             List<ItemPlanejamento> itens) {
        Paragraph igreja = new Paragraph("ASSEMBLEIA DE DEUS PSV", FONTE_TITULO);
        igreja.setAlignment(Element.ALIGN_CENTER);
        igreja.setSpacingBefore(10);
        igreja.setSpacingAfter(4);
        document.add(igreja);

        Paragraph titulo = new Paragraph("Relatório de Planejamento Orçamentário", FONTE_SECAO);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(4);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph(
                planejamento.getNome() + " (" + planejamento.getAno() + ")"
                        + "   |   Itens: " + itens.size()
                        + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT), FONTE_SUBTITULO);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(14);
        document.add(subtitulo);
    }

    private void adicionarResumoPlanejamento(Document document, List<ItemPlanejamento> itens) {
        Paragraph titulo = new Paragraph("Previsto x Realizado por Tipo", FONTE_SECAO);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        PdfPTable tabela = new PdfPTable(new float[]{2.5f, 2f, 2f, 1.5f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Tipo", "Previsto", "Realizado", "Execução"}) {
            tabela.addCell(cabecalho(coluna));
        }

        if (itens == null || itens.isEmpty()) {
            PdfPCell vazia = new PdfPCell(new Phrase("Nenhum item neste planejamento.", FONTE_NORMAL));
            vazia.setColspan(4);
            vazia.setPadding(6);
            tabela.addCell(vazia);
        }

        for (TipoItemOrcamento tipo : TipoItemOrcamento.values()) {
            List<ItemPlanejamento> grupo = itens.stream().filter(i -> i.getTipo() == tipo).toList();
            if (grupo.isEmpty()) {
                continue;
            }
            BigDecimal previsto = saldoPorTipo(grupo, tipo, true);
            BigDecimal realizado = saldoPorTipo(grupo, tipo, false);
            tabela.addCell(celula(tipo.getDescricao() + "s", Element.ALIGN_LEFT, FONTE_NORMAL));
            tabela.addCell(celula(moeda(previsto), Element.ALIGN_RIGHT, FONTE_NORMAL));
            tabela.addCell(celula(moeda(realizado), Element.ALIGN_RIGHT, FONTE_NORMAL));
            tabela.addCell(celula(percentual(previsto, realizado), Element.ALIGN_CENTER, FONTE_NORMAL));
        }

        document.add(tabela);
    }

    private void adicionarDetalhePlanejamento(Document document, List<ItemPlanejamento> itens) {
        Paragraph titulo = new Paragraph("Detalhe por Item", FONTE_SECAO);
        titulo.setSpacingBefore(18);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        if (itens == null || itens.isEmpty()) {
            document.add(new Paragraph("Nenhum item neste planejamento.", FONTE_NORMAL));
            return;
        }

        PdfPTable tabela = new PdfPTable(new float[]{3.2f, 1.6f, 1.6f, 1.1f, 1.5f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Item (categoria)", "Previsto", "Realizado", "Execução", "Saldo"}) {
            tabela.addCell(cabecalho(coluna));
        }

        for (TipoItemOrcamento tipo : TipoItemOrcamento.values()) {
            List<ItemPlanejamento> grupo = itens.stream().filter(i -> i.getTipo() == tipo).toList();
            if (grupo.isEmpty()) {
                continue;
            }
            BigDecimal subPrevisto = BigDecimal.ZERO;
            BigDecimal subRealizado = BigDecimal.ZERO;
            for (ItemPlanejamento item : grupo) {
                tabela.addCell(celula(valorOuTraco(item.getDescricao()) + " (" + item.rotuloCategoria() + ")",
                        Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(moeda(item.getValorPrevisto()), Element.ALIGN_RIGHT, FONTE_NORMAL));
                tabela.addCell(celula(moeda(item.getValorRealizado()), Element.ALIGN_RIGHT, FONTE_NORMAL));
                tabela.addCell(celula(percentual(item.getValorPrevisto(), item.getValorRealizado()),
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(moeda(item.saldo()), Element.ALIGN_RIGHT, FONTE_NORMAL));
                subPrevisto = subPrevisto.add(item.getValorPrevisto() == null ? BigDecimal.ZERO : item.getValorPrevisto());
                subRealizado = subRealizado.add(item.getValorRealizado() == null ? BigDecimal.ZERO : item.getValorRealizado());
            }
            tabela.addCell(total("Subtotal — " + tipo.getDescricao() + "s", Element.ALIGN_RIGHT));
            tabela.addCell(total(moeda(subPrevisto), Element.ALIGN_RIGHT));
            tabela.addCell(total(moeda(subRealizado), Element.ALIGN_RIGHT));
            tabela.addCell(total(percentual(subPrevisto, subRealizado), Element.ALIGN_CENTER));
            tabela.addCell(total(moeda(subRealizado.subtract(subPrevisto)), Element.ALIGN_RIGHT));
        }

        document.add(tabela);
    }

    private String percentual(BigDecimal previsto, BigDecimal realizado) {
        if (previsto == null || previsto.compareTo(BigDecimal.ZERO) == 0) {
            return "—";
        }
        BigDecimal p = realizado.multiply(BigDecimal.valueOf(100))
                .divide(previsto, 1, java.math.RoundingMode.HALF_UP);
        return p.toPlainString().replace('.', ',') + "%";
    }

    @Override
    public byte[] gerarRelatorioOfertas(List<DetalheOferta> ofertas, LocalDate inicio, LocalDate fim, TipoOferta tipo) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            adicionarTituloOfertas(document, ofertas, inicio, fim, tipo);
            adicionarResumoOfertasPorDestino(document, ofertas);
            adicionarDetalheOfertas(document, ofertas);
            adicionarOfertasPorCampanha(document, ofertas);

            BigDecimal total = ofertas.stream().map(DetalheOferta::valor)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Paragraph totalParagraph = new Paragraph(
                    "Total de ofertas: " + moeda(total) + " (" + ofertas.size() + " lançamento(s))", FONTE_RESUMO);
            totalParagraph.setSpacingBefore(14);
            document.add(totalParagraph);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF de ofertas: " + e.getMessage(), e);
        }
    }

    private void adicionarTituloOfertas(Document document, List<DetalheOferta> ofertas,
                                        LocalDate inicio, LocalDate fim, TipoOferta tipo) {
        Paragraph igreja = new Paragraph("ASSEMBLEIA DE DEUS PSV", FONTE_TITULO);
        igreja.setAlignment(Element.ALIGN_CENTER);
        igreja.setSpacingBefore(10);
        igreja.setSpacingAfter(4);
        document.add(igreja);

        Paragraph titulo = new Paragraph("Relatório de Ofertas", FONTE_SECAO);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(4);
        document.add(titulo);

        String periodo = (inicio == null && fim == null)
                ? "Período: todo o período"
                : "Período: " + (inicio == null ? "…" : inicio.format(DATA_FMT))
                        + " a " + (fim == null ? "…" : fim.format(DATA_FMT));
        String filtroTipo = tipo == null ? "" : "   |   Tipo: " + tipo.getDescricao();
        Paragraph subtitulo = new Paragraph(
                periodo + filtroTipo + "   |   Lançamentos: " + ofertas.size()
                        + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT), FONTE_SUBTITULO);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(14);
        document.add(subtitulo);
    }

    private Map<TipoOferta, List<DetalheOferta>> agruparOfertasPorDestino(List<DetalheOferta> ofertas) {
        Map<TipoOferta, List<DetalheOferta>> porTipo = new EnumMap<>(TipoOferta.class);
        if (ofertas != null) {
            for (DetalheOferta oferta : ofertas) {
                if (oferta.tipo() != null) {
                    porTipo.computeIfAbsent(oferta.tipo(), t -> new java.util.ArrayList<>()).add(oferta);
                }
            }
        }
        return porTipo;
    }

    private void adicionarResumoOfertasPorDestino(Document document, List<DetalheOferta> ofertas) {
        Paragraph titulo = new Paragraph("Ofertas por Destino", FONTE_SECAO);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        PdfPTable tabela = new PdfPTable(new float[]{3.4f, 1.6f, 1.2f, 2f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Destino (Tipo de Oferta)", "Moeda", "Qtd. Ofertas", "Total"}) {
            tabela.addCell(cabecalho(coluna));
        }

        Map<TipoOferta, List<DetalheOferta>> porTipo = agruparOfertasPorDestino(ofertas);
        BigDecimal totalGeral = BigDecimal.ZERO;
        long totalQtd = 0;

        if (porTipo.isEmpty()) {
            PdfPCell vazia = new PdfPCell(new Phrase("Nenhuma oferta no período.", FONTE_NORMAL));
            vazia.setColspan(4);
            vazia.setPadding(6);
            tabela.addCell(vazia);
        }

        for (TipoOferta tipo : TipoOferta.values()) {
            List<DetalheOferta> grupo = porTipo.get(tipo);
            if (grupo == null || grupo.isEmpty()) {
                continue;
            }
            BigDecimal subtotal = grupo.stream().map(DetalheOferta::valor)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            tabela.addCell(celula(tipo.getDescricao(), Element.ALIGN_LEFT, FONTE_NORMAL));
            tabela.addCell(celula(moedasDescricao(grupo.stream().map(DetalheOferta::formaPagamento).toList()),
                    Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(String.valueOf(grupo.size()), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(subtotal), Element.ALIGN_RIGHT, FONTE_NORMAL));
            totalGeral = totalGeral.add(subtotal);
            totalQtd += grupo.size();
        }

        tabela.addCell(total("Totais", Element.ALIGN_LEFT));
        tabela.addCell(total("", Element.ALIGN_LEFT));
        tabela.addCell(total(String.valueOf(totalQtd), Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(totalGeral), Element.ALIGN_RIGHT));

        document.add(tabela);
    }

    @Override
    public byte[] gerarRelatorioCampanhas(List<Campanha> campanhas) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            adicionarTituloGenerico(document, "Relatório de Campanhas",
                    "Campanhas: " + campanhas.size() + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT));
            adicionarTabelaCampanhas(document, campanhas);

            BigDecimal totalArrecadado = campanhas.stream().map(Campanha::getTotalArrecadado)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalMetas = campanhas.stream().map(Campanha::getMeta)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Paragraph totalParagraph = new Paragraph(
                    "Total arrecadado em campanhas: " + moeda(totalArrecadado)
                            + " (metas somadas: " + moeda(totalMetas) + ")", FONTE_RESUMO);
            totalParagraph.setSpacingBefore(14);
            document.add(totalParagraph);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF de campanhas: " + e.getMessage(), e);
        }
    }

    @Override
    public byte[] gerarRelatorioCampanha(Campanha campanha, List<DetalheOferta> ofertas) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            adicionarTituloCampanha(document, campanha, ofertas.size());
            adicionarProgressoCampanha(document, campanha);
            adicionarDetalheOfertas(document, ofertas);

            Paragraph totalParagraph = new Paragraph(
                    "Total arrecadado: " + moeda(campanha.getTotalArrecadado())
                            + " de " + moeda(campanha.getMeta()) + " ("
                            + percentual(campanha.getMeta(), campanha.getTotalArrecadado())
                            + ") — faltam " + moeda(campanha.falta()), FONTE_RESUMO);
            totalParagraph.setSpacingBefore(14);
            document.add(totalParagraph);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF da campanha: " + e.getMessage(), e);
        }
    }

    @Override
    public byte[] gerarRelatorioConsultaMembro(ConsultaMembro consulta) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            Membro membro = consulta.membro();
            String cargo = membro.getCargo() == null ? "Membro" : membro.getCargo().getDescricao();
            String periodo = (consulta.inicio() == null && consulta.fim() == null)
                    ? "Período: todo o período"
                    : "Período: " + (consulta.inicio() == null ? "…" : consulta.inicio().format(DATA_FMT))
                            + " a " + (consulta.fim() == null ? "…" : consulta.fim().format(DATA_FMT));
            adicionarTituloGenerico(document, "Consulta Histórico Membro",
                    cargo + " · " + valorOuTraco(membro.getNome())
                            + "   |   " + periodo
                            + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT));
            adicionarDadosMembroConsulta(document, membro);
            adicionarResumoConsulta(document, consulta);
            adicionarDetalheDizimosConsulta(document, consulta.dizimos());
            adicionarDetalheOfertas(document, consulta.ofertas());
            adicionarDetalheDespesas(document, consulta.despesas());

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF da consulta por membro: " + e.getMessage(), e);
        }
    }

    @Override
    public byte[] gerarRelatorioConsultaTodosMembros(List<ConsultaMembro> consultas, LocalDate inicio, LocalDate fim) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            String periodo = (inicio == null && fim == null)
                    ? "Período: todo o período"
                    : "Período: " + (inicio == null ? "…" : inicio.format(DATA_FMT))
                            + " a " + (fim == null ? "…" : fim.format(DATA_FMT));
            adicionarTituloGenerico(document, "Consulta Histórico Membros",
                    periodo + "   |   Membros com movimentos: " + consultas.size()
                            + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT));

            if (consultas == null || consultas.isEmpty()) {
                document.add(new Paragraph("Nenhum dízimo, oferta ou despesa vinculada no período.", FONTE_NORMAL));
            } else {
                adicionarResumoTodosMembros(document, consultas);
                adicionarDetalheDizimosTodos(document, consultas);
                List<DetalheOferta> todasOfertas = consultas.stream()
                        .flatMap(c -> c.ofertas().stream()).toList();
                adicionarDetalheOfertas(document, todasOfertas);
                List<DetalheDespesa> todasDespesas = consultas.stream()
                        .flatMap(c -> c.despesas().stream()).toList();
                adicionarDetalheDespesas(document, todasDespesas);
            }

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF da consulta de todos os membros: " + e.getMessage(), e);
        }
    }

    private void adicionarResumoTodosMembros(Document document, List<ConsultaMembro> consultas) {
        Paragraph titulo = new Paragraph("Resumo por Membro", FONTE_SECAO);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        PdfPTable tabela = new PdfPTable(new float[]{2.4f, 0.85f, 1.35f, 0.95f, 1.35f, 0.9f, 1.35f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Membro", "Qtd. Dízimos", "Total Dízimos", "Qtd. Ofertas",
                "Total Ofertas", "Qtd. Despesas", "Total Despesas"}) {
            tabela.addCell(cabecalho(coluna));
        }

        BigDecimal totalDizimos = BigDecimal.ZERO;
        BigDecimal totalOfertas = BigDecimal.ZERO;
        BigDecimal totalDespesas = BigDecimal.ZERO;
        long qtdDizimos = 0;
        long qtdOfertas = 0;
        long qtdDespesas = 0;

        for (ConsultaMembro consulta : consultas) {
            Membro membro = consulta.membro();
            String cargo = membro.getCargo() == null ? null : membro.getCargo().getDescricao();
            BigDecimal diz = somarDizimos(consulta.dizimos(), null);
            BigDecimal ofer = somarOfertasConsulta(consulta.ofertas(), null);
            BigDecimal desp = somarDespesasConsulta(consulta.despesas(), null);

            tabela.addCell(celula(nomeComCargo(membro.getNome(), cargo), Element.ALIGN_LEFT, FONTE_NORMAL));
            tabela.addCell(celula(String.valueOf(consulta.dizimos().size()), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(diz), Element.ALIGN_RIGHT, FONTE_NORMAL));
            tabela.addCell(celula(String.valueOf(consulta.ofertas().size()), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(ofer), Element.ALIGN_RIGHT, FONTE_NORMAL));
            tabela.addCell(celula(String.valueOf(consulta.despesas().size()), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(desp), Element.ALIGN_RIGHT, FONTE_NORMAL));

            totalDizimos = totalDizimos.add(diz);
            totalOfertas = totalOfertas.add(ofer);
            totalDespesas = totalDespesas.add(desp);
            qtdDizimos += consulta.dizimos().size();
            qtdOfertas += consulta.ofertas().size();
            qtdDespesas += consulta.despesas().size();
        }

        tabela.addCell(total("Totais", Element.ALIGN_LEFT));
        tabela.addCell(total(String.valueOf(qtdDizimos), Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(totalDizimos), Element.ALIGN_RIGHT));
        tabela.addCell(total(String.valueOf(qtdOfertas), Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(totalOfertas), Element.ALIGN_RIGHT));
        tabela.addCell(total(String.valueOf(qtdDespesas), Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(totalDespesas), Element.ALIGN_RIGHT));

        document.add(tabela);
    }

    private void adicionarDetalheDizimosTodos(Document document, List<ConsultaMembro> consultas) {
        Paragraph titulo = new Paragraph("Detalhe dos Dízimos — Todos os Membros", FONTE_SECAO);
        titulo.setSpacingBefore(18);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        long totalDizimos = consultas.stream().mapToLong(c -> c.dizimos().size()).sum();
        if (totalDizimos == 0) {
            document.add(new Paragraph("Nenhum dízimo no período.", FONTE_NORMAL));
            return;
        }

        PdfPTable tabela = new PdfPTable(new float[]{1.15f, 2.2f, 1.1f, 1.5f, 2.3f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Data", "Dizimista", "Forma", "Valor", "Observação"}) {
            tabela.addCell(cabecalho(coluna));
        }

        BigDecimal total = BigDecimal.ZERO;
        for (ConsultaMembro consulta : consultas) {
            Membro membro = consulta.membro();
            String cargo = membro.getCargo() == null ? null : membro.getCargo().getDescricao();
            for (Dizimo dizimo : consulta.dizimos()) {
                tabela.addCell(celula(dizimo.getData() == null ? "—" : dizimo.getData().format(DATA_FMT),
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(nomeComCargo(membro.getNome(), cargo), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(dizimo.getFormaPagamento() == FormaPagamento.DINHEIRO ? "Dinheiro" : "PIX",
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(moeda(dizimo.getValor()), Element.ALIGN_RIGHT, FONTE_NORMAL));
                tabela.addCell(celula(valorOuTraco(dizimo.getObservacao()), Element.ALIGN_LEFT, FONTE_NORMAL));
                total = total.add(dizimo.getValor() == null ? BigDecimal.ZERO : dizimo.getValor());
            }
        }

        PdfPCell rotuloTotal = total("Total de dízimos (" + totalDizimos + " lançamento(s))", Element.ALIGN_RIGHT);
        rotuloTotal.setColspan(3);
        tabela.addCell(rotuloTotal);
        tabela.addCell(total(moeda(total), Element.ALIGN_RIGHT));
        tabela.addCell(total("", Element.ALIGN_LEFT));

        document.add(tabela);
    }

    @Override
    public byte[] gerarRelatorioTiposOferta(List<TipoOfertaResumo> resumo, LocalDate inicio, LocalDate fim) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            String periodo = (inicio == null && fim == null)
                    ? "Período: todo o período"
                    : "Período: " + (inicio == null ? "…" : inicio.format(DATA_FMT))
                            + " a " + (fim == null ? "…" : fim.format(DATA_FMT));
            long comMovimento = resumo.stream()
                    .filter(r -> r.quantidadeOfertas() > 0 || r.quantidadeDespesasVinculadas() > 0)
                    .count();
            adicionarTituloGenerico(document, "Relatório de Ofertas por Tipo",
                    periodo + "   |   Tipos com movimentos: " + comMovimento + " de " + resumo.size()
                            + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT));

            adicionarResumoTiposOferta(document, resumo);
            for (TipoOfertaResumo tipo : resumo) {
                if (tipo.quantidadeOfertas() == 0 && tipo.quantidadeDespesasVinculadas() == 0) {
                    continue;
                }
                adicionarDetalheTipoOferta(document, tipo);
            }

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF por tipo de oferta: " + e.getMessage(), e);
        }
    }

    private void adicionarResumoTiposOferta(Document document, List<TipoOfertaResumo> resumo) {
        Paragraph titulo = new Paragraph("Resumo por Tipo de Oferta", FONTE_SECAO);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        PdfPTable tabela = new PdfPTable(new float[]{1.85f, 0.7f, 1.1f, 1.1f, 1.25f, 0.8f, 1.15f, 1.15f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Tipo de Oferta", "Qtd. Ofertas", "Total PIX", "Total Dinheiro",
                "Total Ofertas", "Qtd. Desp.", "Total Desp. Vinc.", "Saldo"}) {
            tabela.addCell(cabecalho(coluna));
        }

        BigDecimal somaOfertas = BigDecimal.ZERO;
        BigDecimal somaPix = BigDecimal.ZERO;
        BigDecimal somaDinheiro = BigDecimal.ZERO;
        BigDecimal somaDespesas = BigDecimal.ZERO;
        long qtdOfertas = 0;
        long qtdDespesas = 0;

        for (TipoOfertaResumo r : resumo) {
            tabela.addCell(celula(r.tipo().getDescricao(), Element.ALIGN_LEFT, FONTE_NORMAL));
            tabela.addCell(celula(String.valueOf(r.quantidadeOfertas()), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(r.totalOfertasPix().signum() == 0 ? "—" : moeda(r.totalOfertasPix()),
                    Element.ALIGN_RIGHT, FONTE_NORMAL));
            tabela.addCell(celula(r.totalOfertasDinheiro().signum() == 0 ? "—" : moeda(r.totalOfertasDinheiro()),
                    Element.ALIGN_RIGHT, FONTE_NORMAL));
            tabela.addCell(celula(moeda(r.totalOfertas()), Element.ALIGN_RIGHT, FONTE_TOTAL));
            tabela.addCell(celula(String.valueOf(r.quantidadeDespesasVinculadas()), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(r.totalDespesasVinculadas()), Element.ALIGN_RIGHT, FONTE_NORMAL));
            tabela.addCell(celula(moeda(r.saldo()), Element.ALIGN_RIGHT, FONTE_TOTAL));

            somaOfertas = somaOfertas.add(r.totalOfertas());
            somaPix = somaPix.add(r.totalOfertasPix());
            somaDinheiro = somaDinheiro.add(r.totalOfertasDinheiro());
            somaDespesas = somaDespesas.add(r.totalDespesasVinculadas());
            qtdOfertas += r.quantidadeOfertas();
            qtdDespesas += r.quantidadeDespesasVinculadas();
        }

        tabela.addCell(total("Totais", Element.ALIGN_LEFT));
        tabela.addCell(total(String.valueOf(qtdOfertas), Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(somaPix), Element.ALIGN_RIGHT));
        tabela.addCell(total(moeda(somaDinheiro), Element.ALIGN_RIGHT));
        tabela.addCell(total(moeda(somaOfertas), Element.ALIGN_RIGHT));
        tabela.addCell(total(String.valueOf(qtdDespesas), Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(somaDespesas), Element.ALIGN_RIGHT));
        tabela.addCell(total(moeda(somaOfertas.subtract(somaDespesas)), Element.ALIGN_RIGHT));

        document.add(tabela);
    }

    private void adicionarDetalheTipoOferta(Document document, TipoOfertaResumo resumoTipo) {
        Paragraph titulo = new Paragraph(resumoTipo.tipo().getDescricao(), FONTE_SECAO);
        titulo.setSpacingBefore(18);
        titulo.setSpacingAfter(4);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph(
                "Ofertas: " + resumoTipo.quantidadeOfertas() + " (" + moeda(resumoTipo.totalOfertas()) + ")"
                        + "   |   Despesas vinculadas: " + resumoTipo.quantidadeDespesasVinculadas()
                        + " (" + moeda(resumoTipo.totalDespesasVinculadas()) + ")"
                        + "   |   Saldo: " + moeda(resumoTipo.saldo()), FONTE_NORMAL);
        subtitulo.setSpacingAfter(8);
        document.add(subtitulo);

        if (resumoTipo.ofertas().isEmpty()) {
            document.add(new Paragraph("Nenhuma oferta deste tipo no período.", FONTE_NORMAL));
        } else {
            PdfPTable tabelaOfertas = new PdfPTable(new float[]{1.1f, 2.2f, 1.1f, 1.4f, 2.4f});
            tabelaOfertas.setWidthPercentage(100);
            for (String coluna : new String[]{"Data", "Membro", "Forma", "Valor", "Observação"}) {
                tabelaOfertas.addCell(cabecalho(coluna));
            }
            for (DetalheOferta oferta : resumoTipo.ofertas()) {
                tabelaOfertas.addCell(celula(oferta.data() == null ? "—" : oferta.data().format(DATA_FMT),
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabelaOfertas.addCell(celula(valorOuTraco(nomeComCargo(oferta.membroNome(), oferta.cargo())),
                        Element.ALIGN_LEFT, FONTE_NORMAL));
                tabelaOfertas.addCell(celula(oferta.formaPagamento() == FormaPagamento.DINHEIRO ? "Dinheiro" : "PIX",
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabelaOfertas.addCell(celula(moeda(oferta.valor()), Element.ALIGN_RIGHT, FONTE_NORMAL));
                tabelaOfertas.addCell(celula(valorOuTraco(oferta.observacao()), Element.ALIGN_LEFT, FONTE_NORMAL));
            }
            PdfPCell rotuloOfertas = total("Total de ofertas — " + resumoTipo.tipo().getDescricao(), Element.ALIGN_RIGHT);
            rotuloOfertas.setColspan(3);
            tabelaOfertas.addCell(rotuloOfertas);
            tabelaOfertas.addCell(total(moeda(resumoTipo.totalOfertas()), Element.ALIGN_RIGHT));
            tabelaOfertas.addCell(total("", Element.ALIGN_LEFT));
            document.add(tabelaOfertas);
        }

        if (resumoTipo.despesasVinculadas().isEmpty()) {
            Paragraph nenhuma = new Paragraph("Nenhuma despesa vinculada a este tipo no período.", FONTE_NORMAL);
            nenhuma.setSpacingBefore(8);
            document.add(nenhuma);
        } else {
            Paragraph subTituloDespesas = new Paragraph("Despesas vinculadas a este tipo", FONTE_DESTAQUE);
            subTituloDespesas.setSpacingBefore(10);
            subTituloDespesas.setSpacingAfter(6);
            document.add(subTituloDespesas);

            PdfPTable tabelaDespesas = new PdfPTable(new float[]{1.1f, 2.1f, 1.1f, 1.1f, 1.5f, 1.3f});
            tabelaDespesas.setWidthPercentage(100);
            for (String coluna : new String[]{"Data", "Descrição", "Forma", "Situação", "Membro vinculado", "Valor"}) {
                tabelaDespesas.addCell(cabecalho(coluna));
            }
            for (DetalheDespesa despesa : resumoTipo.despesasVinculadas()) {
                tabelaDespesas.addCell(celula(despesa.data() == null ? "—" : despesa.data().format(DATA_FMT),
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabelaDespesas.addCell(celula(valorOuTraco(despesa.descricao()), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabelaDespesas.addCell(celula(despesa.formaPagamento() == FormaPagamento.DINHEIRO ? "Dinheiro" : "PIX",
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabelaDespesas.addCell(celula(despesa.paga() ? "Paga" : "Não paga", Element.ALIGN_CENTER, FONTE_NORMAL));
                tabelaDespesas.addCell(celula(valorOuTraco(nomeComCargo(despesa.membroNome(), despesa.cargo())),
                        Element.ALIGN_LEFT, FONTE_NORMAL));
                tabelaDespesas.addCell(celula(moeda(despesa.valor()), Element.ALIGN_RIGHT, FONTE_NORMAL));
            }
            PdfPCell rotuloDespesas = total("Total de despesas vinculadas — " + resumoTipo.tipo().getDescricao(),
                    Element.ALIGN_RIGHT);
            rotuloDespesas.setColspan(5);
            tabelaDespesas.addCell(rotuloDespesas);
            tabelaDespesas.addCell(total(moeda(resumoTipo.totalDespesasVinculadas()), Element.ALIGN_RIGHT));
            document.add(tabelaDespesas);
        }
    }

    @Override
    public byte[] gerarRecibo(Recibo recibo) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(new Rectangle(595, 420), 24, 24, 24, 24);
            PdfWriter.getInstance(document, baos);
            document.open();

            Font tituloIgreja = new Font(Font.TIMES_ROMAN, 15, Font.BOLD);
            Font texto = new Font(Font.TIMES_ROMAN, 11.5f, Font.NORMAL);
            Font textoNegrito = new Font(Font.TIMES_ROMAN, 11.5f, Font.BOLD);
            Font pequeno = new Font(Font.TIMES_ROMAN, 10, Font.NORMAL);
            Font reciboTitulo = new Font(Font.TIMES_ROMAN, 13, Font.BOLD);
            Font valorFonte = new Font(Font.TIMES_ROMAN, 12, Font.BOLDITALIC);
            // Dados digitados pelo usuario saem em negrito italico na impressao
            Font textoDigitado = new Font(Font.TIMES_ROMAN, 11.5f, Font.BOLDITALIC);

            PdfPTable moldura = new PdfPTable(1);
            moldura.setWidthPercentage(100);
            PdfPCell celulaMoldura = new PdfPCell();
            celulaMoldura.setBorder(Rectangle.BOX);
            celulaMoldura.setBorderWidth(1.8f);
            celulaMoldura.setPaddingLeft(12);
            celulaMoldura.setPaddingRight(12);
            celulaMoldura.setPaddingTop(8);
            celulaMoldura.setPaddingBottom(10);

            // Cabecalho: logo a esquerda + nome/endereco da igreja ao centro
            PdfPTable cabecalho = new PdfPTable(new float[]{1.05f, 4.1f});
            cabecalho.setWidthPercentage(100);
            PdfPCell celulaLogo = new PdfPCell();
            celulaLogo.setBorder(Rectangle.NO_BORDER);
            celulaLogo.setPadding(0);
            try (var entrada = getClass().getClassLoader().getResourceAsStream("logoAssembleiaDeusMaua.jpeg")) {
                if (entrada != null) {
                    Image logo = Image.getInstance(entrada.readAllBytes());
                    logo.scaleToFit(84, 52);
                    celulaLogo.addElement(logo);
                }
            }
            cabecalho.addCell(celulaLogo);

            PdfPCell celulaInfo = new PdfPCell();
            celulaInfo.setBorder(Rectangle.NO_BORDER);
            celulaInfo.setPadding(0);
            Paragraph nomeIgreja = new Paragraph("Igreja Evangélica Assembléia de Deus", tituloIgreja);
            nomeIgreja.setAlignment(Element.ALIGN_CENTER);
            nomeIgreja.setSpacingAfter(2);
            celulaInfo.addElement(nomeIgreja);
            for (String linha : new String[]{
                    "R. Manoel Pedro Júnior, 670 - Vila Bocaina - Mauá - SP",
                    "CEP 09310-720  fone: (11) 4514-5364",
                    "CNPJ 44.172.567/0001-10"}) {
                Paragraph p = new Paragraph(linha, texto);
                p.setAlignment(Element.ALIGN_CENTER);
                p.setLeading(12);
                celulaInfo.addElement(p);
            }
            cabecalho.addCell(celulaInfo);
            celulaMoldura.addElement(cabecalho);

            // Linha horizontal sob o cabecalho
            PdfPTable linhaCabecalho = new PdfPTable(1);
            linhaCabecalho.setWidthPercentage(100);
            linhaCabecalho.setSpacingBefore(6);
            PdfPCell celulaLinha = new PdfPCell(new Phrase(" ", texto));
            celulaLinha.setBorder(Rectangle.BOTTOM);
            celulaLinha.setBorderWidth(1.2f);
            celulaLinha.setPadding(1);
            linhaCabecalho.addCell(celulaLinha);
            celulaMoldura.addElement(linhaCabecalho);

            // RECIBO - R$ [valor]
            PdfPTable linhaRecibo = new PdfPTable(new float[]{2.9f, 1.55f, 1.85f});
            linhaRecibo.setWidthPercentage(100);
            linhaRecibo.setSpacingBefore(8);
            linhaRecibo.addCell(celulaSemBorda("", texto, Element.ALIGN_LEFT));
            linhaRecibo.addCell(celulaSemBorda("R E C I B O - R$", reciboTitulo, Element.ALIGN_RIGHT));
            linhaRecibo.addCell(celulaCaixa(valorFormatado(recibo.getValor()), valorFonte, Element.ALIGN_RIGHT));
            celulaMoldura.addElement(linhaRecibo);

            Paragraph recebi = new Paragraph("Recebi de IGREJA EVANGÉLICA ASSEMBLÉIA DE DEUS EM MAUÁ", texto);
            recebi.setSpacingBefore(8);
            celulaMoldura.addElement(recebi);

            // a quantia de: [extenso linha 1] / [extenso linha 2]
            String[] extenso = dividirEmDuasLinhas(capitalizarCadaPalavra(recibo.getValorExtenso()), 62);
            PdfPTable linhaQuantia = new PdfPTable(new float[]{0.95f, 4.35f});
            linhaQuantia.setWidthPercentage(100);
            linhaQuantia.setSpacingBefore(6);
            linhaQuantia.addCell(celulaSemBorda("a quantia de:", texto, Element.ALIGN_LEFT));
            linhaQuantia.addCell(celulaCaixa(extenso[0], textoDigitado, Element.ALIGN_LEFT));
            celulaMoldura.addElement(linhaQuantia);
            PdfPTable linhaQuantia2 = new PdfPTable(1);
            linhaQuantia2.setWidthPercentage(100);
            linhaQuantia2.setSpacingBefore(3);
            linhaQuantia2.addCell(celulaCaixa(extenso[1], textoDigitado, Element.ALIGN_LEFT));
            celulaMoldura.addElement(linhaQuantia2);

            // referente a [linha 1] / [linha 2]
            String[] referente = dividirEmDuasLinhas(recibo.getReferenteA(), 80);
            PdfPTable linhaReferente = new PdfPTable(new float[]{0.95f, 4.35f});
            linhaReferente.setWidthPercentage(100);
            linhaReferente.setSpacingBefore(8);
            linhaReferente.addCell(celulaSemBorda("referente a", texto, Element.ALIGN_LEFT));
            linhaReferente.addCell(celulaLinhaAbaixo(referente[0], textoDigitado, Element.ALIGN_LEFT));
            celulaMoldura.addElement(linhaReferente);
            PdfPTable linhaReferente2 = new PdfPTable(1);
            linhaReferente2.setWidthPercentage(100);
            linhaReferente2.setSpacingBefore(6);
            linhaReferente2.addCell(celulaLinhaAbaixo(referente[1], textoDigitado, Element.ALIGN_LEFT));
            celulaMoldura.addElement(linhaReferente2);

            // Maua, dia de mes de ano.
            Paragraph dataLinha = new Paragraph();
            dataLinha.add(new Chunk("Mauá, ", texto));
            dataLinha.add(new Chunk(dataPorExtenso(recibo.getData()), textoDigitado));
            dataLinha.setSpacingBefore(8);
            celulaMoldura.addElement(dataLinha);

            PdfPTable linhaNome = new PdfPTable(new float[]{0.62f, 4.68f});
            linhaNome.setWidthPercentage(100);
            linhaNome.setSpacingBefore(6);
            linhaNome.addCell(celulaSemBorda("Nome:", texto, Element.ALIGN_LEFT));
            linhaNome.addCell(celulaLinhaAbaixo(recibo.getNome(), textoDigitado, Element.ALIGN_LEFT));
            celulaMoldura.addElement(linhaNome);

            PdfPTable linhaRgCpf = new PdfPTable(new float[]{0.42f, 1.95f, 0.62f, 2.31f});
            linhaRgCpf.setWidthPercentage(100);
            linhaRgCpf.setSpacingBefore(8);
            linhaRgCpf.addCell(celulaSemBorda("RG:", texto, Element.ALIGN_LEFT));
            linhaRgCpf.addCell(celulaLinhaAbaixo(recibo.getRg(), textoDigitado, Element.ALIGN_LEFT));
            linhaRgCpf.addCell(celulaSemBorda("CPF:", texto, Element.ALIGN_RIGHT));
            linhaRgCpf.addCell(celulaLinhaAbaixo(recibo.getCpf(), textoDigitado, Element.ALIGN_LEFT));
            celulaMoldura.addElement(linhaRgCpf);

            // Assinatura
            PdfPTable linhaAssinatura = new PdfPTable(new float[]{1.65f, 2.2f, 1.45f});
            linhaAssinatura.setWidthPercentage(100);
            linhaAssinatura.setSpacingBefore(8);
            linhaAssinatura.addCell(celulaSemBorda("", texto, Element.ALIGN_LEFT));
            linhaAssinatura.addCell(celulaLinhaAbaixo("", texto, Element.ALIGN_CENTER));
            linhaAssinatura.addCell(celulaSemBorda("", texto, Element.ALIGN_LEFT));
            celulaMoldura.addElement(linhaAssinatura);
            Paragraph assinatura = new Paragraph("(assinatura)", pequeno);
            assinatura.setAlignment(Element.ALIGN_CENTER);
            celulaMoldura.addElement(assinatura);

            moldura.addCell(celulaMoldura);
            document.add(moldura);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar PDF do recibo: " + e.getMessage(), e);
        }
    }

    private PdfPCell celulaSemBorda(String texto, Font fonte, int alinhamento) {
        PdfPCell celula = new PdfPCell(new Phrase(texto == null ? "" : texto, fonte));
        celula.setBorder(Rectangle.NO_BORDER);
        celula.setHorizontalAlignment(alinhamento);
        celula.setPadding(2);
        return celula;
    }

    private PdfPCell celulaCaixa(String texto, Font fonte, int alinhamento) {
        PdfPCell celula = new PdfPCell(new Phrase(texto == null ? "" : texto, fonte));
        celula.setBorder(Rectangle.BOX);
        celula.setBorderWidth(0.9f);
        celula.setHorizontalAlignment(alinhamento);
        celula.setPadding(5);
        celula.setMinimumHeight(16);
        return celula;
    }

    private PdfPCell celulaLinhaAbaixo(String texto, Font fonte, int alinhamento) {
        PdfPCell celula = new PdfPCell(new Phrase(texto == null ? "" : texto, fonte));
        celula.setBorder(Rectangle.BOTTOM);
        celula.setBorderWidth(0.8f);
        celula.setHorizontalAlignment(alinhamento);
        celula.setPaddingLeft(4);
        celula.setPaddingBottom(2);
        celula.setMinimumHeight(15);
        return celula;
    }

    /** Capitaliza a primeira letra de cada palavra do valor por extenso (ex.: "... Reais E ... Centavos"). */
    private String capitalizarCadaPalavra(String texto) {
        if (texto == null || texto.isBlank()) {
            return "";
        }
        StringBuilder resultado = new StringBuilder();
        boolean inicioPalavra = true;
        for (char c : texto.trim().toCharArray()) {
            if (Character.isWhitespace(c)) {
                resultado.append(' ');
                inicioPalavra = true;
            } else if (inicioPalavra) {
                resultado.append(Character.toUpperCase(c));
                inicioPalavra = false;
            } else {
                resultado.append(Character.toLowerCase(c));
            }
        }
        // A conjunção "e" isolada fica minúscula (ex.: "Trinta Reais e ... Centavos")
        return resultado.toString().replaceAll(" +", " ").trim().replaceAll("(?<=\\s)E(?=\\s)", "e");
    }

    /** Divide o texto em ate duas linhas (linha 1 ate maxCaracteres, resto na linha 2). */
    private String[] dividirEmDuasLinhas(String texto, int maxCaracteres) {
        String limpo = texto == null ? "" : texto.trim().replaceAll("\\s+", " ");
        if (limpo.length() <= maxCaracteres) {
            return new String[]{limpo, ""};
        }
        int corte = limpo.lastIndexOf(' ', maxCaracteres);
        if (corte <= 0) {
            corte = maxCaracteres;
        }
        return new String[]{limpo.substring(0, corte).trim(), limpo.substring(corte).trim()};
    }

    private String valorFormatado(BigDecimal valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(new Locale("pt", "BR"));
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);
        return formato.format(valor == null ? BigDecimal.ZERO : valor);
    }

    private String dataPorExtenso(LocalDate data) {
        if (data == null) {
            return "___ de ______________________ de 20___.";
        }
        String[] meses = {"janeiro", "fevereiro", "março", "abril", "maio", "junho",
                "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"};
        return data.getDayOfMonth() + " de " + meses[data.getMonthValue() - 1] + " de " + data.getYear() + ".";
    }

    private void adicionarDadosMembroConsulta(Document document, Membro membro) {
        StringBuilder dados = new StringBuilder();
        dados.append("Telefone: ").append(valorOuTraco(membro.getTelefone()));
        dados.append("   |   E-mail: ").append(valorOuTraco(membro.getEmail()));
        if (membro.getDataNascimento() != null) {
            dados.append("   |   Nascimento: ").append(membro.getDataNascimento().format(DATA_FMT));
        }
        if (membro.getDataCasamento() != null) {
            dados.append("   |   Casamento: ").append(membro.getDataCasamento().format(DATA_FMT));
        }
        Paragraph paragraph = new Paragraph(dados.toString(), FONTE_NORMAL);
        paragraph.setSpacingAfter(12);
        document.add(paragraph);
    }

    private BigDecimal somarDizimos(List<Dizimo> dizimos, FormaPagamento forma) {
        if (dizimos == null) {
            return BigDecimal.ZERO;
        }
        return dizimos.stream()
                .filter(d -> forma == null || d.getFormaPagamento() == forma)
                .map(d -> d.getValor() == null ? BigDecimal.ZERO : d.getValor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal somarOfertasConsulta(List<DetalheOferta> ofertas, FormaPagamento forma) {
        if (ofertas == null) {
            return BigDecimal.ZERO;
        }
        return ofertas.stream()
                .filter(o -> forma == null || o.formaPagamento() == forma)
                .map(o -> o.valor() == null ? BigDecimal.ZERO : o.valor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal somarDespesasConsulta(List<DetalheDespesa> despesas, FormaPagamento forma) {
        if (despesas == null) {
            return BigDecimal.ZERO;
        }
        return despesas.stream()
                .filter(d -> forma == null || d.formaPagamento() == forma)
                .map(d -> d.valor() == null ? BigDecimal.ZERO : d.valor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void adicionarResumoConsulta(Document document, ConsultaMembro consulta) {
        Paragraph titulo = new Paragraph("Resumo", FONTE_SECAO);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        PdfPTable tabela = new PdfPTable(new float[]{2.2f, 1.1f, 1.6f, 1.6f, 1.7f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Tipo", "Qtd.", "Total PIX", "Total Dinheiro", "Total Geral"}) {
            tabela.addCell(cabecalho(coluna));
        }

        BigDecimal totalPix = BigDecimal.ZERO;
        BigDecimal totalDinheiro = BigDecimal.ZERO;

        BigDecimal dizPix = somarDizimos(consulta.dizimos(), FormaPagamento.PIX);
        BigDecimal dizDin = somarDizimos(consulta.dizimos(), FormaPagamento.DINHEIRO);
        tabela.addCell(celula("Dízimos", Element.ALIGN_LEFT, FONTE_NORMAL));
        tabela.addCell(celula(String.valueOf(consulta.dizimos().size()), Element.ALIGN_CENTER, FONTE_NORMAL));
        tabela.addCell(celula(dizPix.signum() == 0 ? "—" : moeda(dizPix), Element.ALIGN_RIGHT, FONTE_NORMAL));
        tabela.addCell(celula(dizDin.signum() == 0 ? "—" : moeda(dizDin), Element.ALIGN_RIGHT, FONTE_NORMAL));
        tabela.addCell(celula(moeda(dizPix.add(dizDin)), Element.ALIGN_RIGHT, FONTE_TOTAL));
        totalPix = totalPix.add(dizPix);
        totalDinheiro = totalDinheiro.add(dizDin);

        BigDecimal ofPix = somarOfertasConsulta(consulta.ofertas(), FormaPagamento.PIX);
        BigDecimal ofDin = somarOfertasConsulta(consulta.ofertas(), FormaPagamento.DINHEIRO);
        tabela.addCell(celula("Ofertas", Element.ALIGN_LEFT, FONTE_NORMAL));
        tabela.addCell(celula(String.valueOf(consulta.ofertas().size()), Element.ALIGN_CENTER, FONTE_NORMAL));
        tabela.addCell(celula(ofPix.signum() == 0 ? "—" : moeda(ofPix), Element.ALIGN_RIGHT, FONTE_NORMAL));
        tabela.addCell(celula(ofDin.signum() == 0 ? "—" : moeda(ofDin), Element.ALIGN_RIGHT, FONTE_NORMAL));
        tabela.addCell(celula(moeda(ofPix.add(ofDin)), Element.ALIGN_RIGHT, FONTE_TOTAL));
        totalPix = totalPix.add(ofPix);
        totalDinheiro = totalDinheiro.add(ofDin);

        BigDecimal dePix = somarDespesasConsulta(consulta.despesas(), FormaPagamento.PIX);
        BigDecimal deDin = somarDespesasConsulta(consulta.despesas(), FormaPagamento.DINHEIRO);
        tabela.addCell(celula("Despesas vinculadas", Element.ALIGN_LEFT, FONTE_NORMAL));
        tabela.addCell(celula(String.valueOf(consulta.despesas().size()), Element.ALIGN_CENTER, FONTE_NORMAL));
        tabela.addCell(celula(dePix.signum() == 0 ? "—" : moeda(dePix), Element.ALIGN_RIGHT, FONTE_NORMAL));
        tabela.addCell(celula(deDin.signum() == 0 ? "—" : moeda(deDin), Element.ALIGN_RIGHT, FONTE_NORMAL));
        tabela.addCell(celula(moeda(dePix.add(deDin)), Element.ALIGN_RIGHT, FONTE_TOTAL));

        tabela.addCell(total("Totais (Dízimos + Ofertas)", Element.ALIGN_LEFT));
        tabela.addCell(total("", Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(totalPix), Element.ALIGN_RIGHT));
        tabela.addCell(total(moeda(totalDinheiro), Element.ALIGN_RIGHT));
        tabela.addCell(total(moeda(totalPix.add(totalDinheiro)), Element.ALIGN_RIGHT));

        document.add(tabela);
    }

    private void adicionarDetalheDizimosConsulta(Document document, List<Dizimo> dizimos) {
        Paragraph titulo = new Paragraph("Detalhe dos Dízimos", FONTE_SECAO);
        titulo.setSpacingBefore(18);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        if (dizimos == null || dizimos.isEmpty()) {
            document.add(new Paragraph("Nenhum dízimo vinculado a este membro.", FONTE_NORMAL));
            return;
        }

        PdfPTable tabela = new PdfPTable(new float[]{1.4f, 1.4f, 2f, 3.4f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Data", "Forma", "Valor", "Observação"}) {
            tabela.addCell(cabecalho(coluna));
        }

        BigDecimal total = BigDecimal.ZERO;
        for (Dizimo dizimo : dizimos) {
            tabela.addCell(celula(dizimo.getData() == null ? "—" : dizimo.getData().format(DATA_FMT),
                    Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(dizimo.getFormaPagamento() == FormaPagamento.DINHEIRO ? "Dinheiro" : "PIX",
                    Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(dizimo.getValor()), Element.ALIGN_RIGHT, FONTE_NORMAL));
            tabela.addCell(celula(valorOuTraco(dizimo.getObservacao()), Element.ALIGN_LEFT, FONTE_NORMAL));
            total = total.add(dizimo.getValor() == null ? BigDecimal.ZERO : dizimo.getValor());
        }

        PdfPCell rotuloTotal = total("Total de dízimos (" + dizimos.size() + " lançamento(s))", Element.ALIGN_RIGHT);
        rotuloTotal.setColspan(2);
        tabela.addCell(rotuloTotal);
        tabela.addCell(total(moeda(total), Element.ALIGN_RIGHT));
        tabela.addCell(total("", Element.ALIGN_LEFT));

        document.add(tabela);
    }

    @Override
    public byte[] gerarDemonstrativoFechamento(DemonstrativoFechamento demonstrativo) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            adicionarLogo(document);
            adicionarTituloGenerico(document, "Demonstrativo do Fechamento",
                    "Mês/Ano: " + periodoFechamento(demonstrativo.inicio(), demonstrativo.fim())
                            + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT));
            adicionarTabelaFechamento(document, demonstrativo);
            adicionarResumoFechamento(document, demonstrativo);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar demonstrativo de fechamento PDF: " + e.getMessage(), e);
        }
    }

    /** Mês/Ano quando o período cobre um mês inteiro; senão, o intervalo de datas. */
    private String periodoFechamento(LocalDate inicio, LocalDate fim) {
        if (inicio == null && fim == null) {
            return "Todo o período";
        }
        if (inicio != null && fim != null
                && inicio.getDayOfMonth() == 1
                && inicio.getYear() == fim.getYear()
                && inicio.getMonth() == fim.getMonth()
                && fim.equals(inicio.with(TemporalAdjusters.lastDayOfMonth()))) {
            String mes = inicio.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
            mes = mes.substring(0, 1).toUpperCase(new Locale("pt", "BR")) + mes.substring(1);
            return mes + "/" + inicio.getYear();
        }
        return (inicio == null ? "…" : inicio.format(DATA_FMT))
                + " a " + (fim == null ? "…" : fim.format(DATA_FMT));
    }

    private void adicionarTabelaFechamento(Document document, DemonstrativoFechamento d) {
        PdfPTable tabela = new PdfPTable(new float[]{2.7f, 2.7f, 1.5f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Descrição", "Detalhe", "Valor"}) {
            tabela.addCell(cabecalho(coluna));
        }

        // Verde: entradas totais (dízimos + ofertas contabilizadas no Dashboard)
        PdfPCell entradas = celulaFechamento("Total de Entradas de Ofertas e Dízimos",
                COR_FECHAMENTO_VERDE, FONTE_DESTAQUE, Element.ALIGN_LEFT);
        entradas.setColspan(2);
        tabela.addCell(entradas);
        tabela.addCell(celulaFechamento(moeda(d.totalEntradas()), COR_FECHAMENTO_VERDE, FONTE_TOTAL, Element.ALIGN_RIGHT));
        linhaEmBrancoFechamento(tabela);

        // Azul: PIX e Dinheiro para a Sede + total 70%
        linhaFechamento(tabela, "Pix para a Sede", "Dízimos + ofertas via PIX",
                moeda(d.pixSede()), COR_FECHAMENTO_AZUL, FONTE_NORMAL);
        linhaFechamento(tabela, "Dinheiro para a Sede", "Dízimos + Ofertas em dinheiro",
                moeda(d.dinheiroSede()), COR_FECHAMENTO_AZUL, FONTE_NORMAL);
        linhaFechamento(tabela, "Total 70%", "70% das Entradas",
                moeda(d.setentaPorCento()), COR_FECHAMENTO_AZUL, FONTE_TOTAL);
        linhaEmBrancoFechamento(tabela);

        // Rosa: total 30%, despesas e valor do investimento (30% - despesas)
        linhaFechamento(tabela, "Total 30%", "30% das entradas",
                moeda(d.trintaPorCento()), COR_FECHAMENTO_ROSA, FONTE_TOTAL);
        linhaFechamento(tabela, "Despesas", "Valor das despesas pagas",
                moeda(d.despesas()), COR_FECHAMENTO_ROSA, FONTE_NORMAL);
        linhaFechamento(tabela, "Valor para Investimentos (Investimento 1)", "30% das entradas – despesas pagas",
                moeda(d.investimento()), COR_FECHAMENTO_ROSA, FONTE_NORMAL);
        linhaEmBrancoFechamento(tabela);

        // Amarelo: investimentos cadastrados no sistema
        List<ReservaInvestimento> investimentos = d.investimentos();
        if (investimentos == null || investimentos.isEmpty()) {
            linhaFechamento(tabela, "Investimentos cadastrados", "Nenhum investimento cadastrado no sistema",
                    moeda(BigDecimal.ZERO), COR_FECHAMENTO_AMARELO, FONTE_NORMAL);
        } else {
            for (ReservaInvestimento investimento : investimentos) {
                String nome = investimento.getNome() == null || investimento.getNome().isBlank()
                        ? "Investimento" : investimento.getNome();
                linhaFechamento(tabela, nome, "",
                        moeda(investimento.saldoAtual()), COR_FECHAMENTO_AMARELO, FONTE_NORMAL);
            }
            linhaFechamento(tabela, "Total de Investimentos", "Valor investimentos",
                    moeda(d.totalInvestimentos()), COR_FECHAMENTO_AMARELO, FONTE_TOTAL);
        }

        document.add(tabela);
    }

    /** Linha em branco entre os blocos de cor (como na planilha modelo do fechamento). */
    private void linhaEmBrancoFechamento(PdfPTable tabela) {
        PdfPCell vazia = new PdfPCell(new Phrase(" ", FONTE_NORMAL));
        vazia.setColspan(3);
        vazia.setFixedHeight(12f);
        vazia.setBorder(Rectangle.NO_BORDER);
        vazia.setPadding(0);
        tabela.addCell(vazia);
    }

    private void linhaFechamento(PdfPTable tabela, String descricao, String detalhe, String valor,
                                 Color cor, Font fonteValor) {
        tabela.addCell(celulaFechamento(descricao, cor, FONTE_DESTAQUE, Element.ALIGN_LEFT));
        tabela.addCell(celulaFechamento(detalhe, cor, FONTE_NORMAL, Element.ALIGN_LEFT));
        tabela.addCell(celulaFechamento(valor, cor, fonteValor, Element.ALIGN_RIGHT));
    }

    private PdfPCell celulaFechamento(String texto, Color cor, Font fonte, int alinhamento) {
        PdfPCell celula = new PdfPCell(new Phrase(texto, fonte));
        celula.setBackgroundColor(cor);
        celula.setHorizontalAlignment(alinhamento);
        celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celula.setPadding(8);
        return celula;
    }

    private void adicionarResumoFechamento(Document document, DemonstrativoFechamento d) {
        Paragraph composicao = new Paragraph(
                "Composição das entradas: dízimos " + moeda(d.totalDizimos())
                        + " + ofertas (contabilizadas no Dashboard) " + moeda(d.totalOfertas())
                        + " = " + moeda(d.totalEntradas()) + ".",
                FONTE_SUBTITULO);
        composicao.setSpacingBefore(14);
        document.add(composicao);

        Paragraph legenda = new Paragraph(
                "Regra do fechamento: 70% das entradas + 30% das entradas = total de entradas; "
                        + "Valor para Investimentos (Investimento 1) = 30% das entradas menos as despesas pagas do período.",
                FONTE_SUBTITULO);
        legenda.setSpacingBefore(4);
        document.add(legenda);
    }

    private void adicionarTituloGenerico(Document document, String tituloRelatorio, String subtituloTexto) {
        Paragraph igreja = new Paragraph("ASSEMBLEIA DE DEUS PSV", FONTE_TITULO);
        igreja.setAlignment(Element.ALIGN_CENTER);
        igreja.setSpacingBefore(10);
        igreja.setSpacingAfter(4);
        document.add(igreja);

        Paragraph titulo = new Paragraph(tituloRelatorio, FONTE_SECAO);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(4);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph(subtituloTexto, FONTE_SUBTITULO);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(14);
        document.add(subtitulo);
    }

    private void adicionarTituloCampanha(Document document, Campanha campanha, int totalOfertas) {
        String periodo = (campanha.getDataInicio() == null ? "…" : campanha.getDataInicio().format(DATA_FMT))
                + " a " + (campanha.getDataFim() == null ? "…" : campanha.getDataFim().format(DATA_FMT));
        adicionarTituloGenerico(document, "Relatório da Campanha: " + campanha.getNome(),
                campanha.getNome() + " (" + periodo + ")" + "   |   Ofertas recebidas: " + totalOfertas
                        + "   |   Situação: " + campanha.status(LocalDate.now()).getDescricao()
                        + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT));
    }

    private void adicionarProgressoCampanha(Document document, Campanha campanha) {
        Paragraph titulo = new Paragraph("Progresso da Campanha", FONTE_SECAO);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        PdfPTable tabela = new PdfPTable(new float[]{2.2f, 1.8f, 1.8f, 1.2f, 1.8f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Meta", "Arrecadado", "Falta", "Execução", "Situação"}) {
            tabela.addCell(cabecalho(coluna));
        }
        tabela.addCell(celula(moeda(campanha.getMeta()), Element.ALIGN_RIGHT, FONTE_NORMAL));
        tabela.addCell(celula(moeda(campanha.getTotalArrecadado()), Element.ALIGN_RIGHT, FONTE_TOTAL));
        tabela.addCell(celula(moeda(campanha.falta()), Element.ALIGN_RIGHT, FONTE_NORMAL));
        tabela.addCell(celula(percentual(campanha.getMeta(), campanha.getTotalArrecadado()),
                Element.ALIGN_CENTER, FONTE_NORMAL));
        tabela.addCell(celula(campanha.status(LocalDate.now()).getDescricao(), Element.ALIGN_CENTER, FONTE_NORMAL));

        document.add(tabela);
    }

    private void adicionarTabelaCampanhas(Document document, List<Campanha> campanhas) {
        PdfPTable tabela = new PdfPTable(new float[]{2.8f, 1.6f, 1.5f, 1.5f, 1f, 1.3f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Campanha", "Período", "Meta", "Arrecadado", "Execução", "Situação"}) {
            tabela.addCell(cabecalho(coluna));
        }

        BigDecimal totalArrecadado = BigDecimal.ZERO;
        if (campanhas == null || campanhas.isEmpty()) {
            PdfPCell vazia = new PdfPCell(new Phrase("Nenhuma campanha cadastrada.", FONTE_NORMAL));
            vazia.setColspan(6);
            vazia.setPadding(6);
            tabela.addCell(vazia);
        } else {
            for (Campanha campanha : campanhas) {
                String periodo = (campanha.getDataInicio() == null ? "…" : campanha.getDataInicio().format(DATA_FMT))
                        + " a " + (campanha.getDataFim() == null ? "…" : campanha.getDataFim().format(DATA_FMT));
                tabela.addCell(celula(valorOuTraco(campanha.getNome()), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(periodo, Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(moeda(campanha.getMeta()), Element.ALIGN_RIGHT, FONTE_NORMAL));
                tabela.addCell(celula(moeda(campanha.getTotalArrecadado()), Element.ALIGN_RIGHT, FONTE_TOTAL));
                tabela.addCell(celula(percentual(campanha.getMeta(), campanha.getTotalArrecadado()),
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(campanha.status(LocalDate.now()).getDescricao(),
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                totalArrecadado = totalArrecadado.add(campanha.getTotalArrecadado());
            }
        }

        tabela.addCell(total("Totais", Element.ALIGN_LEFT));
        tabela.addCell(total("", Element.ALIGN_CENTER));
        tabela.addCell(total("", Element.ALIGN_RIGHT));
        tabela.addCell(total(moeda(totalArrecadado), Element.ALIGN_RIGHT));
        tabela.addCell(total("", Element.ALIGN_CENTER));
        tabela.addCell(total("", Element.ALIGN_CENTER));

        document.add(tabela);
    }

    private void adicionarLogo(Document document) throws Exception {
        try (var entrada = getClass().getClassLoader().getResourceAsStream("logoAssembleiaDeusMaua.jpeg")) {
            if (entrada == null) {
                return;
            }
            Image logo = Image.getInstance(entrada.readAllBytes());
            logo.scaleToFit(180, 80);
            logo.setAlignment(Element.ALIGN_CENTER);
            document.add(logo);
        }
    }

    private void adicionarTitulo(Document document, LocalDate inicio, LocalDate fim) {
        Paragraph titulo = new Paragraph("Relatório de Dízimos e Ofertas por Membro", FONTE_TITULO);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingBefore(10);
        titulo.setSpacingAfter(4);
        document.add(titulo);

        String periodo = (inicio == null && fim == null)
                ? "Período: todo o período"
                : "Período: " + (inicio == null ? "…" : inicio.format(DATA_FMT))
                        + " a " + (fim == null ? "…" : fim.format(DATA_FMT));
        Paragraph subtitulo = new Paragraph(
                periodo + "   |   Gerado em: " + LocalDate.now().format(DATA_FMT), FONTE_SUBTITULO);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(14);
        document.add(subtitulo);
    }

    private void adicionarTabela(Document document, List<RelatorioMembro> linhas) {
        PdfPTable tabela = new PdfPTable(new float[]{3f, 1f, 1.4f, 1f, 1.4f, 1.3f, 1.5f});
        tabela.setWidthPercentage(100);

        for (String titulo : new String[]{"Membro", "Qtd. Dízimos", "Total Dízimos",
                "Qtd. Ofertas", "Total Ofertas", "Moeda", "Total Geral"}) {
            tabela.addCell(cabecalho(titulo));
        }

        BigDecimal somaDizimos = BigDecimal.ZERO;
        BigDecimal somaOfertas = BigDecimal.ZERO;
        long qtdDizimos = 0;
        long qtdOfertas = 0;

        if (linhas.isEmpty()) {
            PdfPCell vazia = new PdfPCell(new Phrase("Nenhum dízimo ou oferta no período.", FONTE_NORMAL));
            vazia.setColspan(7);
            vazia.setPadding(6);
            tabela.addCell(vazia);
        }

        for (RelatorioMembro linha : linhas) {
            tabela.addCell(celula(nomeComCargo(linha.getMembroNome(),
                    linha.getMembroId() == null ? null : linha.getCargoDescricao()), Element.ALIGN_LEFT, FONTE_NORMAL));
            tabela.addCell(celula(String.valueOf(linha.getQuantidadeDizimos()), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(linha.getTotalDizimos()), Element.ALIGN_RIGHT, FONTE_NORMAL));
            tabela.addCell(celula(String.valueOf(linha.getQuantidadeOfertas()), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(linha.getTotalOfertas()), Element.ALIGN_RIGHT, FONTE_NORMAL));
            tabela.addCell(celula(linha.getMoedasDescricao(), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(linha.totalGeral()), Element.ALIGN_RIGHT, FONTE_TOTAL));

            somaDizimos = somaDizimos.add(linha.getTotalDizimos());
            somaOfertas = somaOfertas.add(linha.getTotalOfertas());
            qtdDizimos += linha.getQuantidadeDizimos();
            qtdOfertas += linha.getQuantidadeOfertas();
        }

        tabela.addCell(total("Totais", Element.ALIGN_LEFT));
        tabela.addCell(total(String.valueOf(qtdDizimos), Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(somaDizimos), Element.ALIGN_RIGHT));
        tabela.addCell(total(String.valueOf(qtdOfertas), Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(somaOfertas), Element.ALIGN_RIGHT));
        tabela.addCell(total("", Element.ALIGN_LEFT));
        tabela.addCell(total(moeda(somaDizimos.add(somaOfertas)), Element.ALIGN_RIGHT));

        document.add(tabela);
    }

    /**
     * Detalhe oferta a oferta, agrupado por destino/tipo (para saber para onde foi cada oferta),
     * com subtotal por destino ao final de cada grupo.
     */
    private void adicionarDetalheOfertas(Document document, List<DetalheOferta> detalhes) {
        Paragraph titulo = new Paragraph("Detalhe das Ofertas por Destino", FONTE_SECAO);
        titulo.setSpacingBefore(18);
        titulo.setSpacingAfter(4);
        document.add(titulo);

        Paragraph legenda = new Paragraph(
                "Destino = para onde a oferta foi direcionada (missionária, Escola Bíblica Dominical, "
                        + "assistência social, uso interno congregação, alçada ou especial). "
                        + "A observação registra quem recebeu, quando informada no lançamento.",
                FONTE_SUBTITULO);
        legenda.setSpacingAfter(8);
        document.add(legenda);

        if (detalhes == null || detalhes.isEmpty()) {
            document.add(new Paragraph("Nenhuma oferta no período.", FONTE_NORMAL));
            return;
        }

        PdfPTable tabela = new PdfPTable(new float[]{1f, 1.8f, 1.9f, 1.35f, 0.85f, 1.15f, 1.9f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Data", "Destino (Tipo de Oferta)", "Membro", "Campanha",
                "Forma", "Valor", "Observação / Destinatário"}) {
            tabela.addCell(cabecalho(coluna));
        }

        Map<TipoOferta, List<DetalheOferta>> porTipo = new EnumMap<>(TipoOferta.class);
        for (DetalheOferta detalhe : detalhes) {
            porTipo.computeIfAbsent(detalhe.tipo(), t -> new java.util.ArrayList<>()).add(detalhe);
        }

        for (TipoOferta tipo : TipoOferta.values()) {
            List<DetalheOferta> grupo = porTipo.get(tipo);
            if (grupo == null || grupo.isEmpty()) {
                continue;
            }
            BigDecimal subtotal = BigDecimal.ZERO;
            for (DetalheOferta detalhe : grupo) {
                tabela.addCell(celula(detalhe.data() == null ? "—" : detalhe.data().format(DATA_FMT),
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(tipo.getDescricao(), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(nomeComCargo(detalhe.membroNome(), detalhe.cargo()), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(detalhe.campanhaNome() == null || detalhe.campanhaNome().isBlank()
                        ? "—" : detalhe.campanhaNome(), Element.ALIGN_LEFT, FONTE_NORMAL));
                tabela.addCell(celula(
                        detalhe.formaPagamento() == FormaPagamento.DINHEIRO ? "Dinheiro" : "PIX",
                        Element.ALIGN_CENTER, FONTE_NORMAL));
                tabela.addCell(celula(moeda(detalhe.valor()), Element.ALIGN_RIGHT, FONTE_NORMAL));
                tabela.addCell(celula(detalhe.observacao() == null || detalhe.observacao().isBlank()
                        ? "—" : detalhe.observacao(), Element.ALIGN_LEFT, FONTE_NORMAL));
                subtotal = subtotal.add(detalhe.valor() == null ? BigDecimal.ZERO : detalhe.valor());
            }
            PdfPCell rotuloSubtotal = total(
                    "Subtotal — " + tipo.getDescricao() + " (" + grupo.size() + " oferta(s))",
                    Element.ALIGN_RIGHT);
            rotuloSubtotal.setColspan(5);
            tabela.addCell(rotuloSubtotal);
            tabela.addCell(total(moeda(subtotal), Element.ALIGN_RIGHT));
            tabela.addCell(total("", Element.ALIGN_LEFT));
        }

        document.add(tabela);
    }

    /** Secao com os totais das ofertas vinculadas a campanhas (identifica a campanha de cada oferta). */
    private void adicionarOfertasPorCampanha(Document document, List<DetalheOferta> detalhes) {
        Paragraph titulo = new Paragraph("Ofertas por Campanha", FONTE_SECAO);
        titulo.setSpacingBefore(18);
        titulo.setSpacingAfter(8);
        document.add(titulo);

        Map<String, List<DetalheOferta>> porCampanha = new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        if (detalhes != null) {
            for (DetalheOferta detalhe : detalhes) {
                if (detalhe.campanhaNome() != null && !detalhe.campanhaNome().isBlank()) {
                    porCampanha.computeIfAbsent(detalhe.campanhaNome(), c -> new java.util.ArrayList<>()).add(detalhe);
                }
            }
        }

        if (porCampanha.isEmpty()) {
            document.add(new Paragraph("Nenhuma oferta vinculada a campanha no período.", FONTE_NORMAL));
            return;
        }

        PdfPTable tabela = new PdfPTable(new float[]{4f, 1.2f, 2f});
        tabela.setWidthPercentage(100);
        for (String coluna : new String[]{"Campanha", "Qtd. Ofertas", "Total"}) {
            tabela.addCell(cabecalho(coluna));
        }

        BigDecimal totalGeral = BigDecimal.ZERO;
        long totalQtd = 0;
        for (Map.Entry<String, List<DetalheOferta>> entrada : porCampanha.entrySet()) {
            BigDecimal subtotal = entrada.getValue().stream().map(DetalheOferta::valor)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            tabela.addCell(celula(entrada.getKey(), Element.ALIGN_LEFT, FONTE_NORMAL));
            tabela.addCell(celula(String.valueOf(entrada.getValue().size()), Element.ALIGN_CENTER, FONTE_NORMAL));
            tabela.addCell(celula(moeda(subtotal), Element.ALIGN_RIGHT, FONTE_NORMAL));
            totalGeral = totalGeral.add(subtotal);
            totalQtd += entrada.getValue().size();
        }

        tabela.addCell(total("Totais (campanhas)", Element.ALIGN_LEFT));
        tabela.addCell(total(String.valueOf(totalQtd), Element.ALIGN_CENTER));
        tabela.addCell(total(moeda(totalGeral), Element.ALIGN_RIGHT));

        document.add(tabela);
    }

    private void adicionarResumo(Document document, List<RelatorioMembro> linhas) {
        BigDecimal somaDizimos = linhas.stream().map(RelatorioMembro::getTotalDizimos).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal somaOfertas = linhas.stream().map(RelatorioMembro::getTotalOfertas).reduce(BigDecimal.ZERO, BigDecimal::add);

        Paragraph resumo = new Paragraph(
                "Total de dízimos: " + moeda(somaDizimos)
                        + "   |   Total de ofertas: " + moeda(somaOfertas)
                        + "   |   Total geral: " + moeda(somaDizimos.add(somaOfertas)),
                FONTE_RESUMO);
        resumo.setSpacingBefore(14);
        document.add(resumo);
    }

    private PdfPCell cabecalho(String texto) {
        return cabecalho(texto, FONTE_CABECALHO);
    }

    private PdfPCell cabecalho(String texto, Font fonte) {
        PdfPCell celula = new PdfPCell(new Phrase(texto, fonte));
        celula.setBackgroundColor(COR_CABECALHO);
        celula.setHorizontalAlignment(Element.ALIGN_CENTER);
        celula.setPadding(6);
        return celula;
    }

    /** Formas presentes num grupo: "PIX", "Dinheiro", "PIX + Dinheiro" ou "—". */
    private String moedasDescricao(Collection<FormaPagamento> formas) {
        if (formas == null || formas.isEmpty()) {
            return "—";
        }
        return formas.stream()
                .distinct()
                .sorted()
                .map(f -> f == FormaPagamento.DINHEIRO ? "Dinheiro" : "PIX")
                .collect(Collectors.joining(" + "));
    }

    /** Nome com etiqueta de identificação na frente (ex.: "Diácono · Maria Silva"); anônima fica sem etiqueta. */
    private String nomeComCargo(String nome, String cargo) {
        if (nome == null || cargo == null || cargo.isBlank() || nome.startsWith("Anônima")) {
            return nome;
        }
        return cargo + " · " + nome;
    }

    private PdfPCell celula(String texto, int alinhamento, Font fonte) {
        PdfPCell celula = new PdfPCell(new Phrase(texto, fonte));
        celula.setHorizontalAlignment(alinhamento);
        celula.setPadding(5);
        return celula;
    }

    /** Conta vencida: ainda não paga e com data de vencimento anterior a hoje. */
    private boolean despesaVencida(DetalheDespesa despesa) {
        return !despesa.paga() && despesa.dataVencimento() != null
                && despesa.dataVencimento().isBefore(LocalDate.now());
    }

    /**
     * Campo Observação da despesa: quando a conta não foi paga e está vencida,
     * destaca "VENCIDA" em vermelho (a observação original, se houver, vem depois).
     */
    private PdfPCell celulaObservacaoDespesa(DetalheDespesa despesa) {
        if (!despesaVencida(despesa)) {
            return celula(valorOuTraco(despesa.observacao()), Element.ALIGN_LEFT, FONTE_NORMAL);
        }
        Phrase frase = new Phrase();
        frase.add(new Chunk("VENCIDA", FONTE_VENCIDA));
        if (despesa.observacao() != null && !despesa.observacao().isBlank()) {
            frase.add(new Chunk(" — " + despesa.observacao(), FONTE_NORMAL));
        }
        PdfPCell celula = new PdfPCell(frase);
        celula.setHorizontalAlignment(Element.ALIGN_LEFT);
        celula.setPadding(5);
        return celula;
    }

    private PdfPCell total(String texto, int alinhamento) {
        PdfPCell celula = celula(texto, alinhamento, FONTE_TOTAL);
        celula.setBackgroundColor(COR_TOTAL);
        return celula;
    }

    private String moeda(BigDecimal valor) {
        return MOEDA.format(valor == null ? BigDecimal.ZERO : valor).replace('\u00A0', ' ');
    }
}
