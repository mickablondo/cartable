package dev.mickablondo.cartable.revision.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;

public record RevisionSession(
		UUID id,
		Subject subject,
		String theme,
		int requestedQuestionCount,
		int availableQuestionCount,
		RevisionSessionStatus status,
		Integer score,
		Instant createdAt,
		Instant completedAt,
		List<RevisionSessionQuestion> questions) {

	public RevisionSession {
		if (id == null || subject == null || status == null || createdAt == null
				|| requestedQuestionCount < 1 || availableQuestionCount < 1) {
			throw new IllegalArgumentException("Les métadonnées de la séance sont obligatoires.");
		}
		if (theme != null && theme.isBlank()) {
			throw new IllegalArgumentException("Le thème doit être absent ou non vide.");
		}
		questions = List.copyOf(questions);
		if (questions.isEmpty() || questions.size() > requestedQuestionCount
				|| questions.size() > availableQuestionCount) {
			throw new IllegalArgumentException("Le nombre de questions de la séance est incohérent.");
		}
		if (status == RevisionSessionStatus.IN_PROGRESS && (score != null || completedAt != null)) {
			throw new IllegalArgumentException("Une séance en cours ne peut pas avoir de résultat final.");
		}
		if (status == RevisionSessionStatus.COMPLETED
				&& (score == null || completedAt == null || score < 0 || score > questions.size())) {
			throw new IllegalArgumentException("Le résultat final de la séance est incohérent.");
		}
	}

	public List<RevisionSessionQuestion> missedQuestions() {
		if (status != RevisionSessionStatus.COMPLETED) {
			return List.of();
		}
		return questions.stream().filter(question -> Boolean.FALSE.equals(question.correct())).toList();
	}

}
