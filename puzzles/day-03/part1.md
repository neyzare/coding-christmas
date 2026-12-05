## Première partie

Chaque ligne du bac est une lettre, au format `Prénom, tournée N, A ans`, dans l'ordre d'arrivée. La première ligne est la lettre n° 1, la deuxième la lettre n° 2, et ainsi de suite.

```
Lison, tournée 4, 7 ans
Marius, tournée 2, 9 ans
Anaïs, tournée 4, 5 ans
Noé, tournée 1, 8 ans
Jade, tournée 2, 6 ans
Rose, tournée 2, 6 ans
```

L'ordre voulu par Margot :

1. par numéro de tournée croissant ;
2. à tournée égale, par âge croissant ;
3. si deux lettres ont la même tournée et le même âge, elles gardent leur ordre d'arrivée.

Une fois trié, l'exemple donne :

| Position | Lettre | N° d'arrivée |
|---|---|---|
| 1 | Noé, tournée 1, 8 ans | 4 |
| 2 | Jade, tournée 2, 6 ans | 5 |
| 3 | Rose, tournée 2, 6 ans | 6 |
| 4 | Marius, tournée 2, 9 ans | 2 |
| 5 | Anaïs, tournée 4, 5 ans | 3 |
| 6 | Lison, tournée 4, 7 ans | 1 |

Pour prouver à Margot que le tri est fait, on calcule un **code de contrôle** : pour chaque lettre, on multiplie sa position dans le bac trié par son numéro d'arrivée, et on additionne le tout.

Ici : 1 × 4 + 2 × 5 + 3 × 6 + 4 × 2 + 5 × 3 + 6 × 1 = **61**.

**Quel est le code de contrôle de ton bac une fois trié ?**
