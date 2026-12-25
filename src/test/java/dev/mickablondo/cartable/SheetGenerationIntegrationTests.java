package dev.mickablondo.cartable;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.nio.charset.StandardCharsets;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyCharacter;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyEvent;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyLandmark;
import dev.mickablondo.cartable.sheet.model.HistoryGeographySheet;
import dev.mickablondo.cartable.sheet.model.french.FrenchExample;
import dev.mickablondo.cartable.sheet.model.FrenchGrammarSheet;
import dev.mickablondo.cartable.sheet.model.FrenchMethodSheet;
import dev.mickablondo.cartable.sheet.model.french.FrenchMethodStep;
import dev.mickablondo.cartable.sheet.model.french.FrenchWorkCharacter;
import dev.mickablondo.cartable.sheet.model.french.FrenchWorkQuote;
import dev.mickablondo.cartable.sheet.model.FrenchWorkSheet;
import dev.mickablondo.cartable.sheet.model.life.LifeEarthProcess;
import dev.mickablondo.cartable.sheet.model.LifeEarthSciencesSheet;
import dev.mickablondo.cartable.sheet.model.life.LifeEarthStructure;
import dev.mickablondo.cartable.sheet.model.math.MathCommonError;
import dev.mickablondo.cartable.sheet.model.math.MathExample;
import dev.mickablondo.cartable.sheet.model.math.MathFormula;
import dev.mickablondo.cartable.sheet.model.math.MathMethod;
import dev.mickablondo.cartable.sheet.model.math.MathProperty;
import dev.mickablondo.cartable.sheet.model.MathSheet;
import dev.mickablondo.cartable.sheet.model.math.MathTheorem;
import dev.mickablondo.cartable.sheet.model.physics.PhysicsChemistryFormula;
import dev.mickablondo.cartable.sheet.model.physics.PhysicsChemistryQuantity;
import dev.mickablondo.cartable.sheet.model.PhysicsChemistrySheet;
import dev.mickablondo.cartable.sheet.model.Sheet;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import dev.mickablondo.cartable.sheet.model.SheetSummary;
import dev.mickablondo.cartable.sheet.internal.model.generic.SheetCourseContent;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.event.SheetGenerated;
import dev.mickablondo.cartable.sheet.api.SheetGenerationService;
import dev.mickablondo.cartable.sheet.api.SheetGenerationException;
import dev.mickablondo.cartable.sheet.model.SheetKnowledgeOrigin;
import dev.mickablondo.cartable.sheet.api.SheetMarkdownExportService;
import dev.mickablondo.cartable.sheet.api.SheetQueryService;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.api.SheetVerificationService;
import dev.mickablondo.cartable.sheet.event.SheetVerified;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyComponent;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyFunction;
import dev.mickablondo.cartable.sheet.model.TechnologySheet;
import dev.mickablondo.cartable.sheet.model.UnavailableSheet;
import dev.mickablondo.cartable.sheet.internal.model.generic.SheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.common.KnowledgeOnlySheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.history.HistoryGeographyCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.history.HistoryGeographySheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchGrammarCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchGrammarSheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchMethodCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchMethodSheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchWorkCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchWorkSheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.math.MathCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.math.MathFormulaDraft;
import dev.mickablondo.cartable.sheet.internal.model.math.MathSheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.common.SheetGeneralKnowledgeDraft;
import dev.mickablondo.cartable.sheet.internal.model.life.LifeEarthCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.life.LifeEarthSheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.physics.PhysicsChemistryCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.physics.PhysicsChemistryFormulaDraft;
import dev.mickablondo.cartable.sheet.internal.model.physics.PhysicsChemistrySheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.technology.TechnologyCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.technology.TechnologySheetDraft;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.PromptSystemSpec;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.context.TestPropertySource;
import tools.jackson.core.exc.StreamReadException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetKnowledgeOrigin;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

@Import({ TestcontainersConfiguration.class, SheetGenerationIntegrationTests.FakeGenerationConfiguration.class })
@RecordApplicationEvents
@SpringBootTest
@TestPropertySource(properties = "cartable.ai.require-local-models=false")
class SheetGenerationIntegrationTests {

	@Autowired
	private SheetGenerationService sheetGenerationService;

	@Autowired
	private SheetVerificationService sheetVerificationService;

	@Autowired
	private SheetMarkdownExportService sheetMarkdownExportService;

	@Autowired
	private SheetQueryService sheetQueryService;

	@Autowired
	private ChatClient chatClient;

	@Autowired
	private VectorStore vectorStore;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private ApplicationEvents applicationEvents;

	private final List<String> suppliedPrompts = new ArrayList<>();

	@Value("classpath:prompts/sheet-generation-common.st")
	private Resource commonPrompt;

	@Value("classpath:prompts/sheet-generation-generic.st")
	private Resource genericPrompt;

	@Value("classpath:prompts/sheet-generation-history-geography.st")
	private Resource historyGeographyPrompt;

	@Value("classpath:prompts/sheet-generation-math.st")
	private Resource mathPrompt;

	@Value("classpath:prompts/sheet-generation-french-grammar.st")
	private Resource frenchGrammarPrompt;

	@Value("classpath:prompts/sheet-generation-french-work.st")
	private Resource frenchWorkPrompt;

	@Value("classpath:prompts/sheet-generation-french-method.st")
	private Resource frenchMethodPrompt;

	@BeforeEach
	void setUp() {
		jdbcTemplate.update("DELETE FROM sheet");
		jdbcTemplate.update("DELETE FROM vector_store");
		suppliedPrompts.clear();
		clearInvocations(chatClient);
		vectorStore.add(List.of(
			Document.builder()
				.text("Les objets techniques répondent à un besoin. Le système est composé d'un capteur et d'un moteur. "
					+ "Le capteur détecte l'entrée. Le moteur produit le mouvement.")
				.metadata(Map.of(
					"origin", "COURSE",
					"subject", Subject.TECHNOLOGY.name(),
					"level", "3ème",
					"chapter", "Chapitre 1 - Objets techniques",
					"sourceFile", "technologie.docx"))
				.build(),
			Document.builder()
				.text("Le programme étudie les objets techniques.")
				.metadata(Map.of(
					"origin", "OFFICIAL_REFERENCE",
					"subject", Subject.TECHNOLOGY.name(),
					"title", "Programme de technologie",
					"sourceUrl", "https://example.test/technology",
					"sourceFile", "programme.pdf",
					"chapter", "Objets techniques",
					"publicationDate", "2025-09-01"))
				.build(),
			Document.builder()
				.text("La Première Guerre mondiale commence en 1914. La Seconde Guerre mondiale débute en 1939. "
					+ "Charles de Gaulle dirige la France libre. Paris est la capitale de la France.")
				.metadata(Map.of(
					"origin", "COURSE",
					"subject", Subject.HISTORY_GEOGRAPHY.name(),
					"level", "3ème",
					"chapter", "Chapitre 1 - Guerres mondiales",
					"sourceFile", "histoire.docx"))
				.build(),
			Document.builder()
				.text("Définition : une fonction linéaire est de la forme y=ax. "
					+ "Propriété : l'image de 3 par la fonction est 6. "
					+ "Théorème : si deux angles sont alternes-internes et les droites parallèles, alors ils sont égaux. "
					+ "Formule à recopier [formule à vérifier] y=2x. "
					+ "Exemple du cours : pour x=3, y=6. "
					+ "Méthode : remplacer x par la valeur, puis calculer. "
					+ "Erreur fréquente : oublier les parenthèses.")
				.metadata(Map.of(
					"origin", "COURSE",
					"subject", Subject.MATHEMATICS.name(),
					"level", "3ème",
					"chapter", "Chapitre 2 - Fonctions",
					"sourceFile", "maths.docx"))
				.build(),
			Document.builder()
				.text("Ce récit contient une description. Le verbe s'accorde avec le sujet. Les oiseaux chantent. "
					+ "Dans une dictée, on relit les accords. Le commentaire comporte une introduction, "
					+ "des axes et une conclusion. La rédaction commence par un brouillon. "
					+ "La nuit tombe doucement sur la ville. Le narrateur utilise une métaphore. "
					+ String.join(" ", java.util.Collections.nCopies(31, "mot")))
				.metadata(Map.of(
					"origin", "COURSE",
					"subject", Subject.FRENCH.name(),
					"level", "3ème",
					"chapter", "Chapitre 3 - Grammaire et écriture",
					"sourceFile", "francais.docx"))
				.build(),
			Document.builder()
				.text("La vitesse est le quotient de la distance parcourue par la durée du trajet : "
					+ "v = d / t [formule à vérifier]. La distance d s'exprime en mètre (m) et la durée t "
					+ "en seconde (s). Voir le schéma de l'expérience.")
				.metadata(Map.of(
					"origin", "COURSE",
					"subject", Subject.PHYSICS_CHEMISTRY.name(),
					"level", "3ème",
					"chapter", "Chapitre 4 - Vitesse",
					"sourceFile", "physique.docx"))
				.build(),
			Document.builder()
				.text("La cellule possède une membrane et un noyau. La membrane délimite la cellule. "
					+ "Le noyau contient l'information génétique. L'observation montre une membrane autour "
					+ "du noyau. On en conclut que la cellule possède une organisation.")
				.metadata(Map.of(
					"origin", "COURSE",
					"subject", Subject.LIFE_AND_EARTH_SCIENCES.name(),
					"level", "3ème",
					"chapter", "Chapitre 5 - Cellule",
					"sourceFile", "svt.docx"))
				.build()));
	}

