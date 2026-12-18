package dev.mickablondo.cartable.revision.internal.session;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.api.InsufficientQuestionsException;
import dev.mickablondo.cartable.revision.api.QuestionQueryService;
import dev.mickablondo.cartable.revision.api.RevisionSessionException;
import dev.mickablondo.cartable.revision.api.RevisionSessionService;
import dev.mickablondo.cartable.revision.internal.persistence.QuestionRepository;
import dev.mickablondo.cartable.revision.internal.persistence.QuestionAttemptSummary;
import dev.mickablondo.cartable.revision.internal.persistence.RevisionSessionRepository;
import dev.mickablondo.cartable.revision.internal.persistence.StoredRevisionSession;
import dev.mickablondo.cartable.revision.internal.persistence.StoredRevisionSessionQuestion;
import dev.mickablondo.cartable.revision.model.AnswerOption;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionReadResult;
import dev.mickablondo.cartable.revision.model.RevisionSession;
import dev.mickablondo.cartable.revision.model.RevisionSessionQuestion;
import dev.mickablondo.cartable.revision.model.RevisionSessionStatus;
import dev.mickablondo.cartable.revision.model.ShortAnswerQuestion;
import dev.mickablondo.cartable.revision.model.TrueFalseQuestion;
import dev.mickablondo.cartable.sheet.api.SheetQueryService;
import dev.mickablondo.cartable.sheet.model.SheetCourseElement;
import dev.mickablondo.cartable.sheet.model.VerifiedSheetCourseContent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RevisionSessionServiceImpl implements RevisionSessionService {

	private final QuestionQueryService questions;
	private final SheetQueryService sheets;
	private final QuestionRepository questionRepository;
	private final RevisionSessionRepository sessions;
	private final int defaultQuestionCount;

	RevisionSessionServiceImpl(
			QuestionQueryService questions,
			SheetQueryService sheets,
			QuestionRepository questionRepository,
			RevisionSessionRepository sessions,
			@Value("${cartable.revision.session.default-question-count:10}") int defaultQuestionCount) {
		if (defaultQuestionCount < 1) {
			throw new IllegalArgumentException("Le nombre de questions par défaut doit être positif.");
		}
		this.questions = questions;
		this.sheets = sheets;
		this.questionRepository = questionRepository;
		this.sessions = sessions;
		this.defaultQuestionCount = defaultQuestionCount;
	}

	@Override
	@Transactional
	public RevisionSession startSession(Subject subject, String theme, Integer questionCount) {
		if (subject == null) {
			throw new RevisionSessionException("Choisissez une matière pour démarrer la séance.");
		}
		String selectedTheme = normalizeTheme(theme);
		int requestedCount = questionCount == null ? defaultQuestionCount : questionCount;
		if (requestedCount < 1) {
			throw new RevisionSessionException("Le nombre de questions doit être supérieur à zéro.");
		}

		List<Question> available = findCurrentQuestions(subject, selectedTheme);
		if (available.isEmpty()) {
			throw new InsufficientQuestionsException(available.size(), requestedCount);
		}
		Map<UUID, QuestionAttemptSummary> attemptSummaries = questionRepository.findAttemptSummary(
			available.stream().map(Question::id).toList());
		List<Question> selected = new QuestionSelectionPolicy().select(
			available, attemptSummaries, requestedCount, new Random());
		return createSession(subject, selectedTheme, requestedCount, available.size(), selected);
	}

	@Override
	@Transactional(readOnly = true)
	public RevisionSession findSession(UUID sessionId) {
		StoredRevisionSession stored = sessions.findById(sessionId)
			.orElseThrow(() -> new RevisionSessionException("Cette séance de révision n'existe pas."));
		List<UUID> questionIds = stored.questions().stream()
			.map(StoredRevisionSessionQuestion::questionId)
			.toList();
		Map<UUID, Question> questionById = new LinkedHashMap<>();
		for (QuestionReadResult result : questionRepository.findByIds(questionIds)) {
			if (result.question() != null) {
				questionById.put(result.question().id(), result.question());
			}
		}
		List<RevisionSessionQuestion> sessionQuestions = stored.questions().stream()
			.map(row -> {
				Question question = questionById.get(row.questionId());
				if (question == null) {
					throw new IllegalStateException("Une question enregistrée dans la séance ne peut plus être lue.");
				}
				return new RevisionSessionQuestion(
					row.position(), question, row.answer(), row.correct(), row.explanation());
			})
			.toList();
		return new RevisionSession(
			stored.id(), stored.subject(), stored.theme(), stored.requestedQuestionCount(),
			stored.availableQuestionCount(), stored.status(), stored.score(), stored.createdAt(),
			stored.completedAt(), sessionQuestions);
	}

	@Override
	@Transactional(readOnly = true)
	public List<RevisionSession> findInProgressSessions() {
		return sessions.findInProgressSessionIds().stream()
			.map(this::findSession)
			.toList();
	}

	@Override
	@Transactional
	public RevisionSession repeatMissedQuestions(UUID sessionId) {
		RevisionSession previous = findSession(sessionId);
		if (previous.status() != RevisionSessionStatus.COMPLETED) {
			throw new RevisionSessionException("Terminez la séance avant de refaire les questions ratées.");
		}
		List<UUID> missedQuestionIds = previous.missedQuestions().stream()
			.map(item -> item.question().id())
			.toList();
		if (missedQuestionIds.isEmpty()) {
			throw new RevisionSessionException("Cette séance ne contient aucune question ratée à refaire.");
		}
		Map<UUID, Question> availableById = findCurrentQuestions(previous.subject(), previous.theme()).stream()
			.collect(java.util.stream.Collectors.toMap(Question::id, question -> question));
		List<Question> missedQuestions = missedQuestionIds.stream()
			.map(availableById::get)
			.toList();
		if (missedQuestions.stream().anyMatch(java.util.Objects::isNull)) {
			throw new RevisionSessionException(
				"Certaines questions ratées ne sont plus disponibles sur une fiche vérifiée.");
		}
		return createSession(
			previous.subject(), previous.theme(), missedQuestions.size(), availableById.size(), missedQuestions);
	}

	@Override
	@Transactional
	public RevisionSession submitAnswer(UUID sessionId, int position, String answer) {
		RevisionSession session = requireInProgress(sessionId);
		RevisionSessionQuestion item = requireQuestion(session, position);
		if (item.answer() != null) {
			throw new RevisionSessionException("Une réponse a déjà été donnée à cette question.");
		}
		if (answer == null || answer.isBlank()) {
			throw new RevisionSessionException("Saisissez une réponse avant de demander la correction.");
		}
		String submitted = answer.strip();
		Boolean correct = switch (item.question()) {
			case MultipleChoiceQuestion multipleChoice -> isCorrect(multipleChoice, submitted);
			case TrueFalseQuestion trueFalse -> isCorrect(trueFalse, submitted);
			case ShortAnswerQuestion ignored -> null;
		};
		sessions.submitAnswer(sessionId, position, submitted, correct, Instant.now());
		sessions.completeIfAllAnswered(sessionId, Instant.now());
		return findSession(sessionId);
	}

	@Override
	@Transactional
	public RevisionSession submitSelfAssessment(UUID sessionId, int position, boolean correct) {
		RevisionSession session = requireInProgress(sessionId);
		RevisionSessionQuestion item = requireQuestion(session, position);
		if (!(item.question() instanceof ShortAnswerQuestion) || !item.awaitsSelfAssessment()) {
			throw new RevisionSessionException("Cette question n'attend pas d'autoévaluation.");
		}
		sessions.submitSelfAssessment(sessionId, position, correct);
		sessions.completeIfAllAnswered(sessionId, Instant.now());
		return findSession(sessionId);
	}

	private List<Question> findCurrentQuestions(Subject subject, String theme) {
		Map<UUID, Optional<VerifiedSheetCourseContent>> verifiedSheets = new LinkedHashMap<>();
		return questions.findAvailableForSubject(subject, theme).stream()
			.filter(question -> question.subject() == subject)
			.filter(question -> theme == null || question.theme().equals(theme))
			.filter(question -> verifiedSheets.computeIfAbsent(
					question.sourceSheetId(), sheets::findVerifiedCourseContent)
				.filter(content -> content.subject() == question.subject()
					&& content.theme().equals(question.theme())
					&& content.elements().stream().anyMatch(
						element -> element.reference().equals(question.sourceReference())))
				.isPresent())
			.toList();
	}

	private RevisionSession createSession(
			Subject subject, String theme, int requestedCount, int availableCount, List<Question> selected) {
		UUID sessionId = UUID.randomUUID();
		Instant createdAt = Instant.now();
		List<StoredRevisionSessionQuestion> storedQuestions = new ArrayList<>();
		for (int index = 0; index < selected.size(); index++) {
			Question question = selected.get(index);
			String explanation = explanationFor(question);
			storedQuestions.add(new StoredRevisionSessionQuestion(
				index + 1, question.id(), null, null, explanation));
		}
		sessions.create(sessionId, subject, theme, requestedCount, availableCount, createdAt, storedQuestions);
		return findSession(sessionId);
	}

	private String explanationFor(Question question) {
		VerifiedSheetCourseContent content = sheets.findVerifiedCourseContent(question.sourceSheetId())
			.orElseThrow(() -> new RevisionSessionException(
				"La fiche source n'est plus vérifiée ; aucune séance n'a été créée."));
		SheetCourseElement source = content.elements().stream()
			.filter(element -> element.reference().equals(question.sourceReference()))
			.findFirst()
			.orElseThrow(() -> new RevisionSessionException(
				"La référence pédagogique n'est plus disponible ; aucune séance n'a été créée."));
		return switch (question) {
			case MultipleChoiceQuestion ignored -> source.text();
			case TrueFalseQuestion trueFalse -> trueFalse.explanation();
			case ShortAnswerQuestion shortAnswer -> shortAnswer.explanation();
		};
	}

	private RevisionSession requireInProgress(UUID sessionId) {
		RevisionSession session = findSession(sessionId);
		if (session.status() != RevisionSessionStatus.IN_PROGRESS) {
			throw new RevisionSessionException("Cette séance est déjà terminée.");
		}
		return session;
	}

	private static RevisionSessionQuestion requireQuestion(RevisionSession session, int position) {
		RevisionSessionQuestion next = session.questions().stream()
			.filter(question -> question.position() == position)
			.findFirst()
			.orElseThrow(() -> new RevisionSessionException("Cette question n'appartient pas à la séance."));
		RevisionSessionQuestion current = session.questions().stream()
			.filter(question -> question.answer() == null || question.awaitsSelfAssessment())
			.findFirst()
			.orElseThrow(() -> new RevisionSessionException("La séance ne contient plus de question à traiter."));
		if (current.position() != position) {
			throw new RevisionSessionException("Répondez aux questions dans l'ordre de la séance.");
		}
		return next;
	}

	private static Boolean isCorrect(MultipleChoiceQuestion question, String answer) {
		return question.options().stream()
			.filter(option -> option.text().equals(answer))
			.findFirst()
			.map(AnswerOption::correct)
			.orElseThrow(() -> new RevisionSessionException("Choisissez une proposition affichée."));
	}

	private static boolean isCorrect(TrueFalseQuestion question, String answer) {
		if (!answer.equalsIgnoreCase("true") && !answer.equalsIgnoreCase("false")) {
			throw new RevisionSessionException("Choisissez « vrai » ou « faux ».");
		}
		return question.expectedAnswer() == Boolean.parseBoolean(answer);
	}

	private static String normalizeTheme(String theme) {
		if (theme == null || theme.isBlank()) {
			return null;
		}
		return theme.strip();
	}

}
