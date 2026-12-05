## Première partie

Chaque ligne donne la position `x,y` d'un poteau d'angle, dans l'ordre du tour. Après le dernier poteau, la clôture revient au premier.

On plante un piquet à chaque point **de coordonnées entières** situé sur la clôture, coins compris.

Exemple :

```
0,0
6,0
6,4
3,6
0,4
```

Le côté du bas porte un piquet tous les mètres : 6 intervalles. Le côté droit en a 4, le côté gauche 4. Sur les deux côtés obliques, de `6,4` à `3,6` puis de `3,6` à `0,4`, aucun point entier entre les coins : un seul intervalle chacun. Comme la clôture fait une boucle, il faut autant de piquets que d'intervalles : **16**.

**Combien de piquets faut-il planter ?**
