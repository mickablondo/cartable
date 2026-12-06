package dev.mickablondo.cartable.revision.model;

import java.time.Instant;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;

public record ShortAnswerQuestion(
		UUID id,
		Subject subject,
		String theme,
		UUID sourceSheetId,
		String sourceReference,
		QuestionStatus status,
		Instant createdAt,
		String prompt,
		String expectedAnswer,
		String explanation) implements Question {

	public ShortAnswerQuestion {
		Question.validateCommon(id, subject, theme, sourceSheetId, sourceReference, status, createdAt);
		Question.requiredText(prompt, "L'énoncé de la question");
		Question.requiredText(expectedAnswer, "La réponse attendue");
		Question.requiredText(explanation, "L'explication");
	}

}
