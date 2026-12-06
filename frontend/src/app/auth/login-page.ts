import { ChangeDetectionStrategy, Component, inject, input, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Auth } from '../core/api';

@Component({
  selector: 'app-login-page',
  imports: [FormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page">
      <form class="papier" (ngSubmit)="submit()" aria-labelledby="titre-connexion">
        <h1 id="titre-connexion">{{ create() ? 'Entrer à l\\'atelier' : 'Revenir à l\\'atelier' }}</h1>
        <div class="onglets" role="group" aria-label="Choix">
          <button type="button" [class.actif]="!create()" [attr.aria-pressed]="!create()" (click)="create.set(false)">J'ai déjà un compte</button>
          <button type="button" [class.actif]="create()" [attr.aria-pressed]="create()" (click)="create.set(true)">Je suis nouveau</button>
        </div>

        <label for="pseudo">Pseudo</label>
        <input id="pseudo" name="pseudo" class="champ" autocomplete="username" required minlength="3" maxlength="32"
               pattern="[A-Za-z0-9_\\-]+" [ngModel]="username()" (ngModelChange)="username.set($event)" aria-describedby="aide-pseudo" />
        <p id="aide-pseudo" class="aide">Lettres, chiffres, tiret ou tiret bas. Il sera visible dans le classement.</p>

        <label for="mdp">Mot de passe</label>
        <input id="mdp" name="mdp" type="password" class="champ" required minlength="8" maxlength="72"
               [attr.autocomplete]="create() ? 'new-password' : 'current-password'" [ngModel]="password()" (ngModelChange)="password.set($event)" aria-describedby="aide-mdp" />
        <p id="aide-mdp" class="aide">Au moins 8 caractères.</p>

        @if (error()) { <p class="erreur" role="alert">{{ error() }}</p> }

        <button class="bouton plein" type="submit" [disabled]="busy()">{{ create() ? 'Créer mon compte' : 'Me connecter' }}</button>
      </form>
    </div>
  `,
  styles: `
    .page { width: min(100% - 2rem, 28rem); margin: 2.5rem auto 4rem; }
    h1 { color: var(--sapin); font-size: 2rem; }
    .onglets { display: flex; gap: 1.2rem; margin-bottom: 1.4rem; border-bottom: 1px solid rgba(42, 31, 23, .25); }
    .onglets button {
      background: none; border: 0; padding: .4rem 0; font: 500 1rem var(--titre); color: var(--encre-douce); cursor: pointer;
      border-bottom: 2px solid transparent; margin-bottom: -1px;
      &.actif { color: var(--canneberge); border-color: var(--canneberge); }
    }
    label { display: block; font: 600 1rem var(--titre); margin-top: 1rem; }
    .champ { width: 100%; margin-top: .3rem; }
    .aide { margin: .25rem 0 0; font-size: .88rem; color: var(--encre-douce); }
    .erreur { color: var(--canneberge-fonce); font-weight: 600; }
    .bouton { margin-top: 1.5rem; width: 100%; justify-content: center; }
  `,
})
export class LoginPage {
  readonly retour = input<string>();
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);

  protected readonly create = signal(false);
  protected readonly username = signal('');
  protected readonly password = signal('');
  protected readonly error = signal('');
  protected readonly busy = signal(false);

  submit() {
    const u = this.username().trim(), p = this.password();
    if (!/^[A-Za-z0-9_-]{3,32}$/.test(u)) { this.error.set('Le pseudo doit faire entre 3 et 32 caractères : lettres, chiffres, - ou _.'); return; }
    if (p.length < 8) { this.error.set('Le mot de passe doit faire au moins 8 caractères.'); return; }
    this.busy.set(true);
    this.error.set('');
    this.auth.login(u, p, this.create()).subscribe({
      next: r => {
        this.auth.store(r);
        const back = this.retour();
        this.router.navigateByUrl(back?.startsWith('/') && !back.startsWith('//') ? back : '/');
      },
      error: (e: HttpErrorResponse) => {
        this.busy.set(false);
        this.error.set(e.status === 409 ? 'Ce pseudo est déjà pris.'
          : e.status === 422 ? "Ce pseudo n'est pas accepté. Choisis-en un autre."
          : e.status === 401 ? 'Pseudo ou mot de passe incorrect.'
          : e.status === 400 ? 'Ces informations ne sont pas acceptées. Vérifie le format.'
          : "L'atelier ne répond pas. Réessaie dans un moment.");
      },
    });
  }
}
