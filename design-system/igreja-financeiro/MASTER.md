# Design System Master File

> **LOGIC:** When building a specific page, first check `design-system/pages/[page-name].md`.
> If that file exists, its rules **override** this Master file.
> If not, strictly follow the rules below.

---

**Project:** Igreja Financeiro — Igreja Ev. Assembléia de Deus PSV Mauá
**World:** Brasa de Conselho (livro-caixa noturno institucional)
**Updated:** 2026-12-27
**Mode:** Operate — familiar navigation and controls, new visual world
**Design Dials:** Variance 5/10 (institutional world, conventional flow) | Motion 3/10 (subtle embers + functional transitions) | Density 8/10 (dense dashboard)

---

## Creative North Star

**"Brasa de Conselho"** — a sala de conselho ao anoitecer com o livro-caixa aberto. O sistema é sóbrio e profissional para uso enterprise — bordas finas, superfícies planas, serifa editorial nos números, sem espetáculo — mas mantém o calor e a assinatura inovadora do mundo noturno: grafite quente, brasa e latão em dose contida e um horizonte discreto de brasas em canvas que nunca cruza áreas de leitura.

Anti-referências: dashboard SaaS azul-marinho com cartões de vidro e acento ciano; banco comercial genérico; startup de criptomoedas; emojis como ícones; brilho radial decorativo e gradientes chamativos em cartões.

Fonte de verdade complementar: `DESIGN.md` (tokens normativos) e `.impeccable/design.json` (sidecar de renderização).

---

## Global Rules

### Color Palette

Tema escuro padrão (`data-theme="dark"`); tokens em `igreja-frontend/src/styles.css`.

| Role | Hex | CSS Variable |
|------|-----|--------------|
| Background / Grafite | `#0B0A09` | `--color-bg` |
| Sidebar topo / base | `#0F0D0C` / `#0B0A09` | `--color-sidebar-top` / `--color-sidebar-bottom` |
| Surface / Card / Carvão | `#12100E` | `--color-surface`, `--color-card` |
| Surface 2 / Carvão alto | `#1A1613` | `--color-surface-2` |
| Input / Entrada | `#0E0C0B` | `--color-input` |
| Foreground / Areia | `#F1E9DF` | `--color-foreground` |
| Foreground suave | `#CDBFB1` | `--color-foreground-soft` |
| Muted / Cinza quente | `#93867A` | `--color-muted-foreground` |
| Border / Borda | `#28221D` | `--color-border` |
| Border forte | `#3E342C` | `--color-border-strong` |
| Primary / Brasa | `#E8602A` | `--color-primary`, `--brasa` |
| Primary hover | `#F2733E` | `--color-primary-hover` |
| On primary (escuro) | `#160B06` | `--color-primary-text` |
| Accent / Latão | `#D3A04A` | `--color-accent`, `--ambar` |
| Focus ring | `#D3A04A` | `--color-ring` |
| Positive / Oliva | `#A4C08A` | `--positivo` |
| Negative / Terracota | `#E88474` | `--negativo` |
| Destructive | `#B8452F` | `--color-destructive` |
| Destructive hover | `#CF533C` | `--color-destructive-hover` |
| Brand plate | `#F7F1E8` | `--color-brand-plate` |
| Row hover | `#181411` | `--color-row-hover` |
| Table line | `#221D19` | `--color-table-line` |

**Tema claro (`:root[data-theme="light"]`):** papel de ata `#F2ECE3` de fundo, cartões `#FBF8F2`, superfície 2 `#EAE2D6`, texto `#1E1915`, texto suave `#443A32`, muted `#6D6156`, borda `#DBD1C3`, borda forte `#B9AB99`, brasa `#B84516` com hover `#9D3810` e texto `#FDF8F2`, latão/foco `#8A5A12`, oliva `#3F6A2C`, terracota `#A63A2E`, input `#FFFDF9`.

**Regra da luz:** brasa e latão só marcam ação, foco ou dado vivo; um único filete ou acento por superfície, nunca brilho radial decorativo.

### Typography

Fontes estáticas self-hosted em `igreja-frontend/public/fonts/` (`/fonts/*.woff2`), com subconjuntos latin/latin-ext:

