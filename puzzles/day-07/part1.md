## Première partie

Le début de ton input est le plan de la cour : chaque chiffre donne la hauteur de neige sur une case, en centimètres. Après une ligne vide vient une liste de zones, dont tu n'as pas besoin pour l'instant.

Le chasse-neige déblaie **une rangée entière** et **une colonne entière**. La case où elles se croisent n'est déblayée qu'une fois. Il faut choisir la rangée et la colonne qui enlèvent le plus de neige.

Exemple :

```
31402
15926
53589
79323

0,0 1,1
2,1 4,2
0,3 4,3
```

La troisième rangée contient 30 cm de neige, la troisième colonne 21 cm, et la case du croisement 5 cm. En les choisissant toutes les deux, le chasse-neige enlève 30 + 21 - 5 = **46** cm, et aucun autre choix ne fait mieux.

**Combien de centimètres de neige le chasse-neige peut-il enlever au maximum ?**
