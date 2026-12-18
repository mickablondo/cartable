package dev.mickablondo.cartable.revision.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuestionModelTests {

	private static final UUID QUESTION_ID = UUID.randomUUID();
	private static final UUID SHEET_ID = UUID.randomUUID();
	private static final Instant CREATED_AT = Instant.parse("2026-12-06T12:00:00Z");

	@Test
	void acceptsMultipleChoiceQuestionWithThreeDistinctOptionsAndOneCorrectAnswer() {
		var question = multipleChoice(List.of(
			new AnswerOption("Réponse exacte", true),
			new AnswerOption("Proposition fausse A", false),
			new AnswerOption("Proposition fausse B", false)));

		assertEquals(3, question.options().size());
	}

	@Test
	void rejectsMultipleChoiceQuestionWithFewerThanThreeOptions() {
		assertThrows(IllegalArgumentException.class, () -> multipleChoice(List.of(
			new AnswerOption("A", true),
			new AnswerOption("B", false))));
	}

	@Test
	void rejectsMultipleChoiceQuestionWithMoreThanFourOptions() {
		assertThrows(IllegalArgumentException.class, () -> multipleChoice(List.of(
			new AnswerOption("A", true),
			new AnswerOption("B", false),
			new AnswerOption("C", false),
			new AnswerOption("D", false),
			new AnswerOption("E", false))));
	}

	@Test
	void rejectsMultipleChoiceQuestionWithoutExactlyOneCorrectAnswer() {
		assertThrows(IllegalArgumentException.class, () -> multipleChoice(List.of(
			new AnswerOption("A", false),
			new AnswerOption("B", false),
			new AnswerOption("C", false))));
		assertThrows(IllegalArgumentException.class, () -> multipleChoice(List.of(
			new AnswerOption("A", true),
			new AnswerOption("B", true),
			new AnswerOption("C", false))));
	}

	@Test
	void rejectsDuplicateMultipleChoiceOptionsIgnoringCaseAndWhitespace() {
		assertThrows(IllegalArgumentException.class, () -> multipleChoice(List.of(
			new AnswerOption(" Réponse ", true),
			new AnswerOption("réponse", false),
			new AnswerOption("Autre", false))));
		assertThrows(IllegalArgumentException.class, () -> multipleChoice(List.of(
			new AnswerOption("Réponse exacte", true),
			new AnswerOption("Réponse   exacte", false),
			new AnswerOption("Autre", false))));
	}

	@Test
	void rejectsQuestionWithoutSourceReferenceOrExpectedAnswer() {
		assertThrows(IllegalArgumentException.class, () -> new ShortAnswerQuestion(
			QUESTION_ID, Subject.MATHEMATICS, "Fractions", SHEET_ID, " ", QuestionStatus.ACTIVE, CREATED_AT,
			"Question ?", "Réponse", "Explication"));
		assertThrows(IllegalArgumentException.class, () -> new ShortAnswerQuestion(
			QUESTION_ID, Subject.MATHEMATICS, "Fractions", SHEET_ID, "keyConcepts/0", QuestionStatus.ACTIVE,
			CREATED_AT, "Question ?", " ", "Explication"));
	}

	@Test
	void acceptsTrueFalseAndShortAnswerVariantsWithTheirRequiredContent() {
		new TrueFalseQuestion(QUESTION_ID, Subject.MATHEMATICS, "Fractions", SHEET_ID, "keyConcepts/0",
			QuestionStatus.ACTIVE, CREATED_AT, "Une fraction représente un quotient.", true, "Définition du cours.");
		new ShortAnswerQuestion(QUESTION_ID, Subject.MATHEMATICS, "Fractions", SHEET_ID, "keyConcepts/0",
			QuestionStatus.FLAGGED, CREATED_AT, "Que représente une fraction ?", "Un quotient.",
			"Réponse donnée par le cours.");
	}

	private static MultipleChoiceQuestion multipleChoice(List<AnswerOption> options) {
		return new MultipleChoiceQuestion(
			QUESTION_ID, Subject.MATHEMATICS, "Fractions", SHEET_ID, "keyConcepts/0",
			QuestionStatus.ACTIVE, CREATED_AT, "Quelle réponse est correcte ?", options);
	}

}
