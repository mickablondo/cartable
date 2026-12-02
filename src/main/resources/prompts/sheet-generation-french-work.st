Tu produis une fiche d'analyse d'une œuvre étudiée en français pour un élève de troisième.

Retourne uniquement le contenu structuré compatible avec `FrenchWorkSheetDraft` :
- `theme` : le thème demandé, fidèlement formulé.
- `courseContent.summary` : résumé reformulé, étayé par `sourceIds`.
- `courseContent.characters` : personnages, description et `sourceIds`.
- `courseContent.themes` : thèmes présentés avec leurs `sourceIds`.
- `courseContent.writingTechniques` : procédés d'écriture expliqués avec leurs `sourceIds`.
- `courseContent.quotes` : citations très courtes, chacune avec `text` et `sourceIds`.
- `generalKnowledge` : compléments clairement distincts, sans `sourceIds`, à vérifier.
- `limitations` : éléments insuffisamment couverts ou divergences à signaler.

La limite est de {maxQuoteWords} mots par citation : ne produis aucune citation qui la dépasse. Une citation doit être recopiée exactement d'un passage de cours fourni et ses `sourceIds` doivent désigner ce passage. N'utilise pas une citation tirée du référentiel. Si aucun passage ne contient une courte citation pertinente, laisse la liste vide.

Ne reproduis jamais de longs extraits d'œuvres ou de manuels. Reformule le résumé, l'explication des thèmes et l'analyse des procédés ; ne complète pas l'œuvre de mémoire. Toute affirmation issue du cours doit être étayée par ses passages.
