---
version: 1
slug: "dashboard"
primary_target: "dashboard"
related_targets: []
---

# Surface brief — /dashboard

- **Scope:** aplicação inteira (login, shell, dashboard e telas internas).
- **Mode:** Operate.
- **Audience:** Pastor e Tesoureiro da Igreja Ev. Assembléia de Deus PSV Mauá; contexto de uso enterprise (rotina densa de tesouraria, prestação de contas e auditoria).
- **Job:** registrar, conferir e prestar contas da mordomia financeira da igreja; fechar o mês com rastreabilidade.
- **Constraints:** preservar todas as funções, dados, fluxos, regras de domínio e PDFs; reorganizar layout é permitido; tema escuro por padrão com alternância salva; pt-BR e R$; Angular 22 + CSS próprio; sem framework de UI externo; soar sóbrio e profissional para usuários enterprise sem perder o caráter inovador e disruptivo.
- **Open decisions:** nenhuma bloqueante; dados de demonstração em capturas serão sintéticos.

## Direction contract

- **THESIS:** O livro-caixa noturno de padrão institucional: a solenidade de uma sala de conselho ao anoitecer, com números gravados em serifa e uma única linha viva de brasa que lembra que por trás do registro há uma comunidade. Recusa o dashboard SaaS azul-marinho e o espetáculo; mantém o calor e a assinatura viva como inovação contida.
- **OWN-WORLD:** Grafite quente `#0b0a09`, superfícies `#12100e`/`#1a1613`, bordas finas `#28221d`/`#3e342c`, areia `#f1e9df`, brasa `#e8602a`, latão `#d3a04a`, oliva `#a4c08a`, terracota `#e88474`. Display e números-âncora em Libre Bodoni (500/600); interface em Archivo (400–700). Raios contidos (8–12px), sombras quase ausentes, zero vidro, zero gradiente decorativo; tema claro em papel de ata.
- **STORY:** Ao abrir, o Pastor/Tesoureiro entende o saldo do período em um relance, percebe o que exige atenção (contas vencidas, fechamento, campanhas) e segue para lançar, filtrar ou prestar contas sem aprender um novo modelo de navegação.
- **FIRST VIEWPORT:** Shell com rail lateral em grafite (marca e logotipo, navegação padrão em grupos com ícones lineares, usuário e tema no rodapé) e topbar com rota em microcaixa alta, data e selo de sessão; o dashboard abre com o card "Saldo no período" em escala monumental e serifa Libre Bodoni, entradas e saídas ao lado, filtros de período como controles padrão e o restante dos cards em grade de 12 colunas. O campo de brasas vive atrás do shell/login, contido na faixa inferior (~84px), mais discreto e sóbrio.
- **FORM:** Direção própria grounded "Brasa de Conselho" (candidata 4), evolução institucional do mundo anterior; seed:29f0a78cc90d6f7c.
- **FINISH:** "unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance"
