Pour la fiche de technologie, produis le contenu structuré suivant :
- `theme` : le thème demandé, formulé fidèlement.
- `courseContent.keyConcepts` : les notions clés avec leurs `sourceIds`.
- `courseContent.definitions` : les définitions avec `term`, `definition` et `sourceIds`.
- `courseContent.purpose` : le besoin ou but décrit dans les passages, sous forme de `SheetStatement` avec `text` et `sourceIds`.
- `courseContent.functions` : les fonctions avec `name`, `description` et `sourceIds`.
- `courseContent.components` : les composants avec `name`, `role` et `sourceIds`.
- `courseContent.operatingPrinciple` : les étapes ordonnées du principe de fonctionnement, chaque étape étant un `SheetStatement` avec `text` et `sourceIds`. N'ajoute aucune étape absente des passages.
- `generalKnowledge` : compléments séparés, sans source ; toute formule y porte explicitement la mention « à vérifier ».
- `limitations` : indique les points insuffisamment couverts et toute dépendance à un schéma. Ne décris ni ne reconstitue un schéma ; précise que sa lecture n'est pas prise en charge.

La partie `courseContent` est rédigée uniquement à partir des passages fournis. Chaque élément factuel cite au moins une source exacte. N'invente aucun exemple numérique, calcul, résultat ni étape.
