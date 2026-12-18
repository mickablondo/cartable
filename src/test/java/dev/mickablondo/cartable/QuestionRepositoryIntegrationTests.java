package dev.mickablondo.cartable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.internal.persistence.QuestionRepository;
import dev.mickablondo.cartable.revision.internal.persistence.QuestionAttemptSummary;
import dev.mickablondo.cartable.revision.internal.persistence.RevisionSessionRepository;
import dev.mickablondo.cartable.revision.internal.persistence.StoredRevisionSessionQuestion;
import dev.mickablondo.cartable.revision.model.AnswerOption;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionReadResult;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import dev.mickablondo.cartable.revision.model.ShortAnswerQuestion;
import dev.mickablondo.cartable.revision.model.TrueFalseQuestion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = {
		"spring.docker.compose.enabled=false",
		"cartable.ai.require-local-models=false"
})
class QuestionRepositoryIntegrationTests {

	@Autowired
	private QuestionRepository questions;

	@Autowired
	private RevisionSessionRepository revisionSessions;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	private final UUID sheetId = UUID.randomUUID();

	@BeforeEach
	void clearQuestions() {
		jdbcTemplate.update("DELETE FROM revision_session");
		jdbcTemplate.update("DELETE FROM revision_question");
		jdbcTemplate.update("DELETE FROM revision_question_generation WHERE source_sheet_id = ?", sheetId);
	}

	@Test
	void storesAndReadsAllQuestionVariantsWithCommonColumnsAndTypedContent() {
		UUID multipleChoiceId = UUID.randomUUID();
		UUID trueFalseId = UUID.randomUUID();
		UUID shortAnswerId = UUID.randomUUID();
		Instant createdAt = Instant.parse("2026-12-06T12:00:00Z");
		var multipleChoice = new MultipleChoiceQuestion(
			multipleChoiceId, Subject.MATHEMATICS, "Fractions", sheetId, "keyConcepts/0",
			QuestionStatus.ACTIVE, createdAt, "Que représente une fraction ?", List.of(
				new AnswerOption("Un quotient.", true),
				new AnswerOption("Une addition.", false),
				new AnswerOption("Une soustraction.", false)));
		var trueFalse = new TrueFalseQuestion(
			trueFalseId, Subject.MATHEMATICS, "Fractions", sheetId, "keyConcepts/0",
			QuestionStatus.FLAGGED, createdAt, "Une fraction représente un quotient.", true, "Définition du cours.");
		var shortAnswer = new ShortAnswerQuestion(
			shortAnswerId, Subject.MATHEMATICS, "Fractions", sheetId, "keyConcepts/0",
			QuestionStatus.DISABLED, createdAt, "Que représente une fraction ?", "Un quotient.",
			"Réponse donnée par le cours.");

		questions.save(multipleChoice);
		questions.save(trueFalse);
		questions.save(shortAnswer);

		List<QuestionReadResult> results = questions.findBySheet(sheetId);
		assertEquals(3, results.size());
		Question loadedMultipleChoice = results.stream()
			.map(QuestionReadResult::question)
			.filter(question -> question != null && question.id().equals(multipleChoiceId))
			.findFirst()
			.orElseThrow();
		Question loadedTrueFalse = results.stream()
			.map(QuestionReadResult::question)
			.filter(question -> question != null && question.id().equals(trueFalseId))
			.findFirst()
			.orElseThrow();
		Question loadedShortAnswer = results.stream()
			.map(QuestionReadResult::question)
			.filter(question -> question != null && question.id().equals(shortAnswerId))
			.findFirst()
			.orElseThrow();

		assertEquals(multipleChoice, assertInstanceOf(MultipleChoiceQuestion.class, loadedMultipleChoice));
		assertEquals(trueFalse, assertInstanceOf(TrueFalseQuestion.class, loadedTrueFalse));
		assertEquals(shortAnswer, assertInstanceOf(ShortAnswerQuestion.class, loadedShortAnswer));
		assertEquals(1, jdbcTemplate.queryForObject(
			"SELECT count(*) FROM revision_question WHERE id = ? AND schema_version = 1",
			Integer.class, multipleChoiceId));
	}

	@Test
	void reportsQuestionsWithUnknownSchemaVersionsInsteadOfFailingTheWholeRead() {
		UUID questionId = UUID.randomUUID();
		jdbcTemplate.update("""
			INSERT INTO revision_question (
				id, question_type, subject, theme, source_sheet_id, source_reference,
				status, created_at, schema_version, content
			) VALUES (?, 'MULTIPLE_CHOICE', 'MATHEMATICS', 'Fractions', ?, 'keyConcepts/0',
				'ACTIVE', ?, 99, '{}'::jsonb)
			""", questionId, sheetId, java.sql.Timestamp.from(Instant.now()));

		var result = questions.findBySheet(sheetId).getFirst();

		assertEquals(questionId, result.id());
		assertNull(result.question());
		org.junit.jupiter.api.Assertions.assertTrue(result.unavailableReason().contains("99"));
	}

