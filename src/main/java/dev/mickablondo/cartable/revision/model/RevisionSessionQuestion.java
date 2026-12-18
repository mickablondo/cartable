package dev.mickablondo.cartable.revision.model;

public record RevisionSessionQuestion(
		int position,
		Question question,
		String answer,
		Boolean correct,
		String explanation) {

	public RevisionSessionQuestion {
		if (position < 1 || question == null || explanation == null || explanation.isBlank()) {
			throw new IllegalArgumentException("La question et sa position et son explication sont obligatoires.");
		}
		if (answer == null && correct != null) {
			throw new IllegalArgumentException("Une question sans réponse ne peut pas avoir de résultat.");
		}
		if (answer != null && !(question instanceof ShortAnswerQuestion) && correct == null) {
			throw new IllegalArgumentException("Une question à choix fermé doit être corrigée automatiquement.");
		}
	}

	public boolean awaitsSelfAssessment() {
		return question instanceof ShortAnswerQuestion && answer != null && correct == null;
	}

}
