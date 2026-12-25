package dev.mickablondo.cartable.web.internal.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.CourseImportResult;
import dev.mickablondo.cartable.course.api.CourseImportService;
import dev.mickablondo.cartable.course.model.CoursePageImage;
import dev.mickablondo.cartable.course.model.CoursePageReview;
import dev.mickablondo.cartable.course.api.CourseQueryService;
import dev.mickablondo.cartable.course.api.CourseReviewService;
import dev.mickablondo.cartable.course.model.CourseStatus;
import dev.mickablondo.cartable.course.model.CourseSummary;
import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.api.QuestionGenerationException;
import dev.mickablondo.cartable.revision.api.QuestionGenerationService;
import dev.mickablondo.cartable.revision.api.QuestionQueryService;
import dev.mickablondo.cartable.revision.model.AnswerOption;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.QuestionGenerationResult;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import dev.mickablondo.cartable.revision.model.RejectedQuestion;
import dev.mickablondo.cartable.sheet.model.GenericSheet;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyCharacter;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyEvent;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyLandmark;
import dev.mickablondo.cartable.sheet.model.HistoryGeographySheet;
import dev.mickablondo.cartable.sheet.model.life.LifeEarthProcess;
import dev.mickablondo.cartable.sheet.model.LifeEarthSciencesSheet;
import dev.mickablondo.cartable.sheet.model.life.LifeEarthStructure;
import dev.mickablondo.cartable.sheet.model.math.MathFormula;
import dev.mickablondo.cartable.sheet.model.MathSheet;
import dev.mickablondo.cartable.sheet.exception.NoCoursePassagesFoundException;
import dev.mickablondo.cartable.sheet.model.physics.PhysicsChemistryFormula;
import dev.mickablondo.cartable.sheet.model.physics.PhysicsChemistryQuantity;
import dev.mickablondo.cartable.sheet.model.PhysicsChemistrySheet;
import dev.mickablondo.cartable.sheet.model.Sheet;
import dev.mickablondo.cartable.sheet.internal.model.generic.SheetCourseContent;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.api.SheetGenerationService;
import dev.mickablondo.cartable.sheet.api.SheetGenerationException;
import dev.mickablondo.cartable.sheet.api.SheetLifecycleService;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.model.SheetKnowledgeOrigin;
import dev.mickablondo.cartable.sheet.api.SheetMarkdownExportService;
import dev.mickablondo.cartable.sheet.api.SheetQueryService;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import dev.mickablondo.cartable.sheet.model.SheetSummary;
import dev.mickablondo.cartable.sheet.api.SheetVerificationService;
import dev.mickablondo.cartable.sheet.model.SheetTypeOption;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyComponent;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyFunction;
import dev.mickablondo.cartable.sheet.model.TechnologySheet;
import dev.mickablondo.cartable.sheet.model.UnavailableSheet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.model.SheetKnowledgeOrigin;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import dev.mickablondo.cartable.sheet.model.SheetTypeOption;

