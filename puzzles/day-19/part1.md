## Première partie

Ton input commence par la `vitesse` actuelle du bouton et par un nombre d'`heures` dont on reparlera. Ensuite, chaque ligne donne le nombre de cadeaux qui attendent dans un atelier.

Chaque heure, le moteur fait tourner le tapis d'**un seul** atelier, qui emporte au plus autant de cadeaux que la vitesse. S'il en reste moins, l'heure est quand même consacrée à cet atelier : on ne change pas de tapis en cours d'heure.

Exemple :

```
vitesse 4
heures 6
3
6
7
11
```

À la vitesse 4, il faut 1 heure pour l'atelier de 3 cadeaux, 2 heures pour celui de 6, 2 pour celui de 7 et 3 pour celui de 11. En tout, **8** heures.

**Combien d'heures faut-il à la vitesse actuelle ?**
