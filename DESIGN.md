---
name: Igreja Financeiro
description: Sistema financeiro da Igreja Ev. Assembléia de Deus PSV Mauá — livro-caixa noturno de padrão institucional, com serifa gravada e um horizonte discreto de brasa viva.
colors:
  grafite: "#0b0a09"
  carvao: "#12100e"
  carvao-alto: "#1a1613"
  areia: "#f1e9df"
  areia-suave: "#cdbfb1"
  cinza-quente: "#93867a"
  brasa: "#e8602a"
  brasa-hover: "#f2733e"
  latao: "#d3a04a"
  oliva: "#a4c08a"
  terracota: "#e88474"
  borda: "#28221d"
  borda-forte: "#3e342c"
  entrada: "#0e0c0b"
typography:
  display:
    fontFamily: "Libre Bodoni, Georgia, Times New Roman, serif"
    fontSize: "clamp(1.7rem, 2.6vw, 2.15rem)"
    fontWeight: 600
    lineHeight: 1.08
    letterSpacing: "-0.015em"
  saldo:
    fontFamily: "Libre Bodoni, Georgia, Times New Roman, serif"
    fontSize: "clamp(2.05rem, 3.7vw, 3.35rem)"
    fontWeight: 500
    lineHeight: 1.05
    letterSpacing: "-0.025em"
  valor:
    fontFamily: "Libre Bodoni, Georgia, Times New Roman, serif"
    fontSize: "1.42rem"
    fontWeight: 600
    lineHeight: 1.15
    letterSpacing: "-0.01em"
  interface:
    fontFamily: "Archivo, Segoe UI, system-ui, sans-serif"
    fontSize: "0.9rem"
    fontWeight: 400
    lineHeight: 1.5
    letterSpacing: "0em"
  rotulo:
    fontFamily: "Archivo, Segoe UI, system-ui, sans-serif"
    fontSize: "0.66rem"
    fontWeight: 600
    lineHeight: 1.3
    letterSpacing: "0.12em"
rounded:
  sm: "5px"
  md: "8px"
  lg: "12px"
  xl: "14px"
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
    textColor: "#160b06"
    rounded: "{rounded.md}"
    padding: "0.54rem 0.95rem"
  button-primary-hover:
    backgroundColor: "{colors.brasa-hover}"
    textColor: "#160b06"
    rounded: "{rounded.md}"
    padding: "0.54rem 0.95rem"
  button-secondary:
    backgroundColor: "{colors.carvao-alto}"
    textColor: "{colors.areia-suave}"
    rounded: "{rounded.md}"
    padding: "0.54rem 0.95rem"
  input:
    backgroundColor: "{colors.entrada}"
    textColor: "{colors.areia}"
    rounded: "{rounded.md}"
    padding: "0.54rem 0.7rem"
  card:
    backgroundColor: "{colors.carvao}"
    textColor: "{colors.areia}"
    rounded: "{rounded.lg}"
    padding: "1.2rem 1.35rem"
  card-saldo:
    backgroundColor: "{colors.carvao}"
    textColor: "{colors.areia}"
    rounded: "{rounded.lg}"
    padding: "1.55rem"
  badge:
    backgroundColor: "{colors.carvao-alto}"
    textColor: "{colors.areia-suave}"
    rounded: "{rounded.sm}"
    padding: "0.17rem 0.48rem"
  sidebar:
    backgroundColor: "#0f0d0c"
    textColor: "{colors.areia}"
    width: "252px"
---

# Design System: Igreja Financeiro

## Overview
**Creative North Star: "Brasa de Conselho"**

O livro-caixa noturno de padrão institucional: a solenidade de uma sala de conselho ao anoitecer, com números gravados em serifa e uma única linha viva de brasa que lembra que por trás do registro há uma comunidade. O sistema financeiro da igreja abandona o brilho de demonstração e assume a sobriedade de uma ferramenta enterprise — bordas finas, superfícies planas, hierarquia tipográfica editorial — sem virar um dashboard SaaS azul-marinho. A inovação permanece no calor do mundo noturno, na serifa monumental dos números-âncora e no campo de brasas contido na borda inferior, agora mais lento e discreto.

O tema escuro é o padrão da casa (grafite quente `#0b0a09`); o modo claro existe como alternativa salva no navegador e reinterpreta a mesma paleta em papel de ata (`#f2ece3` de fundo, cartões `#fbf8f2`, brasa `#b84516`). O movimento-assinatura é um campo de brasas em canvas, contido na faixa inferior (~84px), atrás do shell e do login, que reage a estados de alerta e selagem sem nunca cruzar áreas de leitura.

