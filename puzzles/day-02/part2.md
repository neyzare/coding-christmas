## Deuxième partie

Tu apportes ta réponse à Gustave. Il prend un des harnais « réglementaires », le secoue au-dessus de sa tête, et on n'entend presque rien.

« Un grelot fêlé, ça ne sonne pas, dit-il. Mais en plus, ça cogne contre ses voisins et ça les étouffe. Tout le monde sait ça. »

Personne ne le savait. Il faut quand même recompter : un grelot `o` qui se trouve **juste à côté** d'un grelot fêlé `x` (immédiatement à sa gauche ou à sa droite) ne sonne plus. Une attache vide `.` entre les deux suffit à les séparer. Seuls les grelots fêlés étouffent leurs voisins : un grelot étouffé n'étouffe personne.

Dans l'exemple :

- le premier harnais n'a aucun grelot fêlé : toujours 11, réglementaire ;
- le deuxième, `ooxoo.ooooooo.`, perd les deux grelots qui encadrent le `x` : il en reste 9, il n'est plus réglementaire ;
- le troisième garde ses 10 grelots ;
- le quatrième, `xoooooooooooox`, perd un grelot à chaque bout : il en reste 10, ça passe ;
- le cinquième ne passait déjà pas.

Il reste **3** harnais réglementaires.

**Avec cette nouvelle règle, combien de harnais sont réglementaires ?**
