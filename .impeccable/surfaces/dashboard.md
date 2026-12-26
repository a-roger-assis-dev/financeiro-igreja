---
version: 1
slug: "dashboard"
primary_target: "dashboard"
related_targets: []
---

# Surface brief — /dashboard

- **Scope:** aplicação inteira (login, shell, dashboard e telas internas).
- **Mode:** Operate.
- **Audience:** Pastor e Tesoureiro da Igreja Ev. Assembléia de Deus PSV Mauá.
- **Job:** registrar, conferir e prestar contas da mordomia financeira da igreja; fechar o mês com rastreabilidade.
- **Constraints:** preservar todas as funções, dados, fluxos, regras de domínio e PDFs; reorganizar layout é permitido; tema escuro por padrão com alternância salva; pt-BR e R$; Angular 22 + CSS próprio; sem framework de UI externo.
- **Open decisions:** nenhuma bloqueante; dados de demonstração em capturas serão sintéticos.

## Direction contract

- **THESIS:** O painel financeiro como uma vigília diante de uma fogueira: um livro-caixa confiável cuja luz vem da própria igreja, recusando o dashboard SaaS azul-marinho com cartões de vidro e acentos ciano.
- **OWN-WORLD:** Noite quente `#0d0907`, carvão `#18110d`, superfícies opacas em camadas, brasa `#ff6a2b`, âmbar `#ffb24a`, cinza-dourado; display e números-âncora em Unbounded, interface em Onest; cantos firmes, filetes quentes, zero vidro decorativo.
- **STORY:** Ao abrir, o Pastor/Tesoureiro entende o saldo do período em um relance, percebe o que exige atenção (contas vencidas, fechamento, campanhas) e segue para lançar, filtrar ou prestar contas sem aprender um novo modelo de navegação.
- **FIRST VIEWPORT:** Shell com rail lateral em carvão (marca e logotipo, navegação padrão com ícones lineares, usuário e tema no rodapé) e área principal com faixa de contexto no topo; o dashboard abre com o card "Saldo no período" em escala monumental, entradas e saídas ao lado, filtros de período como controles padrão e o restante dos cards em grade de 12 colunas. O fundo de brasas vive atrás do shell, mais forte na borda inferior e ao redor do resumo, nunca sob o texto.
- **FORM:** Direção própria grounded "Brasa de Pentecostes", 7ª da lista ordenada por ressonância; seed:1179231bd6b9f815.
- **FINISH:** "unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance"