	@Test
	void generatesAndStoresSheetWithCitationsAndPublishesEvent() {
		fixChatClientResponse(new SheetDraft(
			"Objets techniques",
			new SheetCourseContent(
				List.of(new SheetStatement("Ils répondent à un besoin.", List.of("C1"))),
				List.of(new SheetDefinition("Objet technique", "Objet conçu pour répondre à un besoin.", List.of("R1"))),
				List.of()),
			List.of(new SheetGeneralKnowledgeDraft("Un objet peut aussi être évalué selon son impact.", List.of())),
			List.of()));

		Sheet sheet = sheetGenerationService.generate("Objets techniques", Subject.TECHNOLOGY);

		assertEquals(Subject.TECHNOLOGY, sheet.subject());
		assertEquals("Objets techniques", sheet.theme());
		assertEquals("TO_VERIFY", sheet.status().name());
		assertEquals(2, sheet.sources().size());
		assertEquals(SheetKnowledgeOrigin.GENERAL_KNOWLEDGE, sheet.generalKnowledge().getFirst().origin());
		assertEquals("technologie.docx", sheet.sources().getFirst().sourceFile());
		assertEquals("https://example.test/technology", sheet.sources().get(1).sourceUrl());
		assertEquals(1, jdbcTemplate.queryForObject("SELECT count(*) FROM sheet WHERE id = ?", Integer.class, sheet.id()));

		Map<String, Object> stored = jdbcTemplate.queryForMap("""
			SELECT subject, status, sheet_type, schema_version,
			       variant_data -> 'definitions' -> 0 ->> 'term' AS variant_definition,
			       key_concepts -> 0 -> 'sourceIds' ->> 0 AS concept_source,
			       definitions -> 0 -> 'sourceIds' ->> 0 AS definition_source,
			       general_knowledge -> 0 ->> 'origin' AS general_origin,
			       general_knowledge -> 0 -> 'sourceIds' AS general_sources,
			       jsonb_array_length(sources) AS source_count
			FROM sheet
			WHERE id = ?
			""", sheet.id());
		assertEquals("TECHNOLOGY", stored.get("subject"));
		assertEquals("TO_VERIFY", stored.get("status"));
		assertEquals("GENERIC", stored.get("sheet_type"));
		assertEquals(1, stored.get("schema_version"));
		assertEquals("Objet technique", stored.get("variant_definition"));
		assertEquals("C1", stored.get("concept_source"));
		assertEquals("R1", stored.get("definition_source"));
		assertEquals("GENERAL_KNOWLEDGE", stored.get("general_origin"));
		assertNull(stored.get("general_sources"));
		assertEquals(2, stored.get("source_count"));
		assertEquals(1, applicationEvents.stream(SheetGenerated.class)
			.filter(event -> event.sheetId().equals(sheet.id()))
			.count());
	}

	@Test
	void refusesSheetWithoutCitedSources() {
		fixChatClientResponse(new SheetDraft(
			"Objets techniques",
			new SheetCourseContent(
				List.of(new SheetStatement("Ils répondent à un besoin.", List.of())),
				List.of(),
				List.of()),
			List.of(),
			List.of("Le référentiel ne précise pas davantage ce thème.")));

		assertThrows(IllegalStateException.class,
			() -> sheetGenerationService.generate("Objets techniques", Subject.TECHNOLOGY));

		assertEquals(0, jdbcTemplate.queryForObject("SELECT count(*) FROM sheet", Integer.class));
		assertEquals(0, applicationEvents.stream(SheetGenerated.class).count());
	}

	@Test
	void refusesCourseContentWithUnknownSourceId() {
		fixChatClientResponse(new SheetDraft(
			"Objets techniques",
			new SheetCourseContent(
				List.of(new SheetStatement("Un fait non étayé.", List.of("C99"))),
				List.of(),
				List.of()),
			List.of(),
			List.of()));

		assertThrows(IllegalStateException.class,
			() -> sheetGenerationService.generate("Objets techniques", Subject.TECHNOLOGY));
		assertEquals(0, jdbcTemplate.queryForObject("SELECT count(*) FROM sheet", Integer.class));
	}

	@Test
	void ignoresSourceIdsOnGeneralKnowledge() {
		fixChatClientResponse(new SheetDraft(
			"Objets techniques",
			new SheetCourseContent(
				List.of(new SheetStatement("Ils répondent à un besoin.", List.of("C1"))),
				List.of(),
				List.of()),
			List.of(new SheetGeneralKnowledgeDraft("Un complément.", List.of("C1"))),
			List.of()));

		Sheet sheet = sheetGenerationService.generate("Objets techniques", Subject.TECHNOLOGY);

		assertEquals(1, sheet.generalKnowledge().size());
		assertEquals(1, sheet.sources().size());
		assertEquals(1, jdbcTemplate.queryForObject("SELECT count(*) FROM sheet", Integer.class));
	}

	@Test
	void generatesHistoryGeographySheetWithValidatedCitationsAndCodeSortedChronology() throws Exception {
		fixHistoryGeographyChatClientResponse(validHistoryGeographyDraft());

		HistoryGeographySheet sheet = (HistoryGeographySheet) sheetGenerationService.generate(
			"Guerres mondiales", Subject.HISTORY_GEOGRAPHY, "HISTORY_GEOGRAPHY");

		assertEquals(List.of("1914", "1939"), sheet.chronology().stream()
			.map(HistoryGeographyEvent::date)
			.toList());
		assertEquals("Charles de Gaulle", sheet.characters().getFirst().name());
		assertEquals("Paris", sheet.spatialLandmarks().getFirst().place());
		assertEquals("TO_VERIFY", sheet.status().name());
		assertEquals("HISTORY_GEOGRAPHY", sheet.sheetType());
		assertTrue(suppliedPrompts.getFirst().contains("Recopie chaque date exactement"));
		assertTrue(suppliedPrompts.getFirst().contains("Recopie chaque nom propre exactement"));

		Map<String, Object> stored = jdbcTemplate.queryForMap("""
			SELECT sheet_type, schema_version,
			       variant_data -> 'chronology' -> 0 ->> 'date' AS first_date,
			       variant_data -> 'characters' -> 0 ->> 'name' AS first_character,
			       variant_data -> 'spatialLandmarks' -> 0 ->> 'place' AS first_place
			FROM sheet
			WHERE id = ?
			""", sheet.id());
		assertEquals("HISTORY_GEOGRAPHY", stored.get("sheet_type"));
		assertEquals(1, stored.get("schema_version"));
		assertEquals("1914", stored.get("first_date"));
		assertEquals("Charles de Gaulle", stored.get("first_character"));
		assertEquals("Paris", stored.get("first_place"));

		String markdown = sheetMarkdownExportService.exportMarkdown(sheet.id());
		assertTrue(markdown.contains("### Chronologie"));
		assertTrue(markdown.contains("- **1914** — Début de la Première Guerre mondiale. [C1]"));
		assertTrue(markdown.indexOf("**1914**") < markdown.indexOf("**1939**"));
		assertTrue(markdown.contains("### Personnages"));
		assertTrue(markdown.contains("Charles de Gaulle"));
		assertTrue(markdown.contains("### Notions à définir"));
		assertTrue(markdown.contains("### Repères spatiaux"));
		assertTrue(markdown.contains("Complément de connaissances générales — à vérifier"));
		assertTrue(markdown.contains("histoire.docx"));
	}

	@Test
	void refusesHistoryGeographyEventWhenDateIsAbsentFromCitedPassages() {
		HistoryGeographySheetDraft draft = validHistoryGeographyDraft();
		HistoryGeographyCourseContent content = new HistoryGeographyCourseContent(
			draft.courseContent().keyConcepts(),
			List.of(new HistoryGeographyEvent("1945", "Fin de la guerre.", List.of("C1"))),
			draft.courseContent().characters(),
			draft.courseContent().definitions(),
			draft.courseContent().spatialLandmarks());
		fixHistoryGeographyChatClientResponse(new HistoryGeographySheetDraft(
			draft.theme(), content, draft.generalKnowledge(), draft.limitations()));

		IllegalStateException exception = assertThrows(IllegalStateException.class,
			() -> sheetGenerationService.generate(
				"Guerres mondiales", Subject.HISTORY_GEOGRAPHY, "HISTORY_GEOGRAPHY"));

		assertTrue(exception.getMessage().contains("la date « 1945 »"));
		assertEquals(0, jdbcTemplate.queryForObject("SELECT count(*) FROM sheet", Integer.class));
		assertEquals(0, applicationEvents.stream(SheetGenerated.class).count());
	}

