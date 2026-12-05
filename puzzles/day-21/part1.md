## Première partie

Chaque ligne relie deux chalets. Si la ligne se termine par `existante`, la guirlande est déjà en place. Sinon, le nombre indique combien de mètres de fil coûterait cette nouvelle guirlande.

Deux chalets s'allument ensemble s'ils sont reliés par une suite de guirlandes **existantes**. Tous les chalets cités dans la liste font partie de la vallée, même ceux qui n'ont encore aucune guirlande.

Exemple :

```
atelier forge existante
forge scierie existante
chalet lac existante
atelier chalet 7
scierie lac 4
forge chalet 9
moulin lac 3
moulin atelier 8
```

Avec les guirlandes existantes, on a trois groupes : atelier, forge et scierie ; chalet et lac ; le moulin tout seul. La réponse est **3**.

**Combien de groupes de chalets s'allument ensemble aujourd'hui ?**
