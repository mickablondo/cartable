package dev.mickablondo.cartable.web.internal.controller;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.api.InsufficientQuestionsException;
import dev.mickablondo.cartable.revision.api.QuestionManagementService;
import dev.mickablondo.cartable.revision.api.QuestionQueryService;
import dev.mickablondo.cartable.revision.api.RevisionSessionService;
import dev.mickablondo.cartable.revision.model.AnswerOption;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.QuestionAttempt;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import dev.mickablondo.cartable.revision.model.RevisionSession;
import dev.mickablondo.cartable.revision.model.RevisionSessionQuestion;
import dev.mickablondo.cartable.revision.model.RevisionSessionStatus;
import dev.mickablondo.cartable.revision.model.ShortAnswerQuestion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(RevisionController.class)
class RevisionControllerTests {

	private static final UUID SESSION_ID = UUID.randomUUID();
	private static final UUID SHEET_ID = UUID.randomUUID();
	private static final UUID QUESTION_ID = UUID.randomUUID();

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RevisionSessionService sessions;

	@MockitoBean
	private QuestionManagementService questionManagement;

	@MockitoBean
	private QuestionQueryService questionQuery;

	@BeforeEach
	void setUp() {
		when(questionManagement.findFlaggedQuestions()).thenReturn(List.of());
	}

