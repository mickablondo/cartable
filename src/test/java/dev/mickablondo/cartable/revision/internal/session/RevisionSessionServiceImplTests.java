package dev.mickablondo.cartable.revision.internal.session;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReference;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.api.InsufficientQuestionsException;
import dev.mickablondo.cartable.revision.api.QuestionQueryService;
import dev.mickablondo.cartable.revision.api.RevisionSessionException;
import dev.mickablondo.cartable.revision.internal.persistence.QuestionRepository;
import dev.mickablondo.cartable.revision.internal.persistence.RevisionSessionRepository;
import dev.mickablondo.cartable.revision.internal.persistence.StoredRevisionSession;
import dev.mickablondo.cartable.revision.internal.persistence.StoredRevisionSessionQuestion;
import dev.mickablondo.cartable.revision.model.AnswerOption;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionReadResult;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import dev.mickablondo.cartable.revision.model.RevisionSessionStatus;
import dev.mickablondo.cartable.revision.model.ShortAnswerQuestion;
import dev.mickablondo.cartable.revision.model.TrueFalseQuestion;
import dev.mickablondo.cartable.sheet.api.SheetQueryService;
import dev.mickablondo.cartable.sheet.model.SheetCourseElement;
import dev.mickablondo.cartable.sheet.model.VerifiedSheetCourseContent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RevisionSessionServiceImplTests {

	private static final UUID SHEET_ID = UUID.randomUUID();
	private static final UUID QUESTION_ID = UUID.randomUUID();
	private static final UUID SESSION_ID = UUID.randomUUID();
	private static final String REFERENCE = "keyConcepts/0";

	private QuestionQueryService questionQueryService;
	private SheetQueryService sheetQueryService;
	private QuestionRepository questionRepository;
	private RevisionSessionRepository sessionRepository;
	private RevisionSessionServiceImpl service;

	@BeforeEach
	void setUp() {
		questionQueryService = mock(QuestionQueryService.class);
		sheetQueryService = mock(SheetQueryService.class);
		questionRepository = mock(QuestionRepository.class);
		sessionRepository = mock(RevisionSessionRepository.class);
		service = new RevisionSessionServiceImpl(
			questionQueryService, sheetQueryService, questionRepository, sessionRepository, 10);
		when(questionRepository.findAttemptSummary(anyList())).thenReturn(Map.of());
	}

	@Test
	void startsWithAvailableQuestionsWhenFewerThanRequestedAndStoresSourceExplanation() {
		MultipleChoiceQuestion question = multipleChoice("Fractions");
		var content = verifiedContent(question.theme());
		AtomicReference<List<StoredRevisionSessionQuestion>> createdQuestions = new AtomicReference<>();
		when(questionQueryService.findAvailableForSubject(Subject.MATHEMATICS, "Fractions"))
			.thenReturn(List.of(question));
		when(sheetQueryService.findVerifiedCourseContent(SHEET_ID)).thenReturn(Optional.of(content));
		when(questionRepository.findByIds(List.of(QUESTION_ID)))
			.thenReturn(List.of(QuestionReadResult.available(question)));
		doAnswer(invocation -> {
			createdQuestions.set(invocation.getArgument(6));
			return null;
		}).when(sessionRepository).create(
			any(UUID.class), eq(Subject.MATHEMATICS), eq("Fractions"), eq(10), eq(1), any(Instant.class), anyList());
		when(sessionRepository.findById(any(UUID.class))).thenAnswer(invocation -> Optional.of(
			storedSession(invocation.getArgument(0), question, null, null, 1, 10)));

		var session = service.startSession(Subject.MATHEMATICS, " Fractions ", 10);

		assertNotNull(session.id());
		assertEquals(10, session.requestedQuestionCount());
		assertEquals(1, session.availableQuestionCount());
		assertEquals(1, session.questions().size());
		assertEquals("Définition issue du cours.", createdQuestions.get().getFirst().explanation());
		verify(sessionRepository).create(
			any(UUID.class), eq(Subject.MATHEMATICS), eq("Fractions"), eq(10), eq(1), any(Instant.class), anyList());
	}

	@Test
	void reportsZeroAvailableQuestionsInsteadOfCreatingAnEmptySession() {
		when(questionQueryService.findAvailableForSubject(Subject.MATHEMATICS, null)).thenReturn(List.of());

		InsufficientQuestionsException exception = assertThrows(
			InsufficientQuestionsException.class,
			() -> service.startSession(Subject.MATHEMATICS, null, null));

		assertEquals(0, exception.availableQuestionCount());
		assertEquals(10, exception.requestedQuestionCount());
	}

	@Test
	void rejectsAQuestionWhoseSheetIsNoLongerVerified() {
		MultipleChoiceQuestion question = multipleChoice("Fractions");
		when(questionQueryService.findAvailableForSubject(Subject.MATHEMATICS, null)).thenReturn(List.of(question));
		when(sheetQueryService.findVerifiedCourseContent(SHEET_ID)).thenReturn(Optional.empty());

		assertThrows(
			InsufficientQuestionsException.class,
			() -> service.startSession(Subject.MATHEMATICS, null, 1));
	}

	@Test
	void recordsMultipleChoiceCorrectionWithoutChangingTheQuestion() {
		MultipleChoiceQuestion question = multipleChoice("Fractions");
		AtomicReference<StoredRevisionSession> stored = new AtomicReference<>(
			storedSession(SESSION_ID, question, null, null, 1, 1));
		when(sessionRepository.findById(SESSION_ID)).thenAnswer(invocation -> Optional.of(stored.get()));
		when(questionRepository.findByIds(List.of(QUESTION_ID)))
			.thenReturn(List.of(QuestionReadResult.available(question)));
		doAnswer(invocation -> {
			String answer = invocation.getArgument(2);
			Boolean correct = invocation.getArgument(3);
			stored.set(storedSession(SESSION_ID, question, answer, correct, 1, 1));
			return null;
		}).when(sessionRepository).submitAnswer(
			eq(SESSION_ID), eq(1), eq("A"), eq(true), any(Instant.class));

		service.submitAnswer(SESSION_ID, 1, "A");

		verify(sessionRepository).submitAnswer(eq(SESSION_ID), eq(1), eq("A"), eq(true), any(Instant.class));
		verify(sessionRepository).completeIfAllAnswered(eq(SESSION_ID), any(Instant.class));
	}

	@Test
	void gradesTrueFalseAnswersAgainstTheRecordedExpectedAnswer() {
		TrueFalseQuestion question = trueFalse();
		AtomicReference<StoredRevisionSession> stored = new AtomicReference<>(
			storedSession(SESSION_ID, question, null, null, 1, 1));
		when(sessionRepository.findById(SESSION_ID)).thenAnswer(invocation -> Optional.of(stored.get()));
		when(questionRepository.findByIds(List.of(QUESTION_ID)))
			.thenReturn(List.of(QuestionReadResult.available(question)));
		doAnswer(invocation -> {
			String answer = invocation.getArgument(2);
			Boolean correct = invocation.getArgument(3);
			stored.set(storedSession(SESSION_ID, question, answer, correct, 1, 1));
			return null;
		}).when(sessionRepository).submitAnswer(
			eq(SESSION_ID), eq(1), eq("false"), eq(false), any(Instant.class));

		var result = service.submitAnswer(SESSION_ID, 1, "false");

		assertEquals(Boolean.FALSE, result.questions().getFirst().correct());
		verify(sessionRepository).submitAnswer(eq(SESSION_ID), eq(1), eq("false"), eq(false), any(Instant.class));
	}

	@Test
	void shortAnswerIsLeftForTheStudentToAssess() {
		ShortAnswerQuestion question = shortAnswer();
		AtomicReference<StoredRevisionSession> stored = new AtomicReference<>(
			storedSession(SESSION_ID, question, null, null, 1, 1));
		when(sessionRepository.findById(SESSION_ID)).thenAnswer(invocation -> Optional.of(stored.get()));
		when(questionRepository.findByIds(List.of(QUESTION_ID)))
			.thenReturn(List.of(QuestionReadResult.available(question)));
		doAnswer(invocation -> {
			String answer = invocation.getArgument(2);
			stored.set(storedSession(SESSION_ID, question, answer, null, 1, 1));
			return null;
		}).when(sessionRepository).submitAnswer(
			eq(SESSION_ID), eq(1), eq("Une réponse."), isNull(), any(Instant.class));
		doAnswer(invocation -> {
			boolean correct = invocation.getArgument(2);
			stored.set(storedSession(SESSION_ID, question, "Une réponse.", correct, 1, 1));
			return null;
		}).when(sessionRepository).submitSelfAssessment(SESSION_ID, 1, true);

		var awaitingAssessment = service.submitAnswer(SESSION_ID, 1, "Une réponse.");

		assertNull(awaitingAssessment.questions().getFirst().correct());
		var assessed = service.submitSelfAssessment(SESSION_ID, 1, true);
		assertEquals(Boolean.TRUE, assessed.questions().getFirst().correct());
		verify(sessionRepository).submitSelfAssessment(SESSION_ID, 1, true);
	}

	@Test
	void rejectsAnswersThatDoNotMatchAnOption() {
		MultipleChoiceQuestion question = multipleChoice("Fractions");
		when(sessionRepository.findById(SESSION_ID))
			.thenReturn(Optional.of(storedSession(SESSION_ID, question, null, null, 1, 1)));
		when(questionRepository.findByIds(List.of(QUESTION_ID)))
			.thenReturn(List.of(QuestionReadResult.available(question)));

		assertThrows(
			RevisionSessionException.class,
			() -> service.submitAnswer(SESSION_ID, 1, "Une option inventée"));
	}

	@Test
	void repeatsOnlyMissedQuestionsFromTheCompletedSession() {
		MultipleChoiceQuestion question = multipleChoice("Fractions");
		var completed = new StoredRevisionSession(
			SESSION_ID, Subject.MATHEMATICS, "Fractions", 1, 1,
			RevisionSessionStatus.COMPLETED, 0,
			Instant.parse("2026-12-06T12:00:00Z"), Instant.parse("2026-12-06T12:01:00Z"),
			List.of(new StoredRevisionSessionQuestion(
				1, QUESTION_ID, "B", false, "Explication issue du cours.")));
		AtomicReference<UUID> newSessionId = new AtomicReference<>();
		when(sessionRepository.findById(any(UUID.class))).thenAnswer(invocation -> {
			UUID requestedId = invocation.getArgument(0);
			if (requestedId.equals(SESSION_ID)) {
				return Optional.of(completed);
			}
			return Optional.of(storedSession(requestedId, question, null, null, 1, 1));
		});
		when(questionRepository.findByIds(List.of(QUESTION_ID)))
			.thenReturn(List.of(QuestionReadResult.available(question)));
		when(questionQueryService.findAvailableForSubject(Subject.MATHEMATICS, "Fractions"))
			.thenReturn(List.of(question));
		when(sheetQueryService.findVerifiedCourseContent(SHEET_ID))
			.thenReturn(Optional.of(verifiedContent("Fractions")));
		doAnswer(invocation -> {
			newSessionId.set(invocation.getArgument(0));
			return null;
		}).when(sessionRepository).create(
			any(UUID.class), eq(Subject.MATHEMATICS), eq("Fractions"), eq(1), eq(1), any(Instant.class), anyList());

		var repeated = service.repeatMissedQuestions(SESSION_ID);

		assertNotNull(newSessionId.get());
		assertEquals(newSessionId.get(), repeated.id());
		assertEquals(1, repeated.questions().size());
		assertEquals(QUESTION_ID, repeated.questions().getFirst().question().id());
		verify(sessionRepository).create(
			any(UUID.class), eq(Subject.MATHEMATICS), eq("Fractions"), eq(1), eq(1), any(Instant.class), anyList());
	}

	private static MultipleChoiceQuestion multipleChoice(String theme) {
		return new MultipleChoiceQuestion(
			QUESTION_ID, Subject.MATHEMATICS, theme, SHEET_ID, REFERENCE, QuestionStatus.ACTIVE,
			Instant.parse("2026-12-06T12:00:00Z"), "Quelle proposition ?",
			List.of(new AnswerOption("A", true), new AnswerOption("B", false), new AnswerOption("C", false)));
	}

	private static ShortAnswerQuestion shortAnswer() {
		return new ShortAnswerQuestion(
			QUESTION_ID, Subject.MATHEMATICS, "Fractions", SHEET_ID, REFERENCE, QuestionStatus.ACTIVE,
			Instant.parse("2026-12-06T12:00:00Z"), "Définir une fraction.",
			"Une part d'un tout.", "Le cours définit la notion.");
	}

	private static TrueFalseQuestion trueFalse() {
		return new TrueFalseQuestion(
			QUESTION_ID, Subject.MATHEMATICS, "Fractions", SHEET_ID, REFERENCE, QuestionStatus.ACTIVE,
			Instant.parse("2026-12-06T12:00:00Z"), "Une fraction représente un quotient.",
			true, "Explication issue du cours.");
	}

	private static VerifiedSheetCourseContent verifiedContent(String theme) {
		return new VerifiedSheetCourseContent(
			SHEET_ID, Subject.MATHEMATICS, theme,
			List.of(new SheetCourseElement(REFERENCE, "Définition issue du cours.")));
	}

	private static StoredRevisionSession storedSession(
			UUID sessionId,
			Question question,
			String answer,
			Boolean correct,
			int available,
			int requested) {
		return new StoredRevisionSession(
			sessionId, Subject.MATHEMATICS, question.theme(), requested, available,
			RevisionSessionStatus.IN_PROGRESS, null,
			Instant.parse("2026-12-06T12:00:00Z"), null,
			List.of(new StoredRevisionSessionQuestion(1, question.id(), answer, correct, "Explication du cours.")));
	}

}
