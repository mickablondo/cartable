package dev.mickablondo.cartable.web.internal.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.api.QuestionGenerationException;
import dev.mickablondo.cartable.revision.api.QuestionGenerationService;
import dev.mickablondo.cartable.revision.api.QuestionQueryService;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionGenerationResult;
import dev.mickablondo.cartable.revision.model.ShortAnswerQuestion;
import dev.mickablondo.cartable.revision.model.TrueFalseQuestion;
import dev.mickablondo.cartable.sheet.model.GenericSheet;
import dev.mickablondo.cartable.sheet.model.FrenchGrammarSheet;
import dev.mickablondo.cartable.sheet.model.FrenchMethodSheet;
import dev.mickablondo.cartable.sheet.model.FrenchWorkSheet;
import dev.mickablondo.cartable.sheet.model.HistoryGeographySheet;
import dev.mickablondo.cartable.sheet.model.LifeEarthSciencesSheet;
import dev.mickablondo.cartable.sheet.model.MathSheet;
import dev.mickablondo.cartable.sheet.model.PhysicsChemistrySheet;
import dev.mickablondo.cartable.sheet.model.Sheet;
import dev.mickablondo.cartable.sheet.model.SheetTypeOption;
import dev.mickablondo.cartable.sheet.api.SheetGenerationService;
import dev.mickablondo.cartable.sheet.api.SheetGenerationException;
import dev.mickablondo.cartable.sheet.api.SheetLifecycleService;
import dev.mickablondo.cartable.sheet.api.SheetMarkdownExportService;
import dev.mickablondo.cartable.sheet.api.SheetQueryService;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import dev.mickablondo.cartable.sheet.api.SheetVerificationService;
import dev.mickablondo.cartable.sheet.model.TechnologySheet;
import dev.mickablondo.cartable.web.internal.view.SubjectOptions;
import dev.mickablondo.cartable.web.internal.view.QuestionView;
import dev.mickablondo.cartable.web.internal.view.QuestionOptionView;
import dev.mickablondo.cartable.web.internal.view.SheetSubjectGroupView;
import dev.mickablondo.cartable.web.internal.view.SheetDiagramRenderer;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import dev.mickablondo.cartable.sheet.model.SheetStatus;

@Controller
class SheetController {

	private final SheetGenerationService sheetGenerationService;
	private final SheetLifecycleService sheetLifecycleService;
	private final SheetQueryService sheetQueryService;
	private final SheetVerificationService sheetVerificationService;
	private final SheetMarkdownExportService sheetMarkdownExportService;
	private final QuestionGenerationService questionGenerationService;
	private final QuestionQueryService questionQueryService;
	private final SheetDiagramRenderer sheetDiagramRenderer;

	SheetController(
			SheetGenerationService sheetGenerationService,
			SheetLifecycleService sheetLifecycleService,
			SheetQueryService sheetQueryService,
			SheetVerificationService sheetVerificationService,
			SheetMarkdownExportService sheetMarkdownExportService,
			QuestionGenerationService questionGenerationService,
			QuestionQueryService questionQueryService,
			SheetDiagramRenderer sheetDiagramRenderer) {
		this.sheetGenerationService = sheetGenerationService;
		this.sheetLifecycleService = sheetLifecycleService;
		this.sheetQueryService = sheetQueryService;
		this.sheetVerificationService = sheetVerificationService;
		this.sheetMarkdownExportService = sheetMarkdownExportService;
		this.questionGenerationService = questionGenerationService;
		this.questionQueryService = questionQueryService;
		this.sheetDiagramRenderer = sheetDiagramRenderer;
	}

	@GetMapping("/sheets")
	String list(Model model) {
		var sheets = sheetQueryService.findAll();
		var sheetGroups = SubjectOptions.all().stream()
			.map(option -> new SheetSubjectGroupView(option.label(), sheets.stream()
				.filter(sheet -> sheet.subject() == option.value())
				.toList()))
			.filter(group -> !group.sheets().isEmpty())
			.toList();
		model.addAttribute("sheetGroups", sheetGroups);
		return "sheet-list";
	}

