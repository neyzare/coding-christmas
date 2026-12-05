## Première partie

La première partie de ton input liste les étapes, une par ligne : le nom de l'étape, puis sa durée en heures. Les étapes sont **numérotées** dans l'ordre de cette liste, à partir de 1. Après une ligne vide, chaque ligne `a -> b` indique que l'étape `a` doit être terminée avant de commencer `b`.

Pour l'instant, un seul lutin s'occupe de tout. Il fait une étape à la fois. Quand plusieurs étapes sont possibles, il prend celle dont le nom vient en premier dans l'ordre alphabétique.

Exemple :

```
patins 4
brancards 2
caisse 3
banquette 1
vernis 5
attelage 2

patins -> brancards
brancards -> caisse
patins -> banquette
banquette -> caisse
caisse -> vernis
banquette -> attelage
vernis -> attelage
```

Le lutin commence par `patins`. Ensuite, `brancards` et `banquette` sont possibles, et `banquette` vient avant dans l'alphabet. L'ordre complet est : patins, banquette, brancards, caisse, vernis, attelage.

Pour vérifier, Margot calcule un code : pour chaque étape, la position dans l'ordre suivi multipliée par le numéro de l'étape, et on additionne. Ici, les numéros dans l'ordre sont 1, 4, 2, 3, 5, 6, donc le code vaut 1 × 1 + 2 × 4 + 3 × 2 + 4 × 3 + 5 × 5 + 6 × 6 = **88**.

**Quel est le code de l'ordre suivi par le lutin ?**
