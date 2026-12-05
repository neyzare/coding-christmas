## Première partie

Chaque ligne de la liste est soit un tube `a-b` qui relie deux postes, dans les deux sens, soit le nom d'un poste seul, qui n'a aucun tube.

Un message peut traverser autant de postes intermédiaires qu'il faut. Deux postes font partie du même **groupe** si un message peut aller de l'un à l'autre.

Exemple :

```
forge-scierie
scierie-peinture
emballage-expedition
cuisine-boulangerie
boulangerie-cuisine
reserve-forge
grenier
```

On trouve quatre groupes : forge, scierie, peinture et reserve ensemble, emballage et expedition, cuisine et boulangerie, et le grenier tout seul. La réponse est **4**.

**Combien de groupes y a-t-il dans le réseau ?**
