import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-about-page',
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page">
      <article class="papier">
        <h1>À propos</h1>
        <p>
          Coding Christmas est un calendrier de l'avent pour les gens qui aiment programmer.
          Chaque jour du 1er au 24 décembre, une case du <a routerLink="/">sapin</a> s'ouvre à minuit, heure de Paris.
          Derrière, il y a un épisode de l'histoire et une petite énigme.
        </p>
        <h2>Comment ça marche</h2>
        <p>
          Tu lis l'énoncé, puis tu récupères ton input : un fichier de données rien qu'à toi, différent de celui des autres joueurs.
          Tu écris un programme qui le lit et calcule la réponse, sur ta machine, dans le langage que tu veux.
          Ensuite tu recopies la réponse sur le site.
        </p>
        <p>
          Chaque jour a deux parties. La deuxième se dévoile quand la première est résolue, et reprend le même input avec une contrainte en plus.
          Une partie réussie vaut une étoile. Il y en a 48 à gagner, et chacune allume une ampoule sur le sapin.
        </p>
        <h2>Quelques règles</h2>
        <p>
          Si ta réponse est fausse, le site te dit si elle est trop haute ou trop basse quand c'est un nombre, puis te demande d'attendre un peu
          avant de réessayer : une minute, puis deux, puis cinq. Ce n'est pas une punition, juste de quoi relire ton code.
        </p>
        <p>
          On peut se promener sur le sapin sans compte. Pour récupérer un input et gagner des étoiles, il suffit d'un pseudo et d'un mot de passe.
          Pas d'adresse e-mail.
        </p>
        <p class="signature">Bonne lecture. Bertille dit que la première case est la plus facile. Elle dit ça tous les ans.</p>
      </article>
    </div>
  `,
  styles: `
    .page { width: min(100% - 2rem, 42rem); margin: 2rem auto 4rem; }
    h1 { color: var(--sapin); font-size: clamp(2rem, 6vw, 2.8rem); }
    h2 { color: var(--canneberge); font-size: 1.35rem; margin-top: 1.8rem; }
    p { font-size: 1.08rem; }
    .signature { font-style: italic; color: var(--encre-douce); margin-top: 2rem; }
  `,
})
export class AboutPage {}
