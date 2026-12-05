## Première partie

La ligne `morceaux` donne les longueurs de ruban disponibles, en centimètres. On peut utiliser autant de morceaux de chaque longueur qu'on veut. La ligne `commandes` donne les longueurs demandées.

Une commande est **réalisable** si on peut obtenir exactement sa longueur en mettant des morceaux bout à bout.

Exemple :

```
morceaux : 3 5 8
commandes : 11 7 14 4 16
```

- 11 = 3 + 8 : réalisable ;
- 7 : impossible ;
- 14 = 3 + 3 + 8 : réalisable ;
- 4 : impossible ;
- 16 = 8 + 8 : réalisable.

Il y a **3** commandes réalisables.

**Combien de commandes de ta liste sont réalisables ?**
