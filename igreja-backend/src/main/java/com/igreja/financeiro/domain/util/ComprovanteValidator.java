package com.igreja.financeiro.domain.util;

import com.igreja.financeiro.domain.exception.NegocioException;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.Set;

/** Regras de anexo de comprovante PIX: PDF ou imagem (print), até 3 MB; imagens são comprimidas/redimensionadas. */
public final class ComprovanteValidator {

    public static final long TAMANHO_MAXIMO = 3L * 1024 * 1024;
    private static final int MAX_DIMENSAO_IMAGEM = 1600;

    /** Resultado do processamento: bytes finais (imagem já comprimida), tipo do conteúdo final e nome para exibição/download. */
    public record ArquivoProcessado(byte[] conteudo, String tipo, String nome) {
    }
    private static final Set<String> TIPOS_PERMITIDOS = Set.of(
            "application/pdf", "image/png", "image/jpeg", "image/webp");

    private ComprovanteValidator() {
    }

    /** Valida conteúdo/tipo e devolve o tipo normalizado (image/jpg vira image/jpeg). */
    public static String validar(byte[] conteudo, String nomeOriginal, String tipoInformado) {
        if (conteudo == null || conteudo.length == 0) {
            throw new NegocioException("Envie um comprovante (PDF ou imagem) para anexar");
        }
        if (conteudo.length > TAMANHO_MAXIMO) {
            throw new NegocioException("Comprovante maior que 3 MB");
        }
        String tipo = resolverTipo(nomeOriginal, tipoInformado);
        if (!TIPOS_PERMITIDOS.contains(tipo)) {
            throw new NegocioException("Comprovante deve ser PDF ou imagem (PNG, JPG ou WEBP)");
        }
        return tipo;
    }

    /**
     * Valida e, para imagens legíveis pelo ImageIO, reduz para no máximo 1600px e
     * recomprime como JPEG (qualidade 0,82) — prints de celular caem de vários MB para centenas de KB.
     * Formatos não legíveis (ex.: WEBP sem plugin) são mantidos como enviados.
     */
    public static ArquivoProcessado processar(byte[] conteudo, String nomeOriginal, String tipoInformado) {
        String tipo = validar(conteudo, nomeOriginal, tipoInformado);
        if (!tipo.startsWith("image/")) {
            return new ArquivoProcessado(conteudo, tipo, nomeOriginal);
        }
        try {
            BufferedImage original = ImageIO.read(new ByteArrayInputStream(conteudo));
            if (original == null) {
                return new ArquivoProcessado(conteudo, tipo, nomeOriginal);
            }
            int maior = Math.max(original.getWidth(), original.getHeight());
            double escala = maior > MAX_DIMENSAO_IMAGEM ? (double) MAX_DIMENSAO_IMAGEM / maior : 1.0;
            int largura = Math.max(1, (int) Math.round(original.getWidth() * escala));
            int altura = Math.max(1, (int) Math.round(original.getHeight() * escala));
            BufferedImage reduzida = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = reduzida.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, largura, altura);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(original, 0, 0, largura, altura, null);
            g.dispose();

            ByteArrayOutputStream saida = new ByteArrayOutputStream();
            ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
            try (javax.imageio.stream.ImageOutputStream ios = ImageIO.createImageOutputStream(saida)) {
                writer.setOutput(ios);
                ImageWriteParam param = writer.getDefaultWriteParam();
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(0.82f);
                writer.write(null, new IIOImage(reduzida, null, null), param);
            } finally {
                writer.dispose();
            }
            String nomeJpg = nomeOriginal;
            if (nomeJpg != null) {
                nomeJpg = nomeJpg.replaceAll("(?i)\\.(png|webp)$", ".jpg");
            }
            return new ArquivoProcessado(saida.toByteArray(), "image/jpeg", nomeJpg);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao comprimir a imagem do comprovante", e);
        }
    }

    private static String resolverTipo(String nomeOriginal, String tipoInformado) {
        if (tipoInformado != null && !tipoInformado.isBlank() && !tipoInformado.contains("octet-stream")) {
            String tipo = tipoInformado.toLowerCase(Locale.ROOT).split(";")[0].trim();
            return tipo.equals("image/jpg") ? "image/jpeg" : tipo;
        }
        String nome = nomeOriginal == null ? "" : nomeOriginal.toLowerCase(Locale.ROOT);
        if (nome.endsWith(".pdf")) return "application/pdf";
        if (nome.endsWith(".png")) return "image/png";
        if (nome.endsWith(".jpg") || nome.endsWith(".jpeg")) return "image/jpeg";
        if (nome.endsWith(".webp")) return "image/webp";
        return "";
    }
}