	@Test
	void generatesMathSheetAndPropagatesImageFormulaWarning() {
		fixMathChatClientResponse(validMathDraft());

		MathSheet sheet = (MathSheet) sheetGenerationService.generate(
			"Fonctions linéaires", Subject.MATHEMATICS, "MATH");

		assertEquals("MATH", sheet.sheetType());
		assertTrue(sheet.formulas().getFirst().requiresVerification());
		assertTrue(sheet.limitations().stream().anyMatch(value -> value.contains("[formule à vérifier]")));
		assertTrue(suppliedPrompts.getFirst().contains("Écris chaque formule en LaTeX"));
		assertTrue(suppliedPrompts.getFirst().contains("N'invente aucun exemple, nombre, calcul, résultat ni contexte"));
		assertTrue(suppliedPrompts.getFirst().contains("n'insère aucun saut de ligne brut dans une chaîne JSON"));
		assertTrue(suppliedPrompts.getFirst().contains("Si tu ne peux pas justifier un élément, omets-le"));

		Map<String, Object> stored = jdbcTemplate.queryForMap("""
			SELECT sheet_type, variant_data -> 'formulas' -> 0 ->> 'latex' AS formula,
			       variant_data -> 'formulas' -> 0 ->> 'requiresVerification' AS requires_verification,
			       variant_data -> 'examples' -> 0 ->> 'text' AS example,
			       limitations -> 0 AS warning
			FROM sheet
			WHERE id = ?
			""", sheet.id());
		assertEquals("MATH", stored.get("sheet_type"));
		assertEquals("\\(y=2x\\)", stored.get("formula"));
		assertEquals("true", stored.get("requires_verification"));
		assertEquals("Exemple du cours : pour x=3, y=6.", stored.get("example"));
		assertTrue(stored.get("warning").toString().contains("[formule à vérifier]"));

		String markdown = sheetMarkdownExportService.exportMarkdown(sheet.id());
		assertTrue(markdown.contains("y=2x [formule à vérifier]"));
		assertTrue(markdown.contains("Exemple du cours : pour x=3, y=6. [C1]"));
		assertTrue(markdown.contains("### Méthodes"));
		assertTrue(markdown.contains("### Théorèmes"));
		assertTrue(markdown.contains("### Erreurs fréquentes"));
	}

	@Test
	void refusesMathFormulaWithoutSource() {
		MathSheetDraft draft = validMathDraft();
		MathCourseContent content = new MathCourseContent(
			draft.courseContent().keyConcepts(),
			draft.courseContent().definitions(),
			draft.courseContent().properties(),
			draft.courseContent().theorems(),
			List.of(new MathFormulaDraft("Fonction linéaire", "\\(y=2x\\)", "Relation.", List.of())),
			draft.courseContent().methods(),
			draft.courseContent().commonErrors(),
			draft.courseContent().examples());
		fixMathChatClientResponse(new MathSheetDraft(
			draft.theme(), content, draft.generalKnowledge(), draft.limitations()));

		assertThrows(SheetGenerationException.class,
			() -> sheetGenerationService.generate("Fonctions linéaires", Subject.MATHEMATICS, "MATH"));
		assertEquals(0, jdbcTemplate.queryForObject("SELECT count(*) FROM sheet", Integer.class));
	}

	@Test
	void reportsMalformedMathResponseAsGenerationFailure() {
		fixMathChatClientFailure(new StreamReadException("JSON invalide"));

		SheetGenerationException exception = assertThrows(SheetGenerationException.class,
			() -> sheetGenerationService.generate("Fonctions linéaires", Subject.MATHEMATICS, "MATH"));

		assertTrue(exception.getMessage().contains("réponse structurée invalide"));
		assertEquals(0, jdbcTemplate.queryForObject("SELECT count(*) FROM sheet", Integer.class));
	}

	@Test
	void refusesMathGeneralKnowledgeFormulaWithoutVerificationWarning() {
		MathSheetDraft draft = validMathDraft();
		fixMathChatClientResponse(new MathSheetDraft(
			draft.theme(),
			draft.courseContent(),
			List.of(new SheetGeneralKnowledgeDraft("Une autre formule : $y=mx+b$.", List.of())),
			draft.limitations()));

		SheetGenerationException exception = assertThrows(SheetGenerationException.class,
			() -> sheetGenerationService.generate("Fonctions linéaires", Subject.MATHEMATICS, "MATH"));

		assertTrue(exception.getMessage().contains("toute formule du complément"));
		assertEquals(0, jdbcTemplate.queryForObject("SELECT count(*) FROM sheet", Integer.class));
	}

	@Test
	void omitsMathExampleNotCopiedFromCourseWithoutRejectingTheSheet() {
		MathSheetDraft draft = validMathDraft();
		MathCourseContent content = new MathCourseContent(
			draft.courseContent().keyConcepts(),
			draft.courseContent().definitions(),
			draft.courseContent().properties(),
			draft.courseContent().theorems(),
			draft.courseContent().formulas(),
			draft.courseContent().methods(),
			draft.courseContent().commonErrors(),
			List.of(new MathExample("Exemple inventé : pour x=8, y=16.", List.of("C1"))));
		fixMathChatClientResponse(new MathSheetDraft(
			draft.theme(), content, draft.generalKnowledge(), draft.limitations()));

		MathSheet sheet = (MathSheet) sheetGenerationService.generate(
			"Fonctions linéaires", Subject.MATHEMATICS, "MATH");

		assertTrue(sheet.examples().isEmpty());
		assertTrue(sheet.limitations().stream().anyMatch(value -> value.contains("exemples proposés")
			&& value.contains("ont été omis")));
		assertFalse(sheet.sources().isEmpty());
		assertEquals(1, jdbcTemplate.queryForObject("SELECT count(*) FROM sheet", Integer.class));
	}

	@Test
	void generatesPhysicsChemistrySheetWithVerbatimFormulaAndUnits() {
		fixPhysicsChemistryChatClientResponse(validPhysicsChemistryDraft());

		PhysicsChemistrySheet sheet = (PhysicsChemistrySheet) sheetGenerationService.generate(
			"Vitesse", Subject.PHYSICS_CHEMISTRY, "PHYSICS_CHEMISTRY");

		assertEquals("PHYSICS_CHEMISTRY", sheet.sheetType());
		assertEquals("v = d / t", sheet.formulasAndEquations().getFirst().expression());
		assertTrue(sheet.formulasAndEquations().getFirst().requiresVerification());
		assertEquals("m", sheet.formulasAndEquations().getFirst().quantities().getFirst().unit());
		assertTrue(sheet.limitations().stream().anyMatch(value -> value.contains("schéma")));
		assertTrue(sheet.limitations().stream().anyMatch(value -> value.contains("[formule à vérifier]")));
		assertTrue(suppliedPrompts.getFirst().contains("Reproduis l'expression exactement"));
		assertTrue(suppliedPrompts.getFirst().contains("Ne décris ni ne reconstitue un schéma"));
		assertTrue(suppliedPrompts.getFirst().contains("Aucun exemple chiffré n'est demandé"));
		assertInstanceOf(PhysicsChemistrySheet.class, sheetQueryService.findById(sheet.id()).orElseThrow());

		String markdown = sheetMarkdownExportService.exportMarkdown(sheet.id());
		assertTrue(markdown.contains("### Formules et équations"));
		assertTrue(markdown.contains("v = d / t [formule à vérifier]"));
		assertTrue(markdown.contains("unité : m [C1]"));
		assertTrue(markdown.contains("lecture n'est pas prise en charge"));
	}

	@Test
	void refusesPhysicsFormulaThatWasNotCopiedFromCourse() {
		PhysicsChemistrySheetDraft draft = validPhysicsChemistryDraft();
		PhysicsChemistryCourseContent content = new PhysicsChemistryCourseContent(
			draft.courseContent().keyConcepts(),
			draft.courseContent().definitions(),
			draft.courseContent().laws(),
			List.of(new PhysicsChemistryFormulaDraft(
				"Vitesse", "v = d + t", "Formule du cours.", List.of(), List.of("C1"))));
		fixPhysicsChemistryChatClientResponse(new PhysicsChemistrySheetDraft(
			draft.theme(), content, draft.generalKnowledge(), draft.limitations()));

		assertThrows(IllegalStateException.class,
			() -> sheetGenerationService.generate("Vitesse", Subject.PHYSICS_CHEMISTRY, "PHYSICS_CHEMISTRY"));
		assertEquals(0, jdbcTemplate.queryForObject("SELECT count(*) FROM sheet", Integer.class));
	}

