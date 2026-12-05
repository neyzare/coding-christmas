<h1 align="center">Coding Christmas</h1>

<p align="center"><em>Un calendrier de l'avent pour les gens qui codent.</em></p>

<p align="center">
  <img src="docs/sapin.jpg" alt="Le sapin du calendrier : vingt-quatre décorations accrochées aux branches, dont certaines encore fermées par un petit cadenas" width="820">
</p>

Du 1er au 24 décembre, une décoration du sapin s'ouvre chaque nuit à minuit. Derrière, il y a une énigme d'algorithmique en deux parties et un épisode d'une petite histoire qui se passe à l'atelier du Père Noël.

Chaque joueur reçoit ses propres données. On les résout chez soi, dans le langage qu'on veut, puis on revient taper la réponse. Une bonne réponse rapporte une étoile, chaque énigme en vaut deux, ce qui fait 48 étoiles pour la saison. Chacune allume une ampoule de la guirlande.

## Comment on joue

1. On clique sur la décoration du jour. Celles qui ne sont pas encore ouvertes tremblent un peu et vous disent d'attendre.
2. On lit l'histoire, puis l'énoncé, avec un petit exemple déjà résolu.
3. On récupère son input, on écrit son programme, on envoie la réponse.
4. Si c'est faux, on vous dit si c'est trop haut ou trop bas, et il faut patienter une minute avant de réessayer (puis deux, puis cinq).
5. Si c'est juste, la seconde partie apparaît. Elle reprend le même problème, mais en assez gros pour que la solution de la première partie ne suffise plus.

Les premiers jours se règlent avec une boucle et un peu de soin. Vers la fin, il faut des graphes, de la programmation dynamique et un peu de géométrie. Le 24, on aide le Père Noël à trouver sa tournée.

<img src="docs/jour.jpg" alt="La page d'un jour sur téléphone : le texte de l'histoire sur une feuille de papier crème, avec une lettrine rouge" width="260" align="right">

## Qui vous attend à l'atelier

**Margot** dirige l'atelier. Elle n'a jamais le temps et parle par listes numérotées.
> « Un : on ne coupe pas. Deux : on ne dépasse pas. Trois : le calendrier va aux toilettes. »

**Gustave** est un vieux renne. Il a mal au genou, un avis sur tout, et il ne sait pas lire.
> « Si une hotte pèse plus lourd que l'autre, je tire de travers. Et à mon âge, tirer de travers, c'est le début de la fin. »

**Bertille** a écrit la plupart des programmes de l'atelier avant de prendre sa retraite dans un chalet, de l'autre côté de la vallée. Elle répond par lettres, en général très courtes.
> « L'ordre alphabétique, c'est pour les dictionnaires. »

**Le Père Noël** arrive à la fin. Il est plus petit qu'on ne croit.

<br clear="right">

## Ce qu'il y a sous le sapin

Le front est en **Angular**, sans bibliothèque de composants : le sapin est un seul dessin SVG, la neige tombe sur un canvas et s'entasse en bas de l'écran, les pages imitent du papier crème posé sur une nuit d'hiver. Les titres sont en Fraunces, le texte en Source Serif, le code en JetBrains Mono. On peut couper la neige, et elle s'arrête d'elle-même si votre système demande moins d'animations. Le son est coupé par défaut.

Le back est en **Spring Boot**, avec **PostgreSQL**. C'est lui qui décide quelles cases sont ouvertes, à l'heure de Paris, et une case fermée reste fermée même si l'on bricole le navigateur. Les inputs sont générés à partir d'un secret, donc on ne peut pas deviner ceux des autres. Chaque énigme a ses tests : l'exemple de l'énoncé doit donner la bonne réponse et une même graine doit toujours donner le même input.

## Le lancer chez soi

Il faut Docker.

```bash
cp .env.example .env      # puis remplir les trois secrets : openssl rand -base64 48
docker compose up --build -d
```

Le sapin est sur http://localhost:8088. Les cases s'ouvrent selon la vraie date, et `CHRISTMAS_YEAR` dans `.env` choisit l'année.
