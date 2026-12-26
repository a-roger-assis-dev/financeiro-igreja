# Design System Master File

> **LOGIC:** When building a specific page, first check `design-system/pages/[page-name].md`.
> If that file exists, its rules **override** this Master file.
> If not, strictly follow the rules below.

---

**Project:** Igreja Financeiro — Igreja Ev. Assembléia de Deus PSV Mauá
**World:** Brasa viva (Brasa de Pentecostes)
**Updated:** 2026-12-26
**Mode:** Operate — familiar navigation and controls, new visual world
**Design Dials:** Variance 6/10 (distinctive world, conventional flow) | Motion 4/10 (signature embers + restrained transitions) | Density 8/10 (dense dashboard)

---

## Creative North Star

**"Brasa de Pentecostes"** — a vigília noturna diante de uma fogueira. O livro-caixa permanece sóbrio, rastreável e reverente; a luz vem da própria igreja: noite quente, carvão, brasa e âmbar. O tema escuro é o padrão da casa e o modo claro preserva a mesma temperatura em papel quente. A assinatura é um campo de brasas em canvas contido na faixa inferior da tela, atrás do shell/login, que nunca cruza áreas de leitura.

Anti-referências: dashboard SaaS azul-marinho com cartões de vidro e acento ciano; estética de banco comercial genérico ou de startup de criptomoedas; emojis como ícones.

Fonte de verdade complementar: `DESIGN.md` (tokens normativos) e `.impeccable/design.json` (sidecar de renderização).

---

## Global Rules

### Color Palette

Tema escuro padrão (`data-theme="dark"`); tokens em `igreja-frontend/src/styles.css`.

| Role | Hex | CSS Variable |
|------|-----|--------------|
| Background / Noite | `#0D0907` | `--color-bg` |
| Sidebar topo / base | `#140E0A` / `#0E0907` | `--color-sidebar-top` / `--color-sidebar-bottom` |
| Surface / Card / Carvão | `#18110D` | `--color-surface`, `--color-card` |
| Surface 2 / Carvão alto | `#221711` | `--color-surface-2` |
| Input / Entrada | `#120C09` | `--color-input` |
| Foreground / Areia | `#F8EFE6` | `--color-foreground` |
| Foreground suave | `#D9C7B6` | `--color-foreground-soft` |
| Muted / Cinza-dourado | `#A99685` | `--color-muted-foreground` |
| Border / Bordô | `#33241B` | `--color-border` |
| Border forte | `#513829` | `--color-border-strong` |
| Primary / Brasa | `#FF6A2B` | `--color-primary`, `--brasa` |
| Primary hover | `#FF8449` | `--color-primary-hover` |
| On primary (escuro) | `#1C0C05` | `--color-primary-text` |
| Accent / Âmbar | `#FFB24A` | `--color-accent`, `--ambar` |
| Focus ring | `#FFB24A` | `--color-ring` |
| Positive / Oliva | `#B3CF7D` | `--positivo` |
| Negative / Coral | `#FF8B78` | `--negativo` |
| Destructive | `#C9432F` | `--color-destructive` |
| Destructive hover | `#DD523C` | `--color-destructive-hover` |
| Brand plate | `#FFFAF4` | `--color-brand-plate` |
| Row hover | `#1F1510` | `--color-row-hover` |
| Table line | `#2A1D15` | `--color-table-line` |

**Tema claro (`:root[data-theme="light"]`):** papel quente `#F6EDE2` de fundo, cartões `#FFFAF4`, superfície 2 `#F2E4D5`, texto `#241610`, texto suave `#4F392B`, muted `#715B4A`, borda `#E2D0BF`, borda forte `#C8AD96`, brasa `#CF4A12` com hover `#B03D0C` e texto `#FFF9F4`, âmbar/foco `#A55F06`, oliva `#3E6B1E`, coral `#B83126`, input `#FFFDF9`.

**Regra da luz:** brasa e âmbar só marcam ação, foco ou dado vivo; nada de confete decorativo.

### Typography

Fontes variáveis self-hosted em `igreja-frontend/public/fonts/` (`/fonts/*.woff2`):

