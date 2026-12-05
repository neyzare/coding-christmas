## Première partie

Sur la carte :

- `#` : un obstacle (maison sans cheminée, arbre, Gustave) ;
- `.` : une rue ;
- `@` : l'atelier, point de départ et d'arrivée ;
- une lettre minuscule : une maison à visiter.

Le traîneau se déplace d'une case à la fois, vers le haut, le bas, la gauche ou la droite. Il peut passer sur une maison sans s'y arrêter.

L'itinéraire de Margot est simple : partir de l'atelier, visiter les maisons dans l'**ordre alphabétique**, puis revenir à l'atelier.

Exemple :

```
#########
#@..#..a#
#.#.#.#.#
#b.....c#
#########
```

De l'atelier à `a`, il faut 10 cases. De `a` à `b`, 8. De `b` à `c`, 6. Et de `c` à l'atelier, 8. L'itinéraire de Margot fait **32** cases.

**Combien de cases fait l'itinéraire de Margot ?**