	@Test
	void refusesPhysicsUnitThatWasNotCopiedFromCourse() {
		PhysicsChemistrySheetDraft draft = validPhysicsChemistryDraft();
		PhysicsChemistryFormulaDraft formula = draft.courseContent().formulasAndEquations().getFirst();
		PhysicsChemistryCourseContent content = new PhysicsChemistryCourseContent(
			draft.courseContent().keyConcepts(),
			draft.courseContent().definitions(),
			draft.courseContent().laws(),
			List.of(new PhysicsChemistryFormulaDraft(
				formula.name(),
				formula.expression(),
				formula.explanation(),
				List.of(
					new PhysicsChemistryQuantity("d", "distance", "km", List.of("C1")),
					formula.quantities().get(1)),
				formula.sourceIds())));
		fixPhysicsChemistryChatClientResponse(new PhysicsChemistrySheetDraft(
			draft.theme(), content, draft.generalKnowledge(), draft.limitations()));

		IllegalStateException exception = assertThrows(IllegalStateException.class,
			() -> sheetGenerationService.generate("Vitesse", Subject.PHYSICS_CHEMISTRY, "PHYSICS_CHEMISTRY"));

		assertTrue(exception.getMessage().contains("l'unité doit être recopiée"));
		assertEquals(0, jdbcTemplate.queryForObject("SELECT count(*) FROM sheet", Integer.class));
	}

	@Test
	void generatesLifeEarthSciencesSheetWithSourcedProcessesObservationsAndConclusions() {
		fixLifeEarthChatClientResponse(validLifeEarthDraft());

		LifeEarthSciencesSheet sheet = (LifeEarthSciencesSheet) sheetGenerationService.generate(
			"Cellule", Subject.LIFE_AND_EARTH_SCIENCES, "LIFE_EARTH_SCIENCES");

		assertEquals("LIFE_EARTH_SCIENCES", sheet.sheetType());
		assertEquals("Noyau", sheet.structures().getFirst().name());
		assertEquals(1, sheet.processes().getFirst().steps().size());
		assertEquals(List.of("C1"), sheet.observations().getFirst().sourceIds());
		assertInstanceOf(LifeEarthSciencesSheet.class, sheetQueryService.findById(sheet.id()).orElseThrow());
		String markdown = sheetMarkdownExportService.exportMarkdown(sheet.id());
		assertTrue(markdown.contains("### Structures"));
		assertTrue(markdown.contains("### Processus"));
		assertTrue(markdown.contains("1. La membrane délimite la cellule. [C1]"));
		assertTrue(markdown.contains("### Observations"));
		assertTrue(markdown.contains("### Conclusions"));
		assertTrue(suppliedPrompts.getFirst().contains("Ne transforme pas une hypothèse en observation"));
	}

	@Test
	void generatesTechnologySheetWithSourcedPurposeFunctionsAndOperatingPrinciple() {
		fixTechnologyChatClientResponse(validTechnologyDraft());

		TechnologySheet sheet = (TechnologySheet) sheetGenerationService.generate(
			"Objets techniques", Subject.TECHNOLOGY, "TECHNOLOGY");

		assertEquals("TECHNOLOGY", sheet.sheetType());
		assertEquals("Répondre à un besoin.", sheet.purpose().text());
		assertEquals("Capteur", sheet.components().getFirst().name());
		assertInstanceOf(TechnologySheet.class, sheetQueryService.findById(sheet.id()).orElseThrow());
		String markdown = sheetMarkdownExportService.exportMarkdown(sheet.id());
		assertTrue(markdown.contains("### Besoin ou but"));
		assertTrue(markdown.contains("### Fonctions"));
		assertTrue(markdown.contains("### Composants"));
		assertTrue(markdown.contains("### Principe de fonctionnement"));
		assertTrue(markdown.contains("1. Le capteur détecte l'entrée. [C1]"));
		assertTrue(suppliedPrompts.getFirst().contains("N'ajoute aucune étape absente des passages"));
	}

	@Test
	void generatesModelOnlySheetWhenNoCoursePassageIsFoundEvenIfReferenceExists() {
		jdbcTemplate.update("DELETE FROM vector_store");
		vectorStore.add(List.of(Document.builder()
			.text("Le programme étudie les objets techniques.")
			.metadata(Map.of(
				"origin", "OFFICIAL_REFERENCE",
				"subject", Subject.TECHNOLOGY.name(),
				"title", "Programme de technologie",
				"sourceUrl", "https://example.test/technology",
				"sourceFile", "programme.pdf",
				"chapter", "Objets techniques",
				"publicationDate", "2025-09-01"))
			.build()));

		fixStructuredChatClientResponse(KnowledgeOnlySheetDraft.class, new KnowledgeOnlySheetDraft(
			"Objets techniques",
			List.of(
				new SheetGeneralKnowledgeDraft("Notion — Un objet technique est conçu pour répondre à un besoin.", List.of()),
				new SheetGeneralKnowledgeDraft("Explication — Son usage est choisi en fonction du service attendu.", List.of()),
				new SheetGeneralKnowledgeDraft("Méthode — Repérer le besoin, puis identifier la fonction qui y répond.", List.of()),
				new SheetGeneralKnowledgeDraft("Exemple — Un objet de transport permet de déplacer une personne ou une charge.", List.of()),
				new SheetGeneralKnowledgeDraft("Erreur fréquente — Ne pas confondre le besoin et la solution technique.", List.of())),
			List.of()));

		Sheet sheet = sheetGenerationService.generate("Objets techniques", Subject.TECHNOLOGY);

		assertEquals("TO_VERIFY", sheet.status().name());
		assertTrue(sheet.sources().isEmpty());
		assertEquals(SheetKnowledgeOrigin.GENERAL_KNOWLEDGE, sheet.generalKnowledge().getFirst().origin());
		assertTrue(sheet.limitations().stream().anyMatch(value -> value.contains("Aucun passage de cours pertinent")));
		assertTrue(suppliedPrompts.getFirst().contains("connaissances générales"));
		assertTrue(suppliedPrompts.getFirst().contains("Le thème demandé est"));
		assertEquals(0, jdbcTemplate.queryForObject("SELECT jsonb_array_length(sources) FROM sheet WHERE id = ?",
			Integer.class, sheet.id()));

		String markdown = sheetMarkdownExportService.exportMarkdown(sheet.id());
		assertTrue(markdown.contains("Connaissances générales générées par le modèle"));
		assertFalse(markdown.contains("## Sources"));
		assertTrue(markdown.contains("/sheets/" + sheet.id() + "/diagram.svg"));
		assertFalse(markdown.contains("[R1]"));
	}

	@Test
	void generatesPythagorasMathSheetWithoutUnrelatedTrigonometryCourse() {
		jdbcTemplate.update("DELETE FROM vector_store");
		vectorStore.add(List.of(Document.builder()
			.text("Le cosinus, le sinus et la tangente servent à calculer des longueurs dans un triangle rectangle.")
			.metadata(Map.of(
				"origin", "COURSE",
				"subject", Subject.MATHEMATICS.name(),
				"level", "3ème",
				"chapter", "Trigonométrie",
				"sourceFile", "maths.docx"))
			.build()));
		fixStructuredChatClientResponse(
			KnowledgeOnlySheetDraft.class, pythagorasKnowledgeOnlyDraft("Théorème de Pythagore"));

		Sheet generatedSheet = sheetGenerationService.generate(
			"Théorème de Pythagore", Subject.MATHEMATICS, "MATH");
		Sheet reloadedSheet = sheetQueryService.findById(generatedSheet.id()).orElseThrow();

		assertEquals("MATH", generatedSheet.sheetType());
		assertEquals("TO_VERIFY", generatedSheet.status().name());
		assertTrue(generatedSheet.sources().isEmpty());
		assertInstanceOf(MathSheet.class, reloadedSheet);
		assertEquals("MATH", reloadedSheet.sheetType());
		String markdown = sheetMarkdownExportService.exportMarkdown(generatedSheet.id());
		assertEquals(6, reloadedSheet.generalKnowledge().size());
		assertTrue(markdown.contains("Démonstration"));
		assertTrue(markdown.contains("3 cm"));
		assertTrue(markdown.contains(
			"![Carte des notions de la fiche](/sheets/" + generatedSheet.id() + "/diagram.svg)"));
		assertFalse(markdown.contains("cosinus"));
	}

	@Test
	void generatesModelOnlyMathSheetWhenModelReturnsNoCourseContent() {
		fixMathChatClient(call -> {
			when(call.entity(MathSheetDraft.class)).thenReturn(new MathSheetDraft(
				"Fonctions linéaires",
				new MathCourseContent(
					List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of()),
				List.of(), List.of()));
			when(call.entity(KnowledgeOnlySheetDraft.class))
				.thenReturn(linearFunctionsKnowledgeOnlyDraft());
		});

		Sheet generatedSheet = sheetGenerationService.generate(
			"Fonctions linéaires", Subject.MATHEMATICS, "MATH");
		Sheet reloadedSheet = sheetQueryService.findById(generatedSheet.id()).orElseThrow();

		assertEquals("MATH", generatedSheet.sheetType());
		assertTrue(generatedSheet.sources().isEmpty());
		assertInstanceOf(MathSheet.class, reloadedSheet);
		assertEquals(6, reloadedSheet.generalKnowledge().size());
		assertEquals(2, suppliedPrompts.size());
		assertTrue(suppliedPrompts.get(1).contains("exemple chiffré"));
	}

