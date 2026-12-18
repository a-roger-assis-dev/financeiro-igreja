package com.igreja.financeiro.infrastructure.config;

import com.igreja.financeiro.domain.model.CategoriaDespesa;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Na subida do sistema: garante que as colunas enum de CategoriaDespesa aceitem todas as
 * categorias do enum.
 *
 * O Hibernate, com ddl-auto=update, cria colunas novas mas NAO acrescenta valores a um
 * enum MySQL ja existente — sem esta correcao, lancar uma despesa com categoria nova
 * falharia com "Data truncated". Bancos recem-criados nao precisam da correcao e bancos
 * que nao usam enum MySQL (H2 dos testes) sao ignorados.
 */
@Component
public class MigracaoCategoriasDespesaInitializer implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(MigracaoCategoriasDespesaInitializer.class);

    /** Colunas enum que persistem CategoriaDespesa. */
    private static final String[][] COLUNAS = {
            {"despesas", "categoria"},
            {"itens_planejamento_orcamento", "categoria_despesa"},
    };

    private final JdbcTemplate jdbc;

    public MigracaoCategoriasDespesaInitializer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        for (String[] coluna : COLUNAS) {
            atualizarEnum(coluna[0], coluna[1]);
        }
    }

    private void atualizarEnum(String tabela, String coluna) {
        try {
            String declarado = colunaEnumDeclarada(tabela, coluna);
            if (declarado == null) {
                return; // sem coluna enum (H2 dos testes, ou tabela ainda nao criada)
            }

            List<String> atuais = valoresEnum(declarado);
            List<String> esperados = List.of(CategoriaDespesa.values()).stream()
                    .map(Enum::name)
                    .toList();

            List<String> faltando = esperados.stream().filter(v -> !atuais.contains(v)).toList();
            if (faltando.isEmpty()) {
                return;
            }

            String lista = esperados.stream().map(v -> "'" + v + "'").reduce((a, b) -> a + "," + b).orElse("");
            String nullability = colunaAnulavel(tabela, coluna) ? "" : " not null";
            jdbc.execute("alter table " + tabela + " modify column " + coluna + " enum(" + lista + ")" + nullability);
            LOG.info("Coluna {}.{} atualizada; categorias acrescentadas: {}", tabela, coluna, faltando);
        } catch (Exception e) {
            LOG.warn("Não foi possível atualizar a coluna {}.{} na subida: {}", tabela, coluna, e.getMessage());
        }
    }

    /** true quando a coluna aceita NULL (mantemos a regra existente ao alterar o enum). */
    private boolean colunaAnulavel(String tabela, String coluna) {
        try {
            List<Map<String, Object>> linhas = jdbc.queryForList(
                    "show columns from " + tabela + " like '" + coluna + "'");
            if (linhas.isEmpty()) {
                return true;
            }
            for (Map.Entry<String, Object> entrada : linhas.get(0).entrySet()) {
                if (entrada.getKey() != null && "null".equalsIgnoreCase(entrada.getKey())) {
                    return !"NO".equalsIgnoreCase(String.valueOf(entrada.getValue()));
                }
            }
        } catch (Exception ignorada) {
            // sem info: mantem anulavel (mais permissivo)
        }
        return true;
    }

    /** Tipo declarado da coluna (ex.: enum('AGUA','OUTRAS')) ou null quando nao e enum MySQL. */
    private String colunaEnumDeclarada(String tabela, String coluna) {
        List<Map<String, Object>> linhas;
        try {
            linhas = jdbc.queryForList("show columns from " + tabela + " like '" + coluna + "'");
        } catch (Exception e) {
            return null;
        }
        if (linhas.isEmpty()) {
            return null;
        }
        for (Map.Entry<String, Object> entrada : linhas.get(0).entrySet()) {
            if (entrada.getKey() != null && "type".equalsIgnoreCase(entrada.getKey())
                    && entrada.getValue() != null) {
                String tipo = entrada.getValue().toString().trim();
                return tipo.toLowerCase(Locale.ROOT).startsWith("enum(") ? tipo : null;
            }
        }
        return null;
    }

    /** Extrai os valores de um tipo enum declarado: enum('A','B') -> [A, B]. */
    private List<String> valoresEnum(String tipoEnum) {
        String interior = tipoEnum.substring(tipoEnum.indexOf('(') + 1, tipoEnum.lastIndexOf(')'));
        return java.util.Arrays.stream(interior.split(","))
                .map(String::trim)
                .map(v -> v.replace("'", ""))
                .filter(v -> !v.isEmpty())
                .toList();
    }
}
