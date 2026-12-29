# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

Pastor e Tesoureiro da Igreja Ev. Assembléia de Deus PSV Mauá. São os únicos papéis com acesso ao sistema; membros aparecem apenas como cadastro e contribuintes. O trabalho principal é registrar dízimos, ofertas e despesas, acompanhar o resumo financeiro, controlar patrimônio, reservas, planejamento e campanhas, fechar o mês e prestar contas por meio de relatórios e recibos em PDF. (Confirmado em `docs/context.md` e na resposta de escopo da pessoa usuária.)

## Product Purpose

Dar ao Pastor e ao Tesoureiro uma visão confiável e rastreável das finanças da igreja local, com registros auditáveis, fechamento mensal que protege os lançamentos e documentos oficiais para prestação de contas. O sucesso é conseguir operar o dia a dia financeiro e responder "quanto entrou, quanto saiu, para onde foi e quem alterou" sem retrabalho.

## Positioning

Não é um ERP genérico nem um painel de vendas: é um livro-caixa eclesiástico com rastreabilidade, fechamento mensal imutável, prestação de contas em PDF e cuidado pastoral com pessoas e patrimônio. O sistema une a rotina administrativa do tesoureiro à responsabilidade de mordomia cristã.

## Operating Context

- Uso em navegador desktop no escritório da igreja e na rotina do tesoureiro, com telas densas de dados, filtros por período, tabelas, formulários e muitos cards no dashboard. (Inferido do código e de `docs/context.md`.)
- A pessoa usuária confirmou: tema escuro por padrão, com alternância de tema preservada e preferência salva no navegador.
- A pessoa usuária pediu um redesenho mais sóbrio e profissional para usuários enterprise, sem perder o estilo inovador e disruptivo (contexto de tesouraria, prestação de contas e auditoria).
- Rotina mensal: lançamentos recorrentes, conferência de contas vencidas/vencendo, importação CSV, fechamento do mês, geração de relatórios PDF, recibos, histórico de auditoria e consulta de histórico por membro.
- Interface em português do Brasil, valores em R$, terminologia eclesiástica e nomes de ministério preservados.

## Capabilities and Constraints

- Stack existente: Angular 22 com componentes standalone, signals, Reactive Forms, RxJS e CSS próprio; sem framework de UI externo. Backend Spring Boot 4 / Java 21 com MySQL 8; API em `/api`.
- Funcionalidades que não podem ser perdidas: login restrito a Pastor/Tesoureiro com bloqueio por força bruta; membros; departamentos; dízimos; ofertas; despesas; patrimônio; reservas e investimentos; planejamento; campanhas; consulta de histórico por membro; recibo de pagamento; fechamento mensal; auditoria; troca/redefinição de senha; importação CSV; dashboard com cards ocultáveis e reordenáveis, máscara de valores e lembretes.
- Regras de domínio e contratos da API-web devem permanecer intactos; o redesenho é de experiência e interface, não de comportamento de negócio.
- A pessoa usuária autorizou reorganizar layout, hierarquia, agrupamento, navegação e apresentação dos cards, mantendo todas as funções, dados e fluxos acessíveis. (Confirmado na resposta "Reorganizar layout, manter funções".)
- Escopo confirmado: aplicação inteira — login, shell/menu, dashboard e todas as telas internas compartilham o novo mundo visual.
- Restrição operacional do projeto: nunca rebuildar `dist/`, `src/main/resources/static/` ou `deploy/` sem pedido explícito; validação do frontend com build para uma pasta temporária em `/tmp/opencode`.

## Brand Commitments

- Nome exibido: Igreja Ev. Assembléia de Deus PSV Mauá.
- Logotipo oficial disponível em `igreja-frontend/public/logoAssembleiaDeusMaua.jpeg` e `igreja-frontend/public/logoAssembleiaDeusMaua.jpeg`; o logotipo deve continuar reconhecível e legível.
- Liderança referenciada na marca: Pastor Marcos Barreto.
- Briefing vinculante da pessoa usuária: design futurista, com fundos chamativos e inovadores, para a aplicação financeira da igreja; na revisão seguinte, mais sóbrio e profissional para usuários enterprise, sem perder o estilo inovador e disruptivo. (Confirmado nas solicitações.)
- Valores de marca: reverência, confiança, clareza, mordomia responsável e cuidado com pessoas; evitar aparência de banco comercial genérico ou de startup de criptomoedas. (Inferido do contexto e do posicionamento.)

## Evidence on Hand

- Aplicação funcional em `igreja-frontend/` com rotas, componentes e estilos existentes; frontend em execução em `http://localhost:4200` e backend em `http://localhost:8080` durante o desenvolvimento.
- Documentação interna: `docs/context.md`, `docs/dominio-regras.md`, `docs/api-contratos.md`, `docs/relatorios-pdf.md`, `docs/tarefas.md`.
- Logotipo da igreja em `igreja-frontend/public/logoAssembleiaDeusMaua.jpeg` e `igreja-frontend/logoAssembleiaDeusMaua.jpeg`.
- Design system atual em `design-system/igreja-financeiro/MASTER.md` (mundo Brasa de Conselho, densidade de dashboard); `DESIGN.md` e `.impeccable/design.json` registram os tokens normativos.
- Sem dados reais de produção disponíveis para demonstração visual; qualquer conteúdo de exemplo em capturas ou protótipos deve ser explicitamente identificado como sintético.

## Product Principles

1. **Clareza que presta contas:** qualquer visão financeira deve permitir entender entradas, saídas, saldo e responsáveis rapidamente, sem esconder contexto.
2. **Rastreabilidade sem atrito:** toda ação relevante deve deixar claro o que será registrado, alterado ou bloqueado, com confirmação e histórico.
3. **Mordomia com reverência:** a interface pode ser ousada e futurista, mas nunca trivializa dinheiro, pessoas ou o propósito espiritual da igreja.
4. **Densidade com respiro:** a rotina do tesoureiro exige muitos dados na mesma tela; hierarquia, agrupamento e tipografia devem tornar o denso escaneável em vez de escondê-lo.
5. **Confiança operacional:** estados de erro, vazio, carregamento, bloqueio, permissão e sucesso devem ser tão cuidados quanto a tela ideal.

## Accessibility & Inclusion

- Manter foco visível para navegação por teclado, contraste mínimo de 4,5:1 em texto normal e 3:1 em texto grande, alvos de toque/clique confortáveis e uso sem dependência exclusiva de cor.
- Respeitar `prefers-reduced-motion`: movimento é assinatura, nunca requisito para compreender ou operar.
- Manter a responsividade existente (do mobile ao desktop) sem rolagem horizontal; layout deve funcionar em 375 px, 768 px, 1024 px e 1440 px. (Inferido do design system anterior e das regras do projeto.)
- Preservar rótulos, mensagens de erro e terminologia em pt-BR já compreendidos pela pessoa usuária.
