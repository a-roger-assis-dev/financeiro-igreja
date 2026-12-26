---
name: Igreja Financeiro
description: Sistema financeiro da Igreja Ev. Assembléia de Deus PSV Mauá — livro-caixa noturno iluminado por brasa viva.
colors:
  noite: "#0d0907"
  carvao: "#18110d"
  carvao-alto: "#221711"
  areia: "#f8efe6"
  areia-suave: "#d9c7b6"
  cinza-dourado: "#a99685"
  brasa: "#ff6a2b"
  brasa-hover: "#ff8449"
  ambar: "#ffb24a"
  oliva: "#b3cf7d"
  coral: "#ff8b78"
  bordo: "#33241b"
  bordo-forte: "#513829"
  entrada: "#120c09"
typography:
  display:
    fontFamily: "Unbounded, Onest, Segoe UI, system-ui, sans-serif"
    fontSize: "clamp(1.3rem, 2.2vw, 1.7rem)"
    fontWeight: 650
    lineHeight: "1.15"
    letterSpacing: "-0.025em"
  saldo:
    fontFamily: "Unbounded, Onest, Segoe UI, system-ui, sans-serif"
    fontSize: "clamp(1.85rem, 3.6vw, 3.15rem)"
    fontWeight: 650
    lineHeight: "1.08"
    letterSpacing: "-0.035em"
  valor:
    fontFamily: "Unbounded, Onest, Segoe UI, system-ui, sans-serif"
    fontSize: "1.3rem"
    fontWeight: 600
    lineHeight: "1.15"
    letterSpacing: "-0.02em"
  interface:
    fontFamily: "Onest, Segoe UI, system-ui, sans-serif"
    fontSize: "0.92rem"
    fontWeight: 400
    lineHeight: 1.5
    letterSpacing: "0em"
  rotulo:
    fontFamily: "Onest, Segoe UI, system-ui, sans-serif"
    fontSize: "0.68rem"
    fontWeight: 700
    lineHeight: 1.3
    letterSpacing: "0.09em"
rounded:
  sm: "8px"
  md: "10px"
  lg: "16px"
  xl: "22px"
  pill: "999px"
spacing:
  xs: "2px"
  sm: "4px"
  md: "8px"
  lg: "12px"
  xl: "16px"
  2xl: "24px"
components:
  button-primary:
    backgroundColor: "{colors.brasa}"
    textColor: "#1c0c05"
    rounded: "{rounded.md}"
    padding: "0.56rem 1rem"
  button-primary-hover:
    backgroundColor: "{colors.brasa-hover}"
    textColor: "#1c0c05"
    rounded: "{rounded.md}"
    padding: "0.56rem 1rem"
  button-secondary:
    backgroundColor: "{colors.carvao-alto}"
    textColor: "{colors.areia-suave}"
    rounded: "{rounded.md}"
    padding: "0.56rem 1rem"
  input:
    backgroundColor: "{colors.entrada}"
    textColor: "{colors.areia}"
    rounded: "{rounded.md}"
    padding: "0.56rem 0.72rem"
  card:
    backgroundColor: "{colors.carvao}"
    textColor: "{colors.areia}"
    rounded: "{rounded.lg}"
    padding: "1.15rem 1.3rem"
  card-saldo:
    backgroundColor: "{colors.carvao}"
    textColor: "{colors.areia}"
    rounded: "{rounded.lg}"
    padding: "1.6rem"
  badge:
    backgroundColor: "{colors.carvao-alto}"
    textColor: "{colors.areia-suave}"
    rounded: "{rounded.pill}"
    padding: "0.16rem 0.55rem"
  sidebar:
    backgroundColor: "#140e0a"
    textColor: "{colors.areia}"
    width: "276px"
---

# Design System: Igreja Financeiro

## Overview
**Creative North Star: "Brasa de Pentecostes"**

O sistema financeiro da igreja como uma vigília noturna diante de uma fogueira: o livro-caixa continua sóbrio, rastreável e reverente, mas a luz vem da própria igreja — brasa laranja, âmbar quente e carvão — em vez do dashboard SaaS azul-marinho com vidro e ciano. A cena física é o escritório da tesouraria ao anoitecer, depois do culto, com a tela iluminando quem confere contas e presta contas.

O tema escuro é o padrão da casa (noite quente `#0d0907`); o modo claro existe como alternativa salva no navegador e reinterpreta a mesma paleta em papel quente (`#f6ede2` de fundo, cartões `#fffaf4`, brasa `#cf4a12`). O movimento-assinatura é um campo de brasas em canvas, contido na faixa inferior da tela, atrás do shell e do login, que reage a estados de alerta e selagem sem nunca cruzar áreas de leitura.