A navegação e os controles permanecem familiares (modo Operate): rail lateral com grupos, topbar com rota em microcaixa alta, data e selo de sessão, cartões, tabelas, formulários e filtros convencionais. O mundo empresta tipo, paleta, densidade e a assinatura em brasas; a pessoa usuária não precisa aprender um novo modelo mental para lançar, filtrar ou fechar o mês.

**Key Characteristics:**
- Chão grafite quente com superfícies opacas em camadas e filetes finos cor de borda.
- Dois timbres: Libre Bodoni para títulos e números-âncora; Archivo para operar.
- Brasa e latão como luz e ação, em dose contida; oliva para positivos e terracota para negativos.
- Geometria retida: raios de 8–12px, botões sólidos, sombras quase ausentes.
- Movimento-assinatura discreto na borda inferior, pausado com aba oculta e estático em `prefers-reduced-motion`.

## Colors
Paleta de noite institucional: grafite, carvão e bordas quentes carregam a estrutura; brasa e latão carregam luz e ação com parcimônia; oliva e terracota carregam significado financeiro. Contraste mínimo 4,5:1 em texto normal.

### Primary
- **Brasa** (`#e8602a`): ação primária, item ativo da navegação, seleção, início da linha de brasa e segmento principal do gráfico 70/30; no tema claro vira `#b84516`.
- **Brasa hover** (`#f2733e`): elevação de botões primários em hover.
- **Latão** (`#d3a04a`): links, ícones de destaque, anel de foco e luz secundária; no tema claro `#8a5a12`.
- **Sobre brasa** (`#160b06`): texto escuro sobre botões primários no tema escuro; no tema claro o texto sobre brasa é `#fdf8f2`.

### Secondary
- **Areia** (`#f1e9df`): texto principal e números-âncora.
- **Areia suave** (`#cdbfb1`): texto de apoio, rótulos de botões secundários e itens de navegação.
- **Cinza quente** (`#93867a`): texto apagado, metadados, cabeçalhos de tabela e legendas.

### Neutral
- **Grafite** (`#0b0a09`): fundo da aplicação e da topbar.
- **Carvão** (`#12100e`): superfície de cartões, gaveta e rail lateral.
- **Carvão alto** (`#1a1613`): botões secundários, trilhos, chips e item ativo de navegação.
- **Borda** (`#28221d`): bordas e linhas de tabela; **Borda forte** (`#3e342c`) para contornos de inputs e controles.
- **Entrada** (`#0e0c0b`): fundo de campos de formulário.

### Semantic
- **Oliva** (`#a4c08a`): valores positivos (entradas), badges pagos e selo de sessão.
- **Terracota** (`#e88474`): valores negativos (despesas), contas vencidas e erros.
- **Destrutivo** (`#b8452f`): preenchimento de ações destrutivas.

### Named Rules
**A luz vem da brasa, em dose de conselho.** Brasa e latão só aparecem onde há ação, foco ou dado vivo; um único filete ou acento por superfície, nunca brilho radial decorativo espalhado pelos cartões.

**Chão quente, nunca azul.** O fundo escuro é um grafite quente; azul-marinho, ciano, vidro translúcido e glow neon estão fora do mundo, assim como o cream frio no modo claro.

## Typography
**Display / Body Fonts:** Libre Bodoni (estática 500/600, self-hosted em `/fonts/`) para display e números-âncora; Archivo (estática 400/500/600/700, self-hosted em `/fonts/`) para interface, formulários, tabelas e texto corrido.

Libre Bodoni traz gravidade editorial e institucional a títulos, marca, valores e percentuais — o número-âncora parece impresso em um relatório de prestação de contas. Archivo sustenta a densidade operacional com neutralidade e clareza em tabelas, filtros e mensagens. Ambas são carregadas de `/fonts/libre-bodoni-*-latin*.woff2` e `/fonts/archivo-*-latin*.woff2` com `unicode-range` latino/latino-estendido e `font-display: swap`.

### Hierarchy
- **Display** (Libre Bodoni, 600, `clamp(1.7rem, 2.6vw, 2.15rem)`, line-height 1.08, tracking −0.015em): títulos `h1` de página; login chega a `clamp(1.85rem, 3.3vw, 2.75rem)` com tracking −0.02em.
- **Saldo monumental** (Libre Bodoni, 500, `clamp(2.05rem, 3.7vw, 3.35rem)`, line-height 1.05, tracking −0.025em): número-âncora do card "Saldo no período"; no mobile `clamp(1.8rem, 9.5vw, 2.45rem)`.
- **Valor** (Libre Bodoni, 600, 1.42rem, line-height 1.15, tracking −0.01em): totais de cartões e números de destaque; `font-variant-numeric: tabular-nums` em colunas de valor.
- **Título de seção** (Libre Bodoni, 600, 1.24rem, tracking −0.005em): `h2` de cartões e formulários.
- **Interface** (Archivo, 400–600, 0.9rem, line-height 1.5): corpo, inputs, botões, tabelas e navegação.
- **Rótulo** (Archivo, 600, 0.66rem, tracking 0.12em, caixa alta): títulos de métricas de cartão, cabeçalhos de tabela (0.65rem, tracking 0.1em), rota da topbar e títulos de grupo da navegação (0.6rem, tracking 0.15em).

