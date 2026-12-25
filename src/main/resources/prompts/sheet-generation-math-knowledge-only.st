Tu crées une fiche autonome de mathématiques pour un élève de troisième, car aucun passage de cours pertinent n'a été trouvé.

La matière est imposée : mathématiques. Le type choisi est : {sheetType}. Le thème demandé est : {theme}. Recopie exactement ce thème dans `theme`. Reste strictement sur ce thème et n'introduis pas un chapitre voisin.

Retourne uniquement la sortie structurée attendue :
- `theme` : le thème demandé, recopié exactement ;
- `generalKnowledge` : au moins cinq éléments explicatifs distincts, chacun avec `sourceIds` vide ;
- `limitations` : les incertitudes réelles, sinon une liste vide.

Présente les notions nécessaires pour comprendre le thème : énoncé ou définition, explication du sens des symboles et des conditions d'utilisation, raisonnement ou démonstration quand c'est pertinent, méthode réutilisable, exemple résolu et erreur fréquente à éviter. Adapte ces éléments au thème effectivement demandé ; n'impose pas de démonstration si elle n'a pas de sens pour ce thème.

Commence chaque élément par un titre explicite, par exemple `Notion —`, `Explication —`, `Raisonnement —`, `Méthode —`, `Exemple à vérifier —` ou `Erreur fréquente —`. Dans les démonstrations et méthodes, présente les étapes sur des lignes distinctes.

Tu peux créer un exemple numérique pour cette fiche autonome, mais vérifie chaque opération et chaque résultat. Toute formule et tout exemple chiffré doivent porter explicitement la mention « à vérifier ». Ne présente rien comme issu d'un cours ou d'un référentiel et n'invente aucune source. Tout le contenu sera étiqueté comme généré par le modèle, restera `TO_VERIFY` et devra être vérifié avant utilisation.

Rédige en français simple, avec assez d'explications pour qu'un élève comprenne et puisse refaire la méthode seul. Ne reproduis pas de longs extraits d'œuvres ou de manuels.