	@PostMapping("/sheets/{sheetId}/delete")
	String delete(@PathVariable UUID sheetId, RedirectAttributes redirectAttributes) {
		try {
			sheetLifecycleService.delete(sheetId);
		}
		catch (IllegalArgumentException exception) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fiche introuvable.", exception);
		}
		redirectAttributes.addFlashAttribute("sheetDeleted", "La fiche a été supprimée.");
		return "redirect:/sheets";
	}

	@GetMapping("/sheets/new")
	String newSheet(Model model) {
		model.addAttribute("subjects", SubjectOptions.all());
		return "sheet-form";
	}

	@GetMapping("/sheets/types")
	@ResponseBody
	List<SheetTypeOption> availableTypes(@RequestParam Subject subject) {
		return sheetGenerationService.availableTypes(subject);
	}

	@PostMapping("/sheets")
	String generate(
			@RequestParam(value = "subject", required = false) String subjectValue,
			@RequestParam(value = "theme", required = false) String theme,
			@RequestParam(value = "sheetType", required = false) String sheetType,
			RedirectAttributes redirectAttributes) {
		Subject subject;
		try {
			subject = subjectValue == null ? null : Subject.valueOf(subjectValue);
		}
		catch (IllegalArgumentException exception) {
			subject = null;
		}
		if (subject == null) {
			redirectAttributes.addFlashAttribute("formError", "Choisissez une matière.");
			return "redirect:/sheets/new";
		}
		if (theme == null || theme.isBlank()) {
			redirectAttributes.addFlashAttribute("formError", "Saisissez un thème de révision.");
			return "redirect:/sheets/new";
		}

		Sheet sheet;
		try {
			sheet = sheetGenerationService.generate(theme.strip(), subject, sheetType);
		}
		catch (IllegalArgumentException | SheetGenerationException exception) {
			redirectAttributes.addFlashAttribute("formError", exception.getMessage());
			return "redirect:/sheets/new";
		}
		return "redirect:/sheets/" + sheet.id();
	}

	@GetMapping("/sheets/{sheetId}")
	String show(@PathVariable UUID sheetId, Model model) {
		Sheet sheet = findSheet(sheetId);
		GenericSheet genericSheet = sheet instanceof GenericSheet value ? value : null;
		HistoryGeographySheet historyGeographySheet =
			sheet instanceof HistoryGeographySheet value ? value : null;
		MathSheet mathSheet = sheet instanceof MathSheet value ? value : null;
		FrenchGrammarSheet frenchGrammarSheet = sheet instanceof FrenchGrammarSheet value ? value : null;
		FrenchWorkSheet frenchWorkSheet = sheet instanceof FrenchWorkSheet value ? value : null;
		FrenchMethodSheet frenchMethodSheet = sheet instanceof FrenchMethodSheet value ? value : null;
		PhysicsChemistrySheet physicsChemistrySheet =
			sheet instanceof PhysicsChemistrySheet value ? value : null;
		LifeEarthSciencesSheet lifeEarthSciencesSheet =
			sheet instanceof LifeEarthSciencesSheet value ? value : null;
		TechnologySheet technologySheet = sheet instanceof TechnologySheet value ? value : null;
		model.addAttribute("sheet", sheet);
		model.addAttribute("genericSheet", genericSheet);
		model.addAttribute("historyGeographySheet", historyGeographySheet);
		model.addAttribute("mathSheet", mathSheet);
		model.addAttribute("frenchGrammarSheet", frenchGrammarSheet);
		model.addAttribute("frenchWorkSheet", frenchWorkSheet);
		model.addAttribute("frenchMethodSheet", frenchMethodSheet);
		model.addAttribute("physicsChemistrySheet", physicsChemistrySheet);
		model.addAttribute("lifeEarthSciencesSheet", lifeEarthSciencesSheet);
		model.addAttribute("technologySheet", technologySheet);
		model.addAttribute("hasCourseContent", !sheet.keyConcepts().isEmpty()
			|| (genericSheet != null && (!genericSheet.definitions().isEmpty() || !genericSheet.landmarks().isEmpty()))
			|| (historyGeographySheet != null
				&& (!historyGeographySheet.chronology().isEmpty() || !historyGeographySheet.characters().isEmpty()
					|| !historyGeographySheet.definitions().isEmpty()
					|| !historyGeographySheet.spatialLandmarks().isEmpty()))
			|| (mathSheet != null
				&& (!mathSheet.definitions().isEmpty() || !mathSheet.properties().isEmpty()
					|| !mathSheet.theorems().isEmpty() || !mathSheet.formulas().isEmpty()
					|| !mathSheet.methods().isEmpty() || !mathSheet.commonErrors().isEmpty()
					|| !mathSheet.examples().isEmpty()))
			|| (frenchGrammarSheet != null
				&& (frenchGrammarSheet.rule() != null || !frenchGrammarSheet.examples().isEmpty()
					|| !frenchGrammarSheet.exceptions().isEmpty() || !frenchGrammarSheet.pitfalls().isEmpty()))
			|| (frenchWorkSheet != null
				&& (frenchWorkSheet.summary() != null || !frenchWorkSheet.characters().isEmpty()
					|| !frenchWorkSheet.themes().isEmpty() || !frenchWorkSheet.writingTechniques().isEmpty()
					|| !frenchWorkSheet.quotes().isEmpty()))
			|| (frenchMethodSheet != null
				&& (!frenchMethodSheet.steps().isEmpty() || !frenchMethodSheet.tips().isEmpty()))
			|| (physicsChemistrySheet != null
				&& (!physicsChemistrySheet.definitions().isEmpty() || !physicsChemistrySheet.laws().isEmpty()
					|| !physicsChemistrySheet.formulasAndEquations().isEmpty()))
			|| (lifeEarthSciencesSheet != null
				&& (!lifeEarthSciencesSheet.definitions().isEmpty() || !lifeEarthSciencesSheet.structures().isEmpty()
					|| !lifeEarthSciencesSheet.processes().isEmpty() || !lifeEarthSciencesSheet.observations().isEmpty()
					|| !lifeEarthSciencesSheet.conclusions().isEmpty()))
			|| (technologySheet != null
				&& (!technologySheet.definitions().isEmpty() || technologySheet.purpose() != null
					|| !technologySheet.functions().isEmpty() || !technologySheet.components().isEmpty()
					|| !technologySheet.operatingPrinciple().isEmpty())));
		model.addAttribute("subjectLabel", SubjectOptions.label(sheet.subject()));
		model.addAttribute("needsVerification", sheet.status() == SheetStatus.TO_VERIFY);
		model.addAttribute("canGenerateQuestions", sheet.status() == SheetStatus.VERIFIED);
		List<QuestionView> revisionQuestions = questionQueryService.findAvailableForSheet(sheetId).stream()
			.map(SheetController::toQuestionView)
			.toList();
		model.addAttribute("revisionQuestions", revisionQuestions);
		model.addAttribute("hasRevisionQuestions", !revisionQuestions.isEmpty());
		return "sheet-detail";
	}

	@GetMapping(value = "/sheets/{sheetId}/diagram.svg", produces = "image/svg+xml")
	@ResponseBody
	ResponseEntity<String> diagramSvg(@PathVariable UUID sheetId) {
		return ResponseEntity.ok()
			.contentType(MediaType.parseMediaType("image/svg+xml;charset=UTF-8"))
			.body(sheetDiagramRenderer.render(findSheet(sheetId)));
	}

	@PostMapping("/sheets/{sheetId}/verify")
	String verify(@PathVariable UUID sheetId) {
		findSheet(sheetId);
		sheetVerificationService.verify(sheetId);
		return "redirect:/sheets/" + sheetId;
	}

	@PostMapping("/sheets/{sheetId}/questions/generate")
	String generateQuestions(@PathVariable UUID sheetId, RedirectAttributes redirectAttributes) {
		findSheet(sheetId);
		try {
			QuestionGenerationResult result = questionGenerationService.generateForSheet(sheetId);
			redirectAttributes.addFlashAttribute(
				"questionGenerationMessage",
				"Nouvelle série : " + result.questions().size() + " question(s) créée(s), "
					+ result.rejectedQuestions().size() + " rejetée(s).");
			if (!result.rejectedQuestions().isEmpty()) {
				redirectAttributes.addFlashAttribute("rejectedQuestions", result.rejectedQuestions());
			}
		}
		catch (QuestionGenerationException exception) {
			redirectAttributes.addFlashAttribute("questionGenerationMessage", exception.getMessage());
		}
		return "redirect:/sheets/" + sheetId;
	}

	@GetMapping("/sheets/{sheetId}/export")
	ResponseEntity<byte[]> exportMarkdown(@PathVariable UUID sheetId) {
		findSheet(sheetId);
		byte[] markdown = sheetMarkdownExportService.exportMarkdown(sheetId).getBytes(StandardCharsets.UTF_8);
		return ResponseEntity.ok()
			.contentType(new MediaType("text", "markdown", StandardCharsets.UTF_8))
			.header(HttpHeaders.CONTENT_DISPOSITION,
				ContentDisposition.attachment().filename("fiche-" + sheetId + ".md").build().toString())
			.body(markdown);
	}

	private Sheet findSheet(UUID sheetId) {
		return sheetQueryService.findById(sheetId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fiche introuvable."));
	}

	private static QuestionView toQuestionView(Question question) {
		return switch (question) {
			case MultipleChoiceQuestion value -> new QuestionView(
				"QCM", value.prompt(), value.sourceReference(),
				value.options().stream()
					.map(option -> new QuestionOptionView(option.text(), option.correct()))
					.toList(),
				null, null);
			case TrueFalseQuestion value -> new QuestionView(
				"Vrai ou faux", value.statement(), value.sourceReference(), List.of(),
				value.expectedAnswer() ? "Vrai" : "Faux", value.explanation());
			case ShortAnswerQuestion value -> new QuestionView(
				"Réponse courte", value.prompt(), value.sourceReference(), List.of(),
				value.expectedAnswer(), value.explanation());
		};
	}

}
