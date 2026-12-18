package dev.mickablondo.cartable.web.internal.controller;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.api.RevisionSessionService;
import dev.mickablondo.cartable.revision.model.AnswerOption;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import dev.mickablondo.cartable.revision.model.RevisionSession;
import dev.mickablondo.cartable.revision.model.RevisionSessionQuestion;
import dev.mickablondo.cartable.revision.model.RevisionSessionStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(RevisionController.class)
class RevisionControllerTests {

	private static final UUID SESSION_ID = UUID.randomUUID();
	private static final UUID SHEET_ID = UUID.randomUUID();

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RevisionSessionService sessions;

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
		var answered = question(UUID.randomUUID());
		var current = question(UUID.randomUUID());
		var session = session(List.of(
			new RevisionSessionQuestion(1, answered, "B", false, "Explication issue du cours."),
			new RevisionSessionQuestion(2, current, null, null, "Autre explication.")));
		when(sessions.findSession(SESSION_ID)).thenReturn(session);

		mockMvc.perform(get("/revision/sessions/{sessionId}", SESSION_ID))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Réponse attendue : A")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Explication issue du cours.")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("/sheets/" + SHEET_ID)));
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

	private static MultipleChoiceQuestion question(UUID questionId) {
		return new MultipleChoiceQuestion(
			questionId, Subject.MATHEMATICS, "Fractions", SHEET_ID, "keyConcepts/0",
			QuestionStatus.ACTIVE, Instant.parse("2026-12-06T12:00:00Z"), "Quelle proposition ?",
			List.of(new AnswerOption("A", true), new AnswerOption("B", false), new AnswerOption("C", false)));
	}

	private static RevisionSession session(List<RevisionSessionQuestion> questions) {
		return new RevisionSession(
			SESSION_ID, Subject.MATHEMATICS, "Fractions", 10, questions.size(),
			RevisionSessionStatus.IN_PROGRESS, null,
			Instant.parse("2026-12-06T12:00:00Z"), null, questions);
	}

}
