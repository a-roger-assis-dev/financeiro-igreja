package com.igreja.financeiro;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class IgrejaFinanceiroApplicationTests {

    @Autowired
    private MockMvc mvc;

    private org.springframework.mock.web.MockHttpSession sessao;

    /** Executa a chamada com a sessão do login (todas as rotas /api/** exigem Pastor/Tesoureiro logado). */
    private org.springframework.test.web.servlet.ResultActions performComSessao(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder builder) throws Exception {
        return mvc.perform(builder.session(sessao));
    }

    @Test
    void semSessaoRetorna401() throws Exception {
        mvc.perform(get("/api/resumo")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/membros")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/departamentos")).andExpect(status().isUnauthorized());
        // login e esqueci-senha são públicos (resposta genérica, sem revelar dados)
        mvc.perform(post("/api/auth/esqueci-senha").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ninguem@email.com\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void fluxoCompletoMembroDizimoOfertaDespesaEResumo() throws Exception {
        // Login com o pastor padrão criado na subida (senha inicial) + troca obrigatória de senha
        sessao = (org.springframework.mock.web.MockHttpSession) mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"pastor@igreja.local\",\"senha\":\"igreja123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cargo").value("PASTOR"))
                .andExpect(jsonPath("$.trocarSenhaObrigatorio").value(true))
                .andReturn().getRequest().getSession(false);
        // Com troca obrigatória, rotas fora de /api/auth/** ficam bloqueadas (403)
        performComSessao(get("/api/resumo")).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/trocar-senha").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\":\"igreja123\",\"novaSenha\":\"nova1234\"}")
                        .session(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trocarSenhaObrigatorio").value(false));
        performComSessao(get("/api/resumo")).andExpect(status().isOk());

        String membro = performComSessao(post("/api/membros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Jose Santos\",\"email\":\"jose@email.com\",\"cpf\":\"529.982.247-25\",\"telefone\":\"(11) 99999-0001\",\"dataNascimento\":\"1985-03-15\",\"dataCasamento\":\"2010-07-20\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.dataNascimento").value("1985-03-15"))
                .andExpect(jsonPath("$.dataCasamento").value("2010-07-20"))
                .andExpect(jsonPath("$.cargo").value("MEMBRO"))
                .andReturn().getResponse().getContentAsString();
        Number membroId = com.jayway.jsonpath.JsonPath.read(membro, "$.id");

        // Nome precisa ter ao menos nome e sobrenome
        performComSessao(post("/api/membros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Mononimo\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Informe ao menos nome e sobrenome"));

        // Configuração global de aniversários no dashboard: todos aparecem ou nenhum aparece
        performComSessao(get("/api/configuracoes/aniversarios-dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exibirAniversariosDashboard").value(true));
        performComSessao(put("/api/configuracoes/aniversarios-dashboard").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"exibirAniversariosDashboard\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exibirAniversariosDashboard").value(false));
        performComSessao(get("/api/configuracoes/aniversarios-dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exibirAniversariosDashboard").value(false));
        performComSessao(put("/api/configuracoes/aniversarios-dashboard").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"exibirAniversariosDashboard\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exibirAniversariosDashboard").value(true));

        // Data de nascimento é opcional: cadastro sem informar aniversário/casamento é aceito
        String semAniversario = performComSessao(post("/api/membros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Sem Aniversario\",\"email\":\"sem.aniversario@email.com\",\"cpf\":\"12345678909\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dataNascimento").doesNotExist())
                .andExpect(jsonPath("$.dataCasamento").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        Number segundoMembroId = com.jayway.jsonpath.JsonPath.read(semAniversario, "$.id");

        // Departamentos: pode ter vários responsáveis, todos membros cadastrados
        String departamento = performComSessao(post("/api/departamentos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Louvor\",\"responsaveisIds\":[" + membroId + "," + segundoMembroId + "],\"tipoOferta\":\"ESPECIAL\",\"descricao\":\"Equipe de louvor\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.tipoOferta").value("ESPECIAL"))
                .andExpect(jsonPath("$.responsaveis.length()").value(2))
                .andExpect(jsonPath("$.responsaveis[0].id").value(membroId))
                .andExpect(jsonPath("$.responsaveis[0].nome").value("Jose Santos"))
                .andExpect(jsonPath("$.responsaveis[1].id").value(segundoMembroId))
                .andExpect(jsonPath("$.responsaveis[1].nome").value("Sem Aniversario"))
                .andReturn().getResponse().getContentAsString();
        Number departamentoId = com.jayway.jsonpath.JsonPath.read(departamento, "$.id");

        // Responsável inexistente na tabela de membros → 400
        performComSessao(post("/api/departamentos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Missões\",\"responsaveisIds\":[99999]}"))
                .andExpect(status().isBadRequest());

        // Sem nenhum responsável → 400
        performComSessao(post("/api/departamentos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Missões\",\"responsaveisIds\":[]}"))
                .andExpect(status().isBadRequest());

        performComSessao(post("/api/departamentos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"louvor\",\"responsaveisIds\":[" + membroId + "]}"))
                .andExpect(status().isBadRequest());

        performComSessao(put("/api/departamentos/" + departamentoId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Louvor\",\"responsaveisIds\":[" + membroId + "],\"tipoOferta\":\"MISSIONARIA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoOferta").value("MISSIONARIA"))
                .andExpect(jsonPath("$.responsaveis.length()").value(1))
                .andExpect(jsonPath("$.responsaveis[0].nome").value("Jose Santos"));

        performComSessao(get("/api/departamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Louvor"));

        performComSessao(delete("/api/departamentos/" + departamentoId))
                .andExpect(status().isNoContent());

        // E-mail/CPF vazios (campos sempre desabilitados no formulário) são gravados como NULL
        // e não podem colidir no índice UNIQUE entre membros diferentes
        performComSessao(post("/api/membros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Sem Contato 1\",\"email\":\"\",\"cpf\":\"\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.cpf").doesNotExist());
        performComSessao(post("/api/membros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Sem Contato 2\",\"email\":\"\",\"cpf\":\"\"}"))
                .andExpect(status().isCreated());

        performComSessao(post("/api/membros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Dup Teste\",\"email\":\"dup@email.com\",\"cpf\":\"52998224725\",\"telefone\":\"11999990001\",\"dataNascimento\":\"1990-05-20\",\"dataCasamento\":\"2012-01-10\"}"))
                .andExpect(status().isBadRequest());

        performComSessao(post("/api/dizimos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"membroId\":" + membroId + ",\"valor\":200.00,\"formaPagamento\":\"PIX\",\"data\":\"2026-12-01\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.membroNome").value("Jose Santos"));

        // Auditoria: criação, alteração e exclusão registradas com data/hora, quem fez, valor antigo e novo
        String dizimoAuditoriaJson = performComSessao(post("/api/dizimos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"membroId\":" + membroId + ",\"valor\":80.00,\"formaPagamento\":\"DINHEIRO\",\"data\":\"2026-12-05\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number dizimoAuditoriaId = com.jayway.jsonpath.JsonPath.read(dizimoAuditoriaJson, "$.id");

        performComSessao(put("/api/dizimos/" + dizimoAuditoriaId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"membroId\":" + membroId + ",\"valor\":95.00,\"formaPagamento\":\"PIX\",\"data\":\"2026-12-05\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(95.00));

        String historicoDizimo = performComSessao(get("/api/historico?entidade=DIZIMO&registroId=" + dizimoAuditoriaId))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertTrue(historicoDizimo.contains("\"acao\":\"CRIAR\""), historicoDizimo);
        org.junit.jupiter.api.Assertions.assertTrue(historicoDizimo.contains("\"acao\":\"ALTERAR\""), historicoDizimo);
        org.junit.jupiter.api.Assertions.assertTrue(historicoDizimo.contains("80,00"), historicoDizimo);
        org.junit.jupiter.api.Assertions.assertTrue(historicoDizimo.contains("95,00"), historicoDizimo);
        org.junit.jupiter.api.Assertions.assertTrue(historicoDizimo.contains("PIX"), historicoDizimo);
        org.junit.jupiter.api.Assertions.assertTrue(historicoDizimo.contains("DINHEIRO"), historicoDizimo);
        org.junit.jupiter.api.Assertions.assertTrue(historicoDizimo.contains("\"usuarioNome\":\"Pastor\""), historicoDizimo);
        org.junit.jupiter.api.Assertions.assertTrue(historicoDizimo.contains("\"dataHora\":"), historicoDizimo);

        // Paginação da auditoria: 15 registros por página por padrão no endpoint /paginado
        performComSessao(get("/api/historico/paginado?entidade=DIZIMO&registroId=" + dizimoAuditoriaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(15))
                .andExpect(jsonPath("$.conteudo.length()").value(3))
                .andExpect(jsonPath("$.totalElementos").value(3))
                .andExpect(jsonPath("$.totalPaginas").value(1));

        String historicoPagina0 = performComSessao(
                get("/api/historico/paginado?entidade=DIZIMO&registroId=" + dizimoAuditoriaId + "&tamanho=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(1))
                .andExpect(jsonPath("$.conteudo.length()").value(1))
                .andExpect(jsonPath("$.totalElementos").value(3))
                .andExpect(jsonPath("$.totalPaginas").value(3))
                .andReturn().getResponse().getContentAsString();
        Number primeiroId = com.jayway.jsonpath.JsonPath.read(historicoPagina0, "$.conteudo[0].id");

        String historicoPagina1 = performComSessao(
                get("/api/historico/paginado?entidade=DIZIMO&registroId=" + dizimoAuditoriaId + "&tamanho=1&pagina=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagina").value(1))
                .andExpect(jsonPath("$.conteudo.length()").value(1))
                .andReturn().getResponse().getContentAsString();
        Number segundoId = com.jayway.jsonpath.JsonPath.read(historicoPagina1, "$.conteudo[0].id");
        org.junit.jupiter.api.Assertions.assertNotEquals(primeiroId, segundoId);

        // Página além do fim volta para a última válida (como nas demais listagens)
        performComSessao(get("/api/historico/paginado?entidade=DIZIMO&registroId=" + dizimoAuditoriaId + "&tamanho=1&pagina=99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagina").value(2))
                .andExpect(jsonPath("$.conteudo.length()").value(1));

        // Exclusão também é registrada na auditoria
        performComSessao(delete("/api/dizimos/" + dizimoAuditoriaId)).andExpect(status().isNoContent());
        String historicoAposExcluir = performComSessao(get("/api/historico?entidade=DIZIMO&registroId=" + dizimoAuditoriaId))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertTrue(historicoAposExcluir.contains("\"acao\":\"EXCLUIR\""),
                historicoAposExcluir);

        // Filtro por período (dia inteiro) e por entidade — usa a data de hoje (o teste roda em qualquer dia)
        String hoje = java.time.LocalDate.now().toString();
        String historicoHoje = performComSessao(get("/api/historico?inicio=" + hoje + "&fim=" + hoje))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertTrue(historicoHoje.contains("\"entidade\":\"DIZIMO\""),
                historicoHoje);

        performComSessao(post("/api/ofertas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"membroId\":" + membroId + ",\"tipo\":\"MISSIONARIA\",\"valor\":50.00,\"formaPagamento\":\"DINHEIRO\",\"data\":\"2026-12-01\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.tipo").value("MISSIONARIA"));

        performComSessao(post("/api/despesas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Energia\",\"categoria\":\"ENERGIA\",\"valor\":120.00,\"formaPagamento\":\"PIX\",\"data\":\"2026-12-02\",\"dataVencimento\":\"2026-12-10\",\"paga\":false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dataVencimento").value("2026-12-10"))
                .andExpect(jsonPath("$.paga").value(false));

        // Filtro por situacao: a despesa criada e nao paga
        performComSessao(get("/api/despesas?paga=false"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].paga").value(false));
        performComSessao(get("/api/despesas?paga=true"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());

        // Despesa paga entra nas bases de cálculo do Dashboard; a não paga só é exibida.
        performComSessao(post("/api/despesas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Aluguel\",\"categoria\":\"ALUGUEL\",\"valor\":30.00,\"formaPagamento\":\"PIX\",\"data\":\"2026-12-03\",\"dataVencimento\":\"2026-12-05\",\"paga\":true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paga").value(true));

        performComSessao(post("/api/patrimonio").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Teclado\",\"categoria\":\"INSTRUMENTOS_MUSICAIS\",\"quantidade\":2,\"valorUnitario\":3000.00,\"dataAquisicao\":\"2026-01-10\",\"situacao\":\"BOM\",\"localizacao\":\"Templo\",\"numeroPatrimonio\":\"PAT-001\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valorTotal").value(6000.00));
        performComSessao(get("/api/patrimonio?situacao=BOM"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].descricao").value("Teclado"));
        performComSessao(get("/api/patrimonio?situacao=RUIM"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());

        String contaReserva = performComSessao(post("/api/reservas-investimentos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Reserva emergencia\",\"tipo\":\"RESERVA\",\"instituicao\":\"Banco X\",\"saldoInicial\":1000.00,\"ativo\":true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldoAtual").value(1000.00))
                .andReturn().getResponse().getContentAsString();
        Number contaId = com.jayway.jsonpath.JsonPath.read(contaReserva, "$.id");
        performComSessao(post("/api/reservas-investimentos/" + contaId + "/movimentacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"APORTE\",\"valor\":500.00,\"data\":\"2026-12-02\"}"))
                .andExpect(status().isCreated());
        performComSessao(post("/api/reservas-investimentos/" + contaId + "/movimentacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"RESGATE\",\"valor\":2000.00,\"data\":\"2026-12-03\"}"))
                .andExpect(status().isBadRequest());
        performComSessao(get("/api/reservas-investimentos/" + contaId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.saldoAtual").value(1500.00));

        String planejamentoResp = performComSessao(post("/api/planejamento").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ano\":2026,\"nome\":\"Orcamento 2026\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number planejamentoId = com.jayway.jsonpath.JsonPath.read(planejamentoResp, "$.id");
        performComSessao(post("/api/planejamento/" + planejamentoId + "/itens").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"RECEITA\",\"categoriaReceita\":\"DIZIMOS\",\"descricao\":\"Dizimos\",\"valorPrevisto\":1000.00}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valorRealizado").value(200.00))
                .andExpect(jsonPath("$.percentualExecucao").value(20.00));

        String campanhaResp = performComSessao(post("/api/campanhas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Construcao\",\"meta\":1000.00,\"dataInicio\":\"2026-12-01\",\"dataFim\":\"2026-12-31\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number campanhaId = com.jayway.jsonpath.JsonPath.read(campanhaResp, "$.id");
        performComSessao(post("/api/ofertas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"ALCADA\",\"valor\":200.00,\"formaPagamento\":\"PIX\",\"data\":\"2026-12-02\",\"campanhaId\":" + campanhaId + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.campanhaNome").value("Construcao"));
        performComSessao(post("/api/ofertas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"USO_INTERNO_CONGREGACAO\",\"valor\":999.00,\"formaPagamento\":\"PIX\",\"data\":\"2026-12-02\",\"contabilizarDashboard\":false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contabilizarDashboard").value(false));

        performComSessao(get("/api/campanhas/" + campanhaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalArrecadado").value(200.00))
                .andExpect(jsonPath("$.percentual").value(20.00))
                .andExpect(jsonPath("$.falta").value(800.00));

        performComSessao(get("/api/ofertas?campanhaId=" + campanhaId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].campanhaId").value(campanhaId.intValue()));
        performComSessao(get("/api/ofertas?semCampanha=true"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].campanhaId").isEmpty());

        performComSessao(get("/api/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDizimos").value(200.00))
                .andExpect(jsonPath("$.totalOfertas").value(250.00))
                // Card exibe todas as despesas; saldo considera só as pagas (30.00).
                .andExpect(jsonPath("$.totalDespesas").value(150.00))
                .andExpect(jsonPath("$.totalDespesasPagas").value(30.00))
                .andExpect(jsonPath("$.saldo").value(420.00))
                .andExpect(jsonPath("$.ofertasPorTipo.MISSIONARIA").value(50.00))
                // O card "Ofertas por tipo" traz todas as ofertas, inclusive as
                // com "contabilizar no dashboard" desmarcado
                .andExpect(jsonPath("$.ofertasPorTipo.USO_INTERNO_CONGREGACAO").value(999.00));

        // Demonstrativo de Fechamento em PDF: mesmos totais de entradas do Dashboard
        // (200 + 250 = 450; 70% = 315; 30% = 135) e cores/logo no PDF
        performComSessao(get("/api/relatorios/fechamento/pdf?inicio=2026-12-01&fim=2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition",
                        org.hamcrest.Matchers.containsString("demonstrativo-fechamento.pdf")));

        performComSessao(get("/api/membros?busca=Jose")).andExpect(status().isOk()).andExpect(jsonPath("$[0].nome").value("Jose Santos"));
        performComSessao(get("/api/naoexiste")).andExpect(status().isNotFound());
    }
}
