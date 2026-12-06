package dev.mickablondo.cartable.revision.model;

import java.util.UUID;

public record QuestionReadResult(UUID id, Question question, String unavailableReason) {

	public QuestionReadResult {
		if (id == null || (question == null) == (unavailableReason == null)) {
			throw new IllegalArgumentException("Une question lisible ou une raison d'indisponibilité est requise.");
		}
	}

	public static QuestionReadResult available(Question question) {
		return new QuestionReadResult(question.id(), question, null);
	}

	public static QuestionReadResult unavailable(UUID id, String reason) {
		return new QuestionReadResult(id, null, Question.requiredText(reason, "La raison d'indisponibilité"));
	}

}