A navegação e os controles permanecem familiares (modo Operate): rail lateral com grupos, topbar com rota e selo de sessão, cartões, tabelas, formulários e filtros convencionais. O mundo novo empresta tipo, paleta, densidade e a assinatura em brasas; a pessoa usuária não precisa aprender um novo modelo mental para lançar, filtrar ou fechar o mês.

**Key Characteristics:**
- Chão noturno quente com superfícies opacas em camadas e filetes cor de bordo.
- Dois timbres: Unbounded para títulos e números-âncora; Onest para operar.
- Brasa e âmbar como luz e ação; oliva para positivos e coral para negativos.
- Movimento-assinatura contido na borda inferior, pausado com aba oculta e estático em `prefers-reduced-motion`.
- Layout denso em grade de 12 colunas com respiro, sem glassmorphism decorativo nem contornos neon.

## Colors
Paleta de noite quente: carvão e bordo carregam a estrutura, brasa e âmbar carregam luz e ação, oliva e coral carregam significado financeiro. Contraste mínimo 4,5:1 em texto normal.

### Primary
- **Brasa** (`#ff6a2b`): ação primária, item ativo da navegação, seleção, trilho das barras e début da linha de brasa; no tema claro vira `#cf4a12`.
- **Brasa hover** (`#ff8449`): elevação de botões primários em hover.
- **Âmbar** (`#ffb24a`): links, ícones de destaque, trilho secundário do gráfico 70/30 e luz de foco; no tema claro `#a55f06`.
- **Sobre brasa** (`#1c0c05`): texto escuro sobre botões primários no tema escuro; no tema claro o texto sobre brasa é `#fff9f4`.

### Secondary
- **Areia** (`#f8efe6`): texto principal e números-âncora.
- **Areia suave** (`#d9c7b6`): texto de apoio, rótulos de botões secundários e itens de navegação.
- **Cinza-dourado** (`#a99685`): texto apagado, metadados, cabeçalhos de tabela e legendas.

### Neutral
- **Noite** (`#0d0907`): fundo da aplicação e da topbar.
- **Carvão** (`#18110d`): superfície de cartões, gaveta e rail lateral.
- **Carvão alto** (`#221711`): botões secundários, trilhos, chips e elevação tonal.
- **Bordô** (`#33241b`): bordas e linhas de tabela; **Bordô forte** (`#513829`) para contornos de inputs e controles.
- **Entrada** (`#120c09`): fundo de campos de formulário.

### Semantic
- **Oliva** (`#b3cf7d`): valores positivos (entradas), badges pagos e selo de sessão.
- **Coral** (`#ff8b78`): valores negativos (despesas), contas vencidas e erros.
- **Destrutivo** (`#c9432f`): preenchimento de ações destrutivas.

### Named Rules
**A luz vem da brasa.** Brasa e âmbar só aparecem onde há ação, foco ou dado vivo (entradas, gráficos, item ativo); não são confete decorativo espalhado pelo chão.

**Chão quente, nunca azul.** O fundo escuro é um marrom-noite quente; azul-marinho, ciano e vidro translúcido estão fora do mundo, assim como o cream frio no modo claro.

## Typography
**Display / Body Fonts:** Unbounded (variável, self-hosted em `/fonts/`) para display e números-âncora; Onest (variável, self-hosted em `/fonts/`) para interface, formulários, tabelas e texto corrido.

Unbounded dá voz monumental a títulos, marca, valores e percentuais; sua largura arredondada ainda cabe em rail de 276px e em cartões apertados. Onest mantém densidade e legibilidade de trabalho em tabelas, filtros e mensagens. Ambos são carregados de `/fonts/unbounded-latin*.woff2` e `/fonts/onest-latin*.woff2` com `unicode-range` latino/latino-estendido e `font-display: swap`.

