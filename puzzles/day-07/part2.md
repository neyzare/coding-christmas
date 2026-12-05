## Deuxième partie

Pour tout le reste de la cour, Margot envoie des équipes avec des pelles. Chaque équipe a sa zone, et chaque équipe veut savoir combien de neige l'attend avant d'empoigner sa pelle.

Chaque ligne après la ligne vide décrit une zone rectangulaire, par deux coins : `x1,y1 x2,y2`. `x` est le numéro de colonne et `y` le numéro de rangée, en partant de 0 en haut à gauche. Les deux coins font partie de la zone. Les zones se mesurent toutes sur le plan d'origine. Si deux zones se recouvrent, la neige commune compte pour chacune.

Dans l'exemple :

- la zone `0,0 1,1` contient 3 + 1 + 1 + 5 = 10 cm ;
- la zone `2,1 4,2` contient 9 + 2 + 6 + 5 + 8 + 9 = 39 cm ;
- la zone `0,3 4,3` est la dernière rangée : 24 cm.

Le total vaut **73**.

Il y a des dizaines de milliers d'équipes, et certaines zones couvrent presque toute la cour.

**Quel est le total de neige de toutes les zones ?**
