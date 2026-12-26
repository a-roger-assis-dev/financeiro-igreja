import {
  AfterViewInit,
  Component,
  ElementRef,
  Injectable,
  NgZone,
  OnDestroy,
  ViewChild,
  effect,
  inject,
  signal,
} from '@angular/core';

export type EstadoBrasa = 'calmo' | 'alerta' | 'selado';

/** Estado compartilhado da brasa: telas podem aquecer (conta vencida) ou assentar (mês fechado) o fundo. */
@Injectable({ providedIn: 'root' })
export class BrasaService {
  readonly estado = signal<EstadoBrasa>('calmo');

  definir(estado: EstadoBrasa): void {
    this.estado.set(estado);
  }

  restaurar(): void {
    this.estado.set('calmo');
  }
}

interface Ember {
  x: number;
  y: number;
  vx: number;
  vy: number;
  r: number;
  vida: number;
  duracao: number;
  fase: number;
  brilho: number;
  quente: boolean;
}

/**
 * Campo de brasas em canvas: vive atrás do shell e do login, sobe pela borda
 * inferior e fica contido na faixa de respiro para nunca cruzar áreas de leitura.
 * Pausa com a aba oculta e desenha uma dispersão estática com prefers-reduced-motion.
 */
@Component({
  selector: 'app-brasa-fundo',
  template: '<canvas #canvas class="brasa-canvas" aria-hidden="true"></canvas>',
  styles: `
    :host {
      position: fixed;
      inset: 0;
      z-index: 0;
      display: block;
      overflow: hidden;
      pointer-events: none;
      background:
        radial-gradient(120% 70% at 50% 112%, color-mix(in srgb, var(--brasa) 26%, transparent) 0%, transparent 62%),
        radial-gradient(70% 45% at 88% -8%, color-mix(in srgb, var(--ambar) 10%, transparent) 0%, transparent 70%),
        var(--color-bg);
    }
    :host(.alerta) {
      background:
        radial-gradient(130% 80% at 50% 116%, color-mix(in srgb, var(--negativo) 34%, transparent) 0%, transparent 66%),
        radial-gradient(70% 45% at 88% -8%, color-mix(in srgb, var(--brasa) 12%, transparent) 0%, transparent 70%),
        var(--color-bg);
    }
    :host(.selado) {
      background:
        radial-gradient(120% 60% at 50% 110%, color-mix(in srgb, var(--ambar) 14%, transparent) 0%, transparent 58%),
        var(--color-bg);
    }
    .brasa-canvas {
      display: block;
      width: 100%;
      height: 100%;
    }
  `,
})
export class BrasaFundo implements AfterViewInit, OnDestroy {
  @ViewChild('canvas', { static: true }) private canvasRef!: ElementRef<HTMLCanvasElement>;

  private readonly zona = inject(NgZone);
  private readonly brasa = inject(BrasaService);

  private ctx: CanvasRenderingContext2D | null = null;
  private embers: Ember[] = [];
  private largura = 0;
  private altura = 0;
  private dpr = 1;
  private raf = 0;
  private ultimoQuadro = 0;
  private reduzido = false;
  private corBrasa = '#ff6a2b';
  private corAmbar = '#ffb24a';
  private corNegativo = '#ff7a66';
  private observadorTema: MutationObserver | null = null;
  private limparTema: (() => void) | null = null;
  private visivel = true;

  constructor() {
    const host = inject(ElementRef<HTMLElement>);
    effect(() => {
      const estado = this.brasa.estado();
      const el = host.nativeElement as HTMLElement;
      el.classList.toggle('alerta', estado === 'alerta');
      el.classList.toggle('selado', estado === 'selado');
      this.ajustarRitmo(estado);
    });
  }

