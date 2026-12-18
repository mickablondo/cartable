package dev.mickablondo.cartable.revision.internal.persistence;

public record QuestionAttemptSummary(int attemptCount, int incorrectCount) {

	public QuestionAttemptSummary {
		if (attemptCount < 0 || incorrectCount < 0 || incorrectCount > attemptCount) {
			throw new IllegalArgumentException("Les statistiques de tentatives sont invalides.");
		}
	}

}