## Layout
- **Shell:** rail lateral fixo/sticky de 252px em carvão com marca, quatro grupos de navegação (Visão geral, Cadastros e lançamentos, Prestação de contas, Sistema), alternador de tema e usuário no rodapé; topbar sticky com rota em microcaixa alta, data e selo "Sessão protegida". Em largura ≤1024px o rail vira gaveta off-canvas de até 288px/86vw com scrim e fechamento por Escape.
- **Conteúdo:** `.area-principal` flexível, `main.conteudo` centralizado com largura máxima 1280px e padding `1.55rem 1.75rem 2.5rem` (mobile `1.15rem 1rem 2rem`).
- **Dashboard:** grade de 12 colunas com `gap: 1rem` e variantes: `.grid-resumo` (saldo ocupa 6 colunas e 2 linhas; entradas/despesas 3 colunas cada; membros 6 colunas), `.grid-duplo` (2 × 6), `.grid-trio` (3 × 4) e `.dash-detalhes` (70/30: span 7 + span 5 acima de 1100px). Os cartões continuam com os mesmos controles de ocultar e arrastar, com arrasto restrito ao mesmo pai.
- **Breakpoints:** 1100px (grade simplificada para 2 colunas; saldo em largura total), 1024px (gaveta), 840px (login em coluna única), 680px (cartões em coluna única, padding 1rem), 560px (selo da topbar oculto).
- **Login:** composição em duas colunas (apresentação com logo, título em serifa, rótulo em microcaixa alta, descrição e filete brasa; cartão de acesso) com largura máxima 1000px e `gap: clamp(2rem, 6vw, 5rem)`.
- **Ritmo de espaço:** base de 4px (`--space-xs` 2px a `--space-2xl` 24px); cartões usam 1.2rem–1.35rem de padding; listas de cartões em `1rem` de intervalo.
- **Assinatura de fundo:** canvas de brasas fixo atrás da aplicação, visualmente contido na faixa inferior (~84px, entre 44px e 84px conforme a altura) para nunca disputar leitura com título, tabelas ou cartões.

## Elevation & Depth
Profundidade é tonal e plana: o fundo grafite é o chão, o carvão dos cartões sobe um degrau e o carvão alto sobe outro. Bordas finas quentes separam planos; nada de `backdrop-filter`, vidro decorativo, brilho radial em cartões ou sombras difusas pesadas. O card de saldo recebe apenas um filete horizontal brasa→latão na base, e o login um filete de 1px no topo.

**Shadow Vocabulary**
- **Baixa** (`0 1px 0 rgba(255, 255, 255, .03)` no escuro; `0 1px 2px rgba(60, 42, 26, .06)` no claro): superfícies discretas e logo do login.
- **Média** (`0 1px 0 rgba(255, 255, 255, .03), 0 16px 40px -30px rgba(0, 0, 0, .9)`; no claro `0 14px 34px -26px rgba(60, 42, 26, .35)`): cartão de login.
- **Alta** (`0 28px 70px -36px rgba(0, 0, 0, .95)`): peças focais e gaveta.

**The Opaque Ground Rule.** Superfície é chão sólido em camadas tonais; vidro translúcido, desfoque decorativo e brilho neon não pertencem ao sistema. A exceção é o campo de brasas, confinado à faixa inferior.

## Shapes
Geometria retida e institucional: controles e botões em 8px, botões pequenos em 6px, cartões em 12px (10px em mobile), cartão de login em 14px, badges e chips em 5px, logo em 9–12px. O logo oficial vive sobre placa clara `#f7f1e8` com borda quente, preservando suas cores originais.

Ícones são SVG inline de traço 1.7–1.8 com `currentColor`, nunca emojis. A linha de brasa (gradiente brasa→latão→transparente, 1px) aparece como assinatura sob o login, na base do card de saldo, no topo do cartão de login e nas barras de progresso. O item ativo do menu usa um filete interno de 2px em brasa como marcador funcional de seleção. Não há polígonos recortados, bevels nem efeitos de metal.