  ngAfterViewInit(): void {
    const canvas = this.canvasRef.nativeElement;
    this.ctx = canvas.getContext('2d');
    this.reduzido = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    this.lerCores();

    this.observadorTema = new MutationObserver(() => this.lerCores());
    this.observadorTema.observe(document.documentElement, {
      attributes: true,
      attributeFilter: ['data-theme'],
    });

    const mqMovimento = window.matchMedia('(prefers-reduced-motion: reduce)');
    const aoMudarMovimento = () => {
      this.reduzido = mqMovimento.matches;
      this.redimensionar();
    };
    mqMovimento.addEventListener('change', aoMudarMovimento);
    this.limparTema = () => mqMovimento.removeEventListener('change', aoMudarMovimento);

    const aoMudarVisibilidade = () => {
      this.visivel = document.visibilityState === 'visible';
      if (this.visivel) this.iniciar();
      else this.parar();
    };
    document.addEventListener('visibilitychange', aoMudarVisibilidade);
    const limparVisibilidade = () => document.removeEventListener('visibilitychange', aoMudarVisibilidade);
    const limparTemaAnterior = this.limparTema;
    this.limparTema = () => {
      limparTemaAnterior?.();
      limparVisibilidade();
    };

    const ro = new ResizeObserver(() => this.redimensionar());
    ro.observe(canvas);
    this.limparTema = ((anterior) => () => {
      anterior?.();
      ro.disconnect();
    })(this.limparTema);

    this.zona.runOutsideAngular(() => {
      this.redimensionar();
      this.iniciar();
    });
  }

  ngOnDestroy(): void {
    this.parar();
    this.observadorTema?.disconnect();
    this.limparTema?.();
  }

  private lerCores(): void {
    const estilo = getComputedStyle(document.documentElement);
    this.corBrasa = estilo.getPropertyValue('--brasa').trim() || '#ff6a2b';
    this.corAmbar = estilo.getPropertyValue('--ambar').trim() || '#ffb24a';
    this.corNegativo = estilo.getPropertyValue('--negativo').trim() || '#ff7a66';
    if (this.reduzido) this.desenhar(0);
  }

  private ajustarRitmo(estado: EstadoBrasa): void {
    if (!this.ctx) return;
    void estado;
    if (this.reduzido) this.desenhar(0);
  }

  private redimensionar(): void {
    const canvas = this.canvasRef.nativeElement;
    this.largura = window.innerWidth;
    this.altura = window.innerHeight;
    this.dpr = Math.min(window.devicePixelRatio || 1, 2);
    canvas.width = Math.round(this.largura * this.dpr);
    canvas.height = Math.round(this.altura * this.dpr);
    this.ctx?.setTransform(this.dpr, 0, 0, this.dpr, 0, 0);
    this.povoar();
    if (this.reduzido) this.desenhar(0);
  }

  private quantidade(): number {
    const estado = this.brasa.estado();
    const base = Math.round((this.largura / 1440) * 34) + 10;
    const fator = estado === 'selado' ? 0.55 : estado === 'alerta' ? 1.35 : 1;
    return Math.max(8, Math.min(64, Math.round(base * fator)));
  }

  private povoar(): void {
    const total = this.quantidade();
    this.embers = [];
    for (let i = 0; i < total; i++) this.embers.push(this.novoEmber(true));
  }

  private novoEmber(inicial: boolean): Ember {
    const estado = this.brasa.estado();
    const faixa = this.altura;
    const alturaBrasa = Math.min(132, Math.max(64, faixa * 0.13));
    const quente = estado === 'alerta' ? Math.random() < 0.55 : Math.random() < 0.22;
    const duracao = (estado === 'selado' ? 7 : estado === 'alerta' ? 3.4 : 5.4) + Math.random() * 3.6;
    return {
      x: Math.random() * this.largura,
      y: inicial ? this.altura - Math.random() * alturaBrasa : this.altura - Math.random() * 14,
      vx: (Math.random() - 0.5) * (estado === 'alerta' ? 16 : 8),
      vy: -(estado === 'selado' ? 7 : estado === 'alerta' ? 24 : 13) * (0.6 + Math.random() * 0.7),
      r: 0.8 + Math.random() * (estado === 'alerta' ? 2.8 : 2.1),
      vida: inicial ? Math.random() * duracao : 0,
      duracao,
      fase: Math.random() * Math.PI * 2,
      brilho: 0.35 + Math.random() * 0.65,
      quente,
    };
  }

