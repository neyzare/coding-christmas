## Première partie

Chaque ligne de ton input est une guirlande. Elle se lit de gauche à droite :

- une lettre est une boule ;
- un nombre est toujours suivi de parenthèses, et veut dire qu'on répète ce qu'il y a entre les parenthèses autant de fois. Les parenthèses peuvent s'emboîter ;
- un nombre entre accolades, comme `{3}`, est une petite étiquette. Margot pense que c'est un numéro de page. En attendant d'en savoir plus, une étiquette compte comme **une** boule.

Exemple :

```
RV2(OB)
3(R){1}
2({2}V){1}
```

- `RV2(OB)` donne `RVOBOB` : 6 boules ;
- `3(R){1}` donne trois boules rouges et une étiquette : 4 ;
- `2({2}V){1}` donne deux fois une étiquette et une boule verte, puis une étiquette : 5.

Les guirlandes du carnet font en tout 6 + 4 + 5 = **15** boules.

**Combien de boules faut-il pour toutes les guirlandes du carnet ?**
