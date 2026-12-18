package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.model.AcaoAuditoria;
import com.igreja.financeiro.domain.model.EntidadeAuditoria;
import com.igreja.financeiro.domain.model.HistoricoAlteracao;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.UsuarioAutenticado;
import com.igreja.financeiro.domain.port.out.HistoricoAlteracaoRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.port.out.UsuarioAtualPort;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Registra toda alteração em dízimos, ofertas e despesas: data/hora, quem fez,
 * campo alterado, valor antigo e valor novo. Grava uma linha por campo alterado
 * (e uma linha resumida em criação/exclusão).
 */
public class AuditoriaService {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final Locale LOCALE_BR = new Locale("pt", "BR");

    private static final Map<String, String> ROTULOS = Map.ofEntries(
            Map.entry("membroId", "Membro"),
            Map.entry("valor", "Valor"),
            Map.entry("formaPagamento", "Forma de pagamento"),
            Map.entry("data", "Data"),
            Map.entry("observacao", "Observação"),
            Map.entry("tipo", "Tipo"),
            Map.entry("campanhaId", "Campanha"),
            Map.entry("contabilizarDashboard", "Contabilizar no dashboard"),
            Map.entry("descricao", "Descrição"),
            Map.entry("categoria", "Categoria"),
            Map.entry("dataVencimento", "Vencimento"),
            Map.entry("paga", "Pago"),
            Map.entry("dataPagamento", "Data do pagamento"),
            Map.entry("reciboId", "Recibo"),
            Map.entry("tipoOfertaUtilizada", "Oferta utilizada"),
            Map.entry("comprovante", "Comprovante"));

    private final HistoricoAlteracaoRepositoryPort historico;
    private final UsuarioAtualPort usuarioAtual;
    /** Para mostrar o nome do membro em vez do número do id (null nos testes antigos). */
    private final MembroRepositoryPort membroRepository;

    public AuditoriaService(HistoricoAlteracaoRepositoryPort historico, UsuarioAtualPort usuarioAtual) {
        this(historico, usuarioAtual, null);
    }

    public AuditoriaService(HistoricoAlteracaoRepositoryPort historico, UsuarioAtualPort usuarioAtual,
                            MembroRepositoryPort membroRepository) {
        this.historico = historico;
        this.usuarioAtual = usuarioAtual;
        this.membroRepository = membroRepository;
    }

    /** Criação: grava uma linha com o resumo do registro criado. */
    public void registrarCriacao(EntidadeAuditoria entidade, Long registroId, Map<String, Object> valores) {
        gravar(entidade, registroId, AcaoAuditoria.CRIAR, null, null, resumo(valores));
    }

    /** Alteração: grava uma linha SOMENTE para cada campo cujo valor mudou. */
    public void registrarAlteracao(EntidadeAuditoria entidade, Long registroId,
                                   Map<String, Object> antes, Map<String, Object> depois) {
        if (antes == null || depois == null) {
            return;
        }
        for (Map.Entry<String, Object> entrada : depois.entrySet()) {
            String campo = entrada.getKey();
            Object valorAntigo = antes.get(campo);
            Object valorNovo = entrada.getValue();
            if (Objects.equals(valorAntigo, valorNovo)) {
                continue;
            }
            gravar(entidade, registroId, AcaoAuditoria.ALTERAR, campo,
                    formatar(campo, valorAntigo), formatar(campo, valorNovo));
        }
    }

    /** Exclusão: grava uma linha com o resumo do registro que foi excluído. */
    public void registrarExclusao(EntidadeAuditoria entidade, Long registroId, Map<String, Object> valores) {
        gravar(entidade, registroId, AcaoAuditoria.EXCLUIR, null, resumo(valores), null);
    }

    /** Anexar/remover comprovante: grava o nome do arquivo antigo e do novo. */
    public void registrarComprovante(EntidadeAuditoria entidade, Long registroId, AcaoAuditoria acao,
                                     String nomeAntigo, String nomeNovo) {
        gravar(entidade, registroId, acao, "comprovante",
                nomeAntigo == null ? null : nomeAntigo, nomeNovo == null ? null : nomeNovo);
    }

    private void gravar(EntidadeAuditoria entidade, Long registroId, AcaoAuditoria acao,
                        String campo, String valorAntigo, String valorNovo) {
        if (historico == null) {
            return;
        }
        UsuarioAutenticado usuario = usuarioAtual == null ? null
                : usuarioAtual.usuarioAtual().orElse(null);
        String nome = usuario != null && usuario.nome() != null ? usuario.nome() : "Sistema";
        String email = usuario != null ? usuario.email() : null;
        historico.salvar(new HistoricoAlteracao(null, entidade, registroId, acao,
                campo, valorAntigo, valorNovo, nome, email, LocalDateTime.now()));
    }

    /** Resumo de uma linha (criação/exclusão): "Membro: João · Valor: 100,00 · ...". */
    private String resumo(Map<String, Object> valores) {
        if (valores == null || valores.isEmpty()) {
            return null;
        }
        List<String> partes = new ArrayList<>();
        for (Map.Entry<String, Object> entrada : valores.entrySet()) {
            String rotulo = ROTULOS.getOrDefault(entrada.getKey(), entrada.getKey());
            String valor = formatar(entrada.getKey(), entrada.getValue());
            if (valor == null || valor.isBlank()) {
                continue;
            }
            partes.add(rotulo + ": " + valor);
        }
        return String.join(" · ", partes);
    }

    /** Converte o valor para texto legível em pt-BR (datas, dinheiro, enums, nome do membro). */
    private String formatar(String campo, Object valor) {
        if (valor == null) {
            return null;
        }
        if (valor instanceof BigDecimal decimal) {
            return NumberFormat.getCurrencyInstance(LOCALE_BR).format(decimal);
        }
        if (valor instanceof LocalDate data) {
            return data.format(FORMATO_DATA);
        }
        if (valor instanceof LocalDateTime dataHora) {
            return dataHora.format(FORMATO_DATA_HORA);
        }
        if (valor instanceof Boolean sim) {
            return sim ? "Sim" : "Não";
        }
        if (valor instanceof Enum<?> enumerado) {
            return enumerado.name().replace('_', ' ');
        }
        if ("membroId".equals(campo) && valor instanceof Long id) {
            return nomeMembro(id);
        }
        return String.valueOf(valor);
    }

    private String nomeMembro(Long membroId) {
        if (membroRepository == null || membroId == null) {
            return String.valueOf(membroId);
        }
        Optional<Membro> membro = membroRepository.findById(membroId);
        return membro.map(Membro::getNome)
                .map(nome -> nome + " (id " + membroId + ")")
                .orElseGet(() -> String.valueOf(membroId));
    }
}