  private iniciar(): void {
    if (this.raf || !this.ctx) return;
    if (this.reduzido) {
      this.desenhar(0);
      return;
    }
    this.ultimoQuadro = performance.now();
    this.zona.runOutsideAngular(() => {
      const passo = (agora: number) => {
        const dt = Math.min(0.05, (agora - this.ultimoQuadro) / 1000);
        this.ultimoQuadro = agora;
        this.atualizar(dt);
        this.desenhar(agora / 1000);
        this.raf = requestAnimationFrame(passo);
      };
      this.raf = requestAnimationFrame(passo);
    });
  }

  private parar(): void {
    if (this.raf) cancelAnimationFrame(this.raf);
    this.raf = 0;
  }

  private atualizar(dt: number): void {
    if (!dt) return;
    const estado = this.brasa.estado();
    const total = this.quantidade();
    while (this.embers.length < total) this.embers.push(this.novoEmber(false));
    if (this.embers.length > total) this.embers.length = total;

    for (let i = 0; i < this.embers.length; i++) {
      const e = this.embers[i];
      e.vida += dt;
      e.x += (e.vx + Math.sin(e.vida * 1.4 + e.fase) * (estado === 'alerta' ? 14 : 7)) * dt;
      e.y += e.vy * dt * (estado === 'selado' ? Math.max(0.25, 1 - e.vida / e.duracao) : 1);
      if (estado === 'selado') e.vy += 4 * dt;
      if (e.vida >= e.duracao || e.y > this.altura + 12) {
        this.embers[i] = this.novoEmber(false);
      }
    }
  }

  private desenhar(tempo: number): void {
    const ctx = this.ctx;
    if (!ctx) return;
    ctx.clearRect(0, 0, this.largura, this.altura);
    const estado = this.brasa.estado();
    const alturaBrasa = Math.min(132, Math.max(64, this.altura * 0.13));

    ctx.save();
    ctx.globalCompositeOperation = 'lighter';

    for (const e of this.embers) {
      if (this.reduzido) {
        const t = (e.fase / (Math.PI * 2) + 0.15) % 1;
        e.x = ((e.fase * 331) % 1 + 1) % 1 * this.largura;
        e.y = this.altura - 8 - t * alturaBrasa;
      }
      const progresso = Math.min(1, e.vida / e.duracao);
      const entrada = Math.min(1, progresso * 6);
      const saida = 1 - Math.max(0, (progresso - 0.55) / 0.45);
      const vida = this.reduzido ? 0.62 : entrada * saida;
      const cintilar = this.reduzido ? 0.72 : 0.72 + Math.sin(tempo * 2.6 + e.fase) * 0.28;
      const alfa = Math.max(0, Math.min(0.62, vida * e.brilho * cintilar * (estado === 'selado' ? 0.55 : 1)));
      if (alfa <= 0.01) continue;

      const corBase = e.quente || estado === 'alerta' ? this.corNegativo : this.corBrasa;
      const corPonta = e.quente ? this.corAmbar : this.corAmbar;
      const gradiente = ctx.createRadialGradient(e.x, e.y, 0, e.x, e.y, e.r * 4.2);
      gradiente.addColorStop(0, this.comAlfa(corPonta, alfa));
      gradiente.addColorStop(0.35, this.comAlfa(corBase, alfa * 0.75));
      gradiente.addColorStop(1, this.comAlfa(corBase, 0));
      ctx.fillStyle = gradiente;
      ctx.beginPath();
      ctx.arc(e.x, e.y, e.r * 4.2, 0, Math.PI * 2);
      ctx.fill();
    }

    ctx.restore();
  }

  private comAlfa(hex: string, alfa: number): string {
    const limpo = hex.replace('#', '');
    const cheio = limpo.length === 3 ? limpo.split('').map((c) => c + c).join('') : limpo;
    const n = parseInt(cheio.substring(0, 6), 16);
    if (isNaN(n)) return `rgba(255, 106, 43, ${alfa})`;
    const r = (n >> 16) & 255;
    const g = (n >> 8) & 255;
    const b = n & 255;
    return `rgba(${r}, ${g}, ${b}, ${alfa.toFixed(3)})`;
  }
}
