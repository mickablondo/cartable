package dev.mickablondo.cartable.web.internal.controller;

import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.api.RevisionSessionException;
import dev.mickablondo.cartable.revision.api.RevisionSessionService;
import dev.mickablondo.cartable.revision.model.RevisionSession;
import dev.mickablondo.cartable.revision.model.RevisionSessionQuestion;
import dev.mickablondo.cartable.revision.model.RevisionSessionStatus;
import dev.mickablondo.cartable.web.internal.view.RevisionSessionQuestionView;
import dev.mickablondo.cartable.web.internal.view.RevisionSessionResumeView;
import dev.mickablondo.cartable.web.internal.view.SubjectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class RevisionController {

	private final RevisionSessionService sessions;
	private final int defaultQuestionCount;

	RevisionController(
			RevisionSessionService sessions,
			@Value("${cartable.revision.session.default-question-count:10}") int defaultQuestionCount) {
		this.sessions = sessions;
		this.defaultQuestionCount = defaultQuestionCount;
	}

	@GetMapping("/revision")
	String newSession(Model model) {
		model.addAttribute("subjects", SubjectOptions.all());
		model.addAttribute("defaultQuestionCount", defaultQuestionCount);
		model.addAttribute("inProgressSessions", sessions.findInProgressSessions().stream()
			.map(RevisionSessionResumeView::new)
			.toList());
		return "revision-session-form";
	}

	@PostMapping("/revision/sessions")
	String startSession(
			@RequestParam(value = "subject", required = false) String subjectValue,
			@RequestParam(value = "theme", required = false) String theme,
			@RequestParam(value = "questionCount", required = false) Integer questionCount,
			RedirectAttributes redirectAttributes) {
		Subject subject = parseSubject(subjectValue);
		if (subject == null) {
			redirectAttributes.addFlashAttribute("formError", "Choisissez une matière.");
			return "redirect:/revision";
		}
		try {
			RevisionSession session = sessions.startSession(subject, theme, questionCount);
			return "redirect:/revision/sessions/" + session.id();
		}
		catch (RevisionSessionException exception) {
			redirectAttributes.addFlashAttribute("formError", exception.getMessage());
			return "redirect:/revision";
		}
	}

	@GetMapping("/revision/sessions/{sessionId}")
	String showSession(@PathVariable UUID sessionId, Model model) {
		RevisionSession session = findSession(sessionId);
		RevisionSessionQuestion currentQuestion = session.status() == RevisionSessionStatus.IN_PROGRESS
			? session.questions().stream()
				.filter(question -> question.answer() == null || question.awaitsSelfAssessment())
				.findFirst()
				.orElse(null)
			: null;
		model.addAttribute("revisionSession", session);
		model.addAttribute("subjectLabel", SubjectOptions.label(session.subject()));
		model.addAttribute("currentQuestion",
			currentQuestion == null ? null : new RevisionSessionQuestionView(currentQuestion));
		RevisionSessionQuestion lastAnsweredQuestion = session.status() == RevisionSessionStatus.IN_PROGRESS
			? session.questions().stream()
				.filter(question -> question.answer() != null && !question.awaitsSelfAssessment())
				.reduce((first, second) -> second)
				.orElse(null)
			: null;
		model.addAttribute("lastAnsweredQuestion",
			lastAnsweredQuestion == null ? null : new RevisionSessionQuestionView(lastAnsweredQuestion));
		model.addAttribute("missedQuestions",
			session.missedQuestions().stream().map(RevisionSessionQuestionView::new).toList());
		model.addAttribute("shorterThanRequested", session.questions().size() < session.requestedQuestionCount());
		model.addAttribute("availabilityMessage", "Nombre demandé : " + session.requestedQuestionCount()
			+ ". Questions disponibles : " + session.availableQuestionCount()
			+ ". Questions dans la séance : " + session.questions().size() + ".");
		return "revision-session";
	}

	@PostMapping("/revision/sessions/{sessionId}/answers/{position}")
	String submitAnswer(
			@PathVariable UUID sessionId,
			@PathVariable int position,
			@RequestParam(value = "answer", required = false) String answer,
			RedirectAttributes redirectAttributes) {
		try {
			sessions.submitAnswer(sessionId, position, answer);
		}
		catch (RevisionSessionException exception) {
			redirectAttributes.addFlashAttribute("formError", exception.getMessage());
		}
		return "redirect:/revision/sessions/" + sessionId;
	}

	@PostMapping("/revision/sessions/{sessionId}/answers/{position}/assessment")
	String submitSelfAssessment(
			@PathVariable UUID sessionId,
			@PathVariable int position,
			@RequestParam(value = "correct", required = false) Boolean correct,
			RedirectAttributes redirectAttributes) {
		if (correct == null) {
			redirectAttributes.addFlashAttribute("formError", "Indiquez si votre réponse était correcte.");
		}
		else {
			try {
				sessions.submitSelfAssessment(sessionId, position, correct);
			}
			catch (RevisionSessionException exception) {
				redirectAttributes.addFlashAttribute("formError", exception.getMessage());
			}
		}
		return "redirect:/revision/sessions/" + sessionId;
	}

	private RevisionSession findSession(UUID sessionId) {
		try {
			return sessions.findSession(sessionId);
		}
		catch (RevisionSessionException exception) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage());
		}
	}

	private static Subject parseSubject(String value) {
		if (value == null) {
			return null;
		}
		try {
			return Subject.valueOf(value);
		}
		catch (IllegalArgumentException exception) {
			return null;
		}
	}

}
