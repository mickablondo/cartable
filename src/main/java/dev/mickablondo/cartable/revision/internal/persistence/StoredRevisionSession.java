package dev.mickablondo.cartable.revision.internal.persistence;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.model.RevisionSessionStatus;

public record StoredRevisionSession(
		UUID id,
		Subject subject,
		String theme,
		int requestedQuestionCount,
		int availableQuestionCount,
		RevisionSessionStatus status,
		Integer score,
		Instant createdAt,
		Instant completedAt,
		List<StoredRevisionSessionQuestion> questions) {
}
