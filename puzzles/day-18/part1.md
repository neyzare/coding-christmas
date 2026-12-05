## Première partie

Chaque ligne de ton input est un lot : une liste de poids. Un lot convient à un attelage de **deux** hottes si on peut répartir **tous** ses cadeaux dans les deux hottes de façon qu'elles pèsent exactement le même poids.

Exemple :

```
4 3 2 3 5 2 1
1 2 3 4
5 5 5 5 4 6
2 2 2 2 3 3 3 3
7 1 1 1
```

- le premier lot pèse 20 : 5 + 3 + 2 d'un côté, le reste de l'autre, 10 chacun ;
- le deuxième pèse 10 : 1 + 4 et 2 + 3 ;
- le troisième pèse 30 : 5 + 5 + 5 et 5 + 4 + 6 ;
- le quatrième pèse 20 : 2 + 2 + 3 + 3 de chaque côté ;
- le cinquième pèse 10, mais le cadeau de 7 dépasse déjà la moitié.

**4** lots conviennent.

**Combien de lots conviennent à un attelage de deux hottes ?**