	@Test
	void rendersAnErrorReportActionForTheCurrentQuestion() throws Exception {
		when(sessions.findSession(SESSION_ID)).thenReturn(session(List.of(
			new RevisionSessionQuestion(1, question(UUID.randomUUID()), null, null, "Explication issue du cours."))));

		mockMvc.perform(get("/revision/sessions/{sessionId}", SESSION_ID))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Signaler une erreur")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Voir l’historique")));
	}

	@Test
	void flagsAQuestionAndReturnsToTheSession() throws Exception {
		mockMvc.perform(post("/revision/sessions/{sessionId}/questions/{questionId}/flag",
				SESSION_ID, QUESTION_ID))
			.andExpect(status().is3xxRedirection())
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
				.redirectedUrl("/revision/sessions/" + SESSION_ID));
		org.mockito.Mockito.verify(questionManagement).flagQuestion(QUESTION_ID);
	}

	@Test
	void listsFlaggedQuestionsWithParentActions() throws Exception {
		var flagged = question(UUID.randomUUID(), "Question à vérifier.", QuestionStatus.FLAGGED);
		when(questionManagement.findFlaggedQuestions()).thenReturn(List.of(flagged));

		mockMvc.perform(get("/revision/questions/flagged"))
			.andExpect(status().isOk())
			.andExpect(view().name("revision-flagged-questions"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Question à vérifier.")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Réactiver")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Désactiver")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Supprimer")));
	}

	@Test
	void parentActionsRedirectToTheFlaggedQuestionList() throws Exception {
		mockMvc.perform(post("/revision/questions/{questionId}/reactivate", QUESTION_ID))
			.andExpect(status().is3xxRedirection())
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
				.redirectedUrl("/revision/questions/flagged"));
		mockMvc.perform(post("/revision/questions/{questionId}/disable", QUESTION_ID))
			.andExpect(status().is3xxRedirection())
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
				.redirectedUrl("/revision/questions/flagged"));
		mockMvc.perform(post("/revision/questions/{questionId}/delete", QUESTION_ID))
			.andExpect(status().is3xxRedirection())
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
				.redirectedUrl("/revision/questions/flagged"));
		org.mockito.Mockito.verify(questionManagement).reactivateQuestion(QUESTION_ID);
		org.mockito.Mockito.verify(questionManagement).disableQuestion(QUESTION_ID);
		org.mockito.Mockito.verify(questionManagement).deleteQuestion(QUESTION_ID);
	}

	@Test
	void displaysQuestionAttemptHistory() throws Exception {
		var question = question(UUID.randomUUID());
		when(questionQuery.findQuestion(question.id())).thenReturn(java.util.Optional.of(question));
		when(questionQuery.findHistory(question.id())).thenReturn(List.of(new QuestionAttempt(
			SESSION_ID, Instant.parse("2026-12-18T12:00:00Z"), false)));

		mockMvc.perform(get("/revision/questions/{questionId}/history", question.id()))
			.andExpect(status().isOk())
			.andExpect(view().name("revision-question-history"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Historique de la question")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString(" — Faux")));
	}

	@Test
	void doesNotShowTheCorrectionBeforeTheStudentAnswers() throws Exception {
		var question = question(UUID.randomUUID());
		var session = session(List.of(
			new RevisionSessionQuestion(1, question, null, null, "Correction à ne pas dévoiler.")));
		when(sessions.findSession(SESSION_ID)).thenReturn(session);

		mockMvc.perform(get("/revision/sessions/{sessionId}", SESSION_ID))
			.andExpect(status().isOk())
			.andExpect(view().name("revision-session"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Quelle proposition ?")))
			.andExpect(content().string(org.hamcrest.Matchers.not(
				org.hamcrest.Matchers.containsString("Correction à ne pas dévoiler."))))
			.andExpect(content().string(org.hamcrest.Matchers.not(
				org.hamcrest.Matchers.containsString("Réponse attendue : A"))));
	}

	@Test
	void showsCorrectionAndSourceLinkAfterTheAnswer() throws Exception {
		var answered = question(UUID.randomUUID(), "Question corrigée ?");
		var current = question(UUID.randomUUID(), "Question suivante ?");
		var session = session(List.of(
			new RevisionSessionQuestion(1, answered, "B", false, "Explication issue du cours."),
			new RevisionSessionQuestion(2, current, null, null, "Autre explication.")));
		when(sessions.findSession(SESSION_ID)).thenReturn(session);

		mockMvc.perform(get("/revision/sessions/{sessionId}", SESSION_ID))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Question corrigée ?")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Réponse attendue : A")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Explication issue du cours.")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("/sheets/" + SHEET_ID)))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Question suivante")))
			.andExpect(content().string(org.hamcrest.Matchers.not(
				org.hamcrest.Matchers.containsString("Question suivante ?"))));
	}

	@Test
	void opensOnlyTheNextQuestionAfterTheStudentChoosesToContinue() throws Exception {
		var answered = question(UUID.randomUUID(), "Question corrigée ?");
		var next = question(UUID.randomUUID(), "Question suivante ?");
		when(sessions.findSession(SESSION_ID)).thenReturn(session(List.of(
			new RevisionSessionQuestion(1, answered, "B", false, "Explication issue du cours."),
			new RevisionSessionQuestion(2, next, null, null, "Autre explication."))));

		mockMvc.perform(get("/revision/sessions/{sessionId}", SESSION_ID).param("question", "2"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Question suivante ?")))
			.andExpect(content().string(org.hamcrest.Matchers.not(
				org.hamcrest.Matchers.containsString("Correction de la question précédente"))));
	}

	@Test
	void repeatsOnlyTheMissedQuestionsFromTheCompletedSession() throws Exception {
		UUID repeatedSessionId = UUID.randomUUID();
		var question = question(UUID.randomUUID());
		when(sessions.repeatMissedQuestions(SESSION_ID)).thenReturn(
			new RevisionSession(
				repeatedSessionId, Subject.MATHEMATICS, "Fractions", 1, 1,
				RevisionSessionStatus.IN_PROGRESS, null, Instant.parse("2026-12-06T12:02:00Z"),
				null, List.of(new RevisionSessionQuestion(1, question, null, null, "Explication issue du cours."))));

		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
				.post("/revision/sessions/{sessionId}/repeat-missed", SESSION_ID))
			.andExpect(status().is3xxRedirection())
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
				.redirectedUrl("/revision/sessions/" + repeatedSessionId));
	}

	@Test
	void displaysExpectedAnswerAndSelfAssessmentForShortAnswerQuestions() throws Exception {
		var shortAnswer = new ShortAnswerQuestion(
			UUID.randomUUID(), Subject.MATHEMATICS, "Fractions", SHEET_ID, "keyConcepts/0",
			QuestionStatus.ACTIVE, Instant.parse("2026-12-06T12:00:00Z"),
			"Que représente une fraction ?", "Une partie du tout.", "Définition extraite du cours.");
		when(sessions.findSession(SESSION_ID)).thenReturn(session(List.of(
			new RevisionSessionQuestion(1, shortAnswer, "Une réponse d'élève.", null, "Définition extraite du cours."))));

		mockMvc.perform(get("/revision/sessions/{sessionId}", SESSION_ID))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Une partie du tout.")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Définition extraite du cours.")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("J’avais juste")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Je m’étais trompé")));
	}

	@Test
	void showsFinalScoreMissedQuestionsAndRepeatAction() throws Exception {
		var question = question(UUID.randomUUID());
		when(sessions.findSession(SESSION_ID)).thenReturn(new RevisionSession(
			SESSION_ID, Subject.MATHEMATICS, "Fractions", 1, 1, RevisionSessionStatus.COMPLETED, 0,
			Instant.parse("2026-12-06T12:00:00Z"), Instant.parse("2026-12-06T12:01:00Z"),
			List.of(new RevisionSessionQuestion(1, question, "B", false, "Explication issue du cours."))));

		mockMvc.perform(get("/revision/sessions/{sessionId}", SESSION_ID))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Score : 0 / 1")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Questions ratées")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Refaire les questions ratées")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("repeat-missed")));
	}

	@Test
	void listsPersistedSessionsForResuming() throws Exception {
		var question = question(UUID.randomUUID());
		when(sessions.findInProgressSessions()).thenReturn(List.of(session(List.of(
			new RevisionSessionQuestion(1, question, null, null, "Explication issue du cours.")))));

		mockMvc.perform(get("/revision"))
			.andExpect(status().isOk())
			.andExpect(view().name("revision-session-form"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Reprendre une séance en cours")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("/revision/sessions/" + SESSION_ID)))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("10")));
	}

	@Test
	void preselectsTheSheetSubjectAndThemeOnTheSessionForm() throws Exception {
		when(sessions.findInProgressSessions()).thenReturn(List.of());

		mockMvc.perform(get("/revision")
				.param("subject", "MATHEMATICS")
				.param("theme", "Fractions")
				.param("sourceSheetId", SHEET_ID.toString()))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"MATHEMATICS\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("selected=\"selected\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"Fractions\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString(
				"name=\"sourceSheetId\" value=\"" + SHEET_ID + "\"")));
	}

	@Test
	void startsSessionAndRedirectsToItsFirstQuestion() throws Exception {
		when(sessions.startSession(Subject.MATHEMATICS, "Fractions", 3))
			.thenReturn(sessionWithId(UUID.randomUUID(), List.of(
				new RevisionSessionQuestion(1, question(UUID.randomUUID()), null, null, "Explication du cours."))));

		mockMvc.perform(post("/revision/sessions")
				.param("subject", "MATHEMATICS")
				.param("theme", "Fractions")
				.param("questionCount", "3"))
			.andExpect(status().is3xxRedirection())
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
				.redirectedUrlPattern("/revision/sessions/*"));
	}

	@Test
	void explainsWhenThereAreNoQuestionsAndKeepsTheFormValues() throws Exception {
		when(sessions.startSession(Subject.MATHEMATICS, "Fractions", 3))
			.thenThrow(new InsufficientQuestionsException(0, 3));
		when(sessions.findInProgressSessions()).thenReturn(List.of());

		var result = mockMvc.perform(post("/revision/sessions")
				.param("subject", "MATHEMATICS")
				.param("theme", "Fractions")
				.param("questionCount", "3")
				.param("sourceSheetId", SHEET_ID.toString()))
			.andExpect(status().is3xxRedirection())
			.andReturn();

		mockMvc.perform(get(result.getResponse().getRedirectedUrl())
				.session((MockHttpSession) result.getRequest().getSession(false)))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("0 questions disponibles")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"Fractions\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"3\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString(
				"Retourner à la fiche pour générer des questions")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("/sheets/" + SHEET_ID)));
	}

	private static MultipleChoiceQuestion question(UUID questionId) {
		return question(questionId, "Quelle proposition ?");
	}

	private static MultipleChoiceQuestion question(UUID questionId, String prompt) {
		return question(questionId, prompt, QuestionStatus.ACTIVE);
	}

	private static MultipleChoiceQuestion question(UUID questionId, String prompt, QuestionStatus status) {
		return new MultipleChoiceQuestion(
			questionId, Subject.MATHEMATICS, "Fractions", SHEET_ID, "keyConcepts/0",
			status, Instant.parse("2026-12-06T12:00:00Z"), prompt,
			List.of(new AnswerOption("A", true), new AnswerOption("B", false), new AnswerOption("C", false)));
	}

	private static RevisionSession session(List<RevisionSessionQuestion> questions) {
		return sessionWithId(SESSION_ID, questions);
	}

	private static RevisionSession sessionWithId(UUID sessionId, List<RevisionSessionQuestion> questions) {
		return new RevisionSession(
			sessionId, Subject.MATHEMATICS, "Fractions", questions.size(), questions.size(),
			RevisionSessionStatus.IN_PROGRESS, null,
			Instant.parse("2026-12-06T12:00:00Z"), null, questions);
	}

}
