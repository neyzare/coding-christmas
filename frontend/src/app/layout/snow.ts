import { ChangeDetectionStrategy, Component, DestroyRef, ElementRef, afterNextRender, effect, inject, signal, viewChild } from '@angular/core';
import { Prefs } from '../core/prefs';

interface Flake { x: number; y: number; r: number; vy: number; sway: number; phase: number; sprite: number; }

const BIN = 6;          // largeur d'une colonne de neige au sol, en px
const MAX_PILE = 22;    // hauteur max du tapis de neige : léger
const SIZES = [1.1, 1.7, 2.4, 3.4];

/**
 * Neige maison sur <canvas> : peu de flocons, sprites pré-dessinés, vent qui tourne doucement,
 * accumulation au bas de l'écran. Pause quand l'onglet est caché, arrêt si l'utilisateur coupe la neige.
 */
@Component({
  selector: 'app-snow',
  template: `<canvas #c aria-hidden="true"></canvas>`,
  styles: `canvas { position: fixed; inset: 0; width: 100%; height: 100%; pointer-events: none; z-index: 0; }`,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Snow {
  private readonly prefs = inject(Prefs);
  private readonly canvas = viewChild.required<ElementRef<HTMLCanvasElement>>('c');
  private readonly ready = signal(false);

  private ctx!: CanvasRenderingContext2D;
  private sprites: HTMLCanvasElement[] = [];
  private flakes: Flake[] = [];
  private ground = new Float32Array(0);
  private w = 0; private h = 0;
  private raf = 0; private last = 0; private t = 0; private frame = 0;

  constructor() {
    const destroy = inject(DestroyRef);
    afterNextRender(() => {
      this.ctx = this.canvas().nativeElement.getContext('2d')!;
      this.sprites = SIZES.map(drawSprite);
      this.resize();
      let timer = 0;
      const onResize = () => { clearTimeout(timer); timer = window.setTimeout(() => this.resize(), 150); };
      const onVisibility = () => document.hidden ? this.stop() : this.prefs.snow() && this.start();
      addEventListener('resize', onResize);
      document.addEventListener('visibilitychange', onVisibility);
      destroy.onDestroy(() => {
        this.stop();
        removeEventListener('resize', onResize);
        document.removeEventListener('visibilitychange', onVisibility);
      });
      this.ready.set(true);
    });
    effect(() => {
      if (!this.ready()) return;
      if (this.prefs.snow()) this.start();
      else { this.stop(); this.ctx.clearRect(0, 0, this.w, this.h); this.ground.fill(0); }
    });
  }

  private resize() {
    const c = this.canvas().nativeElement;
    const dpr = Math.min(devicePixelRatio || 1, 1.5);
    this.w = innerWidth; this.h = innerHeight;
    c.width = Math.round(this.w * dpr); c.height = Math.round(this.h * dpr);
    this.ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    // ~50 flocons sur mobile, 130 au plus sur grand écran
    const count = Math.round(Math.min(130, Math.max(40, (this.w * this.h) / 11000)));
    this.flakes = Array.from({ length: count }, () => this.spawn(false));
    this.ground = new Float32Array(Math.ceil(this.w / BIN) + 2);
  }

  private spawn(top: boolean): Flake {
    const sprite = Math.min(3, Math.floor(Math.pow(Math.random(), 1.8) * 4));
    const r = SIZES[sprite];
    return {
      x: Math.random() * this.w, y: top ? -8 - Math.random() * 40 : Math.random() * this.h,
      r, vy: 16 + r * 12 + Math.random() * 10, sway: 6 + Math.random() * 18, phase: Math.random() * 6.28, sprite,
    };
  }

  private start() {
    if (this.raf || document.hidden) return;
    this.last = performance.now();
    const loop = (now: number) => { this.step(now); this.raf = requestAnimationFrame(loop); };
    this.raf = requestAnimationFrame(loop);
  }

  private stop() {
    cancelAnimationFrame(this.raf);
    this.raf = 0;
  }

  private step(now: number) {
    const dt = Math.min(0.05, (now - this.last) / 1000);
    this.last = now; this.t += dt; this.frame++;
    const { ctx, w, h, ground } = this;
    // vent : deux houles lentes superposées, jamais de rafale brutale
    const wind = Math.sin(this.t * 0.13) * 14 + Math.sin(this.t * 0.037 + 1.3) * 20;

    ctx.clearRect(0, 0, w, h);
    for (const f of this.flakes) {
      f.y += f.vy * dt;
      f.x += (wind * (0.4 + f.r / 4) + Math.sin(this.t * 0.8 + f.phase) * f.sway) * dt;
      if (f.x < -10) f.x += w + 20; else if (f.x > w + 10) f.x -= w + 20;
      const b = Math.max(0, Math.min(ground.length - 1, Math.floor(f.x / BIN)));
      if (f.y >= h - ground[b]) {
        if (ground[b] < MAX_PILE) ground[b] += f.r * 0.45;
        Object.assign(f, this.spawn(true));
        continue;
      }
      const s = this.sprites[f.sprite];
      ctx.drawImage(s, f.x - s.width / 2, f.y - s.height / 2);
    }

    // tassement : on lisse le tapis de temps en temps pour qu'il ondule au lieu de faire des pics
    if (this.frame % 12 === 0) {
      for (let i = 1; i < ground.length - 1; i++) ground[i] = (ground[i - 1] + ground[i] * 2 + ground[i + 1]) / 4;
    }
    ctx.beginPath();
    ctx.moveTo(0, h);
    for (let i = 0; i < ground.length; i++) ctx.lineTo(i * BIN, h - ground[i]);
    ctx.lineTo(w, h);
    ctx.closePath();
    ctx.fillStyle = 'rgba(236, 240, 244, .92)';
    ctx.fill();
  }
}

/** Petits flocons : points flous. Les plus gros : une étoile à six branches tracée à la main. */
function drawSprite(r: number): HTMLCanvasElement {
  const size = Math.ceil(r * 5);
  const c = document.createElement('canvas');
  c.width = c.height = size;
  const g = c.getContext('2d')!;
  const m = size / 2;
  if (r < 3) {
    const grad = g.createRadialGradient(m, m, 0, m, m, r * 1.6);
    grad.addColorStop(0, 'rgba(255,255,255,.95)');
    grad.addColorStop(1, 'rgba(255,255,255,0)');
    g.fillStyle = grad;
    g.fillRect(0, 0, size, size);
  } else {
    g.strokeStyle = 'rgba(255,255,255,.9)';
    g.lineWidth = 1.1;
    g.lineCap = 'round';
    for (let k = 0; k < 6; k++) {
      const a = (k * Math.PI) / 3 + 0.2;
      const ex = m + Math.cos(a) * r * 1.9, ey = m + Math.sin(a) * r * 1.9;
      g.beginPath(); g.moveTo(m, m); g.lineTo(ex, ey); g.stroke();
      const bx = m + Math.cos(a) * r * 1.1, by = m + Math.sin(a) * r * 1.1;
      for (const s of [-0.6, 0.6]) {
        g.beginPath(); g.moveTo(bx, by);
        g.lineTo(bx + Math.cos(a + s) * r * 0.6, by + Math.sin(a + s) * r * 0.6); g.stroke();
      }
    }
  }
  return c;
}