	@Test
	void discardsCourseContentWhenTheModelChangesTheRequestedTheme() {
		jdbcTemplate.update("DELETE FROM vector_store");
		vectorStore.add(List.of(Document.builder()
			.text("Le théorème de Pythagore et les fonctions trigonométriques utilisent des triangles rectangles.")
			.metadata(Map.of(
				"origin", "COURSE",
				"subject", Subject.MATHEMATICS.name(),
				"level", "3ème",
				"chapter", "Trigonométrie",
				"sourceFile", "maths.docx"))
			.build()));
		fixMathChatClient(call -> {
			when(call.entity(MathSheetDraft.class)).thenReturn(new MathSheetDraft(
				"Trigonométrie",
				new MathCourseContent(
					List.of(new SheetStatement("Une relation trigonométrique.", List.of("C1"))),
					List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of()),
				List.of(new SheetGeneralKnowledgeDraft("Pythagore concerne les triangles rectangles.", List.of())),
				List.of()));
			when(call.entity(KnowledgeOnlySheetDraft.class)).thenReturn(new KnowledgeOnlySheetDraft(
				"Pythagore",
				pythagorasKnowledgeOnlyDraft("Pythagore").generalKnowledge(),
				List.of()));
		});

		Sheet sheet = sheetGenerationService.generate("Pythagore", Subject.MATHEMATICS, "MATH");
		String markdown = sheetMarkdownExportService.exportMarkdown(sheet.id());

		assertEquals("Pythagore", sheet.theme());
		assertEquals("MATH", sheet.sheetType());
		assertTrue(sheet.sources().isEmpty());
		assertTrue(markdown.contains("hypoténuse"));
		assertFalse(markdown.contains("trigonométrique"));
		assertTrue(suppliedPrompts.getFirst().contains("Recopie exactement ce thème"));
		assertEquals(2, suppliedPrompts.size());
	}

	@Test
	void refusesModelOnlyMathExampleWithoutVerificationWarning() {
		KnowledgeOnlySheetDraft draft = pythagorasKnowledgeOnlyDraft("Pythagore");
		List<SheetGeneralKnowledgeDraft> knowledge = new ArrayList<>(draft.generalKnowledge());
		knowledge.set(4, new SheetGeneralKnowledgeDraft(
			"Exemple chiffré : les côtés mesurent 3 cm et 4 cm, la longueur cherchée vaut 5 cm.",
			List.of()));
		fixStructuredChatClientResponse(
			KnowledgeOnlySheetDraft.class,
			new KnowledgeOnlySheetDraft(draft.theme(), knowledge, draft.limitations()));

		IllegalStateException exception = assertThrows(IllegalStateException.class,
			() -> sheetGenerationService.generate("Pythagore", Subject.MATHEMATICS, "MATH"));

		assertTrue(exception.getMessage().contains("doit porter la mention « à vérifier »"));
	}

	@Test
	void generatesFrenchGrammarSheetWithSourcedRuleExamplesExceptionsAndPitfalls() throws Exception {
		fixFrenchGrammarChatClientResponse(validFrenchGrammarDraft());

		FrenchGrammarSheet sheet = (FrenchGrammarSheet) sheetGenerationService.generate(
			"Accord du verbe", Subject.FRENCH, "FRENCH_GRAMMAR");

		assertEquals("FRENCH_GRAMMAR", sheet.sheetType());
		assertEquals(Subject.FRENCH, sheet.subject());
		assertEquals("TO_VERIFY", sheet.status().name());
		assertEquals(List.of("C1"), sheet.examples().getFirst().sourceIds());
		assertInstanceOf(FrenchGrammarSheet.class, sheetQueryService.findById(sheet.id()).orElseThrow());
		assertTrue(suppliedPrompts.getFirst().contains("courseContent.examples"));
		assertTrue(suppliedPrompts.getFirst().contains("N'invente et ne corrige aucun exemple"));
		String markdown = sheetMarkdownExportService.exportMarkdown(sheet.id());
		assertTrue(markdown.contains("### Règle"));
		assertTrue(markdown.contains("### Exemples du cours"));
		assertTrue(markdown.contains("Les oiseaux chantent. [C1]"));
		assertTrue(markdown.contains("### Exceptions"));
		assertTrue(markdown.contains("### Pièges"));
	}

	@Test
	void generatesFrenchWorkAnalysisWithVerbatimShortCitation() throws Exception {
		fixFrenchWorkChatClientResponse(validFrenchWorkDraft(
			List.of(new FrenchWorkQuote("La nuit tombe doucement sur la ville.", List.of("C1")))));

		FrenchWorkSheet sheet = (FrenchWorkSheet) sheetGenerationService.generate(
			"Récit et description", Subject.FRENCH, "FRENCH_WORK");

		assertEquals("FRENCH_WORK", sheet.sheetType());
		assertEquals("La nuit tombe doucement sur la ville.", sheet.quotes().getFirst().text());
		assertInstanceOf(FrenchWorkSheet.class, sheetQueryService.findById(sheet.id()).orElseThrow());
		assertTrue(suppliedPrompts.getFirst().contains("La limite est de {maxQuoteWords} mots par citation"));
		String markdown = sheetMarkdownExportService.exportMarkdown(sheet.id());
		assertTrue(markdown.contains("### Résumé"));
		assertTrue(markdown.contains("### Personnages"));
		assertTrue(markdown.contains("### Thèmes"));
		assertTrue(markdown.contains("### Procédés d'écriture"));
		assertTrue(markdown.contains("### Citations courtes"));
		assertTrue(markdown.contains("« La nuit tombe doucement sur la ville. » [C1]"));
	}

	@Test
	void refusesFrenchWorkCitationLongerThanConfiguredWordLimit() {
		String overlongQuote = String.join(" ", java.util.Collections.nCopies(31, "mot"));
		fixFrenchWorkChatClientResponse(validFrenchWorkDraft(
			List.of(new FrenchWorkQuote(overlongQuote, List.of("C1")))));

		IllegalStateException exception = assertThrows(IllegalStateException.class,
			() -> sheetGenerationService.generate("Récit et description", Subject.FRENCH, "FRENCH_WORK"));

		assertTrue(exception.getMessage().contains("dépasse la limite de 30 mots"));
		assertEquals(0, jdbcTemplate.queryForObject("SELECT count(*) FROM sheet", Integer.class));
	}

	@Test
	void generatesFrenchMethodSheetWithSourcedOrderedStepsAndTips() throws Exception {
		fixFrenchMethodChatClientResponse(new FrenchMethodSheetDraft(
			"Dictée",
			new FrenchMethodCourseContent(
				List.of(
					new FrenchMethodStep("Écouter la phrase.", List.of("C1")),
					new FrenchMethodStep("Relire les accords.", List.of("C1"))),
				List.of(new SheetStatement("Vérifier les accords.", List.of("C1")))),
			List.of(),
			List.of()));

		FrenchMethodSheet sheet = (FrenchMethodSheet) sheetGenerationService.generate(
			"Dictée", Subject.FRENCH, "FRENCH_METHOD");

		assertEquals("FRENCH_METHOD", sheet.sheetType());
		assertEquals(2, sheet.steps().size());
		assertInstanceOf(FrenchMethodSheet.class, sheetQueryService.findById(sheet.id()).orElseThrow());
		assertTrue(suppliedPrompts.getFirst().contains("courseContent.steps"));
		String markdown = sheetMarkdownExportService.exportMarkdown(sheet.id());
		assertTrue(markdown.contains("### Étapes"));
		assertTrue(markdown.contains("1. Écouter la phrase. [C1]"));
		assertTrue(markdown.contains("2. Relire les accords. [C1]"));
		assertTrue(markdown.contains("### Conseils"));
	}

	@Test
	void verifiesSheetAndPublishesEventOnlyOnce() {
		fixChatClientResponse(validDraft());
		Sheet sheet = sheetGenerationService.generate("Objets techniques", Subject.TECHNOLOGY);

		sheetVerificationService.verify(sheet.id());

		assertEquals("VERIFIED",
			jdbcTemplate.queryForObject("SELECT status FROM sheet WHERE id = ?", String.class, sheet.id()));
		assertEquals(1, applicationEvents.stream(SheetVerified.class)
			.filter(event -> event.sheetId().equals(sheet.id())
				&& event.subject() == Subject.TECHNOLOGY
				&& event.theme().equals("Objets techniques"))
			.count());
		assertThrows(IllegalStateException.class, () -> sheetVerificationService.verify(sheet.id()));
		assertEquals(1, applicationEvents.stream(SheetVerified.class).count());
	}

	@Test
	void listsAllSheetsRegardlessOfVerificationStatus() {
		fixChatClientResponse(validDraft());
		Sheet verifiedSheet = sheetGenerationService.generate("Objets techniques", Subject.TECHNOLOGY);
		sheetVerificationService.verify(verifiedSheet.id());

		fixChatClientResponse(validDraft());
		Sheet unverifiedSheet = sheetGenerationService.generate("Objets techniques", Subject.TECHNOLOGY);

		List<SheetSummary> summaries = sheetQueryService.findAll();

		assertEquals(2, summaries.size());
		assertEquals(SheetStatus.VERIFIED, summaries.stream()
			.filter(summary -> summary.id().equals(verifiedSheet.id()))
			.findFirst().orElseThrow().status());
		assertEquals(SheetStatus.TO_VERIFY, summaries.stream()
			.filter(summary -> summary.id().equals(unverifiedSheet.id()))
			.findFirst().orElseThrow().status());
	}

