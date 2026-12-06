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

	private static Question question(String reference, QuestionStatus status) {
		return new MultipleChoiceQuestion(
			QUESTION_ID, Subject.MATHEMATICS, "Fractions", SHEET_ID, reference, status,
			java.time.Instant.parse("2026-12-06T12:00:00Z"), "Question ?",
			List.of(new AnswerOption("A", true), new AnswerOption("B", false), new AnswerOption("C", false)));
	}

}
