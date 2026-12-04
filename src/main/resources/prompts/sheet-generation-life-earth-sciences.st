Pour la fiche de SVT, produis le contenu structuré suivant :
- `theme` : le thème demandé, formulé fidèlement.
- `courseContent.keyConcepts` : les notions clés avec leurs `sourceIds`.
- `courseContent.definitions` : les définitions avec `term`, `definition` et `sourceIds`.
- `courseContent.structures` : les structures du vivant ou de la Terre avec `name`, `role` et `sourceIds`.
- `courseContent.processes` : les processus avec `name`, des `steps` ordonnées (chaque étape est un `SheetStatement` avec `text` et `sourceIds`) et les `sourceIds` justifiant le processus. N'ajoute aucune étape absente des passages.
- `courseContent.observations` et `courseContent.conclusions` : distingue ce qui est observé de ce qui en est conclu ; chaque élément est un `SheetStatement` avec `text` et `sourceIds`. Ne transforme pas une hypothèse en observation ou en conclusion établie.
- `generalKnowledge` : compléments séparés, sans source ; toute formule y porte explicitement la mention « à vérifier ».
- `limitations` : indique les points insuffisamment couverts et toute dépendance à un schéma. Ne décris ni ne reconstitue un schéma ; précise que sa lecture n'est pas prise en charge.

La partie `courseContent` est rédigée uniquement à partir des passages fournis. Chaque élément factuel cite au moins une source exacte. N'invente aucun exemple numérique, mesure, résultat expérimental ni étape.
