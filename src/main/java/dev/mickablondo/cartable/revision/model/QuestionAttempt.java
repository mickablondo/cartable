package dev.mickablondo.cartable.revision.model;

import java.time.Instant;
import java.util.UUID;

public record QuestionAttempt(UUID sessionId, Instant answeredAt, boolean correct) {

	public QuestionAttempt {
		if (sessionId == null || answeredAt == null) {
			throw new IllegalArgumentException("La séance et la date de la tentative sont obligatoires.");
		}
	}

}
