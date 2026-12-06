package dev.mickablondo.cartable.revision.model;

import java.time.Instant;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;

public sealed interface Question permits MultipleChoiceQuestion, TrueFalseQuestion, ShortAnswerQuestion {

	UUID id();

	Subject subject();

	String theme();

	UUID sourceSheetId();

	String sourceReference();

	QuestionStatus status();

	Instant createdAt();

	static void validateCommon(
			UUID id,
			Subject subject,
			String theme,
			UUID sourceSheetId,
			String sourceReference,
			QuestionStatus status,
			Instant createdAt) {
		if (id == null || subject == null || sourceSheetId == null || status == null || createdAt == null) {
			throw new IllegalArgumentException("Les métadonnées de la question sont obligatoires.");
		}
		if (theme == null || theme.isBlank() || sourceReference == null || sourceReference.isBlank()) {
			throw new IllegalArgumentException("Le thème et la référence de la question sont obligatoires.");
		}
	}

	static String requiredText(String value, String field) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(field + " est obligatoire.");
		}
		return value;
	}

}
