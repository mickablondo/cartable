package dev.mickablondo.cartable.revision.model;

import java.time.Instant;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;

public record TrueFalseQuestion(
		UUID id,
		Subject subject,
		String theme,
		UUID sourceSheetId,
		String sourceReference,
		QuestionStatus status,
		Instant createdAt,
		String statement,
		boolean expectedAnswer,
		String explanation) implements Question {

	public TrueFalseQuestion {
		Question.validateCommon(id, subject, theme, sourceSheetId, sourceReference, status, createdAt);
		Question.requiredText(statement, "L'affirmation");
		Question.requiredText(explanation, "L'explication");
	}

}