### Hierarchy
- **Display** (Unbounded, 650, `clamp(1.3rem, 2.2vw, 1.7rem)`, line-height 1.15, tracking −0.025em): títulos `h1` de página; login chega a `clamp(1.65rem, 3.4vw, 2.85rem)` com tracking −0.035em.
- **Saldo monumental** (Unbounded, 650, `clamp(1.85rem, 3.6vw, 3.15rem)`, line-height 1.08, tracking −0.035em): número-âncora do card "Saldo no período"; no mobile `clamp(1.65rem, 9vw, 2.3rem)`.
- **Valor** (Unbounded, 600, 1.3rem, line-height 1.15, tracking −0.02em): totais de cartões e números de destaque; `font-variant-numeric: tabular-nums` em colunas de valor.
- **Título de seção** (Unbounded, 600, 1.02rem, tracking −0.015em): `h2` de cartões e formulários.
- **Interface** (Onest, 400–650, 0.92rem, line-height 1.5): corpo, inputs, botões, tabelas e navegação.
- **Rótulo** (Onest, 700, 0.68rem, tracking 0.09em, caixa alta): títulos de métricas de cartão, cabeçalhos de tabela e títulos de grupo da navegação (0.64rem, tracking 0.14em).

## Layout
- **Shell:** rail lateral fixo/sticky de 276px em carvão com marca, quatro grupos de navegação (Visão geral, Cadastros e lançamentos, Prestação de contas, Sistema), alternador de tema e usuário no rodapé; topbar sticky com rota, data e selo "Sessão protegida". Em largura ≤1024px o rail vira gaveta off-canvas de até 300px/86vw com scrim e fechamento por Escape.
- **Conteúdo:** `.area-principal` flexível, `main.conteudo` centralizado com largura máxima 1320px e padding `1.5rem 1.75rem 2.5rem`.
- **Dashboard:** grade de 12 colunas com `gap: 1rem` e variantes: `.grid-resumo` (saldo ocupa 6 colunas e 2 linhas; entradas/despesas 3 colunas cada; membros 6 colunas), `.grid-duplo` (2 × 6), `.grid-trio` (3 × 4) e `.dash-detalhes` (70/30: span 7 + span 5 acima de 1100px). Os cartões continuam com os mesmos controles de ocultar e arrastar, com arrasto restrito ao mesmo pai.
- **Breakpoints:** 1100px (grade simplificada para 2 colunas; saldo em largura total), 1024px (gaveta), 840px (login em coluna única), 680px (cartões em coluna única, padding 1rem), 560px (selo da topbar oculto).
- **Login:** composição em duas colunas (apresentação com logo, título, subtítulo, descrição e filete brasa; cartão de acesso) com largura máxima 1040px e `gap: clamp(2rem, 6vw, 5.5rem)`.
- **Ritmo de espaço:** base de 4px (`--space-xs` 2px a `--space-2xl` 24px); cartões usam 1.15rem–1.3rem de padding; listas de cartões em `1rem` de intervalo.
- **Assinatura de fundo:** canvas de brasas fixo atrás da aplicação, visualmente contido na faixa inferior (~132px) para nunca disputar leitura com título, tabelas ou cartões.

## Elevation & Depth
Profundidade é tonal e opaca: o fundo noite é o chão, o carvão dos cartões sobe um degrau e o carvão alto sobe outro. Bordas finas quentes separam planos; nada de `backdrop-filter` ou vidro decorativo. O card de saldo recebe um brilho radial de brasa no canto inferior direito e um filete horizontal brasa→âmbar na base. O login usa o mesmo brilho radial no topo do cartão.

**Shadow Vocabulary**
- **Baixa** (`0 1px 2px rgba(0, 0, 0, .45)` no escuro; `0 1px 2px rgba(73, 38, 16, .08)` no claro): lembretes e superfícies discretas.
- **Média** (`0 12px 34px -18px rgba(0, 0, 0, .85), 0 2px 8px rgba(0, 0, 0, .35)`): cartões, gaveta e controles principais.
- **Alta** (`0 30px 70px -30px rgba(0, 0, 0, .9), 0 8px 22px rgba(0, 0, 0, .45)`): cartão de login e peças focais.

**The Opaque Ground Rule.** Superfície é chão sólido em camadas tonais; vidro translúcido, desfoque decorativo e brilho neon não pertencem ao sistema.

## Shapes
Cantos firmes e generosos: controles e botões em 10px (`--radius` md), inputs e botões pequenos em 8–10px, cartões em 16px, cartão de login e logo em 22px/14–18px, chips e badges em pílula 999px. O logo oficial vive sobre placa clara `#fffaf4` com borda quente, preservando suas cores originais.

Ícones são SVG inline de traço 1.7–1.8 com `currentColor`, nunca emojis. A linha de brasa (gradiente brasa→âmbar→transparente, 1–2px) aparece como assinatura sob o login, na base do card de saldo e nas barras de progresso. Não há polígonos recortados, bevels nem efeitos de metal.