@WebMvcTest({ HomeController.class, CourseController.class, SheetController.class })
class CourseAndSheetControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CourseImportService courseImportService;

	@MockitoBean
	private CourseQueryService courseQueryService;

	@MockitoBean
	private CourseReviewService courseReviewService;

	@MockitoBean
	private SheetGenerationService sheetGenerationService;

	@MockitoBean
	private SheetLifecycleService sheetLifecycleService;

	@MockitoBean
	private SheetQueryService sheetQueryService;

	@MockitoBean
	private SheetVerificationService sheetVerificationService;

	@MockitoBean
	private SheetMarkdownExportService sheetMarkdownExportService;

	@MockitoBean
	private QuestionGenerationService questionGenerationService;

	@MockitoBean
	private QuestionQueryService questionQueryService;

	@Test
	void displaysCourseImportFormOnDedicatedPage() throws Exception {
		mockMvc.perform(get("/courses/import"))
			.andExpect(status().isOk())
			.andExpect(view().name("course-import"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"course-file\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Choisir une matière")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("newlySelectedFiles")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("required")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("multiple")));
	}

	@Test
	void listsCoursesGroupedBySubjectAndRefreshesWhileProcessing() throws Exception {
		Instant recent = Instant.parse("2026-11-16T10:00:00Z");
		Instant older = Instant.parse("2026-11-15T10:00:00Z");
		when(courseQueryService.findAll()).thenReturn(List.of(
			new CourseSummary(UUID.randomUUID(), "nouveau.docx", Subject.MATHEMATICS, recent,
				CourseStatus.TEXT_EXTRACTION_IN_PROGRESS, false),
			new CourseSummary(UUID.randomUUID(), "ancien.docx", Subject.MATHEMATICS, older,
				CourseStatus.INDEXED, false),
			new CourseSummary(UUID.randomUUID(), "francais.pdf", Subject.FRENCH, older,
				CourseStatus.TEXT_TO_REVIEW, false)));

		String rendered = mockMvc.perform(get("/courses"))
			.andExpect(status().isOk())
			.andExpect(view().name("course-list"))
			.andExpect(content().string(containsString("Mes cours")))
			.andExpect(content().string(containsString("Mathématiques")))
			.andExpect(content().string(containsString("Français")))
			.andExpect(content().string(not(containsString("Sciences physiques"))))
			.andExpect(content().string(containsString("http-equiv=\"refresh\"")))
			.andExpect(content().string(containsString("s’actualise automatiquement")))
			.andExpect(content().string(containsString("Relire et valider le texte")))
			.andExpect(content().string(containsString("Importer un cours")))
			.andReturn().getResponse().getContentAsString();
		assertTrue(rendered.indexOf("nouveau.docx") < rendered.indexOf("ancien.docx"));
	}

	@Test
	void displaysEmptyStateOnCourseList() throws Exception {
		when(courseQueryService.findAll()).thenReturn(List.of());

		mockMvc.perform(get("/courses"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Aucun cours importé pour le moment.")))
			.andExpect(content().string(not(containsString("http-equiv=\"refresh\""))));
	}

	@Test
	void importsCourseWithRequiredSubjectAndDeletesTemporaryUpload() throws Exception {
		when(courseImportService.importCourse(anyList(), eq(Subject.MATHEMATICS)))
			.thenReturn(new CourseImportResult(
				UUID.randomUUID(), "maths.docx", Subject.MATHEMATICS, Instant.now(),
				CourseStatus.IMPORTED, false));
		MockMultipartFile file = new MockMultipartFile(
			"file", "maths.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
			"contenu de test".getBytes());

		mockMvc.perform(multipart("/courses").file(file).param("subject", "MATHEMATICS"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/courses"));

		var uploadedPaths = org.mockito.ArgumentCaptor.forClass(List.class);
		verify(courseImportService).importCourse(uploadedPaths.capture(), eq(Subject.MATHEMATICS));
		Path uploadedPath = (Path) uploadedPaths.getValue().getFirst();
		assertEquals("maths.docx", uploadedPath.getFileName().toString());
		assertFalse(Files.exists(uploadedPath));
		assertFalse(Files.exists(uploadedPath.getParent()));
	}

	@Test
	void importsMultipleImagePagesInSelectionOrder() throws Exception {
		when(courseImportService.importCourse(anyList(), eq(Subject.MATHEMATICS)))
			.thenReturn(new CourseImportResult(
				UUID.randomUUID(), "page-1.jpg", Subject.MATHEMATICS, Instant.now(),
				CourseStatus.IMPORTED, true));
		MockMultipartFile firstPage = new MockMultipartFile("file", "page-1.jpg", "image/jpeg", new byte[] { 1 });
		MockMultipartFile secondPage = new MockMultipartFile("file", "page-2.png", "image/png", new byte[] { 2 });

		mockMvc.perform(multipart("/courses")
				.file(firstPage)
				.file(secondPage)
				.param("subject", "MATHEMATICS"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/courses"))
			.andExpect(flash().attribute("importSuccess",
				"Le cours a été importé. La lecture des images reste à effectuer."));

		var uploadedPaths = org.mockito.ArgumentCaptor.forClass(List.class);
		verify(courseImportService).importCourse(uploadedPaths.capture(), eq(Subject.MATHEMATICS));
		List<?> paths = uploadedPaths.getValue();
		assertEquals("page-1.jpg", ((Path) paths.get(0)).getFileName().toString());
		assertEquals("page-2.png", ((Path) paths.get(1)).getFileName().toString());
		for (Object path : paths) {
			Path uploadedPath = (Path) path;
			assertFalse(Files.exists(uploadedPath));
			assertFalse(Files.exists(uploadedPath.getParent()));
		}
	}

	@Test
	void refusesCourseImportWithoutSubject() throws Exception {
		MockMultipartFile file = new MockMultipartFile("file", "cours.pdf", "application/pdf", new byte[] { 1 });

		mockMvc.perform(multipart("/courses").file(file))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/courses/import"));

		verify(courseImportService, never()).importCourse(anyList(), any());
	}

	@Test
	void displaysAndSavesTranscribedImagePagesForReview() throws Exception {
		UUID courseId = UUID.randomUUID();
		when(courseReviewService.findPages(courseId)).thenReturn(
			List.of(new CoursePageReview(1, "page-1.png", "Texte transcrit")));

		mockMvc.perform(get("/courses/{courseId}/review", courseId))
			.andExpect(status().isOk())
			.andExpect(view().name("course-review"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Texte transcrit")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Valider le texte")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString(
				"/courses/" + courseId + "/pages/1/image")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("<table>")));

		mockMvc.perform(post("/courses/{courseId}/pages/{pageNumber}", courseId, 1)
				.param("text", "Texte corrigé"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/courses/" + courseId + "/review"));
		verify(courseReviewService).updatePageText(courseId, 1, "Texte corrigé");
	}

	@Test
	void servesPageImageWithoutCaching() throws Exception {
		UUID courseId = UUID.randomUUID();
		when(courseReviewService.findPageImage(courseId, 2))
			.thenReturn(new CoursePageImage(new byte[] { 1, 2, 3 }, "image/png"));

		mockMvc.perform(get("/courses/{courseId}/pages/{pageNumber}/image", courseId, 2))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.IMAGE_PNG))
			.andExpect(header().string("Cache-Control", "no-store"))
			.andExpect(header().string("X-Content-Type-Options", "nosniff"))
			.andExpect(content().bytes(new byte[] { 1, 2, 3 }));

		verify(courseReviewService).findPageImage(courseId, 2);
	}

	@Test
	void validatesReviewedImageText() throws Exception {
		UUID courseId = UUID.randomUUID();

		mockMvc.perform(post("/courses/{courseId}/validate", courseId))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/courses"));

		verify(courseReviewService).validate(courseId);
	}

	@Test
	void displaysSheetRequestFormWithFrenchSubjectChoices() throws Exception {
		mockMvc.perform(get("/sheets/new"))
			.andExpect(status().isOk())
			.andExpect(view().name("sheet-form"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("/logo_court.svg")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Mickaël Blondeau")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("https://github.com/mickablondo")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Matière")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Mathématiques")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Type de fiche")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Choisissez d’abord une matière")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("disabled")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Thème")));
	}

	@Test
	void listsSheetTypesForTheSelectedSubject() throws Exception {
		when(sheetGenerationService.availableTypes(Subject.MATHEMATICS))
			.thenReturn(List.of(
				new SheetTypeOption("GENERIC", "Fiche générique"),
				new SheetTypeOption("MATH", "Fiche de mathématiques")));

		mockMvc.perform(get("/sheets/types").param("subject", "MATHEMATICS"))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(content().string(containsString("\"value\":\"GENERIC\"")))
			.andExpect(content().string(containsString("\"value\":\"MATH\"")));
	}

	@Test
	void listsSheetsWithEveryVerificationStatus() throws Exception {
		UUID unverifiedId = UUID.randomUUID();
		UUID verifiedId = UUID.randomUUID();
		when(sheetQueryService.findAll()).thenReturn(List.of(
			new SheetSummary(unverifiedId, Subject.MATHEMATICS, "Géométrie", "GENERIC",
				SheetStatus.TO_VERIFY, Instant.parse("2026-11-15T10:00:00Z")),
			new SheetSummary(verifiedId, Subject.FRENCH, "Accords", "FRENCH_GRAMMAR",
				SheetStatus.VERIFIED, Instant.parse("2026-11-16T10:00:00Z"))));

		mockMvc.perform(get("/sheets"))
			.andExpect(status().isOk())
			.andExpect(view().name("sheet-list"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Géométrie")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Accords")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Mathématiques")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Français")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("À vérifier")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Validée")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("sheet-subject-group")))
			.andExpect(content().string(org.hamcrest.Matchers.not(
				org.hamcrest.Matchers.containsString("Histoire-géographie"))))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("/sheets/" + unverifiedId)))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("/sheets/" + verifiedId)))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Supprimer cette fiche")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("sheet-card-header-actions")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("class=\"button-danger icon-button\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("aria-label=\"Supprimer cette fiche\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Supprimer définitivement cette fiche")));
	}

	@Test
	void deletesSheetAndReturnsToTheSheetList() throws Exception {
		UUID sheetId = UUID.randomUUID();

		mockMvc.perform(post("/sheets/{sheetId}/delete", sheetId))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/sheets"))
			.andExpect(flash().attribute("sheetDeleted", "La fiche a été supprimée."));

		verify(sheetLifecycleService).delete(sheetId);
	}

	@Test
	void reportsNotFoundWhenDeletingAMissingSheet() throws Exception {
		UUID sheetId = UUID.randomUUID();
		doThrow(new IllegalArgumentException("Aucune fiche ne correspond à cet identifiant."))
			.when(sheetLifecycleService).delete(sheetId);

		mockMvc.perform(post("/sheets/{sheetId}/delete", sheetId))
			.andExpect(status().isNotFound());
	}

	@Test
	void generatesSheetOnlyWhenSubjectAndThemeAreProvided() throws Exception {
		Sheet sheet = sampleSheet();
		when(sheetGenerationService.generate("Géométrie", Subject.MATHEMATICS, "GENERIC")).thenReturn(sheet);

		mockMvc.perform(post("/sheets").param("subject", "MATHEMATICS").param("theme", " Géométrie ")
				.param("sheetType", "GENERIC"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/sheets/" + sheet.id()));

		mockMvc.perform(post("/sheets").param("subject", "MATHEMATICS").param("theme", " "))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/sheets/new"));

		verify(sheetGenerationService).generate("Géométrie", Subject.MATHEMATICS, "GENERIC");
		verify(sheetGenerationService, never()).generate("", Subject.MATHEMATICS, "GENERIC");
	}

	@Test
	void reportsWhenNoCoursePassageIsAvailable() throws Exception {
		when(sheetGenerationService.generate("Géométrie", Subject.MATHEMATICS, null))
			.thenThrow(new NoCoursePassagesFoundException());

		mockMvc.perform(post("/sheets").param("subject", "MATHEMATICS").param("theme", "Géométrie"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/sheets/new"))
			.andExpect(flash().attribute("formError",
				"Aucun passage de cours n'a été trouvé pour ce thème et cette matière. "
					+ "Importez ou indexez d'abord un cours correspondant."));

		mockMvc.perform(get("/sheets/new").flashAttrs(java.util.Map.of(
				"formError", "Aucun passage de cours n'a été trouvé pour ce thème et cette matière.")))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString(
				"Aucun passage de cours")));
	}

	@Test
	void reportsWhenSheetGenerationRejectsTheModelResponse() throws Exception {
		String message = "La fiche est refusée : chaque élément doit citer au moins une source.";
		when(sheetGenerationService.generate("Géométrie", Subject.MATHEMATICS, "MATH"))
			.thenThrow(new SheetGenerationException(message));

		mockMvc.perform(post("/sheets").param("subject", "MATHEMATICS").param("theme", "Géométrie")
				.param("sheetType", "MATH"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/sheets/new"))
			.andExpect(flash().attribute("formError", message));

		mockMvc.perform(get("/sheets/new").flashAttrs(java.util.Map.of("formError", message)))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString(message)));
	}

	@Test
	void displaysSheetWithSourcesAndValidationAction() throws Exception {
		Sheet sheet = sampleSheet();
		when(sheetQueryService.findById(sheet.id())).thenReturn(Optional.of(sheet));

		mockMvc.perform(get("/sheets/{id}", sheet.id()))
			.andExpect(status().isOk())
			.andExpect(view().name("sheet-detail"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("À vérifier")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Géométrie plane")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("GENERAL_KNOWLEDGE")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Complément de connaissances générales")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("cours-maths.pdf")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Chapitre 2")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("https://example.test/geometry")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("2025-09-01")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Valider")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Exporter en Markdown")))
			.andExpect(content().string(org.hamcrest.Matchers.not(
				org.hamcrest.Matchers.containsString("source-reference"))));
	}

	@Test
	void displaysHistoryGeographyContent() throws Exception {
		SheetSource source = new SheetSource(
			"C1", "COURSE", "histoire.docx", "Chapitre 1", null, null, null);
		Sheet sheet = new HistoryGeographySheet(
			UUID.randomUUID(),
			Subject.HISTORY_GEOGRAPHY,
			"Guerres mondiales",
			"HISTORY_GEOGRAPHY",
			1,
			List.of(),
			List.of(
				new HistoryGeographyEvent("1939", "Début de la Seconde Guerre mondiale.", List.of("C1")),
				new HistoryGeographyEvent("1914", "Début de la Première Guerre mondiale.", List.of("C1"))),
			List.of(new HistoryGeographyCharacter("Charles de Gaulle", "Dirige la France libre.", List.of("C1"))),
			List.of(new SheetDefinition("France libre", "Organisation dirigée depuis l'extérieur.", List.of("C1"))),
			List.of(new HistoryGeographyLandmark("Paris", List.of("C1"))),
			List.of(),
			List.of(),
			List.of(source),
			SheetStatus.TO_VERIFY,
			Instant.parse("2026-11-15T10:00:00Z"));
		when(sheetQueryService.findById(sheet.id())).thenReturn(Optional.of(sheet));

		mockMvc.perform(get("/sheets/{id}", sheet.id()))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Chronologie")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("1914")))
			.andExpect(content().string(org.hamcrest.Matchers.stringContainsInOrder("1914", "1939")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Charles de Gaulle")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Notions à définir")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Repères spatiaux")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("[C1]")));
	}

	@Test
	void displaysMathFormulasAndTheirVerificationWarning() throws Exception {
		SheetSource source = new SheetSource(
			"C1", "COURSE", "maths.docx", "Chapitre 2", null, null, null);
		Sheet sheet = new MathSheet(
			UUID.randomUUID(),
			Subject.MATHEMATICS,
			"Fonctions linéaires",
			"MATH",
			1,
			List.of(),
			List.of(),
			List.of(),
			List.of(),
			List.of(new MathFormula(
				"Cosinus",
				"\\cos(\\theta) = \\frac{\\text{côté adjacent}}{\\text{hypoténuse}}",
				"Formule du cours.",
				List.of("C1"),
				true)),
			List.of(),
			List.of(),
			List.of(),
			List.of(),
			List.of(),
			List.of(source),
			SheetStatus.TO_VERIFY,
			Instant.parse("2026-11-15T10:00:00Z"));
		when(sheetQueryService.findById(sheet.id())).thenReturn(Optional.of(sheet));

		mockMvc.perform(get("/sheets/{id}", sheet.id()))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Fonctions linéaires")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString(
				"cos(θ) = côté adjacent / hypoténuse")))
			.andExpect(content().string(org.hamcrest.Matchers.not(
				org.hamcrest.Matchers.containsString("\\frac"))))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("[formule à vérifier]")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("[C1]")));
	}

	@Test
	void displaysPhysicsChemistryFormulaAndSourcedUnits() throws Exception {
		SheetSource source = new SheetSource(
			"C1", "COURSE", "physique.docx", "Chapitre 4", null, null, null);
		Sheet sheet = new PhysicsChemistrySheet(
			UUID.randomUUID(),
			Subject.PHYSICS_CHEMISTRY,
			"Vitesse",
			"PHYSICS_CHEMISTRY",
			1,
			List.of(),
			List.of(),
			List.of(),
			List.of(new PhysicsChemistryFormula(
				"Vitesse", "v = d / t", "Rapport entre distance et durée.",
				List.of(new PhysicsChemistryQuantity("d", "distance", "m", List.of("C1"))),
				List.of("C1"), true)),
			List.of(),
			List.of(),
			List.of(source),
			SheetStatus.TO_VERIFY,
			Instant.parse("2026-11-15T10:00:00Z"));
		when(sheetQueryService.findById(sheet.id())).thenReturn(Optional.of(sheet));

		mockMvc.perform(get("/sheets/{id}", sheet.id()))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Formules et équations")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("v = d / t")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("unité : m")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("[formule à vérifier]")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("[C1]")));
	}

	@Test
	void displaysLifeEarthProcessesAndObservations() throws Exception {
		SheetSource source = new SheetSource(
			"C1", "COURSE", "svt.docx", "Chapitre 5", null, null, null);
		Sheet sheet = new LifeEarthSciencesSheet(
			UUID.randomUUID(),
			Subject.LIFE_AND_EARTH_SCIENCES,
			"Cellule",
			"LIFE_EARTH_SCIENCES",
			1,
			List.of(),
			List.of(),
			List.of(new LifeEarthStructure("Noyau", "Contient l'information génétique.", List.of("C1"))),
			List.of(new LifeEarthProcess(
				"Organisation cellulaire",
				List.of(new SheetStatement("La membrane délimite la cellule.", List.of("C1"))),
				List.of("C1"))),
			List.of(new SheetStatement("Une membrane entoure le noyau.", List.of("C1"))),
			List.of(new SheetStatement("La cellule possède une organisation.", List.of("C1"))),
			List.of(),
			List.of(),
			List.of(source),
			SheetStatus.TO_VERIFY,
			Instant.parse("2026-11-15T10:00:00Z"));
		when(sheetQueryService.findById(sheet.id())).thenReturn(Optional.of(sheet));

		mockMvc.perform(get("/sheets/{id}", sheet.id()))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Structures")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Processus")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Observations")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Conclusions")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("[C1]")));
	}

	@Test
	void displaysTechnologyPurposeFunctionsAndOperatingPrinciple() throws Exception {
		SheetSource source = new SheetSource(
			"C1", "COURSE", "technologie.docx", "Chapitre 1", null, null, null);
		Sheet sheet = new TechnologySheet(
			UUID.randomUUID(),
			Subject.TECHNOLOGY,
			"Objets techniques",
			"TECHNOLOGY",
			1,
			List.of(),
			List.of(),
			new SheetStatement("Répondre à un besoin.", List.of("C1")),
			List.of(new TechnologyFunction("Détecter", "Détecter l'entrée.", List.of("C1"))),
			List.of(new TechnologyComponent("Capteur", "Détecte l'entrée.", List.of("C1"))),
			List.of(new SheetStatement("Le capteur détecte l'entrée.", List.of("C1"))),
			List.of(),
			List.of(),
			List.of(source),
			SheetStatus.TO_VERIFY,
			Instant.parse("2026-11-15T10:00:00Z"));
		when(sheetQueryService.findById(sheet.id())).thenReturn(Optional.of(sheet));

		mockMvc.perform(get("/sheets/{id}", sheet.id()))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Besoin ou but")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Fonctions")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Composants")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Principe de fonctionnement")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("[C1]")));
	}

	@Test
	void displaysDegradedSheetWithAnExplanatoryMessage() throws Exception {
		Sheet sheet = new UnavailableSheet(
			UUID.randomUUID(),
			Subject.MATHEMATICS,
			"Géométrie plane",
			"FUTURE_TYPE",
			2,
			List.of(),
			List.of(),
			List.of(),
			List.of(),
			SheetStatus.TO_VERIFY,
			Instant.parse("2026-11-15T10:00:00Z"),
			"La fiche est affichée en mode dégradé.");
		when(sheetQueryService.findById(sheet.id())).thenReturn(Optional.of(sheet));

		mockMvc.perform(get("/sheets/{id}", sheet.id()))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("FUTURE_TYPE")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString(
				"La fiche est affichée en mode dégradé.")));
	}

	@Test
	void validatesSheetAndExportsMarkdownAsDownload() throws Exception {
		Sheet sheet = sampleSheet();
		when(sheetQueryService.findById(sheet.id())).thenReturn(Optional.of(sheet));
		when(sheetMarkdownExportService.exportMarkdown(sheet.id())).thenReturn("# Géométrie plane\n");

		mockMvc.perform(post("/sheets/{id}/verify", sheet.id()))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/sheets/" + sheet.id()));
		verify(sheetVerificationService).verify(sheet.id());

		mockMvc.perform(get("/sheets/{id}/export", sheet.id()))
			.andExpect(status().isOk())
			.andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("fiche-" + sheet.id() + ".md")))
			.andExpect(content().contentType(MediaType.parseMediaType("text/markdown;charset=UTF-8")))
			.andExpect(content().string("# Géométrie plane\n"));
		verify(sheetMarkdownExportService).exportMarkdown(sheet.id());
	}

	@Test
	void generatesQuestionsOnDemandAndReportsRejectedQuestions() throws Exception {
		Sheet sheet = verifiedSampleSheet();
		var question = new MultipleChoiceQuestion(
			UUID.randomUUID(), Subject.MATHEMATICS, sheet.theme(), sheet.id(), "keyConcepts/0",
			QuestionStatus.ACTIVE, Instant.now(), "Que représente une fraction ?", List.of(
				new AnswerOption("Un quotient.", true),
				new AnswerOption("Une addition.", false),
				new AnswerOption("Une soustraction.", false)));
		when(sheetQueryService.findById(sheet.id())).thenReturn(Optional.of(sheet));
		when(questionGenerationService.generateForSheet(sheet.id())).thenReturn(new QuestionGenerationResult(
			List.of(question), List.of(new RejectedQuestion("Question ?", "Réponse non issue du cours."))));

		mockMvc.perform(post("/sheets/{id}/questions/generate", sheet.id()))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/sheets/" + sheet.id()))
			.andExpect(flash().attribute(
				"questionGenerationMessage", "Nouvelle série : 1 question(s) créée(s), 1 rejetée(s)."))
			.andExpect(flash().attribute("rejectedQuestions",
				List.of(new RejectedQuestion("Question ?", "Réponse non issue du cours."))));

		verify(questionGenerationService).generateForSheet(sheet.id());
	}

	@Test
	void displaysGeneratedQuestionsAndTheGenerateButtonForVerifiedSheets() throws Exception {
		Sheet sheet = verifiedSampleSheet();
		var question = new MultipleChoiceQuestion(
			UUID.randomUUID(), Subject.MATHEMATICS, sheet.theme(), sheet.id(), "keyConcepts/0",
			QuestionStatus.ACTIVE, Instant.now(), "Que représente une fraction ?", List.of(
				new AnswerOption("Un quotient.", true),
				new AnswerOption("Une addition.", false),
				new AnswerOption("Une soustraction.", false)));
		when(sheetQueryService.findById(sheet.id())).thenReturn(Optional.of(sheet));
		when(questionQueryService.findAvailableForSheet(sheet.id())).thenReturn(List.of(question));

		mockMvc.perform(get("/sheets/{id}", sheet.id()))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Générer une autre série")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Questions générées à partir du cours")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Un quotient.")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("bonne réponse")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("keyConcepts/0")));
	}

	@Test
	void displaysTheReasonWhenQuestionGenerationIsRejected() throws Exception {
		Sheet sheet = sampleSheet();
		when(sheetQueryService.findById(sheet.id())).thenReturn(Optional.of(sheet));
		when(questionGenerationService.generateForSheet(sheet.id()))
			.thenThrow(new QuestionGenerationException("La fiche doit être vérifiée."));

		mockMvc.perform(post("/sheets/{id}/questions/generate", sheet.id()))
			.andExpect(status().is3xxRedirection())
			.andExpect(flash().attribute("questionGenerationMessage", "La fiche doit être vérifiée."));
	}

	private static Sheet sampleSheet() {
		SheetSource courseSource = new SheetSource(
			"C1", "COURSE", "cours-maths.pdf", "Chapitre 2", null, null, null);
		SheetSource referenceSource = new SheetSource(
			"R1", "OFFICIAL_REFERENCE", "programme.pdf", "Géométrie", "Programme de mathématiques",
			"https://example.test/geometry", java.time.LocalDate.parse("2025-09-01"));
		return new GenericSheet(
			UUID.fromString("6a7dce15-8fb2-4c64-b9f0-d20c470e32d4"),
			Subject.MATHEMATICS,
			"Géométrie plane",
			"GENERIC",
			1,
			List.of(new SheetStatement("Les angles d'un triangle ont une somme de 180°.", List.of("C1"))),
			List.of(new SheetDefinition("Triangle", "Polygone à trois côtés.", List.of("C1"))),
			List.of(),
			List.of(new SheetGeneralKnowledge(
				"Un triangle peut aussi être classé selon ses côtés.", SheetKnowledgeOrigin.GENERAL_KNOWLEDGE)),
			List.of(),
			List.of(courseSource, referenceSource),
			SheetStatus.TO_VERIFY,
			Instant.parse("2026-11-15T10:00:00Z"));
	}

	private static Sheet verifiedSampleSheet() {
		GenericSheet sheet = (GenericSheet) sampleSheet();
		return new GenericSheet(
			sheet.id(), sheet.subject(), sheet.theme(), sheet.sheetType(), sheet.schemaVersion(),
			sheet.keyConcepts(), sheet.definitions(), sheet.landmarks(), sheet.generalKnowledge(),
			sheet.limitations(), sheet.sources(), SheetStatus.VERIFIED, sheet.generatedAt());
	}

}
