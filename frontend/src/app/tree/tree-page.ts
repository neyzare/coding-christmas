import { ChangeDetectionStrategy, Component, ElementRef, computed, effect, inject, signal, viewChild } from '@angular/core';
import { httpResource } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { LiveAnnouncer } from '@angular/cdk/a11y';
import gsap from 'gsap';
import { Auth, DaySummary } from '../core/api';
import { Prefs } from '../core/prefs';
import { BULBS, GARLAND_PATHS, SKY, SPOTS, STAR_PATH, Spot, TIER_PATHS } from './tree-geometry';

type State = 'verrouillee' | 'disponible' | 'argent' | 'or';

@Component({
  selector: 'app-tree-page',
  imports: [RouterLink],
  templateUrl: './tree-page.html',
  styleUrl: './tree-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TreePage {
  protected readonly auth = inject(Auth);
  private readonly prefs = inject(Prefs);
  private readonly router = inject(Router);
  private readonly announcer = inject(LiveAnnouncer);
  private readonly svg = viewChild<ElementRef<SVGSVGElement>>('sapin');

  protected readonly days = httpResource<DaySummary[]>(() => '/api/days');
  protected readonly spots = [...SPOTS].sort((a, b) => a.day - b.day); // ordre DOM = ordre de tabulation
  protected readonly tiers = [...TIER_PATHS].reverse(); // on dessine du bas vers le haut
  protected readonly garlands = GARLAND_PATHS;
  protected readonly bulbs = BULBS;
  protected readonly sky = SKY;
  protected readonly starPath = STAR_PATH;
  protected readonly message = signal('');

  private readonly list = computed(() => (this.days.hasValue() ? this.days.value() : []));
  private readonly byDay = computed(() => new Map(this.list().map(d => [d.day, d])));
  protected readonly stars = computed(() => this.list().reduce((n, d) => n + d.stars, 0));
  protected readonly year = computed(() => {
    const last = this.list()[23]; // minuit à Paris le 24 = encore le 23 en UTC, même année
    return last ? new Date(last.unlockAt).getUTCFullYear() : '';
  });
  protected readonly halo = computed(() => 0.08 + (this.stars() / 48) * 0.5);

  constructor() {
    // apparition des décorations, une fois les états connus
    effect(() => {
      if (!this.list().length || this.prefs.reducedMotion) return;
      const el = this.svg()?.nativeElement;
      if (el) gsap.from(el.querySelectorAll('.case'), { opacity: 0, scale: 0.85, transformOrigin: '50% 0%', duration: 0.6, stagger: 0.035, ease: 'power2.out' });
    });
  }

  protected state(day: number): State {
    const d = this.byDay().get(day);
    if (!d?.unlocked) return 'verrouillee';
    return d.stars === 2 ? 'or' : d.stars === 1 ? 'argent' : 'disponible';
  }

  protected label(day: number): string {
    const date = day === 1 ? '1er décembre' : `${day} décembre`;
    switch (this.state(day)) {
      case 'verrouillee': return `${date}, case fermée`;
      case 'disponible': return `${date}, case ouverte`;
      case 'argent': return `${date}, une étoile sur deux`;
      case 'or': return `${date}, deux étoiles`;
    }
  }

  protected open(day: number, event: Event) {
    const el = (event.currentTarget as Element).querySelector('.pendule');
    if (this.state(day) === 'verrouillee') {
      const msg = `Patience, cette case s'ouvre le ${day === 1 ? '1er' : day} décembre.`;
      this.message.set(msg);
      this.announcer.announce(msg);
      if (el && !this.prefs.reducedMotion) {
        gsap.fromTo(el, { rotation: 0 }, { keyframes: { rotation: [0, -10, 8, -5, 3, 0] }, duration: 0.9, ease: 'sine.inOut', transformOrigin: '50% 0%' });
      }
      return;
    }
    this.prefs.play('papier');
    const go = () => this.router.navigate(['/jour', day]);
    if (el && !this.prefs.reducedMotion) {
      gsap.to(el, { scale: 1.15, duration: 0.16, yoyo: true, repeat: 1, transformOrigin: '50% 50%', ease: 'power1.out', onComplete: go });
    } else {
      go();
    }
  }

  protected key(day: number, event: Event) {
    event.preventDefault();
    this.open(day, event);
  }

  protected track(s: Spot) { return s.day; }
}