## Components
**Buttons** — Ação primária em gradiente vertical de brasa com texto escuro, padding `0.56rem 1rem`, raio 10px, sombra curta de brasa; hover clareia para brasa-hover, active desce 1px, disabled reduz opacidade para 0.5. Secundário em carvão alto com borda bordô forte e texto areia suave; hover mistura 18% de brasa na borda. Destrutivo em coral-tijolo com texto claro. Variante pequena `.btn-sm` (0.32rem 0.64rem, 0.78rem). Botões com ícone usam `.btn-com-icone` com gap 0.45rem.

**Inputs** — Fundo `entrada` (#120c09), borda bordô forte, raio 10px, padding `0.56rem 0.72rem`, texto areia e placeholder cinza-dourado. Foco em foco-visible global (anel âmbar 2px, offset 2px) e em campos com borda brasa + halo de 3px a 22% de brasa. Checkboxes e radios usam `accent-color: var(--brasa)`. Rótulos em 0.8rem/600 areia suave.

**Cards** — Retângulo opaco carvão com borda bordô, raio 16px, padding 1.15rem 1.3rem, sombra média e `margin-bottom: 1rem` fora das grades. Cartões com tabela habilitam rolagem horizontal interna; cartões ocultáveis reservam 2.9rem no topo direito para o punho de arrastar e o botão fechar. O card "Saldo no período" é o focal: ocupa 6 colunas × 2 linhas, recebe brilho radial de brasa, filete brasa→âmbar e número monumental em Unbounded.

**Badges and chips** — Pílulas compactas (0.7rem/650, padding 0.16rem 0.55rem) em carvão alto. PIX e "Paga" usam oliva a 16% com texto oliva; Dinheiro usa âmbar a 14%; "Não paga" usa coral a 15%. Nunca dependem só da cor: trazem o rótulo textual.

**Navigation rail** — Rail de 276px em gradiente vertical carvão-escuro, marca com logo em placa clara, grupos com título em caixa alta 0.64rem, itens em 0.85rem com ícone de 17px. Item ativo combina 15% de brasa sobre carvão, borda brasa a 38%, ícone brasa e texto areia. Hover sobe para carvão alto com ícone âmbar. No mobile, a gaveta entra com `translateX` usando `cubic-bezier(.16, 1, .3, 1)` em 220ms.

**BrasaFundo (signature)** — Canvas fixo atrás do shell/login desenhando partículas de brasa em dispersão na faixa inferior, com densidade controlada por `BrasaService` (`calmo`, `alerta` no dashboard com contas vencidas, `selado` no fechamento). Pausa com aba oculta e desenha dispersão estática sob `prefers-reduced-motion`; observa mudança de `data-theme`.

**Login e mensagens** — Login em duas colunas com filete brasa e cartão com brilho superior; avisos, lembretes e alertas usam superfícies tingidas de coral/oliva/âmbar com borda correspondente e ícone textual/SVG, mantendo contraste e texto explícito.

## Do's and Don'ts
### Do:
- **Do** manter o tema escuro como padrão e preservar a alternância salva em `localStorage` (`igreja-tema`), com o modo claro em papel quente `#f6ede2`.
- **Do** usar Unbounded para títulos e números-âncora e Onest para operar, com valores tabulares e fonte self-hosted.
- **Do** manter as brasas contidas na faixa inferior, atrás do conteúdo, e pausá-las com aba oculta ou `prefers-reduced-motion`.
- **Do** sinalizar positivos em oliva e negativos em coral com rótulo textual, nunca só pela cor.
- **Do** preservar o logotipo oficial sobre placa clara `#fffaf4` com cantos arredondados.
- **Do** manter a grade de 12 colunas, hierarquia monumental do saldo e todos os cartões/fluxos existentes do dashboard.

### Don't:
- **Don't** usar azul-marinho, ciano, vidro translúcido ou brilho neon como decoração.
- **Don't** usar emojis como ícones de interface; use SVG inline de traço fino.
- **Don't** usar gradiente em texto, sombras duras deslocadas, faixas laterais coloridas ou polígonos muitos vértices no lugar de conteúdo.
- **Don't** espalhar brasa/âmbar como confete sem função; a luz marca ação, foco e dado vivo.
- **Don't** deixar o canvas de brasas cruzar texto, tabelas ou cartões, nem remover a pausa/estado estático de acessibilidade.
- **Don't** trocar a tipografia por fontes de sistema como display ou voltar a um modal/overlay com blur decorativo.