## Components
**Buttons** — Ação primária sólida em brasa, sem gradiente nem sombra colorida, texto escuro, padding `0.54rem 0.95rem`, raio 8px; hover clareia para brasa-hover, active desce 1px, disabled reduz opacidade para 0.5. Secundário em carvão alto com borda forte e texto areia suave; hover mistura 16% de brasa na borda. Destrutivo em terracota-tijolo com texto claro. Variante pequena `.btn-sm` (0.3rem 0.6rem, 0.77rem, raio 6px). Botões com ícone usam `.btn-com-icone` com gap 0.45rem.

**Inputs** — Fundo `entrada` (#0e0c0b), borda borda-forte, raio 8px, padding `0.54rem 0.7rem`, texto areia e placeholder cinza quente. Foco em `:focus-visible` global (anel latão 2px, offset 2px) e em campos com borda brasa + halo de 3px a 20% de latão. Checkboxes e radios usam `accent-color: var(--color-primary)`. Rótulos em 0.78rem/600 areia suave.

**Cards** — Retângulo opaco carvão com borda fina, raio 12px, padding 1.2rem 1.35rem, sem sombra e `margin-bottom: 1rem` fora das grades. Cartões com tabela habilitam rolagem horizontal interna; cartões ocultáveis reservam 2.9rem no topo direito para o punho de arrastar e o botão fechar. O card "Saldo no período" é o focal: ocupa 6 colunas × 2 linhas, usa gradiente tonal sutil de superfície, filete brasa→latão na base e número monumental em Libre Bodoni.

**Badges and chips** — Etiquetas compactas (0.64rem/600, caixa alta, tracking 0.06em, raio 5px, padding 0.17rem 0.48rem) em carvão alto. PIX e "Paga" usam oliva a 13% com texto oliva; Dinheiro usa latão a 12%; "Não paga" usa terracota a 13%. Nunca dependem só da cor: trazem o rótulo textual.

**Navigation rail** — Rail de 252px em gradiente tonal grafite, marca com logo em placa clara, nome em Libre Bodoni, grupos com título em caixa alta 0.6rem, itens em 0.83rem com ícone de 16px. Item ativo usa carvão alto com filete interno de 2px em brasa, ícone brasa e texto areia. Hover usa carvão alto com ícone latão. No mobile, a gaveta entra com `translateX` usando `cubic-bezier(.16, 1, .3, 1)` em 200ms.

**Topbar** — Faixa sticky sólida no fundo grafite com borda inferior; rota em microcaixa alta 0.72rem/600, data em 0.77rem apagada e selo "Sessão protegida" em 0.66rem/600 com ponto oliva.

**Donut e barras** — Donut 184px com centro 118px em carvão alto; barras finas de 8px com trilho em carvão alto e preenchimento em gradiente brasa→latão, raio 2px para acompanhar a geometria retida.

**Campo de brasas** — Canvas fixo atrás do shell/login com 13–14% de brasa no gradiente inferior, partículas pequenas (0.7–2.7px), alfa máximo 0.4, faixa de 44–84px e 26 partículas na largura desktop. Estados: `calmo`, `alerta` (mais partículas e terracota) e `selado` (mais lentas e latão).

## Motion
- Transições de cor/borda: 140ms; gaveta: 200ms com `--ease-saida: cubic-bezier(.16, 1, .3, 1)`.
- Nenhum efeito de scroll reveal; movimento é a assinatura das brasas e as transições funcionais.
- `prefers-reduced-motion: reduce` zera animações/transições e desenha as brasas como dispersão estática.
- A aba oculta pausa o canvas.

## Do's and Don'ts
### Do
- **Do** usar Libre Bodoni para títulos e números-âncora e Archivo para operar, com valores tabulares e fontes self-hosted.
- **Do** manter o tema escuro como padrão e preservar o modo claro em papel quente salvo em `localStorage` (`igreja-tema`).
- **Do** deixar brasa e latão para ação, foco e dado vivo; usar oliva/terracota com rótulo textual.
- **Do** manter raios de 8–12px, botões sólidos e sombras quase ausentes para o tom institucional.
- **Do** conter as brasas na faixa inferior e respeitar `prefers-reduced-motion` e aba oculta.
- **Do** preservar todos os fluxos, textos de domínio, mascaramento de valores, ocultar/arrastar cards e relatórios PDF.

### Don't
- **Don't** usar emojis como ícones — usar SVG inline.
- **Don't** usar vidro/glassmorphism, neon, azul-marinho, ciano ou brilho radial decorativo em cartões.
- **Don't** usar gradiente em texto, sombras coloridas pesadas, side stripes decorativas ou polígonos recortados.
- **Don't** deixar as brasas cruzarem texto/tabelas/cartões ou rodarem sem pausa/reduced-motion.
- **Don't** remover `cursor: pointer` de clicáveis nem foco visível por teclado.
- **Don't** baixar contraste abaixo de 4,5:1 em texto normal nos temas escuro e claro.
