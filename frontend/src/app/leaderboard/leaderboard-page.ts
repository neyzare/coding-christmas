import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { httpResource } from '@angular/common/http';
import { Auth, LeaderRow } from '../core/api';

const HEURE = new Intl.DateTimeFormat('fr-FR', { day: 'numeric', month: 'long', hour: '2-digit', minute: '2-digit', timeZone: 'Europe/Paris' });

@Component({
  selector: 'app-leaderboard-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page">
      <article class="papier registre">
        <h1>Le registre des étoiles</h1>
        <p class="chapeau">Margot tient ce cahier à jour. À nombre d'étoiles égal, passe devant celui qui a eu sa dernière étoile le plus tôt.</p>

        @if (rows.error()) {
          <p class="vide">Le registre est introuvable pour l'instant.</p>
        } @else if (rows.hasValue() && rows.value().length === 0) {
          <p class="vide">Personne n'a encore d'étoile. La première ligne t'attend.</p>
        } @else if (rows.hasValue()) {
          @let list = rows.value();
          <table>
            <caption class="sr-only">Classement des joueurs par nombre d'étoiles</caption>
            <thead>
              <tr><th scope="col">Rang</th><th scope="col">Pseudo</th><th scope="col">Étoiles</th><th scope="col" class="quand">Dernière étoile</th></tr>
            </thead>
            <tbody>
              @for (r of list; track r.username; let i = $index) {
                <tr [class.moi]="r.username === auth.username()" [attr.aria-current]="r.username === auth.username() ? 'true' : null">
                  <td class="rang">{{ i + 1 }}</td>
                  <td class="pseudo">{{ r.username }}@if (r.username === auth.username()) {<span class="sr-only"> (toi)</span>}</td>
                  <td class="nb">
                    {{ r.stars }}
                    <svg viewBox="-12 -12 24 24" aria-hidden="true"><path d="M0-10 2.9-3.6 9.5-3.1 4.5 1.3 6 8 0 4.6-6 8-4.5 1.3-9.5-3.1-2.9-3.6Z" /></svg>
                  </td>
                  <td class="quand">{{ when(r.lastStarAt) }}</td>
                </tr>
              }
            </tbody>
          </table>
        }
      </article>
    </div>
  `,
  styles: `
    .page { width: min(100% - 2rem, 44rem); margin: 2rem auto 4rem; }
    h1 { color: var(--sapin); font-size: clamp(1.9rem, 6vw, 2.6rem); }
    .chapeau { color: var(--encre-douce); font-style: italic; margin-top: 0; }
    .vide { font-style: italic; }
    table { width: 100%; border-collapse: collapse; margin-top: 1.5rem; font-variant-numeric: tabular-nums; }
    th { font: 600 .8rem var(--titre); letter-spacing: .1em; text-transform: uppercase; text-align: left; color: var(--canneberge); padding: 0 .5rem .5rem; border-bottom: 1.5px solid var(--encre); }
    td { padding: .65rem .5rem; border-bottom: 1px solid rgba(42, 31, 23, .2); }
    .rang { font: 600 1.25rem var(--titre); width: 3.5rem; color: var(--encre-douce); }
    tr:nth-child(-n + 3) .rang { color: var(--canneberge); }
    .pseudo { font-weight: 600; overflow-wrap: anywhere; }
    .nb { white-space: nowrap; svg { width: .95rem; vertical-align: -1px; fill: var(--or); stroke: var(--encre); stroke-width: 1; } }
    td.quand { color: var(--encre-douce); font-size: .95rem; }
    .moi td { background: rgba(201, 162, 39, .16); }
    @media (max-width: 520px) { .quand { display: none; } }
  `,
})
export class LeaderboardPage {
  protected readonly auth = inject(Auth);
  protected readonly rows = httpResource<LeaderRow[]>(() => '/api/leaderboard');
  protected when(iso: string) { return HEURE.format(new Date(iso)).replace(' à ', ' à '); }
}
