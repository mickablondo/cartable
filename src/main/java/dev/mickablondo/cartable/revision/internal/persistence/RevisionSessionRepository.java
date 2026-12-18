package dev.mickablondo.cartable.revision.internal.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.model.RevisionSessionStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RevisionSessionRepository {

	private final JdbcTemplate jdbcTemplate;

	public RevisionSessionRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public void create(
			UUID sessionId,
			Subject subject,
			String theme,
			int requestedQuestionCount,
			int availableQuestionCount,
			Instant createdAt,
			List<StoredRevisionSessionQuestion> questions) {
		jdbcTemplate.update("""
			INSERT INTO revision_session (
			    id, subject, theme, requested_question_count, available_question_count,
			    status, score, created_at, completed_at
			) VALUES (?, ?, ?, ?, ?, ?, NULL, ?, NULL)
			""",
			sessionId,
			subject.name(),
			theme,
			requestedQuestionCount,
			availableQuestionCount,
			RevisionSessionStatus.IN_PROGRESS.name(),
			Timestamp.from(createdAt));

		jdbcTemplate.batchUpdate("""
			INSERT INTO revision_session_question (
			    session_id, position, question_id, answer, is_correct, explanation
			) VALUES (?, ?, ?, NULL, NULL, ?)
			""", questions, questions.size(), (statement, question) -> {
			statement.setObject(1, sessionId);
			statement.setInt(2, question.position());
			statement.setObject(3, question.questionId());
			statement.setString(4, question.explanation());
		});
	}

	public Optional<StoredRevisionSession> findById(UUID sessionId) {
		if (sessionId == null) {
			throw new IllegalArgumentException("L'identifiant de la séance est obligatoire.");
		}
		List<StoredRevisionSession> sessions = jdbcTemplate.query("""
			SELECT id, subject, theme, requested_question_count, available_question_count,
			       status, score, created_at, completed_at
			FROM revision_session
			WHERE id = ?
			""", (resultSet, rowNumber) -> readSession(resultSet), sessionId);
		if (sessions.isEmpty()) {
			return Optional.empty();
		}
		StoredRevisionSession session = sessions.getFirst();
		List<StoredRevisionSessionQuestion> questions = jdbcTemplate.query("""
			SELECT position, question_id, answer, is_correct, explanation
			FROM revision_session_question
			WHERE session_id = ?
			ORDER BY position
			""", (resultSet, rowNumber) -> readQuestion(resultSet), sessionId);
		return Optional.of(new StoredRevisionSession(
			session.id(), session.subject(), session.theme(), session.requestedQuestionCount(),
			session.availableQuestionCount(), session.status(), session.score(), session.createdAt(),
			session.completedAt(), questions));
	}

	public List<UUID> findInProgressSessionIds() {
		return jdbcTemplate.query("""
			SELECT id
			FROM revision_session
			WHERE status = ?
			ORDER BY created_at DESC, id
			""", (resultSet, rowNumber) -> resultSet.getObject("id", UUID.class),
			RevisionSessionStatus.IN_PROGRESS.name());
	}

	public void submitAnswer(UUID sessionId, int position, String answer, Boolean correct, Instant answeredAt) {
		int updated = jdbcTemplate.update("""
			UPDATE revision_session_question
			SET answer = ?, is_correct = ?, answered_at = ?
			WHERE session_id = ? AND position = ? AND answer IS NULL AND is_correct IS NULL
			""",
			answer,
			correct,
			Timestamp.from(answeredAt),
			sessionId,
			position);
		if (updated != 1) {
			throw new IllegalStateException("La réponse n'a pas été enregistrée ; vérifiez l'état de la séance.");
		}
	}

	public void submitSelfAssessment(UUID sessionId, int position, boolean correct) {
		int updated = jdbcTemplate.update("""
			UPDATE revision_session_question
			SET is_correct = ?
			WHERE session_id = ? AND position = ? AND answer IS NOT NULL AND is_correct IS NULL
			""",
			correct,
			sessionId,
			position);
		if (updated != 1) {
			throw new IllegalStateException("L'autoévaluation n'a pas été enregistrée ; vérifiez l'état de la séance.");
		}
	}

	public void completeIfAllAnswered(UUID sessionId, Instant completedAt) {
		Integer unanswered = jdbcTemplate.queryForObject("""
			SELECT count(*)
			FROM revision_session_question
			WHERE session_id = ? AND is_correct IS NULL
			""", Integer.class, sessionId);
		if (unanswered == null || unanswered != 0) {
			return;
		}
		Integer score = jdbcTemplate.queryForObject("""
			SELECT count(*)
			FROM revision_session_question
			WHERE session_id = ? AND is_correct = TRUE
			""", Integer.class, sessionId);
		jdbcTemplate.update("""
			UPDATE revision_session
			SET status = ?, score = ?, completed_at = ?
			WHERE id = ? AND status = ?
			""",
			RevisionSessionStatus.COMPLETED.name(),
			score,
			Timestamp.from(completedAt),
			sessionId,
			RevisionSessionStatus.IN_PROGRESS.name());
	}

	private static StoredRevisionSession readSession(ResultSet resultSet) throws SQLException {
		return new StoredRevisionSession(
			resultSet.getObject("id", UUID.class),
			Subject.valueOf(resultSet.getString("subject")),
			resultSet.getString("theme"),
			resultSet.getInt("requested_question_count"),
			resultSet.getInt("available_question_count"),
			RevisionSessionStatus.valueOf(resultSet.getString("status")),
			resultSet.getObject("score", Integer.class),
			resultSet.getTimestamp("created_at").toInstant(),
			instantOrNull(resultSet, "completed_at"),
			List.of());
	}

	private static StoredRevisionSessionQuestion readQuestion(ResultSet resultSet) throws SQLException {
		return new StoredRevisionSessionQuestion(
			resultSet.getInt("position"),
			resultSet.getObject("question_id", UUID.class),
			resultSet.getString("answer"),
			resultSet.getObject("is_correct", Boolean.class),
			resultSet.getString("explanation"));
	}

	private static Instant instantOrNull(ResultSet resultSet, String column) throws SQLException {
		Timestamp timestamp = resultSet.getTimestamp(column);
		return timestamp == null ? null : timestamp.toInstant();
	}

}