- **Display e números-âncora:** **Unbounded** (200–900, pesos usados 500–700) — títulos `h1`/`h2`, marca, saldo monumental, totais e percentuais.
- **Interface:** **Onest** (100–900, pesos usados 400–700) — corpo, formulários, tabelas, botões e navegação.
- **Rótulos:** Onest 700, caixa alta, tracking 0.09em; grupos de navegação 0.64rem/0.14em.
- **Números:** `font-variant-numeric: tabular-nums` em valores e colunas financeiras.

Escala principal:

- `h1`: `clamp(1.3rem, 2.2vw, 1.7rem)` / 650 / line-height 1.15 / tracking −0.025em.
- Saldo do dashboard: `clamp(1.85rem, 3.6vw, 3.15rem)` / 650 / line-height 1.08 / tracking −0.035em (mobile `clamp(1.65rem, 9vw, 2.3rem)`).
- Valor de cartão: `1.3rem` / 600 / Unbounded.
- `h2`: `1.02rem` / 600 / Unbounded.
- Interface: `0.92rem` / 400–650 / Onest.
- Rótulo: `0.68rem` / 700 / caixa alta.

### Spacing, Radius, Shadows

- Espaço: `--space-xs` 2px, `--space-sm` 4px, `--space-md` 8px, `--space-lg` 12px, `--space-xl` 16px, `--space-2xl` 24px.
- Raios: 8px (sm/btn-sm), 10px (md/controles), 16px (lg/cartões; 14px em mobile ≤680px), 22px (login), 999px (badges).
- Sombras (escuro): `--shadow-sm` `0 1px 2px rgba(0,0,0,.45)`; `--shadow-md` `0 12px 34px -18px rgba(0,0,0,.85), 0 2px 8px rgba(0,0,0,.35)`; `--shadow-lg` `0 30px 70px -30px rgba(0,0,0,.9), 0 8px 22px rgba(0,0,0,.45)`.
- Profundidade é tonal e opaca; sem glassmorphism, `backdrop-filter` decorativo ou neon.

---

## Layout

- **Shell:** rail lateral sticky de 276px em carvão com marca/logo, 4 grupos de navegação (Visão geral; Cadastros e lançamentos; Prestação de contas; Sistema), tema e usuário no rodapé. Topbar sticky com título da rota, data e selo "Sessão protegida".
- **Gaveta mobile (≤1024px):** off-canvas de até 300px/86vw com scrim, fecha por clique/Escape; transição `translateX` 220ms `cubic-bezier(.16,1,.3,1)`.
- **Conteúdo:** `main.conteudo` com máximo 1320px, padding `1.5rem 1.75rem 2.5rem` (mobile `1.15rem 1rem 2rem`).
- **Dashboard:** grade de 12 colunas, `gap: 1rem`; `.grid-resumo` (saldo 6 colunas × 2 linhas; entradas/despesas 3 colunas; membros 6 colunas), `.grid-duplo` (2 × 6), `.grid-trio` (3 × 4) e `.dash-detalhes` (70/30: span 7 + span 5 acima de 1100px). Cartões ocultáveis e arrastáveis preservados; arrasto restrito ao mesmo pai.
- **Quebras:** 1100px (grade em 2 colunas), 1024px (gaveta), 840px (login em 1 coluna), 680px (cartões em 1 coluna), 560px (selo oculto).
- **Login:** composição em 2 colunas (máx. 1040px): apresentação com logo, título, subtítulo, descrição e filete brasa; cartão de acesso à direita.
- **Fundo de brasas:** canvas fixo atrás da aplicação, contido na faixa inferior (~132px), pausado com aba oculta e estático em `prefers-reduced-motion`.

---

## Component Specs

### Buttons

- Primário: gradiente vertical brasa → primário, texto `--color-primary-text`, padding `.56rem 1rem`, raio 10px, peso 650, 0.86rem, sombra curta de brasa. Hover clareia; active desce 1px; disabled opacidade .5.
- Secundário: `--color-surface-2`, borda forte, texto areia suave; hover mistura 18% de brasa na borda.
- Destrutivo: `--color-destructive` com texto claro; hover `--color-destructive-hover`.
- Pequeno: `.btn-sm` `.32rem .64rem`, 0.78rem, raio 8px.
- Com ícone: `.btn-com-icone` + SVG `.icone` 1.05em, gap .45rem.

