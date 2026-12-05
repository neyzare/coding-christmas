import { ChangeDetectionStrategy, Component, DestroyRef, ElementRef, Injector, afterNextRender, computed, effect, inject, input, signal, viewChild } from '@angular/core';
import { HttpErrorResponse, httpResource } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Title } from '@angular/platform-browser';
import { LiveAnnouncer } from '@angular/cdk/a11y';
import { MarkdownPipe } from '../core/markdown';
import gsap from 'gsap';
import confetti from 'canvas-confetti';
import { Api, Auth, DayView } from '../core/api';
import { Prefs } from '../core/prefs';

@Component({
  selector: 'app-day-page',
  imports: [RouterLink, FormsModule, MarkdownPipe],
  templateUrl: './day-page.html',
  styleUrl: './day-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DayPage {
  readonly day = input.required<string>();

  protected readonly auth = inject(Auth);
  private readonly api = inject(Api);
  private readonly prefs = inject(Prefs);
  private readonly announcer = inject(LiveAnnouncer);
  private readonly router = inject(Router);
  private readonly feuille = viewChild<ElementRef<HTMLElement>>('feuille');

  protected readonly n = computed(() => Number(this.day()));
  protected readonly view = httpResource<DayView>(() => {
    const n = this.n();
    return Number.isInteger(n) && n >= 1 && n <= 24 ? `/api/days/${n}` : undefined;
  });
  protected readonly data = computed(() => (this.view.hasValue() ? this.view.value() : undefined));
  protected readonly status = computed(() => (this.view.error() as HttpErrorResponse | undefined)?.status);
  protected readonly part = computed(() => (this.data()?.stars ?? 0) + 1); // partie à résoudre : 1, 2, ou 3 = fini

  protected readonly input = signal<string | null>(null);
  protected readonly loadingInput = signal(false);
  protected readonly answer = signal('');
  protected readonly sending = signal(false);
  protected readonly feedback = signal<{ ok: boolean; text: string } | null>(null);
  protected readonly wait = signal(0);
  protected readonly copied = signal(false);

  constructor() {
    const title = inject(Title);
    const timer = setInterval(() => this.wait.update(s => Math.max(0, s - 1)), 1000);
    inject(DestroyRef).onDestroy(() => clearInterval(timer));

    effect(() => title.setTitle(`Jour ${this.day()} · Coding Christmas`));
    // changement de jour : on repart de zéro
    effect(() => {
      this.n();
      this.input.set(null);
      this.feedback.set(null);
      this.answer.set('');
    });
    effect(() => this.wait.set(this.data()?.retryAfterSeconds ?? 0));
    // animation d'entrée : l'histoire au premier affichage, la partie 2 quand elle apparaît
    const injector = inject(Injector);
    let shown = '';
    effect(() => {
      const v = this.data();
      if (!v) return;
      const key = `${v.day}-${v.part2 !== null}`;
      if (key === shown) return;
      const sel = shown.startsWith(`${v.day}-`) ? '.partie2 > *' : '.histoire > *';
      shown = key;
      afterNextRender(() => this.reveal(sel), { injector });
    });
  }

  /** Le texte se pose sur la page, paragraphe après paragraphe. */
  private reveal(selector: string) {
    const el = this.feuille()?.nativeElement;
    if (el && !this.prefs.reducedMotion) {
      gsap.from(el.querySelectorAll(selector), { opacity: 0, y: 8, duration: 0.7, stagger: 0.1, ease: 'power2.out' });
    }
  }

  protected date(n: number) {
    return n === 1 ? '1er décembre' : `${n} décembre`;
  }

  protected fetchInput() {
    this.loadingInput.set(true);
    this.api.input(this.n()).subscribe({
      next: text => { this.input.set(text); this.loadingInput.set(false); this.prefs.play('papier'); },
      error: () => { this.loadingInput.set(false); this.feedback.set({ ok: false, text: "L'input n'a pas pu être récupéré. Réessaie dans un instant." }); },
    });
  }

  protected copy() {
    navigator.clipboard?.writeText(this.input() ?? '').then(() => {
      this.copied.set(true);
      setTimeout(() => this.copied.set(false), 1800);
    });
  }

  protected download() {
    const url = URL.createObjectURL(new Blob([this.input() ?? ''], { type: 'text/plain' }));
    const a = Object.assign(document.createElement('a'), { href: url, download: `input-jour-${String(this.n()).padStart(2, '0')}.txt` });
    a.click();
    URL.revokeObjectURL(url);
  }

  protected submit() {
    const value = this.answer().trim();
    if (!value || this.wait() > 0 || this.sending()) return;
    this.sending.set(true);
    this.api.answer(this.n(), this.part(), value).subscribe({
      next: r => {
        this.sending.set(false);
        if (r.correct) {
          this.say(true, this.part() === 1
            ? "C'est juste. Une étoile d'argent pour toi, et la suite de l'histoire."
            : "C'est juste. L'étoile passe à l'or, et une ampoule de plus s'allume sur le sapin.");
          this.answer.set('');
          this.celebrate();
          this.view.reload();
          this.auth.me.reload();
        } else {
          const hint = r.hint === 'TOO_HIGH' ? ' Ta réponse est trop haute.' : r.hint === 'TOO_LOW' ? ' Ta réponse est trop basse.' : '';
          this.wait.set(r.retryAfterSeconds);
          this.say(false, `Ce n'est pas la bonne réponse.${hint} Tu pourras réessayer dans ${this.duration(r.retryAfterSeconds)}.`);
        }
      },
      error: (e: HttpErrorResponse) => {
        this.sending.set(false);
        if (e.status === 429) {
          this.wait.set(e.error?.retryAfterSeconds ?? 60);
          this.say(false, 'Encore un peu de patience avant de proposer une nouvelle réponse.');
        } else if (e.status === 401) {
          this.router.navigate(['/connexion'], { queryParams: { retour: `/jour/${this.n()}` } });
        } else {
          this.say(false, "La réponse n'est pas partie. Vérifie ta connexion et réessaie.");
        }
      },
    });
  }

  protected duration(s: number) {
    if (s < 60) return `${s} s`;
    const m = Math.floor(s / 60), r = s % 60;
    return r ? `${m} min ${String(r).padStart(2, '0')} s` : `${m} min`;
  }

  private say(ok: boolean, text: string) {
    this.feedback.set({ ok, text });
    this.announcer.announce(text, ok ? 'polite' : 'assertive');
  }

  private celebrate() {
    this.prefs.play('grelot');
    confetti({
      particleCount: 90, spread: 70, startVelocity: 38, origin: { y: 0.75 }, ticks: 220, scalar: 0.9,
      colors: ['#A3242B', '#C9A227', '#F4ECD8', '#1F3B2D'], shapes: ['square', 'circle'], disableForReducedMotion: true,
    });
  }
}
