package dev.mickablondo.cartable.revision.internal.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionReadResult;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import dev.mickablondo.cartable.revision.model.QuestionAttempt;
import dev.mickablondo.cartable.revision.model.ShortAnswerQuestion;
import dev.mickablondo.cartable.revision.model.TrueFalseQuestion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Repository
public class QuestionRepository {

	private static final Logger LOGGER = LoggerFactory.getLogger(QuestionRepository.class);
	private static final int SCHEMA_VERSION = 1;
	private static final String MULTIPLE_CHOICE = "MULTIPLE_CHOICE";
	private static final String TRUE_FALSE = "TRUE_FALSE";
	private static final String SHORT_ANSWER = "SHORT_ANSWER";

	private final JdbcTemplate jdbcTemplate;
	private final JsonMapper jsonMapper;

	public QuestionRepository(JdbcTemplate jdbcTemplate, JsonMapper jsonMapper) {
		this.jdbcTemplate = jdbcTemplate;
		this.jsonMapper = jsonMapper;
	}

	public void save(Question question) {
		Object content = contentOf(question);
		try {
			String json = jsonMapper.writeValueAsString(content);
			jdbcTemplate.update("""
				INSERT INTO revision_question (
				    id, question_type, subject, theme, source_sheet_id, source_reference,
				    status, created_at, schema_version, content
				) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?::jsonb)
				""",
				question.id(),
				typeOf(question),
				question.subject().name(),
				question.theme(),
				question.sourceSheetId(),
				question.sourceReference(),
				question.status().name(),
				Timestamp.from(question.createdAt()),
				SCHEMA_VERSION,
				json);
		}
		catch (JacksonException exception) {
			throw new IllegalStateException("Le contenu de la question n'a pas pu être sérialisé.", exception);
		}
	}

	public boolean acquireGenerationLock(UUID sheetId) {
		int inserted = jdbcTemplate.update("""
			INSERT INTO revision_question_generation (source_sheet_id, generated_at)
			VALUES (?, CURRENT_TIMESTAMP)
			ON CONFLICT (source_sheet_id) DO NOTHING
			""", sheetId);
		jdbcTemplate.queryForObject(
			"SELECT source_sheet_id FROM revision_question_generation WHERE source_sheet_id = ? FOR UPDATE",
			UUID.class,
			sheetId);
		return inserted == 0;
	}

	public void releaseGenerationLock(UUID sheetId) {
		jdbcTemplate.update("DELETE FROM revision_question_generation WHERE source_sheet_id = ?", sheetId);
	}

	public List<QuestionReadResult> findBySheet(UUID sheetId) {
		if (sheetId == null) {
			throw new IllegalArgumentException("L'identifiant de la fiche est obligatoire.");
		}
		return jdbcTemplate.query("""
			SELECT id, question_type, subject, theme, source_sheet_id, source_reference,
			       status, created_at, schema_version, content
			FROM revision_question
			WHERE source_sheet_id = ?
			ORDER BY created_at, id
			""",
			(resultSet, rowNumber) -> read(resultSet),
			sheetId);
	}

	public QuestionReadResult findById(UUID questionId) {
		if (questionId == null) {
			throw new IllegalArgumentException("L'identifiant de la question est obligatoire.");
		}
		List<QuestionReadResult> results = jdbcTemplate.query("""
			SELECT id, question_type, subject, theme, source_sheet_id, source_reference,
			       status, created_at, schema_version, content
			FROM revision_question
			WHERE id = ?
			""", (resultSet, rowNumber) -> read(resultSet), questionId);
		return results.isEmpty() ? null : results.getFirst();
	}

	public List<QuestionReadResult> findFlagged() {
		return jdbcTemplate.query("""
			SELECT id, question_type, subject, theme, source_sheet_id, source_reference,
			       status, created_at, schema_version, content
			FROM revision_question
			WHERE status = ?
			ORDER BY created_at, id
			""", (resultSet, rowNumber) -> read(resultSet), QuestionStatus.FLAGGED.name());
	}

	public boolean changeStatus(UUID questionId, QuestionStatus expected, QuestionStatus target) {
		return jdbcTemplate.update(
			"UPDATE revision_question SET status = ? WHERE id = ? AND status = ?",
			target.name(), questionId, expected.name()) == 1;
	}

	public QuestionStatus findStatus(UUID questionId) {
		List<String> statuses = jdbcTemplate.query(
			"SELECT status FROM revision_question WHERE id = ?",
			(resultSet, rowNumber) -> resultSet.getString("status"),
			questionId);
		return statuses.isEmpty() ? null : QuestionStatus.valueOf(statuses.getFirst());
	}

	public Map<UUID, QuestionAttemptSummary> findAttemptSummary(List<UUID> questionIds) {
		if (questionIds == null || questionIds.isEmpty()) {
			return Map.of();
		}
		String placeholders = String.join(", ", java.util.Collections.nCopies(questionIds.size(), "?"));
		String sql = """
			SELECT question_id,
			       count(*) FILTER (WHERE is_correct IS NOT NULL) AS attempt_count,
			       count(*) FILTER (WHERE is_correct = FALSE) AS incorrect_count
			FROM revision_session_question
			WHERE question_id IN (
			""" + placeholders + ") GROUP BY question_id";
		return jdbcTemplate.query(sql,
			resultSet -> {
				Map<UUID, QuestionAttemptSummary> summaries = new java.util.LinkedHashMap<>();
				while (resultSet.next()) {
					summaries.put(
						resultSet.getObject("question_id", UUID.class),
						new QuestionAttemptSummary(
							resultSet.getInt("attempt_count"), resultSet.getInt("incorrect_count")));
				}
				return summaries;
			},
			questionIds.toArray());
	}