	@Test
	void exportsSheetWithInlineCitationsAndVerificationWarning() {
		fixChatClientResponse(validDraft());
		Sheet sheet = sheetGenerationService.generate("Objets techniques", Subject.TECHNOLOGY);

		String unverifiedMarkdown = sheetMarkdownExportService.exportMarkdown(sheet.id());

		assertTrue(unverifiedMarkdown.contains("n'a pas encore été vérifiée"));
		assertTrue(unverifiedMarkdown.contains("**Statut :** À vérifier"));
		assertTrue(unverifiedMarkdown.contains("Ils répondent à un besoin."));
		assertTrue(unverifiedMarkdown.contains("Ils répondent à un besoin. [C1]"));
		assertTrue(unverifiedMarkdown.contains("Objet technique"));
		assertTrue(unverifiedMarkdown.contains("Programme de technologie"));
		assertTrue(unverifiedMarkdown.contains("### Repères"));
		assertTrue(unverifiedMarkdown.contains("Un besoin est à l'origine de l'objet."));
		assertTrue(unverifiedMarkdown.contains("Un besoin est à l'origine de l'objet. [R1]"));
		assertTrue(unverifiedMarkdown.contains("## Points à compléter"));
		assertTrue(unverifiedMarkdown.contains("Le cours ne précise pas davantage ce thème."));
		assertTrue(unverifiedMarkdown.contains("technologie.docx"));
		assertTrue(unverifiedMarkdown.contains("Chapitre 1 - Objets techniques"));
		assertTrue(unverifiedMarkdown.contains("https://example.test/technology"));
		assertTrue(unverifiedMarkdown.contains("2025-09-01"));
		assertTrue(unverifiedMarkdown.contains("Complément de connaissances générales — à vérifier"));
		assertTrue(unverifiedMarkdown.contains("[GENERAL_KNOWLEDGE] — À vérifier"));
		assertTrue(unverifiedMarkdown.contains("Le rapport v = d / t — à vérifier."));
		assertFalse(unverifiedMarkdown.contains("Le rapport v = d / t — à vérifier. ["));

		sheetVerificationService.verify(sheet.id());
		String verifiedMarkdown = sheetMarkdownExportService.exportMarkdown(sheet.id());

		assertFalse(verifiedMarkdown.contains("n'a pas encore été vérifiée"));
		assertTrue(verifiedMarkdown.contains("**Statut :** Vérifiée"));
	}