### Cards

```css
.card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: 16px;
  padding: 1.15rem 1.3rem;
  margin-bottom: 1rem;
  box-shadow: var(--shadow-md);
}
.card-saldo {
  background: radial-gradient(110% 130% at 100% 110%, color-mix(in srgb, var(--brasa) 16%, transparent) 0%, transparent 58%), var(--color-card);
  padding: 1.6rem 1.6rem 1.5rem;
}
```

O card de saldo ocupa 6 colunas e 2 linhas no resumo, exibe o número em Unbounded monumental e um filete brasa→âmbar na base. Cartões com tabela ganham rolagem horizontal interna; cartões ocultáveis reservam espaço para punho de arrastar e botão fechar.

### Inputs

Fundo `--color-input`, borda `--color-border-strong`, raio 10px, padding `.56rem .72rem`, 0.92rem. Foco com borda brasa e halo de 3px a 22%; foco global `:focus-visible` com anel âmbar de 2px e offset 2px. Checkbox/radio com `accent-color: var(--brasa)`.

### Badges e lembretes

Badges em pílula com variantes `.pix`/`.badge-paga` (oliva), `.dinheiro` (âmbar) e `.badge-nao-paga` (coral). Lembretes de vencidas/vencendo/próximas usam superfície tingida, borda semântica e ícone SVG; nunca dependem só da cor.

### Navegação

Item ativo: 15% de brasa sobre carvão, borda brasa a 38%, ícone brasa. Hover: carvão alto com ícone âmbar. Ícones SVG inline de traço 1.7–1.8 (sem emojis).

### Assinatura BrasaFundo

Componente standalone `igreja-frontend/src/app/shared/brasa-fundo.ts` com `BrasaService` (`definir('calmo' | 'alerta' | 'selado')`, `restaurar()`). Desenha partículas em canvas com DPR, `ResizeObserver`, pausa em `visibilitychange`, dispersão estática em `prefers-reduced-motion` e observa `data-theme`. O dashboard ativa `alerta` quando há despesas vencidas; o fechamento ativa `selado`.

---

## Motion

- Transições de cor/borda: 150ms; gaveta: 220ms com `--ease-saida: cubic-bezier(.16, 1, .3, 1)`.
- Nenhum efeito de scroll reveal; movimento é a assinatura das brasas e as transições funcionais.
- `prefers-reduced-motion: reduce` zera animações/transições e desenha as brasas como dispersão estática.
- A aba oculta pausa o canvas.

---

## Anti-Patterns (Do NOT Use)

- ❌ **Emojis como ícones** — usar SVG inline.
- ❌ **Vidro/glassmorphism, neon, azul-marinho, ciano** — o mundo é opaco e quente.
- ❌ **Gradiente em texto, sombras duras deslocadas, side stripes, polígonos muitos vértices** no lugar de conteúdo.
- ❌ **Brasas cruzando texto/tabelas/cartões** ou sem pausa/reduced-motion.
- ❌ **Ausência de `cursor: pointer`** em clicáveis e foco visível.
- ❌ **Contraste abaixo de 4,5:1** em texto normal (textos semânticos sempre com rótulo textual).

---

## Pre-Delivery Checklist

Before delivering any UI code, verify:

- [ ] Tema escuro é o padrão; alternância de tema salva em `localStorage` (`igreja-tema`).
- [ ] Fontes Unbounded/Onest self-hosted carregando de `/fonts/`.
- [ ] Sem emojis como ícones; SVG inline consistente.
- [ ] `cursor: pointer` em clicáveis e foco visível por teclado.
- [ ] Contraste mínimo 4,5:1 em texto normal nos temas escuro e claro.
- [ ] `prefers-reduced-motion` respeitado e canvas pausado com aba oculta.
- [ ] Responsivo em 375px, 768px, 1024px e 1440px, sem rolagem horizontal.
- [ ] Brasas contidas na faixa inferior, sem cruzar conteúdo de leitura.
- [ ] Nenhum rebuild de `dist/`, `static/` ou `deploy/` sem pedido explícito.