	public List<QuestionAttempt> findHistory(UUID questionId) {
		if (questionId == null) {
			throw new IllegalArgumentException("L'identifiant de la question est obligatoire.");
		}
		return jdbcTemplate.query("""
			SELECT session_id, answered_at, is_correct
			FROM revision_session_question
			WHERE question_id = ? AND is_correct IS NOT NULL
			ORDER BY answered_at DESC, session_id DESC, position
			""",
			(resultSet, rowNumber) -> new QuestionAttempt(
				resultSet.getObject("session_id", UUID.class),
				resultSet.getTimestamp("answered_at").toInstant(),
				resultSet.getBoolean("is_correct")),
			questionId);
	}

	public List<QuestionReadResult> findBySubject(Subject subject, String theme) {
		if (subject == null) {
			throw new IllegalArgumentException("La matière est obligatoire.");
		}
		String sql = """
			SELECT id, question_type, subject, theme, source_sheet_id, source_reference,
			       status, created_at, schema_version, content
			FROM revision_question
			WHERE subject = ? AND status = ?
			""" + (theme == null ? "" : " AND theme = ?")
			+ " ORDER BY created_at, id";
		Object[] parameters = theme == null
			? new Object[] { subject.name(), QuestionStatus.ACTIVE.name() }
			: new Object[] { subject.name(), QuestionStatus.ACTIVE.name(), theme };
		return jdbcTemplate.query(sql, (resultSet, rowNumber) -> read(resultSet), parameters);
	}

	public List<QuestionReadResult> findByIds(List<UUID> questionIds) {
		if (questionIds == null || questionIds.isEmpty()) {
			return List.of();
		}
		String placeholders = String.join(", ", java.util.Collections.nCopies(questionIds.size(), "?"));
		return jdbcTemplate.query("""
			SELECT id, question_type, subject, theme, source_sheet_id, source_reference,
			       status, created_at, schema_version, content
			FROM revision_question
			WHERE id IN (
			""" + placeholders + ")",
			(resultSet, rowNumber) -> read(resultSet),
			questionIds.toArray());
	}

	public void disableForSheet(UUID sheetId) {
		jdbcTemplate.update(
			"UPDATE revision_question SET status = ? WHERE source_sheet_id = ? AND status NOT IN (?, ?)",
			QuestionStatus.DISABLED.name(), sheetId, QuestionStatus.DISABLED.name(), QuestionStatus.DELETED.name());
	}

	private QuestionReadResult read(ResultSet resultSet) throws SQLException {
		UUID id = resultSet.getObject("id", UUID.class);
		String type = resultSet.getString("question_type");
		int schemaVersion = resultSet.getInt("schema_version");
		if (schemaVersion != SCHEMA_VERSION) {
			return unavailable(id, "Version de contenu non prise en charge : " + schemaVersion + ".");
		}
		try {
			Subject subject = Subject.valueOf(resultSet.getString("subject"));
			String theme = resultSet.getString("theme");
			UUID sheetId = resultSet.getObject("source_sheet_id", UUID.class);
			String sourceReference = resultSet.getString("source_reference");
			QuestionStatus status = QuestionStatus.valueOf(resultSet.getString("status"));
			var createdAt = resultSet.getTimestamp("created_at").toInstant();
			String content = resultSet.getString("content");
			Question question = switch (type) {
				case MULTIPLE_CHOICE -> {
					MultipleChoiceContent data = jsonMapper.readValue(content, MultipleChoiceContent.class);
					yield new MultipleChoiceQuestion(
						id, subject, theme, sheetId, sourceReference, status, createdAt, data.prompt(), data.options());
				}
				case TRUE_FALSE -> {
					TrueFalseContent data = jsonMapper.readValue(content, TrueFalseContent.class);
					yield new TrueFalseQuestion(id, subject, theme, sheetId, sourceReference, status, createdAt,
						data.statement(), data.expectedAnswer(), data.explanation());
				}
				case SHORT_ANSWER -> {
					ShortAnswerContent data = jsonMapper.readValue(content, ShortAnswerContent.class);
					yield new ShortAnswerQuestion(id, subject, theme, sheetId, sourceReference, status, createdAt,
						data.prompt(), data.expectedAnswer(), data.explanation());
				}
				default -> null;
			};
			if (question == null) {
				return unavailable(id, "Type de question non pris en charge : " + type + ".");
			}
			return QuestionReadResult.available(question);
		}
		catch (JacksonException | IllegalArgumentException | NullPointerException exception) {
			LOGGER.warn("La question {} ne peut pas être lue et sera ignorée.", id, exception);
			return QuestionReadResult.unavailable(id, "Le contenu enregistré est invalide.");
		}
	}

	private static QuestionReadResult unavailable(UUID id, String reason) {
		LOGGER.warn("La question {} est ignorée : {}", id, reason);
		return QuestionReadResult.unavailable(id, reason);
	}

	private static String typeOf(Question question) {
		return switch (question) {
			case MultipleChoiceQuestion ignored -> MULTIPLE_CHOICE;
			case TrueFalseQuestion ignored -> TRUE_FALSE;
			case ShortAnswerQuestion ignored -> SHORT_ANSWER;
		};
	}

	private static Object contentOf(Question question) {
		return switch (question) {
			case MultipleChoiceQuestion value -> new MultipleChoiceContent(value.prompt(), value.options());
			case TrueFalseQuestion value ->
				new TrueFalseContent(value.statement(), value.expectedAnswer(), value.explanation());
			case ShortAnswerQuestion value ->
				new ShortAnswerContent(value.prompt(), value.expectedAnswer(), value.explanation());
		};
	}

}