	@Test
	void disablesQuestionsOwnedByAnInvalidatedSheet() {
		var question = new ShortAnswerQuestion(
			UUID.randomUUID(), Subject.MATHEMATICS, "Fractions", sheetId, "keyConcepts/0",
			QuestionStatus.ACTIVE, Instant.parse("2026-12-06T12:00:00Z"),
			"Que représente une fraction ?", "Un quotient.", "Réponse donnée par le cours.");
		questions.save(question);

		questions.disableForSheet(sheetId);

		var result = questions.findBySheet(sheetId).getFirst();
		assertEquals(QuestionStatus.DISABLED, result.question().status());
	}

	@Test
	void persistsSessionProgressAndFinalResultForReloadAfterRestart() {
		var question = new ShortAnswerQuestion(
			UUID.randomUUID(), Subject.MATHEMATICS, "Fractions", sheetId, "keyConcepts/0",
			QuestionStatus.ACTIVE, Instant.parse("2026-12-06T12:00:00Z"),
			"Que représente une fraction ?", "Un quotient.", "Réponse donnée par le cours.");
		questions.save(question);
		UUID sessionId = UUID.randomUUID();
		Instant startedAt = Instant.parse("2026-12-06T12:00:00Z");
		revisionSessions.create(
			sessionId, Subject.MATHEMATICS, "Fractions", 10, 1, startedAt,
			List.of(new StoredRevisionSessionQuestion(
				1, question.id(), null, null, "Réponse donnée par le cours.")));

		assertTrue(revisionSessions.findById(sessionId).isPresent());
		assertEquals(List.of(sessionId), revisionSessions.findInProgressSessionIds());
		revisionSessions.submitAnswer(sessionId, 1, "Un quotient.", null, startedAt.plusSeconds(5));
		revisionSessions.submitSelfAssessment(sessionId, 1, true);
		revisionSessions.completeIfAllAnswered(sessionId, startedAt.plusSeconds(10));

		var reloaded = revisionSessions.findById(sessionId).orElseThrow();
		assertEquals("Un quotient.", reloaded.questions().getFirst().answer());
		assertEquals(Boolean.TRUE, reloaded.questions().getFirst().correct());
		assertEquals(1, questions.findHistory(question.id()).size());
		assertEquals(sessionId, questions.findHistory(question.id()).getFirst().sessionId());
		assertEquals(startedAt.plusSeconds(5), questions.findHistory(question.id()).getFirst().answeredAt());
		assertTrue(questions.findHistory(question.id()).getFirst().correct());
		assertEquals(
			java.util.Map.of(question.id(), new QuestionAttemptSummary(1, 0)),
			questions.findAttemptSummary(List.of(question.id())));
		assertEquals(dev.mickablondo.cartable.revision.model.RevisionSessionStatus.COMPLETED, reloaded.status());
		assertEquals(1, reloaded.score());
		assertEquals(List.of(), revisionSessions.findInProgressSessionIds());
	}

	@Test
	void keepsDeletedQuestionsOutOfNewSessionsAndPreservesExistingSessionHistory() {
		var question = new ShortAnswerQuestion(
			UUID.randomUUID(), Subject.MATHEMATICS, "Fractions", sheetId, "keyConcepts/0",
			QuestionStatus.FLAGGED, Instant.parse("2026-12-06T12:00:00Z"),
			"Que représente une fraction ?", "Un quotient.", "Réponse donnée par le cours.");
		questions.save(question);
		UUID sessionId = UUID.randomUUID();
		Instant answeredAt = Instant.parse("2026-12-06T12:01:00Z");
		revisionSessions.create(sessionId, Subject.MATHEMATICS, "Fractions", 1, 1, answeredAt.minusSeconds(30),
			List.of(new StoredRevisionSessionQuestion(1, question.id(), null, null, "Correction.")));
		revisionSessions.submitAnswer(sessionId, 1, "Un quotient.", null, answeredAt);
		revisionSessions.submitSelfAssessment(sessionId, 1, true);
		assertTrue(questions.changeStatus(question.id(), QuestionStatus.FLAGGED, QuestionStatus.DELETED));

		var deletedQuestion = questions.findById(question.id());

		assertEquals(QuestionStatus.DELETED, deletedQuestion.question().status());
		assertEquals(QuestionStatus.DELETED, questions.findStatus(question.id()));
		assertEquals(List.of(), questions.findBySubject(Subject.MATHEMATICS, null));
		assertEquals(sessionId, revisionSessions.findById(sessionId).orElseThrow().id());
		assertEquals(1, questions.findHistory(question.id()).size());
	}

	@Test
	@Transactional
	void serializesQuestionGenerationForTheSameSheet() {
		assertFalse(questions.acquireGenerationLock(sheetId));
		assertTrue(questions.acquireGenerationLock(sheetId));
		assertEquals(1, jdbcTemplate.queryForObject(
			"SELECT count(*) FROM revision_question_generation WHERE source_sheet_id = ?",
			Integer.class, sheetId));
	}

}
