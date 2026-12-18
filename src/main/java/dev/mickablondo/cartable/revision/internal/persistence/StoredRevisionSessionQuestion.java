package dev.mickablondo.cartable.revision.internal.persistence;

import java.util.UUID;

public record StoredRevisionSessionQuestion(
		int position,
		UUID questionId,
		String answer,
		Boolean correct,
		String explanation) {
}