	@Test
	void promptSeparatesGeneralKnowledgeAndSetsScienceRestrictions() throws Exception {
		fixChatClientResponse(validDraft());
		sheetGenerationService.generate("Objets techniques", Subject.TECHNOLOGY);

		String common = new String(commonPrompt.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
		String variant = new String(genericPrompt.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
		String prompt = common + variant;
		assertTrue(prompt.contains("courseContent"));
		assertTrue(prompt.contains("generalKnowledge"));
		assertTrue(prompt.contains("GENERAL_KNOWLEDGE"));
		assertTrue(prompt.contains("Si aucun passage fourni n'est pertinent, ne force pas de contenu"));
		assertTrue(prompt.contains("n'invente aucun exemple numérique"));
		assertTrue(prompt.contains("Toute formule placée dans `generalKnowledge` doit être explicitement suivie de « à vérifier »"));
		assertTrue(common.contains("Les règles de citation et de séparation ci-dessus s'appliquent à tous les types"));
		assertTrue(variant.contains("courseContent.definitions"));
		assertEquals(1, suppliedPrompts.size());
		assertTrue(suppliedPrompts.getFirst().contains("Les règles de citation et de séparation"));
		assertTrue(suppliedPrompts.getFirst().contains("courseContent.definitions"));
	}

	@Test
	void rejectsTypeNotExplicitlyAvailableForTheSelectedSubject() {
		assertThrows(IllegalArgumentException.class,
			() -> sheetGenerationService.generate("Objets techniques", Subject.TECHNOLOGY, "CHRONOLOGY"));
		verify(chatClient, org.mockito.Mockito.never()).prompt();
	}

	@Test
	void unknownTypeAndSchemaVersionAreReadableInDegradedMode() {
		UUID unknownTypeId = UUID.randomUUID();
		jdbcTemplate.update("""
			INSERT INTO sheet
				(id, subject, theme, sheet_type, schema_version, variant_data, key_concepts,
				 definitions, landmarks, general_knowledge, limitations, sources, status, generated_at)
			VALUES (?, 'TECHNOLOGY', 'Fiche inconnue', 'FUTURE_TYPE', 1, '{}'::jsonb, '[]'::jsonb,
				'[]'::jsonb, '[]'::jsonb, '[]'::jsonb, '[]'::jsonb, '[]'::jsonb, 'TO_VERIFY', now())
			""", unknownTypeId);

		Sheet unknownType = sheetQueryService.findById(unknownTypeId).orElseThrow();
		assertInstanceOf(UnavailableSheet.class, unknownType);
		assertTrue(unknownType.degradationMessage().contains("FUTURE_TYPE"));

		UUID oldSchemaId = UUID.randomUUID();
		jdbcTemplate.update("""
			INSERT INTO sheet
				(id, subject, theme, sheet_type, schema_version, variant_data, key_concepts,
				 definitions, landmarks, general_knowledge, limitations, sources, status, generated_at)
			VALUES (?, 'TECHNOLOGY', 'Ancienne fiche', 'GENERIC', 0,
				'{"definitions":[],"landmarks":[]}'::jsonb, '[]'::jsonb, '[]'::jsonb, '[]'::jsonb,
				'[]'::jsonb, '[]'::jsonb, '[]'::jsonb, 'TO_VERIFY', now())
			""", oldSchemaId);

		Sheet oldSchema = sheetQueryService.findById(oldSchemaId).orElseThrow();
		assertInstanceOf(UnavailableSheet.class, oldSchema);
		assertTrue(oldSchema.degradationMessage().contains("version 0"));
	}

	@Test
	void unknownJsonPayloadIsReadableInDegradedMode() {
		UUID sheetId = UUID.randomUUID();
		jdbcTemplate.update("""
			INSERT INTO sheet
				(id, subject, theme, sheet_type, schema_version, variant_data, key_concepts,
				 definitions, landmarks, general_knowledge, limitations, sources, status, generated_at)
			VALUES (?, 'TECHNOLOGY', 'Fiche évolutive', 'GENERIC', 1,
				'{"definitions":[],"landmarks":[],"futureField":"ignored"}'::jsonb,
				'[]'::jsonb, '[]'::jsonb, '[]'::jsonb, '[]'::jsonb, '[]'::jsonb, '[]'::jsonb,
				'TO_VERIFY', now())
			""", sheetId);

		Sheet sheet = sheetQueryService.findById(sheetId).orElseThrow();
		assertInstanceOf(UnavailableSheet.class, sheet);
		assertTrue(sheet.degradationMessage().contains("format JSON"));
	}

	@Test
	void rejectsVerificationAndExportForUnknownSheet() {
		java.util.UUID missingSheetId = java.util.UUID.randomUUID();

		assertThrows(IllegalArgumentException.class, () -> sheetVerificationService.verify(missingSheetId));
		assertThrows(IllegalArgumentException.class, () -> sheetMarkdownExportService.exportMarkdown(missingSheetId));
		assertEquals(0, applicationEvents.stream(SheetVerified.class).count());
	}

	private static SheetDraft validDraft() {
		return new SheetDraft(
			"Objets techniques",
			new SheetCourseContent(
				List.of(new SheetStatement("Ils répondent à un besoin.", List.of("C1"))),
				List.of(new SheetDefinition("Objet technique", "Objet conçu pour répondre à un besoin.", List.of("R1"))),
				List.of(new SheetStatement("Un besoin est à l'origine de l'objet.", List.of("R1")))),
			List.of(new SheetGeneralKnowledgeDraft("Le rapport v = d / t — à vérifier.", List.of())),
			List.of("Le cours ne précise pas davantage ce thème."));
	}

	private static HistoryGeographySheetDraft validHistoryGeographyDraft() {
		return new HistoryGeographySheetDraft(
			"Guerres mondiales",
			new HistoryGeographyCourseContent(
				List.of(new SheetStatement("Les deux guerres mondiales ont marqué le XXe siècle.", List.of("C1"))),
				List.of(
					new HistoryGeographyEvent("1939", "Début de la Seconde Guerre mondiale.", List.of("C1")),
					new HistoryGeographyEvent("1914", "Début de la Première Guerre mondiale.", List.of("C1"))),
				List.of(new HistoryGeographyCharacter(
					"Charles de Gaulle", "Dirige la France libre.", List.of("C1"))),
				List.of(new SheetDefinition("France libre", "Organisation dirigée depuis l'extérieur.", List.of("C1"))),
				List.of(new HistoryGeographyLandmark("Paris", List.of("C1")))),
			List.of(new SheetGeneralKnowledgeDraft("Un repère complémentaire — à vérifier.", List.of())),
			List.of());
	}

	private static MathSheetDraft validMathDraft() {
		return new MathSheetDraft(
			"Fonctions linéaires",
			new MathCourseContent(
				List.of(new SheetStatement("Une fonction linéaire est de la forme y=ax.", List.of("C1"))),
				List.of(new SheetDefinition("Fonction linéaire", "Fonction de la forme y=ax.", List.of("C1"))),
				List.of(new MathProperty("Image de 3", "L'image de 3 est 6.", List.of("C1"))),
				List.of(new MathTheorem(
					"Angles alternes-internes",
					"Si les droites sont parallèles, les angles alternes-internes sont égaux.",
					List.of("C1"))),
				List.of(new MathFormulaDraft(
					"Fonction linéaire", "\\(y=2x\\)", "Formule donnée par le cours.", List.of("C1"))),
				List.of(new MathMethod(
					"Calculer une image", List.of("Remplacer x par la valeur.", "Effectuer le calcul."), List.of("C1"))),
				List.of(new MathCommonError(
					"Oublier les parenthèses.", "Écrire les parenthèses avant le calcul.", List.of("C1"))),
				List.of(new MathExample("Exemple du cours : pour x=3, y=6.", List.of("C1")))),
			List.of(new SheetGeneralKnowledgeDraft("Une autre formule : $y=mx+b$ — à vérifier.", List.of())),
			List.of());
	}

	private static KnowledgeOnlySheetDraft pythagorasKnowledgeOnlyDraft(String theme) {
		return new KnowledgeOnlySheetDraft(
			theme,
			List.of(
				new SheetGeneralKnowledgeDraft(
					"Énoncé — Dans un triangle rectangle, le carré de la longueur de l'hypoténuse est égal à la somme des carrés des deux autres côtés.",
					List.of()),
				new SheetGeneralKnowledgeDraft(
					"Explication — L'hypoténuse est le côté opposé à l'angle droit et le plus long côté du triangle. Si a et b désignent les deux côtés de l'angle droit et c l'hypoténuse, alors c² = a² + b² — formule à vérifier.",
					List.of()),
				new SheetGeneralKnowledgeDraft(
					"Démonstration — Construire un grand carré de côté a+b avec quatre triangles rectangles identiques. La surface restante forme un carré de côté c. L'aire du grand carré est donc (a+b)² = c² + 4×(a×b/2). En développant puis en retirant 2ab des deux côtés, on obtient c² = a² + b² — démonstration à vérifier.",
					List.of()),
				new SheetGeneralKnowledgeDraft(
					"Méthode — Vérifier que le triangle est rectangle. Repérer l'hypoténuse. Pour calculer l'hypoténuse, additionner les carrés des deux autres côtés puis prendre la racine carrée. Pour calculer un autre côté, soustraire le carré de ce côté à celui de l'hypoténuse, puis prendre la racine carrée.",
					List.of()),
				new SheetGeneralKnowledgeDraft(
					"Exemple chiffré créé par le modèle — à vérifier : les côtés de l'angle droit mesurent 3 cm et 4 cm. Alors c² = 3² + 4² = 9 + 16 = 25 cm², donc c = 5 cm. Vérifier les calculs et les unités avant usage.",
					List.of()),
				new SheetGeneralKnowledgeDraft(
					"Erreur fréquente — Ne pas utiliser ce théorème dans un triangle qui n'est pas rectangle. Vérifier aussi que la lettre c désigne bien l'hypoténuse.",
					List.of())),
			List.of());
	}

	private static KnowledgeOnlySheetDraft linearFunctionsKnowledgeOnlyDraft() {
		return new KnowledgeOnlySheetDraft(
			"Fonctions linéaires",
			List.of(
				new SheetGeneralKnowledgeDraft(
					"Notion — Une fonction linéaire associe x à son image en le multipliant toujours par le même coefficient a.",
					List.of()),
				new SheetGeneralKnowledgeDraft(
					"Forme — Elle s'écrit f(x)=ax — formule à vérifier.",
					List.of()),
				new SheetGeneralKnowledgeDraft(
					"Explication — Le coefficient a détermine comment l'image évolue quand x change.",
					List.of()),
				new SheetGeneralKnowledgeDraft(
					"Méthode — Remplacer x par la valeur demandée, puis effectuer les opérations dans l'ordre.",
					List.of()),
				new SheetGeneralKnowledgeDraft(
					"Exemple chiffré créé par le modèle — à vérifier : si a=2 et x=3, alors f(3)=2×3=6.",
					List.of()),
				new SheetGeneralKnowledgeDraft(
					"Erreur fréquente — Ne pas confondre le coefficient a et la valeur de x.",
					List.of())),
			List.of());
	}

	private static PhysicsChemistrySheetDraft validPhysicsChemistryDraft() {
		return new PhysicsChemistrySheetDraft(
			"Vitesse",
			new PhysicsChemistryCourseContent(
				List.of(new SheetStatement("La vitesse dépend de la distance et de la durée.", List.of("C1"))),
				List.of(new SheetDefinition(
					"Vitesse", "Quotient de la distance parcourue par la durée du trajet.", List.of("C1"))),
				List.of(),
				List.of(new PhysicsChemistryFormulaDraft(
					"Vitesse",
					"v = d / t",
					"Quotient de la distance parcourue par la durée du trajet.",
					List.of(
						new PhysicsChemistryQuantity("d", "distance", "m", List.of("C1")),
						new PhysicsChemistryQuantity("t", "durée", "s", List.of("C1"))),
					List.of("C1")))),
			List.of(),
			List.of());
	}

	private static LifeEarthSheetDraft validLifeEarthDraft() {
		return new LifeEarthSheetDraft(
			"Cellule",
			new LifeEarthCourseContent(
				List.of(new SheetStatement("La cellule possède une membrane et un noyau.", List.of("C1"))),
				List.of(new SheetDefinition("Cellule", "Unité présentant une membrane et un noyau.", List.of("C1"))),
				List.of(new LifeEarthStructure("Noyau", "Contient l'information génétique.", List.of("C1"))),
				List.of(new LifeEarthProcess(
					"Délimitation cellulaire",
					List.of(new SheetStatement("La membrane délimite la cellule.", List.of("C1"))),
					List.of("C1"))),
				List.of(new SheetStatement(
					"L'observation montre une membrane autour du noyau.", List.of("C1"))),
				List.of(new SheetStatement(
					"On en conclut que la cellule possède une organisation.", List.of("C1")))),
			List.of(),
			List.of());
	}

	private static TechnologySheetDraft validTechnologyDraft() {
		return new TechnologySheetDraft(
			"Objets techniques",
			new TechnologyCourseContent(
				List.of(new SheetStatement("Les objets techniques répondent à un besoin.", List.of("C1"))),
				List.of(),
				new SheetStatement("Répondre à un besoin.", List.of("C1")),
				List.of(new TechnologyFunction(
					"Détecter", "Le capteur détecte l'entrée.", List.of("C1"))),
				List.of(
					new TechnologyComponent("Capteur", "Détecte l'entrée.", List.of("C1")),
					new TechnologyComponent("Moteur", "Produit le mouvement.", List.of("C1"))),
				List.of(new SheetStatement("Le capteur détecte l'entrée.", List.of("C1")))),
			List.of(),
			List.of());
	}

	private static FrenchGrammarSheetDraft validFrenchGrammarDraft() {
		return new FrenchGrammarSheetDraft(
			"Accord du verbe",
			new FrenchGrammarCourseContent(
				new SheetStatement("Le verbe s'accorde avec le sujet.", List.of("C1")),
				List.of(new FrenchExample("Les oiseaux chantent.", List.of("C1"))),
				List.of(new SheetStatement("Aucune exception n'est précisée dans cet extrait.", List.of("C1"))),
				List.of(new SheetStatement("Relire l'accord avec le sujet.", List.of("C1")))),
			List.of(),
			List.of());
	}

	private static FrenchWorkSheetDraft validFrenchWorkDraft(List<FrenchWorkQuote> quotes) {
		return new FrenchWorkSheetDraft(
			"Récit et description",
			new FrenchWorkCourseContent(
				new SheetStatement("Le passage présente une scène de nuit en ville.", List.of("C1")),
				List.of(new FrenchWorkCharacter("Le narrateur", "Décrit la ville.", List.of("C1"))),
				List.of(new SheetStatement("La description de la ville.", List.of("C1"))),
				List.of(new SheetStatement("Une métaphore est employée.", List.of("C1"))),
				quotes),
			List.of(),
			List.of());
	}

	private void fixChatClientResponse(SheetDraft response) {
		ChatClient.ChatClientRequestSpec request = mock(ChatClient.ChatClientRequestSpec.class);
		ChatClient.CallResponseSpec call = mock(ChatClient.CallResponseSpec.class);
		PromptSystemSpec systemSpec = mock(PromptSystemSpec.class);
		doAnswer(invocation -> {
			suppliedPrompts.add(invocation.getArgument(0, String.class));
			return systemSpec;
		}).when(systemSpec).text(anyString());
		when(systemSpec.param(anyString(), any())).thenReturn(systemSpec);
		when(chatClient.prompt()).thenReturn(request);
		doAnswer(invocation -> {
			Consumer<PromptSystemSpec> system = invocation.getArgument(0);
			system.accept(systemSpec);
			return request;
		}).when(request).system(
			org.mockito.ArgumentMatchers.<Consumer<PromptSystemSpec>>any());
		when(request.call()).thenReturn(call);
		when(call.entity(SheetDraft.class)).thenReturn(response);
	}

	private void fixHistoryGeographyChatClientResponse(HistoryGeographySheetDraft response) {
		ChatClient.ChatClientRequestSpec request = mock(ChatClient.ChatClientRequestSpec.class);
		ChatClient.CallResponseSpec call = mock(ChatClient.CallResponseSpec.class);
		PromptSystemSpec systemSpec = mock(PromptSystemSpec.class);
		doAnswer(invocation -> {
			suppliedPrompts.add(invocation.getArgument(0, String.class));
			return systemSpec;
		}).when(systemSpec).text(anyString());
		when(systemSpec.param(anyString(), any())).thenReturn(systemSpec);
		when(chatClient.prompt()).thenReturn(request);
		doAnswer(invocation -> {
			Consumer<PromptSystemSpec> system = invocation.getArgument(0);
			system.accept(systemSpec);
			return request;
		}).when(request).system(
			org.mockito.ArgumentMatchers.<Consumer<PromptSystemSpec>>any());
		when(request.call()).thenReturn(call);
		when(call.entity(HistoryGeographySheetDraft.class)).thenReturn(response);
	}

	private void fixMathChatClientResponse(MathSheetDraft response) {
		fixMathChatClient(call -> when(call.entity(MathSheetDraft.class)).thenReturn(response));
	}

	private void fixMathChatClientFailure(StreamReadException exception) {
		fixMathChatClient(call -> when(call.entity(MathSheetDraft.class)).thenThrow(exception));
	}

	private void fixMathChatClient(Consumer<ChatClient.CallResponseSpec> responseStub) {
		ChatClient.ChatClientRequestSpec request = mock(ChatClient.ChatClientRequestSpec.class);
		ChatClient.CallResponseSpec call = mock(ChatClient.CallResponseSpec.class);
		PromptSystemSpec systemSpec = mock(PromptSystemSpec.class);
		doAnswer(invocation -> {
			suppliedPrompts.add(invocation.getArgument(0, String.class));
			return systemSpec;
		}).when(systemSpec).text(anyString());
		when(systemSpec.param(anyString(), any())).thenReturn(systemSpec);
		when(chatClient.prompt()).thenReturn(request);
		when(request.options(any())).thenAnswer(invocation -> {
			OllamaChatOptions options = invocation
				.getArgument(0, OllamaChatOptions.Builder.class)
				.build();
			assertEquals("json", options.getFormat());
			assertEquals(Boolean.FALSE, options.getThinkOption().toJsonValue());
			return request;
		});
		doAnswer(invocation -> {
			Consumer<PromptSystemSpec> system = invocation.getArgument(0);
			system.accept(systemSpec);
			return request;
		}).when(request).system(
			org.mockito.ArgumentMatchers.<Consumer<PromptSystemSpec>>any());
		when(request.call()).thenReturn(call);
		responseStub.accept(call);
	}

	private void fixFrenchGrammarChatClientResponse(FrenchGrammarSheetDraft response) {
		ChatClient.ChatClientRequestSpec request = mock(ChatClient.ChatClientRequestSpec.class);
		ChatClient.CallResponseSpec call = mock(ChatClient.CallResponseSpec.class);
		PromptSystemSpec systemSpec = mock(PromptSystemSpec.class);
		doAnswer(invocation -> {
			suppliedPrompts.add(invocation.getArgument(0, String.class));
			return systemSpec;
		}).when(systemSpec).text(anyString());
		when(systemSpec.param(anyString(), any())).thenReturn(systemSpec);
		when(chatClient.prompt()).thenReturn(request);
		doAnswer(invocation -> {
			Consumer<PromptSystemSpec> system = invocation.getArgument(0);
			system.accept(systemSpec);
			return request;
		}).when(request).system(org.mockito.ArgumentMatchers.<Consumer<PromptSystemSpec>>any());
		when(request.call()).thenReturn(call);
		when(call.entity(FrenchGrammarSheetDraft.class)).thenReturn(response);
	}

	private void fixFrenchWorkChatClientResponse(FrenchWorkSheetDraft response) {
		ChatClient.ChatClientRequestSpec request = mock(ChatClient.ChatClientRequestSpec.class);
		ChatClient.CallResponseSpec call = mock(ChatClient.CallResponseSpec.class);
		PromptSystemSpec systemSpec = mock(PromptSystemSpec.class);
		doAnswer(invocation -> {
			suppliedPrompts.add(invocation.getArgument(0, String.class));
			return systemSpec;
		}).when(systemSpec).text(anyString());
		when(systemSpec.param(anyString(), any())).thenReturn(systemSpec);
		when(chatClient.prompt()).thenReturn(request);
		doAnswer(invocation -> {
			Consumer<PromptSystemSpec> system = invocation.getArgument(0);
			system.accept(systemSpec);
			return request;
		}).when(request).system(org.mockito.ArgumentMatchers.<Consumer<PromptSystemSpec>>any());
		when(request.call()).thenReturn(call);
		when(call.entity(FrenchWorkSheetDraft.class)).thenReturn(response);
	}

	private void fixFrenchMethodChatClientResponse(FrenchMethodSheetDraft response) {
		ChatClient.ChatClientRequestSpec request = mock(ChatClient.ChatClientRequestSpec.class);
		ChatClient.CallResponseSpec call = mock(ChatClient.CallResponseSpec.class);
		PromptSystemSpec systemSpec = mock(PromptSystemSpec.class);
		doAnswer(invocation -> {
			suppliedPrompts.add(invocation.getArgument(0, String.class));
			return systemSpec;
		}).when(systemSpec).text(anyString());
		when(systemSpec.param(anyString(), any())).thenReturn(systemSpec);
		when(chatClient.prompt()).thenReturn(request);
		doAnswer(invocation -> {
			Consumer<PromptSystemSpec> system = invocation.getArgument(0);
			system.accept(systemSpec);
			return request;
		}).when(request).system(org.mockito.ArgumentMatchers.<Consumer<PromptSystemSpec>>any());
		when(request.call()).thenReturn(call);
		when(call.entity(FrenchMethodSheetDraft.class)).thenReturn(response);
	}

	private void fixPhysicsChemistryChatClientResponse(PhysicsChemistrySheetDraft response) {
		fixStructuredChatClientResponse(PhysicsChemistrySheetDraft.class, response);
	}

	private void fixLifeEarthChatClientResponse(LifeEarthSheetDraft response) {
		fixStructuredChatClientResponse(LifeEarthSheetDraft.class, response);
	}

	private void fixTechnologyChatClientResponse(TechnologySheetDraft response) {
		fixStructuredChatClientResponse(TechnologySheetDraft.class, response);
	}

	private <T> void fixStructuredChatClientResponse(Class<T> responseType, T response) {
		ChatClient.ChatClientRequestSpec request = mock(ChatClient.ChatClientRequestSpec.class);
		ChatClient.CallResponseSpec call = mock(ChatClient.CallResponseSpec.class);
		PromptSystemSpec systemSpec = mock(PromptSystemSpec.class);
		doAnswer(invocation -> {
			suppliedPrompts.add(invocation.getArgument(0, String.class));
			return systemSpec;
		}).when(systemSpec).text(anyString());
		when(systemSpec.param(anyString(), any())).thenReturn(systemSpec);
		when(chatClient.prompt()).thenReturn(request);
		doAnswer(invocation -> {
			Consumer<PromptSystemSpec> system = invocation.getArgument(0);
			system.accept(systemSpec);
			return request;
		}).when(request).system(org.mockito.ArgumentMatchers.<Consumer<PromptSystemSpec>>any());
		when(request.call()).thenReturn(call);
		when(call.entity(responseType)).thenReturn(response);
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class FakeGenerationConfiguration {

		@Bean
		@Primary
		ChatClient fixedChatClient() {
			return mock(ChatClient.class);
		}

		@Bean
		@Primary
		EmbeddingModel fakeEmbeddingModel() {
			return new EmbeddingModel() {
				@Override
				public EmbeddingResponse call(EmbeddingRequest request) {
					return new EmbeddingResponse(Stream.generate(() -> new Embedding(fakeVector(), 0))
						.limit(request.getInstructions().size())
						.toList());
				}

				@Override
				public float[] embed(Document document) {
					return fakeVector();
				}

				@Override
				public int dimensions() {
					return 1024;
				}
			};
		}

		private static float[] fakeVector() {
			float[] vector = new float[1024];
			vector[0] = 1.0f;
			return vector;
		}

	}

}