- **Display e números-âncora:** **Libre Bodoni** (500, 600) — títulos `h1`/`h2`, marca, saldo monumental, totais e percentuais.
- **Interface:** **Archivo** (400, 500, 600, 700) — corpo, formulários, tabelas, botões e navegação.
- **Rótulos:** Archivo 600, caixa alta, tracking 0.12em; grupos de navegação 0.6rem/0.15em; rota da topbar 0.72rem/0.1em.
- **Números:** `font-variant-numeric: tabular-nums` em valores e colunas financeiras.

Escala principal:

- `h1`: `clamp(1.7rem, 2.6vw, 2.15rem)` / 600 / line-height 1.08 / tracking −0.015em.
- Saldo do dashboard: `clamp(2.05rem, 3.7vw, 3.35rem)` / 500 / line-height 1.05 / tracking −0.025em (mobile `clamp(1.8rem, 9.5vw, 2.45rem)`).
- Valor de cartão: `1.42rem` / 600 / Libre Bodoni.
- `h2`: `1.24rem` / 600 / Libre Bodoni.
- Interface: `0.9rem` / 400–600 / Archivo.
- Rótulo: `0.66rem` / 600 / caixa alta.

### Spacing, Radius, Shadows

- Espaço: `--space-xs` 2px, `--space-sm` 4px, `--space-md` 8px, `--space-lg` 12px, `--space-xl` 16px, `--space-2xl` 24px.
- Raios: 5px (badges), 6px (btn-sm), 8px (md/controles/inputs/botões), 12px (lg/cartões; 10px em mobile ≤680px), 14px (login), 999px (pílulas pontuais).
- Sombras (escuro): `--shadow-sm` `0 1px 0 rgba(255,255,255,.03)`; `--shadow-md` `0 1px 0 rgba(255,255,255,.03), 0 16px 40px -30px rgba(0,0,0,.9)`; `--shadow-lg` `0 28px 70px -36px rgba(0,0,0,.95)`.
- Profundidade é tonal e plana; cartões sem sombra, sem glassmorphism, `backdrop-filter` decorativo ou neon.

---

## Layout

- **Shell:** rail lateral sticky de 252px em carvão com marca/logo, 4 grupos de navegação (Visão geral; Cadastros e lançamentos; Prestação de contas; Sistema), tema e usuário no rodapé. Topbar sticky com rota em microcaixa alta, data e selo "Sessão protegida".
- **Gaveta mobile (≤1024px):** off-canvas de até 288px/86vw com scrim, fecha por clique/Escape; transição `translateX` 200ms `cubic-bezier(.16,1,.3,1)`.
- **Conteúdo:** `main.conteudo` com máximo 1280px, padding `1.55rem 1.75rem 2.5rem` (mobile `1.15rem 1rem 2rem`).
- **Dashboard:** grade de 12 colunas, `gap: 1rem`; `.grid-resumo` (saldo 6 colunas × 2 linhas; entradas/despesas 3 colunas; membros 6 colunas), `.grid-duplo` (2 × 6), `.grid-trio` (3 × 4) e `.dash-detalhes` (70/30: span 7 + span 5 acima de 1100px). Cartões ocultáveis e arrastáveis preservados; arrasto restrito ao mesmo pai.
- **Quebras:** 1100px (grade em 2 colunas), 1024px (gaveta), 840px (login em 1 coluna), 680px (cartões em 1 coluna), 560px (selo oculto).
- **Login:** composição em 2 colunas (máx. 1000px): apresentação com logo, título em Libre Bodoni, rótulo em microcaixa alta, descrição e filete brasa; cartão de acesso à direita.
- **Fundo de brasas:** canvas fixo atrás da aplicação, contido na faixa inferior (44–84px, ~9% da altura), pausado com aba oculta e estático em `prefers-reduced-motion`.

---

## Component Specs

### Buttons

- Primário: **sólido** em brasa, texto `--color-primary-text`, padding `.54rem .95rem`, raio 8px, peso 600, 0.84rem, sem gradiente e sem sombra colorida. Hover clareia para brasa-hover; active desce 1px; disabled opacidade .5.
- Secundário: `--color-surface-2`, borda forte, texto areia suave; hover mistura 16% de brasa na borda.
- Destrutivo: `--color-destructive` com texto claro; hover `--color-destructive-hover`.
- Pequeno: `.btn-sm` `.3rem .6rem`, 0.77rem, raio 6px.
- Com ícone: `.btn-com-icone` + SVG `.icone` 1.05em, gap .45rem.

### Cards

