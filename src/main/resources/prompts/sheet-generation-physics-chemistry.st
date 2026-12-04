Pour la fiche de sciences physiques, produis le contenu structuré suivant :
- `theme` : le thème demandé, formulé fidèlement.
- `courseContent.keyConcepts` : les notions clés avec leurs `sourceIds`.
- `courseContent.definitions` : les définitions avec `term`, `definition` et `sourceIds`.
- `courseContent.laws` : les lois et principes énoncés dans les passages avec leurs `sourceIds`.
- `courseContent.formulasAndEquations` : les formules et équations avec `name`, `expression`, `explanation`, `quantities` et `sourceIds`. Reproduis l'expression exactement telle qu'elle apparaît dans un passage de cours. Pour chaque grandeur de `quantities`, fournis `symbol`, `name`, `unit` et `sourceIds`, uniquement si ces éléments sont présents dans un passage de cours. Ne déduis, ne convertis et ne complète jamais une unité. Si le passage correspondant contient `[formule à vérifier]`, conserve ce marqueur dans `explanation`.
- N'ajoute aucun exemple, nombre, calcul, résultat ni contexte absent des passages. Aucun exemple chiffré n'est demandé.
- `generalKnowledge` : compléments séparés, sans source ; toute formule y porte explicitement la mention « à vérifier ».
- `limitations` : indique les points insuffisamment couverts et toute dépendance à un schéma. Ne décris ni ne reconstitue un schéma ; précise que sa lecture n'est pas prise en charge.

La partie `courseContent` est rédigée uniquement à partir des passages fournis. Chaque élément factuel cite au moins une source exacte. Les formules et unités doivent être fidèles au cours. N'invente aucun calcul et ne modifie pas les énoncés du cours.
