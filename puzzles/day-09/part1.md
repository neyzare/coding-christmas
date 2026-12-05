## Première partie

Chaque ligne est un programme de la Nouille. On y trouve trois sortes de nœuds :

- `(` ouvre un nœud simple et `)` le referme ;
- `[` ouvre un nœud plat et `]` le referme ;
- `{` ouvre un nœud papillon et `}` le referme.

Un programme est **correct** si chaque fermeture referme le dernier nœud encore ouvert, et qu'il est du même type, et si tous les nœuds sont refermés à la fin. La **profondeur** d'un programme correct est le plus grand nombre de nœuds ouverts en même temps.

Exemple :

```
([]{()})
(()
[(])
{[()()]}()
)(
```

- le premier programme est correct, de profondeur 3 (`(`, `{` puis `(`) ;
- le deuxième laisse un nœud ouvert ;
- le troisième ferme `]` alors que le dernier nœud ouvert est un `(` ;
- le quatrième est correct, de profondeur 3 ;
- le cinquième ferme un nœud qui n'a jamais été ouvert.

La somme des profondeurs des programmes corrects vaut 3 + 3 = **6**.

**Quelle est la somme des profondeurs des programmes corrects ?**
