package dev.mickablondo.cartable.revision.internal.query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.internal.persistence.QuestionRepository;
import dev.mickablondo.cartable.revision.model.AnswerOption;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionReadResult;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import dev.mickablondo.cartable.sheet.api.SheetQueryService;
import dev.mickablondo.cartable.sheet.model.SheetCourseElement;
import dev.mickablondo.cartable.sheet.model.VerifiedSheetCourseContent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class QuestionQueryServiceImplTests {

	private static final UUID SHEET_ID = UUID.randomUUID();
	private static final UUID QUESTION_ID = UUID.randomUUID();

	@Test
	void doesNotOfferQuestionsWhenSheetIsNoLongerVerified() {
		QuestionRepository repository = mock(QuestionRepository.class);
		SheetQueryService sheets = mock(SheetQueryService.class);
		when(sheets.findVerifiedCourseContent(SHEET_ID)).thenReturn(Optional.empty());

		assertEquals(List.of(), new QuestionQueryServiceImpl(repository, sheets).findAvailableForSheet(SHEET_ID));
	}

	@Test
	void offersOnlyActiveQuestionsWhoseSourceReferenceExistsOnTheVerifiedSheet() {
		QuestionRepository repository = mock(QuestionRepository.class);
		SheetQueryService sheets = mock(SheetQueryService.class);
		var content = new VerifiedSheetCourseContent(
			SHEET_ID, Subject.MATHEMATICS, "Fractions", List.of(new SheetCourseElement("keyConcepts/0", "Une fraction.")));
		when(sheets.findVerifiedCourseContent(SHEET_ID)).thenReturn(Optional.of(content));

		Question active = question("keyConcepts/0", QuestionStatus.ACTIVE);
		Question missingReference = question("definitions/99", QuestionStatus.ACTIVE);
		Question disabled = question("keyConcepts/0", QuestionStatus.DISABLED);
		when(repository.findBySheet(SHEET_ID)).thenReturn(List.of(
			QuestionReadResult.available(active),
			QuestionReadResult.available(missingReference),
			QuestionReadResult.available(disabled),
			QuestionReadResult.unavailable(UUID.randomUUID(), "Version non prise en charge.")));

		assertEquals(List.of(active), new QuestionQueryServiceImpl(repository, sheets).findAvailableForSheet(SHEET_ID));
	}

	@Test
	void filtersAvailableQuestionsBySubjectAndThemeAndRechecksTheirSourceSheets() {
		UUID otherSheetId = UUID.randomUUID();
		Question matching = question("keyConcepts/0", QuestionStatus.ACTIVE);
		Question anotherTheme = new MultipleChoiceQuestion(
			UUID.randomUUID(), Subject.MATHEMATICS, "Pourcentages", SHEET_ID, "keyConcepts/0",
			QuestionStatus.ACTIVE, java.time.Instant.parse("2026-12-06T12:00:00Z"), "Question ?",
			List.of(new AnswerOption("A", true), new AnswerOption("B", false), new AnswerOption("C", false)));
		Question anotherSubject = new MultipleChoiceQuestion(
			UUID.randomUUID(), Subject.FRENCH, "Fractions", SHEET_ID, "keyConcepts/0",
			QuestionStatus.ACTIVE, java.time.Instant.parse("2026-12-06T12:00:00Z"), "Question ?",
			List.of(new AnswerOption("A", true), new AnswerOption("B", false), new AnswerOption("C", false)));
		Question unverifiedSheetQuestion = new MultipleChoiceQuestion(
			UUID.randomUUID(), Subject.MATHEMATICS, "Fractions", otherSheetId, "keyConcepts/0",
			QuestionStatus.ACTIVE, java.time.Instant.parse("2026-12-06T12:00:00Z"), "Question ?",
			List.of(new AnswerOption("A", true), new AnswerOption("B", false), new AnswerOption("C", false)));
		QuestionRepository repository = mock(QuestionRepository.class);
		SheetQueryService sheets = mock(SheetQueryService.class);
		when(repository.findBySubject(Subject.MATHEMATICS, "Fractions")).thenReturn(List.of(
			QuestionReadResult.available(matching),
			QuestionReadResult.available(anotherTheme),
			QuestionReadResult.available(anotherSubject),
			QuestionReadResult.available(unverifiedSheetQuestion)));
		when(sheets.findVerifiedCourseContent(SHEET_ID)).thenReturn(Optional.of(new VerifiedSheetCourseContent(
			SHEET_ID, Subject.MATHEMATICS, "Fractions",
			List.of(new SheetCourseElement("keyConcepts/0", "Une fraction.")))));
		when(sheets.findVerifiedCourseContent(otherSheetId)).thenReturn(Optional.empty());
		when(repository.findBySheet(SHEET_ID)).thenReturn(List.of(
			QuestionReadResult.available(matching),
			QuestionReadResult.available(anotherTheme),
			QuestionReadResult.available(anotherSubject)));

		assertEquals(
			List.of(matching),
			new QuestionQueryServiceImpl(repository, sheets).findAvailableForSubject(Subject.MATHEMATICS, "Fractions"));
	}

	private static Question question(String reference, QuestionStatus status) {
		return new MultipleChoiceQuestion(
			QUESTION_ID, Subject.MATHEMATICS, "Fractions", SHEET_ID, reference, status,
			java.time.Instant.parse("2026-12-06T12:00:00Z"), "Question ?",
			List.of(new AnswerOption("A", true), new AnswerOption("B", false), new AnswerOption("C", false)));
	}

}
