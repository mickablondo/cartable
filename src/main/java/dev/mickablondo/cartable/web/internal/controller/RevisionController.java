package dev.mickablondo.cartable.web.internal.controller;

import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.api.InsufficientQuestionsException;
import dev.mickablondo.cartable.revision.api.QuestionManagementException;
import dev.mickablondo.cartable.revision.api.QuestionManagementService;
import dev.mickablondo.cartable.revision.api.QuestionQueryService;
import dev.mickablondo.cartable.revision.api.RevisionSessionException;
import dev.mickablondo.cartable.revision.api.RevisionSessionService;
import dev.mickablondo.cartable.revision.model.RevisionSession;
import dev.mickablondo.cartable.revision.model.RevisionSessionQuestion;
import dev.mickablondo.cartable.revision.model.RevisionSessionStatus;
import dev.mickablondo.cartable.web.internal.view.QuestionDetailsView;
import dev.mickablondo.cartable.web.internal.view.QuestionAttemptView;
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
	private final QuestionManagementService questionManagement;
	private final QuestionQueryService questionQuery;
	private final int defaultQuestionCount;

	RevisionController(
			RevisionSessionService sessions,
			QuestionManagementService questionManagement,
			QuestionQueryService questionQuery,
			@Value("${cartable.revision.session.default-question-count:10}") int defaultQuestionCount) {
		this.sessions = sessions;
		this.questionManagement = questionManagement;
		this.questionQuery = questionQuery;
		this.defaultQuestionCount = defaultQuestionCount;
	}

	@GetMapping("/revision")
	String newSession(
			@RequestParam(value = "subject", required = false) String subject,
			@RequestParam(value = "theme", required = false) String theme,
			@RequestParam(value = "questionCount", required = false) Integer questionCount,
			@RequestParam(value = "sourceSheetId", required = false) UUID sourceSheetId,
			Model model) {
		model.addAttribute("subjects", SubjectOptions.all());
		model.addAttribute("defaultQuestionCount", defaultQuestionCount);
		model.addAttribute("selectedSubject", parseSubject(subject));
		model.addAttribute("selectedTheme", theme == null ? "" : theme);
		model.addAttribute("selectedQuestionCount", questionCount == null ? defaultQuestionCount : questionCount);
		model.addAttribute("sourceSheetId", sourceSheetId);
		model.addAttribute("flaggedQuestionCount", questionManagement.findFlaggedQuestions().size());
		if (!model.containsAttribute("noQuestionsAvailable")) {
			model.addAttribute("noQuestionsAvailable", false);
		}
		model.addAttribute("inProgressSessions", sessions.findInProgressSessions().stream()
			.map(RevisionSessionResumeView::new)
			.toList());
		return "revision-session-form";
	}

	@PostMapping("/revision/sessions/{sessionId}/questions/{questionId}/flag")
	String flagQuestion(
			@PathVariable UUID sessionId,
			@PathVariable UUID questionId,
			RedirectAttributes redirectAttributes) {
		try {
			questionManagement.flagQuestion(questionId);
			redirectAttributes.addFlashAttribute("questionMessage", "La question a été signalée.");
		}
		catch (QuestionManagementException exception) {
			redirectAttributes.addFlashAttribute("formError", exception.getMessage());
		}
		return "redirect:/revision/sessions/" + sessionId;
	}

	@GetMapping("/revision/questions/flagged")
	String flaggedQuestions(Model model) {
		model.addAttribute("flaggedQuestions", questionManagement.findFlaggedQuestions().stream()
			.map(QuestionDetailsView::new)
			.toList());
		return "revision-flagged-questions";
	}

	@PostMapping("/revision/questions/{questionId}/reactivate")
	String reactivateQuestion(@PathVariable UUID questionId, RedirectAttributes redirectAttributes) {
		return manageFlaggedQuestion(questionId, questionManagement::reactivateQuestion,
			"Question réactivée.", redirectAttributes);
	}

	@PostMapping("/revision/questions/{questionId}/disable")
	String disableQuestion(@PathVariable UUID questionId, RedirectAttributes redirectAttributes) {
		return manageFlaggedQuestion(questionId, questionManagement::disableQuestion,
			"Question désactivée.", redirectAttributes);
	}

	@PostMapping("/revision/questions/{questionId}/delete")
	String deleteQuestion(@PathVariable UUID questionId, RedirectAttributes redirectAttributes) {
		return manageFlaggedQuestion(questionId, questionManagement::deleteQuestion,
			"Question supprimée.", redirectAttributes);
	}

	@GetMapping("/revision/questions/{questionId}/history")
	String questionHistory(@PathVariable UUID questionId, Model model) {
		var question = questionQuery.findQuestion(questionId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cette question n'existe pas."));
		model.addAttribute("question", new QuestionDetailsView(question));
		model.addAttribute("attempts", questionQuery.findHistory(questionId).stream()
			.map(QuestionAttemptView::new)
			.toList());
		return "revision-question-history";
	}

	@PostMapping("/revision/sessions")
	String startSession(
			@RequestParam(value = "subject", required = false) String subjectValue,
			@RequestParam(value = "theme", required = false) String theme,
			@RequestParam(value = "questionCount", required = false) Integer questionCount,
			@RequestParam(value = "sourceSheetId", required = false) UUID sourceSheetId,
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
		catch (InsufficientQuestionsException exception) {
			redirectAttributes.addFlashAttribute("formError", exception.getMessage());
			redirectAttributes.addFlashAttribute("noQuestionsAvailable", exception.availableQuestionCount() == 0);
			redirectAttributes.addAttribute("subject", subject.name());
			if (theme != null && !theme.isBlank()) {
				redirectAttributes.addAttribute("theme", theme.strip());
			}
			if (questionCount != null) {
				redirectAttributes.addAttribute("questionCount", questionCount);
			}
			if (sourceSheetId != null) {
				redirectAttributes.addAttribute("sourceSheetId", sourceSheetId);
			}
			return "redirect:/revision";
		}
		catch (RevisionSessionException exception) {
			redirectAttributes.addFlashAttribute("formError", exception.getMessage());
			redirectAttributes.addAttribute("subject", subject.name());
			if (theme != null && !theme.isBlank()) {
				redirectAttributes.addAttribute("theme", theme.strip());
			}
			if (questionCount != null) {
				redirectAttributes.addAttribute("questionCount", questionCount);
			}
			if (sourceSheetId != null) {
				redirectAttributes.addAttribute("sourceSheetId", sourceSheetId);
			}
			return "redirect:/revision";
		}
	}

	@GetMapping("/revision/sessions/{sessionId}")
	String showSession(
			@PathVariable UUID sessionId,
			@RequestParam(value = "question", required = false) Integer requestedPosition,
			Model model) {
		RevisionSession session = findSession(sessionId);
		RevisionSessionQuestion currentQuestion = session.status() == RevisionSessionStatus.IN_PROGRESS
			? session.questions().stream()
				.filter(question -> question.answer() == null || question.awaitsSelfAssessment())
				.findFirst()
				.orElse(null)
			: null;
		boolean showQuestion = currentQuestion != null
			&& (currentQuestion.awaitsSelfAssessment()
				|| currentQuestion.position() == 1
				|| currentQuestion.position() == (requestedPosition == null ? -1 : requestedPosition));
		RevisionSessionQuestion correctionQuestion = currentQuestion != null && !showQuestion
			? session.questions().stream()
				.filter(question -> question.position() == currentQuestion.position() - 1)
				.findFirst()
				.orElse(null)
			: null;
		model.addAttribute("revisionSession", session);
		model.addAttribute("subjectLabel", SubjectOptions.label(session.subject()));
		model.addAttribute("currentQuestion", currentQuestion == null || !showQuestion
			? null : new RevisionSessionQuestionView(currentQuestion));
		model.addAttribute("correctionQuestion", correctionQuestion == null
			? null : new RevisionSessionQuestionView(correctionQuestion));
		model.addAttribute("nextQuestionPosition", currentQuestion == null ? null : currentQuestion.position());
		model.addAttribute("missedQuestions",
			session.missedQuestions().stream().map(RevisionSessionQuestionView::new).toList());
		model.addAttribute("shorterThanRequested", session.questions().size() < session.requestedQuestionCount());
		model.addAttribute("availabilityMessage", "Nombre demandé : " + session.requestedQuestionCount()
			+ ". " + session.availableQuestionCount()
			+ (session.availableQuestionCount() == 1 ? " question disponible. " : " questions disponibles. ")
			+ "La séance en contient " + session.questions().size() + ".");
		return "revision-session";
	}

	@PostMapping("/revision/sessions/{sessionId}/repeat-missed")
	String repeatMissedQuestions(@PathVariable UUID sessionId, RedirectAttributes redirectAttributes) {
		try {
			RevisionSession repeated = sessions.repeatMissedQuestions(sessionId);
			return "redirect:/revision/sessions/" + repeated.id();
		}
		catch (RevisionSessionException exception) {
			redirectAttributes.addFlashAttribute("formError", exception.getMessage());
			return "redirect:/revision/sessions/" + sessionId;
		}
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

	private String manageFlaggedQuestion(
			UUID questionId,
			java.util.function.Consumer<UUID> action,
			String successMessage,
			RedirectAttributes redirectAttributes) {
		try {
			action.accept(questionId);
			redirectAttributes.addFlashAttribute("managementMessage", successMessage);
		}
		catch (QuestionManagementException exception) {
			redirectAttributes.addFlashAttribute("formError", exception.getMessage());
		}
		return "redirect:/revision/questions/flagged";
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
