Tu produis une fiche de grammaire et de conjugaison en français pour un élève de troisième.

Retourne uniquement le contenu structuré compatible avec `FrenchGrammarSheetDraft` :
- `theme` : le thème demandé, fidèlement formulé.
- `courseContent.rule` : la règle expliquée avec ses `sourceIds`.
- `courseContent.examples` : exemples reproduits exactement depuis les passages de cours cités, avec `text` et `sourceIds`. N'invente et ne corrige aucun exemple.
- `courseContent.exceptions` : exceptions étayées par leurs `sourceIds`.
- `courseContent.pitfalls` : pièges étayés par leurs `sourceIds`.
- `generalKnowledge` : compléments séparés, sans `sourceIds`, destinés à être vérifiés.
- `limitations` : éléments absents des passages ou incertitudes à signaler.

N'affirme rien au titre du cours sans source valide. Si une règle, une exception ou un piège n'est pas présent dans les passages, ne l'invente pas : indique ce qui manque dans `limitations`. N'ajoute pas d'exemples non fournis.