```css
.card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: 12px;
  padding: 1.2rem 1.35rem;
  margin-bottom: 1rem;
  box-shadow: none;
}
.card-saldo {
  background: linear-gradient(180deg, var(--color-surface) 0%, var(--color-card) 100%);
  padding: 1.55rem 1.55rem 1.7rem;
}
```

O card de saldo ocupa 6 colunas e 2 linhas no resumo, exibe o número em Libre Bodoni monumental e um filete brasa→latão na base. Cartões com tabela ganham rolagem horizontal interna; cartões ocultáveis reservam espaço para punho de arrastar e botão fechar.

### Inputs

Fundo `--color-input`, borda `--color-border-strong`, raio 8px, padding `.54rem .7rem`, 0.9rem. Foco com borda brasa e halo de 3px a 20% de latão; foco global `:focus-visible` com anel latão de 2px e offset 2px. Checkbox/radio com `accent-color: var(--color-primary)`.

### Badges e lembretes

Etiquetas retidas (raio 5px, 0.64rem/600, caixa alta, tracking .06em) com variantes `.pix`/`.badge-paga` (oliva), `.dinheiro` (latão) e `.badge-nao-paga` (terracota). Lembretes de vencidas/vencendo/próximas usam superfície tingida, borda semântica e ícone SVG; nunca dependem só da cor.

### Navegação

Item ativo: fundo carvão alto, filete interno de 2px em brasa (`box-shadow: inset 2px 0 0 var(--brasa)`), texto areia e ícone brasa. Hover: carvão alto com ícone latão. Ícones SVG inline de traço 1.7–1.8 (sem emojis).

### Assinatura BrasaFundo

Componente standalone `igreja-frontend/src/app/shared/brasa-fundo.ts` com `BrasaService` (`definir('calmo' | 'alerta' | 'selado')`, `restaurar()`). Desenha partículas em canvas com DPR, `ResizeObserver`, pausa em `visibilitychange`, dispersão estática em `prefers-reduced-motion` e observa `data-theme`. O dashboard ativa `alerta` quando há despesas vencidas; o fechamento ativa `selado`. Campo sóbrio: 26 partículas em desktop, alfa máximo 0.4, faixa de 84px, brilho inferior de 13% de brasa.

---

## Motion

- Transições de cor/borda: 140ms; gaveta: 200ms com `--ease-saida: cubic-bezier(.16, 1, .3, 1)`.
- Nenhum efeito de scroll reveal; movimento é a assinatura das brasas e as transições funcionais.
- `prefers-reduced-motion: reduce` zera animações/transições e desenha as brasas como dispersão estática.
- A aba oculta pausa o canvas.

---

## Anti-Patterns (Do NOT Use)

- ❌ **Emojis como ícones** — usar SVG inline.
- ❌ **Vidro/glassmorphism, neon, azul-marinho, ciano** — o mundo é opaco, plano e quente.
- ❌ **Brilho radial decorativo em cartões, sombras coloridas pesadas, gradiente em botão ou texto** — sobriedade institucional.
- ❌ **Gradiente em texto, sombras duras deslocadas, side stripes decorativas, polígonos muitos vértices** no lugar de conteúdo.
- ❌ **Brasas cruzando texto/tabelas/cartões** ou sem pausa/reduced-motion.
- ❌ **Ausência de `cursor: pointer`** em clicáveis e foco visível.
- ❌ **Contraste abaixo de 4,5:1** em texto normal (textos semânticos sempre com rótulo textual).

---

## Pre-Delivery Checklist

Before delivering any UI code, verify:

- [ ] Tema escuro é o padrão; alternância de tema salva em `localStorage` (`igreja-tema`).
- [ ] Fontes Libre Bodoni/Archivo self-hosted carregando de `/fonts/`.
- [ ] Sem emojis como ícones; SVG inline consistente.
- [ ] `cursor: pointer` em clicáveis e foco visível por teclado.
- [ ] Contraste mínimo 4,5:1 em texto normal nos temas escuro e claro.
- [ ] `prefers-reduced-motion` respeitado e canvas pausado com aba oculta.
- [ ] Responsivo em 375px, 768px, 1024px e 1440px, sem rolagem horizontal.
- [ ] Brasas contidas na faixa inferior, sem cruzar conteúdo de leitura.
- [ ] Nenhum rebuild de `dist/`, `static/` ou `deploy/` sem pedido explícito.
