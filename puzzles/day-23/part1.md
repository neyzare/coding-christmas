## Première partie

La première ligne de ton input décrit la guirlande : `#` pour une ampoule allumée, `.` pour une ampoule éteinte. Les ampoules forment une **boucle** : la première et la dernière sont voisines.

Après une ligne vide viennent les règles, toujours au nombre de huit : une pour chaque voisinage possible. Chaque seconde, toutes les ampoules changent **en même temps**. Le nouvel état d'une ampoule dépend de son voisin de gauche, d'elle-même et de son voisin de droite, dans cet ordre. Par exemple, `#.. => #` veut dire : si le voisin de gauche est allumé, l'ampoule éteinte et le voisin de droite éteint, l'ampoule s'allume.

Exemple :

```
..#..#.##

### => .
##. => .
#.# => .
#.. => #
.## => #
.#. => #
..# => #
... => .
```

Au bout de 100 secondes, cette guirlande a **7** ampoules allumées.

**Combien d'ampoules sont allumées au bout de 100 secondes ?**
