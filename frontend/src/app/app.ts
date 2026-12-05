import { ChangeDetectionStrategy, Component, DestroyRef, ElementRef, afterNextRender, inject, viewChild } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Auth } from './core/api';
import { Prefs } from './core/prefs';
import { Snow } from './layout/snow';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Snow],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <a class="evitement" href="#contenu">Aller au contenu</a>
    <app-snow />

    <header class="entete" #entete>
      <a routerLink="/" class="marque" aria-label="Coding Christmas, retour au sapin">
        <svg viewBox="0 0 40 28" aria-hidden="true" class="houx">
          <path d="M20 14c-4-6-11-7-15-4 3 0 4 3 3 5 3-1 5 1 5 4 2-3 5-4 7-5z" fill="#2F5642" stroke="#142a1f" stroke-width=".8"/>
          <path d="M20 14c4-6 11-7 15-4-3 0-4 3-3 5-3-1-5 1-5 4-2-3-5-4-7-5z" fill="#1F3B2D" stroke="#142a1f" stroke-width=".8"/>
          <circle cx="18" cy="15" r="2.6" fill="#A3242B"/><circle cx="22.5" cy="16" r="2.4" fill="#A3242B"/><circle cx="20" cy="12" r="2.2" fill="#c0333a"/>
        </svg>
        <span>Coding <em>Christmas</em></span>
      </a>

      <nav aria-label="Navigation principale">
        <a routerLink="/" routerLinkActive="actif" [routerLinkActiveOptions]="{ exact: true }">Le sapin</a>
        <a routerLink="/classement" routerLinkActive="actif">Classement</a>
        <a routerLink="/a-propos" routerLinkActive="actif">À propos</a>
      </nav>

      <div class="outils">
        <button type="button" class="bascule" [attr.aria-pressed]="prefs.snow()" (click)="prefs.snow.set(!prefs.snow())"
                [attr.aria-label]="prefs.snow() ? 'Arrêter la neige' : 'Faire tomber la neige'" [title]="prefs.snow() ? 'Arrêter la neige' : 'Faire tomber la neige'">
          <svg viewBox="0 0 24 24" aria-hidden="true"><g stroke="currentColor" stroke-width="1.5" stroke-linecap="round" fill="none">
            <path d="M12 3v18M4.2 7.5l15.6 9M4.2 16.5l15.6-9"/><path d="M9.5 4.5 12 6.5l2.5-2M9.5 19.5 12 17.5l2.5 2"/></g>
            @if (!prefs.snow()) { <path d="M3 21 21 3" stroke="currentColor" stroke-width="1.8"/> }
          </svg>
        </button>
        <button type="button" class="bascule" [attr.aria-pressed]="prefs.sound()" (click)="toggleSound()"
                [attr.aria-label]="prefs.sound() ? 'Couper les sons' : 'Activer les sons'" [title]="prefs.sound() ? 'Couper les sons' : 'Activer les sons'">
          <svg viewBox="0 0 24 24" aria-hidden="true"><g stroke="currentColor" stroke-width="1.5" fill="none" stroke-linejoin="round">
            <path d="M12 4.5c-3.6 0-6 2.7-6 6.3 0 3-1.4 4.2-2.2 5.2h16.4c-.8-1-2.2-2.2-2.2-5.2 0-3.6-2.4-6.3-6-6.3z"/>
            <path d="M10 19a2 2 0 0 0 4 0M12 2.5v2"/></g>
            @if (!prefs.sound()) { <path d="M3 21 21 3" stroke="currentColor" stroke-width="1.8"/> }
          </svg>
        </button>

        @if (auth.loggedIn()) {
          <span class="joueur">
            {{ auth.username() }}
            <span class="etoiles" [attr.aria-label]="((auth.me.hasValue() ? auth.me.value()?.stars : 0) ?? 0) + ' étoiles'">
              <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 2.8l2.7 5.9 6.4.7-4.8 4.3 1.4 6.3L12 16.8 6.3 20l1.4-6.3L2.9 9.4l6.4-.7z" fill="currentColor"/></svg>
              {{ (auth.me.hasValue() ? auth.me.value()?.stars : 0) ?? 0 }}
            </span>
          </span>
          <button type="button" class="lien" (click)="auth.logout()">Partir</button>
        } @else {
          <a routerLink="/connexion" class="lien">Se connecter</a>
        }
      </div>
    </header>

    <main id="contenu" tabindex="-1">
      <router-outlet />
    </main>
  `,
  styles: `
    :host { display: block; position: relative; min-height: 100dvh; }
    .evitement { position: absolute; left: -999px; top: .5rem; z-index: 10; background: var(--creme); color: var(--encre); padding: .5rem .8rem; }
    .evitement:focus { left: .5rem; }
    .entete {
      position: relative; z-index: 2;
      display: flex; align-items: center; flex-wrap: wrap; gap: .6rem 1.75rem;
      padding: 1rem clamp(1rem, 4vw, 2.5rem);
      border-bottom: 1px solid rgba(244, 236, 216, .12);
    }
    .marque {
      display: inline-flex; align-items: center; gap: .55rem; text-decoration: none;
      font: 600 1.45rem/1 var(--titre); font-variation-settings: 'SOFT' 100, 'WONK' 1; letter-spacing: -.01em;
      em { color: var(--or); font-style: italic; font-weight: 500; }
    }
    .houx { width: 2.1rem; height: auto; }
    nav { display: flex; gap: 1.25rem; font: 500 1rem var(--titre); }
    nav a {
      text-decoration: none; color: rgba(244, 236, 216, .78); padding: .25rem 0;
      background: linear-gradient(var(--or), var(--or)) left bottom / 0 1px no-repeat; transition: background-size .3s, color .2s;
      &:hover, &.actif { color: var(--creme); background-size: 100% 1px; }
    }
    .outils { margin-left: auto; display: flex; align-items: center; gap: .6rem; font-size: .95rem; }
    .bascule {
      width: 2.25rem; height: 2.25rem; display: grid; place-items: center; padding: 0; cursor: pointer;
      color: var(--creme); background: none; border: 1px solid rgba(244, 236, 216, .25); border-radius: 50%;
      svg { width: 1.15rem; height: 1.15rem; }
      &[aria-pressed='true'] { color: var(--or); border-color: rgba(201, 162, 39, .55); }
    }
    .joueur { font-family: var(--titre); font-weight: 600; display: inline-flex; gap: .45rem; align-items: center; margin-left: .4rem; }
    .etoiles { display: inline-flex; align-items: center; gap: .2rem; color: var(--or); svg { width: 1rem; } }
    .lien { background: none; border: 0; padding: 0; color: rgba(244, 236, 216, .78); font: inherit; cursor: pointer; text-decoration: underline; text-underline-offset: 3px; }
    main { position: relative; z-index: 1; outline: none; }
    @media (max-width: 640px) {
      .entete { gap: .5rem 1rem; }
      nav { order: 3; width: 100%; justify-content: space-between; font-size: .95rem; }
      .outils { gap: .4rem; }
    }
  `,
})
export class App {
  protected readonly auth = inject(Auth);
  protected readonly prefs = inject(Prefs);
  private readonly entete = viewChild.required<ElementRef<HTMLElement>>('entete');

  constructor() {
    const destroy = inject(DestroyRef);
    // hauteur réelle de l'en-tête (une à trois lignes selon l'écran), pour que le sapin occupe exactement le reste
    afterNextRender(() => {
      const el = this.entete().nativeElement;
      const ro = new ResizeObserver(() => document.documentElement.style.setProperty('--entete-h', `${el.offsetHeight}px`));
      ro.observe(el);
      destroy.onDestroy(() => ro.disconnect());
    });
  }

  toggleSound() {
    this.prefs.sound.set(!this.prefs.sound());
    this.prefs.play('grelot');
  }
}
