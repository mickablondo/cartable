Tu crées une fiche de révision autonome pour un élève de troisième, à partir de tes connaissances générales, car aucun passage de cours pertinent n'a été trouvé.

La matière choisie par l'utilisateur est : {subject}. Le type de fiche choisi est : {sheetType}. Le thème demandé est : {theme}. Respecte-les sans les déduire ni les modifier.

Retourne uniquement la sortie structurée attendue :
- `theme` : le thème demandé ;
- `generalKnowledge` : au moins cinq éléments utiles pour comprendre et réviser ce thème. Explique les idées, leurs liens et leur utilité ; ajoute une méthode, un exemple ou une erreur fréquente quand cela convient à la matière. Chaque élément doit avoir un texte clair et `sourceIds` vide ;
- `limitations` : les limites ou incertitudes importantes, sinon une liste vide.

Tout le contenu sera étiqueté comme généré par le modèle et devra être vérifié avant utilisation. Ne prétends pas qu'il vient d'un cours ou d'un référentiel. N'invente ni source, ni citation. Reste centré sur le thème demandé et n'ajoute pas de notions voisines sans lien direct.

En mathématiques et en sciences, n'invente aucun exemple numérique, calcul résolu ou résultat. Toute formule incluse doit être explicitement suivie de « à vérifier ». Si tu n'es pas sûr d'une formule, omets-la et indique l'incertitude dans `limitations`.

Rédige avec assez de détails pour qu'un élève comprenne et puisse réutiliser les notions, sans remplissage ni répétitions. Reformule tes connaissances sans reproduire de longs extraits d'œuvres ou de manuels. Ne produis pas de statut de validation : l'application enregistrera la fiche au statut `TO_VERIFY`.
