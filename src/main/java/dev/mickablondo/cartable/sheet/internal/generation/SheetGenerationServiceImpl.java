package dev.mickablondo.cartable.sheet.internal.generation;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.CoursePassage;
import dev.mickablondo.cartable.course.api.CourseSearchService;
import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.reference.model.ReferencePassage;
import dev.mickablondo.cartable.reference.api.ReferenceSearchService;
import dev.mickablondo.cartable.sheet.model.GenericSheet;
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
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyCharacter;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyEvent;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyLandmark;
import dev.mickablondo.cartable.sheet.model.HistoryGeographySheet;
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
import dev.mickablondo.cartable.sheet.internal.model.generic.SheetCourseContent;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.api.SheetGenerationService;
import dev.mickablondo.cartable.sheet.api.SheetGenerationException;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.event.SheetGenerated;
import dev.mickablondo.cartable.sheet.model.SheetKnowledgeOrigin;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetTypeOption;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyComponent;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyFunction;
import dev.mickablondo.cartable.sheet.model.TechnologySheet;
import dev.mickablondo.cartable.sheet.internal.generation.configuration.SheetVariantDefinition;
import dev.mickablondo.cartable.sheet.internal.generation.configuration.SheetVariantRegistry;
import dev.mickablondo.cartable.sheet.internal.model.generic.GenericSheetContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchGrammarCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchGrammarSheetContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchGrammarSheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchMethodCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchMethodSheetContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchMethodSheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchWorkCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchWorkSheetContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchWorkSheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.history.HistoryGeographyCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.history.HistoryGeographySheetContent;
import dev.mickablondo.cartable.sheet.internal.model.history.HistoryGeographySheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.life.LifeEarthCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.life.LifeEarthSheetContent;
import dev.mickablondo.cartable.sheet.internal.model.life.LifeEarthSheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.math.MathCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.math.MathFormulaDraft;
import dev.mickablondo.cartable.sheet.internal.model.math.MathSheetContent;
import dev.mickablondo.cartable.sheet.internal.model.math.MathSheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.physics.PhysicsChemistryCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.physics.PhysicsChemistryFormulaDraft;
import dev.mickablondo.cartable.sheet.internal.model.physics.PhysicsChemistrySheetContent;
import dev.mickablondo.cartable.sheet.internal.model.physics.PhysicsChemistrySheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.technology.TechnologyCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.technology.TechnologySheetContent;
import dev.mickablondo.cartable.sheet.internal.model.technology.TechnologySheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.generic.SheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.common.KnowledgeOnlySheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.common.SheetGeneralKnowledgeDraft;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.core.JacksonException;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.model.SheetKnowledgeOrigin;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import dev.mickablondo.cartable.sheet.model.SheetTypeOption;

@Service
class SheetGenerationServiceImpl implements SheetGenerationService {

	private static final Set<String> GENERIC_THEME_TERMS = Set.of(
		"theoreme", "theoremes", "notion", "notions", "formule", "formules", "methode", "methodes",
		"calcul", "calculs", "exemple", "exemples", "chapitre", "cours",
		"triangle", "triangles", "rectangle", "rectangles", "angle", "angles", "cote", "cotes");

	private final CourseSearchService courseSearchService;
	private final ReferenceSearchService referenceSearchService;
	private final ChatClient chatClient;
	private final Resource commonPrompt;
	private final ResourceLoader resourceLoader;
	private final SheetVariantRegistry variantRegistry;
	private final JdbcTemplate jdbcTemplate;
	private final JsonMapper jsonMapper;
	private final ApplicationEventPublisher events;
	private final int maxFrenchQuoteWords;

	SheetGenerationServiceImpl(
			CourseSearchService courseSearchService,
			ReferenceSearchService referenceSearchService,
			ChatClient chatClient,
			@Value("classpath:prompts/sheet-generation-common.st") Resource commonPrompt,
			ResourceLoader resourceLoader,
			SheetVariantRegistry variantRegistry,
			JdbcTemplate jdbcTemplate,
			JsonMapper jsonMapper,
			ApplicationEventPublisher events,
			@Value("${cartable.sheet.french.max-quote-words:30}") int maxFrenchQuoteWords) {
		if (maxFrenchQuoteWords < 1) {
			throw new IllegalArgumentException("La limite de mots des citations de français doit être positive.");
		}
		this.courseSearchService = courseSearchService;
		this.referenceSearchService = referenceSearchService;
		this.chatClient = chatClient;
		this.commonPrompt = commonPrompt;
		this.resourceLoader = resourceLoader;
		this.variantRegistry = variantRegistry;
		this.jdbcTemplate = jdbcTemplate;
		this.jsonMapper = jsonMapper;
		this.events = events;
		this.maxFrenchQuoteWords = maxFrenchQuoteWords;
	}

	@Override
	public Sheet generate(String theme, Subject subject) {
		return generate(theme, subject, null);
	}

	@Override
	public List<SheetTypeOption> availableTypes(Subject subject) {
		return variantRegistry.availableTypes(subject);
	}

	@Override
	public Sheet generate(String theme, Subject subject, String requestedSheetType) {
		if (theme == null || theme.isBlank()) {
			throw new IllegalArgumentException("Le thème est obligatoire.");
		}
		if (subject == null) {
			throw new IllegalArgumentException("La matière est obligatoire.");
		}
		String sheetType = requestedSheetType == null || requestedSheetType.isBlank()
			? variantRegistry.defaultType(subject)
			: requestedSheetType.strip();
		SheetVariantDefinition variant = variantRegistry.require(subject, sheetType);

		List<CoursePassage> coursePassages = courseSearchService.search(theme, subject).stream()
			.filter(passage -> matchesTheme(theme, passage))
			.toList();
		if (coursePassages.isEmpty()) {
			return generateKnowledgeOnly(theme, subject, variant);
		}
		List<ReferencePassage> referencePassages = referenceSearchService.search(theme, subject);
		Map<String, SheetSource> sourceCatalog = new LinkedHashMap<>();
		Map<String, String> sourcePassages = new LinkedHashMap<>();
		List<String> context = new ArrayList<>();
		addCoursePassages(coursePassages, sourceCatalog, sourcePassages, context, subject);
		addReferencePassages(referencePassages, sourceCatalog, sourcePassages, context, subject);

		String prompt = readPrompt(commonPrompt) + "\n\n" + readPrompt(resourceLoader.getResource(variant.promptResource()));
		if ("HISTORY_GEOGRAPHY".equals(variant.sheetType())) {
			return generateHistoryGeography(
				theme, subject, variant, prompt, sourceCatalog, sourcePassages, context);
		}
		if ("MATH".equals(variant.sheetType())) {
			return generateMath(theme, subject, variant, prompt, sourceCatalog, sourcePassages, context);
		}
		if ("FRENCH_GRAMMAR".equals(variant.sheetType())) {
			return generateFrenchGrammar(theme, subject, variant, prompt, sourceCatalog, sourcePassages, context);
		}
		if ("FRENCH_WORK".equals(variant.sheetType())) {
			return generateFrenchWork(theme, subject, variant, prompt, sourceCatalog, sourcePassages, context);
		}
		if ("FRENCH_METHOD".equals(variant.sheetType())) {
			return generateFrenchMethod(theme, subject, variant, prompt, sourceCatalog, sourcePassages, context);
		}
		if ("PHYSICS_CHEMISTRY".equals(variant.sheetType())) {
			return generatePhysicsChemistry(theme, subject, variant, prompt, sourceCatalog, sourcePassages, context);
		}
		if ("LIFE_EARTH_SCIENCES".equals(variant.sheetType())) {
			return generateLifeEarthSciences(theme, subject, variant, prompt, sourceCatalog, sourcePassages, context);
		}
		if ("TECHNOLOGY".equals(variant.sheetType())) {
			return generateTechnology(theme, subject, variant, prompt, sourceCatalog, sourcePassages, context);
		}
		SheetDraft draft = chatClient.prompt()
			.system(system -> system.text(prompt)
				.param("subject", subjectLabel(subject))
				.param("theme", theme.strip())
				.param("passages", String.join("\n\n", context)))
			.call()
			.entity(SheetDraft.class);
		if (draft == null) {
			throw new IllegalStateException("Le modèle n'a retourné aucun contenu structuré pour la fiche.");
		}
		if (themeWasChanged(theme, draft.theme())) {
			return generateKnowledgeOnly(theme, subject, variant);
		}
		if (hasNoCourseContent(draft.courseContent())) {
			return saveKnowledgeOnly(
				theme.strip(), subject, variant, draft.generalKnowledge(), draft.limitations());
		}

		SheetCourseContent courseContent = requiredValue(
			draft.courseContent(), "Le contenu issu des sources est absent.");
		List<SheetSource> citedSources = validateAndResolveSources(courseContent, sourceCatalog);
		List<SheetGeneralKnowledge> generalKnowledge = validateGeneralKnowledge(draft.generalKnowledge());
		GenericSheetContent variantContent = new GenericSheetContent(
			courseContent.definitions(), courseContent.landmarks());
		Instant generatedAt = Instant.now();
		Sheet sheet = new GenericSheet(
			UUID.randomUUID(),
			subject,
			theme.strip(),
			variant.sheetType(),
			variant.schemaVersion(),
			courseContent.keyConcepts(),
			variantContent.definitions(),
			variantContent.landmarks(),
			generalKnowledge,
			requiredList(draft.limitations(), "Les limites sont absentes."),
			citedSources,
			dev.mickablondo.cartable.sheet.model.SheetStatus.TO_VERIFY,
			generatedAt);

		save(sheet, variantContent);
		events.publishEvent(new SheetGenerated(sheet.id(), sheet.subject(), sheet.theme(), sheet.generatedAt()));
		return sheet;
	}

	private Sheet generateFrenchGrammar(
			String theme,
			Subject subject,
			SheetVariantDefinition variant,
			String prompt,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages,
			List<String> context) {
		FrenchGrammarSheetDraft draft = chatClient.prompt()
			.system(system -> system.text(prompt)
				.param("subject", subjectLabel(subject))
				.param("theme", theme.strip())
				.param("passages", String.join("\n\n", context)))
			.call()
			.entity(FrenchGrammarSheetDraft.class);
		if (draft == null) {
			throw new IllegalStateException("Le modèle n'a retourné aucun contenu structuré pour la fiche.");
		}
		if (themeWasChanged(theme, draft.theme())) {
			return generateKnowledgeOnly(theme, subject, variant);
		}
		if (hasNoCourseContent(draft.courseContent())) {
			return saveKnowledgeOnly(
				theme.strip(), subject, variant, draft.generalKnowledge(), draft.limitations());
		}
		FrenchGrammarCourseContent courseContent = requiredValue(
			draft.courseContent(), "Le contenu issu des sources est absent.");
		Map<String, SheetSource> citedSources = new LinkedHashMap<>();
		SheetStatement rule = requiredValue(courseContent.rule(), "La règle de grammaire ou de conjugaison est absente.");
		requiredText(rule.text(), "La règle de grammaire ou de conjugaison est vide.");
		addCitationIds(rule.sourceIds(), sourceCatalog, citedSources);
		List<FrenchExample> examples = new ArrayList<>();
		for (FrenchExample example : requiredList(courseContent.examples(), "Les exemples sont absents.")) {
			String text = requiredText(example.text(), "Un exemple de français est vide.");
			addFrenchVerbatimCitation(text, example.sourceIds(), sourceCatalog, sourcePassages, citedSources,
				"l'exemple doit être recopié exactement depuis un passage de cours cité.");
			examples.add(new FrenchExample(text, example.sourceIds()));
		}
		List<SheetStatement> exceptions = validateFrenchStatements(
			courseContent.exceptions(), "Les exceptions sont absentes.", sourceCatalog, citedSources);
		List<SheetStatement> pitfalls = validateFrenchStatements(
			courseContent.pitfalls(), "Les pièges sont absents.", sourceCatalog, citedSources);
		requireFrenchSources(citedSources);
		List<SheetGeneralKnowledge> generalKnowledge = validateGeneralKnowledge(draft.generalKnowledge());
		FrenchGrammarSheet sheet = new FrenchGrammarSheet(
			UUID.randomUUID(), subject, theme.strip(),
			variant.sheetType(), variant.schemaVersion(), List.of(), rule, examples, exceptions, pitfalls,
			generalKnowledge, requiredList(draft.limitations(), "Les limites sont absentes."),
			List.copyOf(citedSources.values()), dev.mickablondo.cartable.sheet.model.SheetStatus.TO_VERIFY, Instant.now());
		FrenchGrammarSheetContent variantContent =
			new FrenchGrammarSheetContent(sheet.rule(), sheet.examples(), sheet.exceptions(), sheet.pitfalls());
		save(sheet, variantContent);
		events.publishEvent(new SheetGenerated(sheet.id(), sheet.subject(), sheet.theme(), sheet.generatedAt()));
		return sheet;
	}

	private Sheet generateFrenchWork(
			String theme,
			Subject subject,
			SheetVariantDefinition variant,
			String prompt,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages,
			List<String> context) {
		FrenchWorkSheetDraft draft = chatClient.prompt()
			.system(system -> system.text(prompt)
				.param("subject", subjectLabel(subject))
				.param("theme", theme.strip())
				.param("passages", String.join("\n\n", context))
				.param("maxQuoteWords", maxFrenchQuoteWords))
			.call()
			.entity(FrenchWorkSheetDraft.class);
		if (draft == null) {
			throw new IllegalStateException("Le modèle n'a retourné aucun contenu structuré pour la fiche.");
		}
		if (themeWasChanged(theme, draft.theme())) {
			return generateKnowledgeOnly(theme, subject, variant);
		}
		if (hasNoCourseContent(draft.courseContent())) {
			return saveKnowledgeOnly(
				theme.strip(), subject, variant, draft.generalKnowledge(), draft.limitations());
		}
		FrenchWorkCourseContent courseContent = requiredValue(
			draft.courseContent(), "Le contenu issu des sources est absent.");
		Map<String, SheetSource> citedSources = new LinkedHashMap<>();
		SheetStatement summary = requiredValue(courseContent.summary(), "Le résumé de l'œuvre est absent.");
		requiredText(summary.text(), "Le résumé de l'œuvre est vide.");
		addCitationIds(summary.sourceIds(), sourceCatalog, citedSources);
		List<FrenchWorkCharacter> characters = new ArrayList<>();
		for (FrenchWorkCharacter character : requiredList(courseContent.characters(), "Les personnages sont absents.")) {
			requiredText(character.name(), "Le nom d'un personnage est vide.");
			requiredText(character.description(), "La description d'un personnage est vide.");
			addCitationIds(character.sourceIds(), sourceCatalog, citedSources);
			characters.add(character);
		}
		List<SheetStatement> themes = validateFrenchStatements(
			courseContent.themes(), "Les thèmes de l'œuvre sont absents.", sourceCatalog, citedSources);
		List<SheetStatement> techniques = validateFrenchStatements(
			courseContent.writingTechniques(), "Les procédés d'écriture sont absents.", sourceCatalog, citedSources);
		List<FrenchWorkQuote> quotes = new ArrayList<>();
		for (FrenchWorkQuote quote : requiredList(courseContent.quotes(), "Les citations sont absentes.")) {
			String text = requiredText(quote.text(), "Une citation est vide.");
			int wordCount = text.split("\\s+").length;
			if (wordCount > maxFrenchQuoteWords) {
				throw new IllegalStateException("La fiche est refusée : une citation dépasse la limite de "
					+ maxFrenchQuoteWords + " mots.");
			}
			addFrenchVerbatimCitation(text, quote.sourceIds(), sourceCatalog, sourcePassages, citedSources,
				"la citation doit apparaître exactement dans un passage de cours cité.");
			quotes.add(new FrenchWorkQuote(text, quote.sourceIds()));
		}
		requireFrenchSources(citedSources);
		List<SheetGeneralKnowledge> generalKnowledge = validateGeneralKnowledge(draft.generalKnowledge());
		FrenchWorkSheet sheet = new FrenchWorkSheet(
			UUID.randomUUID(), subject, theme.strip(),
			variant.sheetType(), variant.schemaVersion(), List.of(), summary, characters, themes, techniques,
			quotes, generalKnowledge, requiredList(draft.limitations(), "Les limites sont absentes."),
			List.copyOf(citedSources.values()), dev.mickablondo.cartable.sheet.model.SheetStatus.TO_VERIFY, Instant.now());
		FrenchWorkSheetContent variantContent = new FrenchWorkSheetContent(
			sheet.summary(), sheet.characters(), sheet.themes(), sheet.writingTechniques(), sheet.quotes());
		save(sheet, variantContent);
		events.publishEvent(new SheetGenerated(sheet.id(), sheet.subject(), sheet.theme(), sheet.generatedAt()));
		return sheet;
	}

	private Sheet generateFrenchMethod(
			String theme,
			Subject subject,
			SheetVariantDefinition variant,
			String prompt,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages,
			List<String> context) {
		FrenchMethodSheetDraft draft = chatClient.prompt()
			.system(system -> system.text(prompt)
				.param("subject", subjectLabel(subject))
				.param("theme", theme.strip())
				.param("passages", String.join("\n\n", context)))
			.call()
			.entity(FrenchMethodSheetDraft.class);
		if (draft == null) {
			throw new IllegalStateException("Le modèle n'a retourné aucun contenu structuré pour la fiche.");
		}
		if (themeWasChanged(theme, draft.theme())) {
			return generateKnowledgeOnly(theme, subject, variant);
		}
		if (hasNoCourseContent(draft.courseContent())) {
			return saveKnowledgeOnly(
				theme.strip(), subject, variant, draft.generalKnowledge(), draft.limitations());
		}
		FrenchMethodCourseContent courseContent = requiredValue(
			draft.courseContent(), "Le contenu issu des sources est absent.");
		Map<String, SheetSource> citedSources = new LinkedHashMap<>();
		List<FrenchMethodStep> steps = new ArrayList<>();
		for (FrenchMethodStep step : requiredList(courseContent.steps(), "Les étapes de la méthode sont absentes.")) {
			requiredText(step.instruction(), "Une étape de méthode est vide.");
			addCitationIds(step.sourceIds(), sourceCatalog, citedSources);
			steps.add(step);
		}
		if (steps.isEmpty()) {
			throw new IllegalStateException("Une méthode de français doit contenir au moins une étape.");
		}
		List<SheetStatement> tips = validateFrenchStatements(
			courseContent.tips(), "Les conseils de méthode sont absents.", sourceCatalog, citedSources);
		requireFrenchSources(citedSources);
		List<SheetGeneralKnowledge> generalKnowledge = validateGeneralKnowledge(draft.generalKnowledge());
		FrenchMethodSheet sheet = new FrenchMethodSheet(
			UUID.randomUUID(), subject, theme.strip(),
			variant.sheetType(), variant.schemaVersion(), List.of(), steps, tips, generalKnowledge,
			requiredList(draft.limitations(), "Les limites sont absentes."), List.copyOf(citedSources.values()),
			dev.mickablondo.cartable.sheet.model.SheetStatus.TO_VERIFY, Instant.now());
		FrenchMethodSheetContent variantContent = new FrenchMethodSheetContent(sheet.steps(), sheet.tips());
		save(sheet, variantContent);
		events.publishEvent(new SheetGenerated(sheet.id(), sheet.subject(), sheet.theme(), sheet.generatedAt()));
		return sheet;
	}

	private static List<SheetStatement> validateFrenchStatements(
			List<SheetStatement> statements,
			String missingMessage,
			Map<String, SheetSource> sourceCatalog,
			Map<String, SheetSource> citedSources) {
		List<SheetStatement> validated = requiredList(statements, missingMessage);
		addCitations(validated, sourceCatalog, citedSources);
		return validated;
	}

	private static void addFrenchVerbatimCitation(
			String text,
			List<String> sourceIds,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages,
			Map<String, SheetSource> citedSources,
			String failureMessage) {
		addCitationIds(sourceIds, sourceCatalog, citedSources);
		boolean copiedFromCourse = sourceIds.stream()
			.filter(sourceId -> isCourseSource(sourceId, sourceCatalog))
			.map(sourcePassages::get)
			.filter(java.util.Objects::nonNull)
			.anyMatch(passage -> passage.contains(text));
		if (!copiedFromCourse) {
			throw new IllegalStateException("La fiche est refusée : " + failureMessage);
		}
	}

	private static void requireFrenchSources(Map<String, SheetSource> citedSources) {
		if (citedSources.isEmpty()) {
			throw new IllegalStateException("La fiche est refusée : elle ne cite aucune source.");
		}
	}

	private static void addCoursePassages(
			List<CoursePassage> passages,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages,
			List<String> context,
			Subject subject) {
		for (int index = 0; index < passages.size(); index++) {
			CoursePassage passage = passages.get(index);
			String id = "C" + (index + 1);
			sourceCatalog.put(id, new SheetSource(
				id, "COURSE", passage.sourceFile(), passage.chapter(), null, null, null));
			sourcePassages.put(id, passage.text());
			context.add("""
				[%s] Origine : cours ; matière : %s ; chapitre : %s ; fichier : %s
				Texte : %s
				""".formatted(id, subjectLabel(subject), passage.chapter(), passage.sourceFile(), passage.text()).strip());
		}
	}

	private static void addReferencePassages(
			List<ReferencePassage> passages,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages,
			List<String> context,
			Subject subject) {
		for (int index = 0; index < passages.size(); index++) {
			ReferencePassage passage = passages.get(index);
			String id = "R" + (index + 1);
			sourceCatalog.put(id, new SheetSource(
				id,
				"OFFICIAL_REFERENCE",
				passage.sourceFile(),
				passage.chapter(),
				passage.title(),
				passage.sourceUrl(),
				passage.publicationDate()));
			sourcePassages.put(id, passage.text());
			context.add("""
				[%s] Origine : référentiel officiel ; matière : %s ; titre : %s ; chapitre : %s ;
				fichier : %s ; URL : %s ; date de publication : %s
				Texte : %s
				""".formatted(
					id,
					subjectLabel(subject),
					passage.title(),
					passage.chapter(),
					passage.sourceFile(),
					passage.sourceUrl(),
					passage.publicationDate(),
					passage.text()).strip());
		}
	}

	private static List<SheetSource> validateAndResolveSources(
			SheetCourseContent courseContent, Map<String, SheetSource> sourceCatalog) {
		Map<String, SheetSource> citedSources = new LinkedHashMap<>();
		addCitations(courseContent.keyConcepts(), sourceCatalog, citedSources);
		addDefinitionCitations(courseContent.definitions(), sourceCatalog, citedSources);
		addCitations(courseContent.landmarks(), sourceCatalog, citedSources);
		if (citedSources.isEmpty()) {
			throw new IllegalStateException("La fiche est refusée : elle ne cite aucune source.");
		}
		return List.copyOf(citedSources.values());
	}

	private Sheet generateHistoryGeography(
			String theme,
			Subject subject,
			SheetVariantDefinition variant,
			String prompt,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages,
			List<String> context) {
		HistoryGeographySheetDraft draft = chatClient.prompt()
			.system(system -> system.text(prompt)
				.param("subject", subjectLabel(subject))
				.param("theme", theme.strip())
				.param("passages", String.join("\n\n", context)))
			.call()
			.entity(HistoryGeographySheetDraft.class);
		if (draft == null) {
			throw new IllegalStateException("Le modèle n'a retourné aucun contenu structuré pour la fiche.");
		}
		if (themeWasChanged(theme, draft.theme())) {
			return generateKnowledgeOnly(theme, subject, variant);
		}
		if (hasNoCourseContent(draft.courseContent())) {
			return saveKnowledgeOnly(
				theme.strip(), subject, variant, draft.generalKnowledge(), draft.limitations());
		}

		HistoryGeographyCourseContent courseContent = requiredValue(
			draft.courseContent(), "Le contenu issu des sources est absent.");
		List<SheetSource> citedSources = validateAndResolveHistoryGeographySources(
			courseContent, sourceCatalog, sourcePassages);
		List<SheetGeneralKnowledge> generalKnowledge = validateGeneralKnowledge(draft.generalKnowledge());
		Instant generatedAt = Instant.now();
		HistoryGeographySheet sheet = new HistoryGeographySheet(
			UUID.randomUUID(),
			subject,
			theme.strip(),
			variant.sheetType(),
			variant.schemaVersion(),
			requiredList(courseContent.keyConcepts(), "Les notions clés sont absentes."),
			requiredList(courseContent.chronology(), "La chronologie est absente."),
			requiredList(courseContent.characters(), "Les personnages sont absents."),
			requiredList(courseContent.definitions(), "Les notions à définir sont absentes."),
			requiredList(courseContent.spatialLandmarks(), "Les repères spatiaux sont absents."),
			generalKnowledge,
			requiredList(draft.limitations(), "Les limites sont absentes."),
			citedSources,
			dev.mickablondo.cartable.sheet.model.SheetStatus.TO_VERIFY,
			generatedAt);
		HistoryGeographySheetContent variantContent = new HistoryGeographySheetContent(
			sheet.chronology(),
			sheet.characters(),
			sheet.definitions(),
			sheet.spatialLandmarks());

		save(sheet, variantContent);
		events.publishEvent(new SheetGenerated(sheet.id(), sheet.subject(), sheet.theme(), sheet.generatedAt()));
		return sheet;
	}

	private static List<SheetSource> validateAndResolveHistoryGeographySources(
			HistoryGeographyCourseContent courseContent,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages) {
		Map<String, SheetSource> citedSources = new LinkedHashMap<>();
		addCitations(courseContent.keyConcepts(), sourceCatalog, citedSources);
		addDefinitionCitations(courseContent.definitions(), sourceCatalog, citedSources);

		for (HistoryGeographyEvent event : requiredList(
				courseContent.chronology(), "La chronologie est absente.")) {
			String date = requiredText(event.date(), "Une date de la chronologie est vide.");
			requiredText(event.event(), "Un événement de la chronologie est vide.");
			addCitationIds(event.sourceIds(), sourceCatalog, citedSources);
			boolean dateIsCited = event.sourceIds().stream()
				.map(sourcePassages::get)
				.filter(java.util.Objects::nonNull)
				.anyMatch(passage -> passage.contains(date));
			if (!dateIsCited) {
				throw new IllegalStateException(
					"La fiche est refusée : la date « " + date + " » n'apparaît dans aucun des passages cités.");
			}
		}
		for (HistoryGeographyCharacter character : requiredList(
				courseContent.characters(), "Les personnages sont absents.")) {
			requiredText(character.name(), "Un nom de personnage est vide.");
			requiredText(character.role(), "Le rôle d'un personnage est vide.");
			addCitationIds(character.sourceIds(), sourceCatalog, citedSources);
		}
		for (HistoryGeographyLandmark landmark : requiredList(
				courseContent.spatialLandmarks(), "Les repères spatiaux sont absents.")) {
			requiredText(landmark.place(), "Un lieu est vide.");
			addCitationIds(landmark.sourceIds(), sourceCatalog, citedSources);
		}
		if (citedSources.isEmpty()) {
			throw new IllegalStateException("La fiche est refusée : elle ne cite aucune source.");
		}
		return List.copyOf(citedSources.values());
	}

	private Sheet generateMath(
			String theme,
			Subject subject,
			SheetVariantDefinition variant,
			String prompt,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages,
			List<String> context) {
		MathSheetDraft draft;
		try {
			draft = chatClient.prompt()
				.options(OllamaChatOptions.builder().format("json").disableThinking())
				.system(system -> system.text(prompt)
					.param("subject", subjectLabel(subject))
					.param("theme", theme.strip())
					.param("passages", String.join("\n\n", context)))
				.call()
				.entity(MathSheetDraft.class);
		}
		catch (JacksonException exception) {
			throw new SheetGenerationException(
				"Le modèle a retourné une réponse structurée invalide pour la fiche. Réessayez la génération.",
				exception);
		}
		MathSheet sheet;
		MathSheetContent variantContent;
		try {
			if (draft == null) {
				throw new IllegalStateException("Le modèle n'a retourné aucun contenu structuré pour la fiche.");
			}
			if (themeWasChanged(theme, draft.theme())) {
				return generateKnowledgeOnly(theme, subject, variant);
			}
			if (hasNoCourseContent(draft.courseContent())) {
				return generateKnowledgeOnly(theme, subject, variant);
			}

			MathCourseContent courseContent = requiredValue(
				draft.courseContent(), "Le contenu issu des sources est absent.");
			MathValidatedContent validated = validateMathCourseContent(courseContent, sourceCatalog, sourcePassages);
			List<SheetGeneralKnowledge> generalKnowledge = validateMathGeneralKnowledge(draft.generalKnowledge());
			List<String> limitations = new ArrayList<>(
				requiredList(draft.limitations(), "Les limites sont absentes."));
			if (validated.examplesOmitted()) {
				limitations.add(
					"Un ou plusieurs exemples proposés n'ont pas pu être vérifiés dans le cours et ont été omis.");
			}
			if (sourcePassages.entrySet().stream()
					.anyMatch(entry -> isCourseSource(entry.getKey(), sourceCatalog)
						&& containsFormulaWarning(entry.getValue()))
					&& limitations.stream().noneMatch(SheetGenerationServiceImpl::containsFormulaWarning)) {
				limitations.add(
					"Le cours contient [formule à vérifier] : vérifiez la transcription de la formule avant de l'utiliser.");
			}

			sheet = new MathSheet(
				UUID.randomUUID(),
				subject,
				theme.strip(),
				variant.sheetType(),
				variant.schemaVersion(),
				requiredList(courseContent.keyConcepts(), "Les notions clés sont absentes."),
				requiredList(courseContent.definitions(), "Les définitions sont absentes."),
				requiredList(courseContent.properties(), "Les propriétés sont absentes."),
				requiredList(courseContent.theorems(), "Les théorèmes sont absents."),
				validated.formulas(),
				requiredList(courseContent.methods(), "Les méthodes sont absentes."),
				requiredList(courseContent.commonErrors(), "Les erreurs fréquentes sont absentes."),
				validated.examples(),
				generalKnowledge,
				limitations,
				validated.sources(),
				dev.mickablondo.cartable.sheet.model.SheetStatus.TO_VERIFY,
				Instant.now());
			variantContent = new MathSheetContent(
				sheet.definitions(),
				sheet.properties(),
				sheet.theorems(),
				sheet.formulas(),
				sheet.methods(),
				sheet.commonErrors(),
				sheet.examples());
		}
		catch (SheetGenerationException exception) {
			throw exception;
		}
		catch (IllegalStateException exception) {
			throw new SheetGenerationException(exception.getMessage(), exception);
		}
		save(sheet, variantContent);
		events.publishEvent(new SheetGenerated(sheet.id(), sheet.subject(), sheet.theme(), sheet.generatedAt()));
		return sheet;
	}

	private static MathValidatedContent validateMathCourseContent(
			MathCourseContent content,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages) {
		Map<String, SheetSource> citedSources = new LinkedHashMap<>();
		addCitations(content.keyConcepts(), sourceCatalog, citedSources);
		addDefinitionCitations(content.definitions(), sourceCatalog, citedSources);
		for (MathProperty property : requiredList(content.properties(), "Les propriétés sont absentes.")) {
			requiredText(property.name(), "Le nom d'une propriété est vide.");
			requiredText(property.statement(), "L'énoncé d'une propriété est vide.");
			addCitationIds(property.sourceIds(), sourceCatalog, citedSources);
		}
		for (MathTheorem theorem : requiredList(content.theorems(), "Les théorèmes sont absents.")) {
			requiredText(theorem.name(), "Le nom d'un théorème est vide.");
			requiredText(theorem.statement(), "L'énoncé d'un théorème est vide.");
			addCitationIds(theorem.sourceIds(), sourceCatalog, citedSources);
		}

		List<MathFormula> formulas = new ArrayList<>();
		for (MathFormulaDraft formula : requiredList(content.formulas(), "Les formules sont absentes.")) {
			requiredText(formula.name(), "Le nom d'une formule est vide.");
			requiredText(formula.latex(), "Une formule est vide.");
			requiredText(formula.explanation(), "L'explication d'une formule est vide.");
			addCitationIds(formula.sourceIds(), sourceCatalog, citedSources);
			boolean requiresVerification = formula.sourceIds().stream()
				.filter(sourceId -> isCourseSource(sourceId, sourceCatalog))
				.map(sourcePassages::get)
				.filter(java.util.Objects::nonNull)
				.anyMatch(SheetGenerationServiceImpl::containsFormulaWarning);
			formulas.add(new MathFormula(
				formula.name().strip(),
				formula.latex(),
				formula.explanation().strip(),
				formula.sourceIds(),
				requiresVerification));
		}
		for (MathMethod method : requiredList(content.methods(), "Les méthodes sont absentes.")) {
			requiredText(method.name(), "Le nom d'une méthode est vide.");
			List<String> steps = requiredList(method.steps(), "Les étapes d'une méthode sont absentes.");
			if (steps.isEmpty()) {
				throw new IllegalStateException("Une méthode doit contenir au moins une étape.");
			}
			steps.forEach(step -> requiredText(step, "Une étape de méthode est vide."));
			addCitationIds(method.sourceIds(), sourceCatalog, citedSources);
		}
		for (MathCommonError error : requiredList(content.commonErrors(), "Les erreurs fréquentes sont absentes.")) {
			requiredText(error.error(), "Une erreur fréquente est vide.");
			requiredText(error.correction(), "La correction d'une erreur fréquente est vide.");
			addCitationIds(error.sourceIds(), sourceCatalog, citedSources);
		}
		List<MathExample> examples = new ArrayList<>();
		List<MathExample> proposedExamples = content.examples();
		boolean examplesOmitted = proposedExamples == null;
		for (MathExample example : proposedExamples == null ? List.<MathExample>of() : proposedExamples) {
			if (example.text() == null || example.text().isBlank()) {
				examplesOmitted = true;
				continue;
			}
			String text = example.text().strip();
			List<String> verifiedSourceIds = List.of();
			if (example.sourceIds() != null) {
				verifiedSourceIds = example.sourceIds().stream()
					.filter(sourceCatalog::containsKey)
					.filter(sourceId -> isCourseSource(sourceId, sourceCatalog))
					.filter(sourceId -> {
						String passage = sourcePassages.get(sourceId);
						return passage != null && passage.contains(text);
					})
					.distinct()
					.toList();
			}
			if (verifiedSourceIds.isEmpty()) {
				examplesOmitted = true;
				continue;
			}
			addCitationIds(verifiedSourceIds, sourceCatalog, citedSources);
			examples.add(new MathExample(text, verifiedSourceIds));
		}
		if (citedSources.isEmpty()) {
			throw new IllegalStateException("La fiche est refusée : elle ne cite aucune source.");
		}
		return new MathValidatedContent(
			List.copyOf(formulas), List.copyOf(examples), List.copyOf(citedSources.values()), examplesOmitted);
	}

	private Sheet generatePhysicsChemistry(
			String theme,
			Subject subject,
			SheetVariantDefinition variant,
			String prompt,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages,
			List<String> context) {
		PhysicsChemistrySheetDraft draft = chatClient.prompt()
			.system(system -> system.text(prompt)
				.param("subject", subjectLabel(subject))
				.param("theme", theme.strip())
				.param("passages", String.join("\n\n", context)))
			.call()
			.entity(PhysicsChemistrySheetDraft.class);
		if (draft == null) {
			throw new IllegalStateException("Le modèle n'a retourné aucun contenu structuré pour la fiche.");
		}
		if (themeWasChanged(theme, draft.theme())) {
			return generateKnowledgeOnly(theme, subject, variant);
		}
		if (hasNoCourseContent(draft.courseContent())) {
			return saveKnowledgeOnly(
				theme.strip(), subject, variant, draft.generalKnowledge(), draft.limitations());
		}

		PhysicsChemistryCourseContent courseContent = requiredValue(
			draft.courseContent(), "Le contenu issu des sources est absent.");
		PhysicsValidatedContent validated =
			validatePhysicsChemistryCourseContent(courseContent, sourceCatalog, sourcePassages);
		PhysicsChemistrySheet sheet = new PhysicsChemistrySheet(
			UUID.randomUUID(),
			subject,
			theme.strip(),
			variant.sheetType(),
			variant.schemaVersion(),
			requiredList(courseContent.keyConcepts(), "Les notions clés sont absentes."),
			requiredList(courseContent.definitions(), "Les définitions sont absentes."),
			requiredList(courseContent.laws(), "Les lois sont absentes."),
			validated.formulas(),
			validateMathGeneralKnowledge(draft.generalKnowledge()),
			scienceLimitations(draft.limitations(), sourcePassages, sourceCatalog),
			validated.sources(),
			dev.mickablondo.cartable.sheet.model.SheetStatus.TO_VERIFY,
			Instant.now());
		PhysicsChemistrySheetContent variantContent = new PhysicsChemistrySheetContent(
			sheet.definitions(), sheet.laws(), sheet.formulasAndEquations());
		save(sheet, variantContent);
		events.publishEvent(new SheetGenerated(sheet.id(), sheet.subject(), sheet.theme(), sheet.generatedAt()));
		return sheet;
	}

	private static PhysicsValidatedContent validatePhysicsChemistryCourseContent(
			PhysicsChemistryCourseContent content,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages) {
		Map<String, SheetSource> citedSources = new LinkedHashMap<>();
		addCitations(content.keyConcepts(), sourceCatalog, citedSources);
		addDefinitionCitations(content.definitions(), sourceCatalog, citedSources);
		addCitations(content.laws(), sourceCatalog, citedSources);
		List<PhysicsChemistryFormula> formulas = new ArrayList<>();
		for (PhysicsChemistryFormulaDraft formula : requiredList(
				content.formulasAndEquations(), "Les formules et équations sont absentes.")) {
			String name = requiredText(formula.name(), "Le nom d'une formule est vide.");
			String expression = requiredText(formula.expression(), "Une formule est vide.");
			String explanation = requiredText(formula.explanation(), "L'explication d'une formule est vide.");
			addCitationIds(formula.sourceIds(), sourceCatalog, citedSources);
			requireVerbatimCourseText(expression, formula.sourceIds(), sourceCatalog, sourcePassages,
				"l'expression doit être recopiée exactement depuis un passage de cours cité.");
			List<PhysicsChemistryQuantity> quantities = new ArrayList<>();
			for (PhysicsChemistryQuantity quantity : requiredList(
					formula.quantities(), "Les grandeurs d'une formule sont absentes.")) {
				String symbol = requiredText(quantity.symbol(), "Le symbole d'une grandeur est vide.");
				String quantityName = requiredText(quantity.name(), "Le nom d'une grandeur est vide.");
				String unit = requiredText(quantity.unit(), "L'unité d'une grandeur est vide.");
				addCitationIds(quantity.sourceIds(), sourceCatalog, citedSources);
				requireVerbatimCourseText(symbol, quantity.sourceIds(), sourceCatalog, sourcePassages,
					"le symbole doit apparaître dans un passage de cours cité.");
				requireVerbatimCourseText(quantityName, quantity.sourceIds(), sourceCatalog, sourcePassages,
					"le nom doit apparaître dans un passage de cours cité.");
				requireVerbatimCourseText(unit, quantity.sourceIds(), sourceCatalog, sourcePassages,
					"l'unité doit être recopiée depuis un passage de cours cité.");
				quantities.add(new PhysicsChemistryQuantity(
					symbol, quantityName, unit, List.copyOf(quantity.sourceIds())));
			}
			boolean requiresVerification = formula.sourceIds().stream()
				.filter(sourceId -> isCourseSource(sourceId, sourceCatalog))
				.map(sourcePassages::get)
				.filter(java.util.Objects::nonNull)
				.anyMatch(SheetGenerationServiceImpl::containsFormulaWarning);
			formulas.add(new PhysicsChemistryFormula(
				name, expression, explanation, quantities, formula.sourceIds(), requiresVerification));
		}
		requireCitedScienceSources(citedSources);
		return new PhysicsValidatedContent(List.copyOf(formulas), List.copyOf(citedSources.values()));
	}

	private Sheet generateLifeEarthSciences(
			String theme,
			Subject subject,
			SheetVariantDefinition variant,
			String prompt,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages,
			List<String> context) {
		LifeEarthSheetDraft draft = chatClient.prompt()
			.system(system -> system.text(prompt)
				.param("subject", subjectLabel(subject))
				.param("theme", theme.strip())
				.param("passages", String.join("\n\n", context)))
			.call()
			.entity(LifeEarthSheetDraft.class);
		if (draft == null) {
			throw new IllegalStateException("Le modèle n'a retourné aucun contenu structuré pour la fiche.");
		}
		if (themeWasChanged(theme, draft.theme())) {
			return generateKnowledgeOnly(theme, subject, variant);
		}
		if (hasNoCourseContent(draft.courseContent())) {
			return saveKnowledgeOnly(
				theme.strip(), subject, variant, draft.generalKnowledge(), draft.limitations());
		}

		LifeEarthCourseContent courseContent = requiredValue(
			draft.courseContent(), "Le contenu issu des sources est absent.");
		Map<String, SheetSource> citedSources = validateLifeEarthCourseContent(courseContent, sourceCatalog);
		LifeEarthSciencesSheet sheet = new LifeEarthSciencesSheet(
			UUID.randomUUID(),
			subject,
			theme.strip(),
			variant.sheetType(),
			variant.schemaVersion(),
			requiredList(courseContent.keyConcepts(), "Les notions clés sont absentes."),
			requiredList(courseContent.definitions(), "Les définitions sont absentes."),
			requiredList(courseContent.structures(), "Les structures sont absentes."),
			requiredList(courseContent.processes(), "Les processus sont absents."),
			requiredList(courseContent.observations(), "Les observations sont absentes."),
			requiredList(courseContent.conclusions(), "Les conclusions sont absentes."),
			validateMathGeneralKnowledge(draft.generalKnowledge()),
			scienceLimitations(draft.limitations(), sourcePassages, sourceCatalog),
			List.copyOf(citedSources.values()),
			dev.mickablondo.cartable.sheet.model.SheetStatus.TO_VERIFY,
			Instant.now());
		LifeEarthSheetContent variantContent = new LifeEarthSheetContent(
			sheet.definitions(), sheet.structures(), sheet.processes(), sheet.observations(), sheet.conclusions());
		save(sheet, variantContent);
		events.publishEvent(new SheetGenerated(sheet.id(), sheet.subject(), sheet.theme(), sheet.generatedAt()));
		return sheet;
	}

	private static Map<String, SheetSource> validateLifeEarthCourseContent(
			LifeEarthCourseContent content, Map<String, SheetSource> sourceCatalog) {
		Map<String, SheetSource> citedSources = new LinkedHashMap<>();
		addCitations(content.keyConcepts(), sourceCatalog, citedSources);
		addDefinitionCitations(content.definitions(), sourceCatalog, citedSources);
		for (LifeEarthStructure structure : requiredList(content.structures(), "Les structures sont absentes.")) {
			requiredText(structure.name(), "Le nom d'une structure est vide.");
			requiredText(structure.role(), "Le rôle d'une structure est vide.");
			addCitationIds(structure.sourceIds(), sourceCatalog, citedSources);
		}
		for (LifeEarthProcess process : requiredList(content.processes(), "Les processus sont absents.")) {
			requiredText(process.name(), "Le nom d'un processus est vide.");
			addCitationIds(process.sourceIds(), sourceCatalog, citedSources);
			List<SheetStatement> steps = requiredList(process.steps(), "Les étapes d'un processus sont absentes.");
			if (steps.isEmpty()) {
				throw new IllegalStateException("Un processus doit contenir au moins une étape.");
			}
			addCitations(steps, sourceCatalog, citedSources);
		}
		addCitations(content.observations(), sourceCatalog, citedSources);
		addCitations(content.conclusions(), sourceCatalog, citedSources);
		requireCitedScienceSources(citedSources);
		return citedSources;
	}

	private Sheet generateTechnology(
			String theme,
			Subject subject,
			SheetVariantDefinition variant,
			String prompt,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages,
			List<String> context) {
		TechnologySheetDraft draft = chatClient.prompt()
			.system(system -> system.text(prompt)
				.param("subject", subjectLabel(subject))
				.param("theme", theme.strip())
				.param("passages", String.join("\n\n", context)))
			.call()
			.entity(TechnologySheetDraft.class);
		if (draft == null) {
			throw new IllegalStateException("Le modèle n'a retourné aucun contenu structuré pour la fiche.");
		}
		if (themeWasChanged(theme, draft.theme())) {
			return generateKnowledgeOnly(theme, subject, variant);
		}
		if (hasNoCourseContent(draft.courseContent())) {
			return saveKnowledgeOnly(
				theme.strip(), subject, variant, draft.generalKnowledge(), draft.limitations());
		}

		TechnologyCourseContent courseContent = requiredValue(
			draft.courseContent(), "Le contenu issu des sources est absent.");
		Map<String, SheetSource> citedSources = validateTechnologyCourseContent(courseContent, sourceCatalog);
		TechnologySheet sheet = new TechnologySheet(
			UUID.randomUUID(),
			subject,
			theme.strip(),
			variant.sheetType(),
			variant.schemaVersion(),
			requiredList(courseContent.keyConcepts(), "Les notions clés sont absentes."),
			requiredList(courseContent.definitions(), "Les définitions sont absentes."),
			requiredValue(courseContent.purpose(), "Le besoin ou le but est absent."),
			requiredList(courseContent.functions(), "Les fonctions sont absentes."),
			requiredList(courseContent.components(), "Les composants sont absents."),
			requiredList(courseContent.operatingPrinciple(), "Le principe de fonctionnement est absent."),
			validateMathGeneralKnowledge(draft.generalKnowledge()),
			scienceLimitations(draft.limitations(), sourcePassages, sourceCatalog),
			List.copyOf(citedSources.values()),
			dev.mickablondo.cartable.sheet.model.SheetStatus.TO_VERIFY,
			Instant.now());
		TechnologySheetContent variantContent = new TechnologySheetContent(
			sheet.definitions(), sheet.purpose(), sheet.functions(), sheet.components(), sheet.operatingPrinciple());
		save(sheet, variantContent);
		events.publishEvent(new SheetGenerated(sheet.id(), sheet.subject(), sheet.theme(), sheet.generatedAt()));
		return sheet;
	}

	private Sheet generateKnowledgeOnly(String theme, Subject subject, SheetVariantDefinition variant) {
		String promptResource = subject == Subject.MATHEMATICS && "MATH".equals(variant.sheetType())
			? "classpath:prompts/sheet-generation-math-knowledge-only.st"
			: "classpath:prompts/sheet-generation-knowledge-only.st";
		String prompt = readPrompt(resourceLoader.getResource(promptResource));
		KnowledgeOnlySheetDraft draft = chatClient.prompt()
			.system(system -> system.text(prompt)
				.param("subject", subjectLabel(subject))
				.param("sheetType", variant.sheetType())
				.param("theme", theme.strip()))
			.call()
			.entity(KnowledgeOnlySheetDraft.class);
		if (draft == null) {
			throw new IllegalStateException("Le modèle n'a retourné aucun contenu structuré pour la fiche.");
		}
		return saveKnowledgeOnly(theme.strip(), subject, variant, draft.generalKnowledge(), draft.limitations());
	}

	private static boolean themeWasChanged(String requestedTheme, String generatedTheme) {
		return generatedTheme == null
			|| !normalizeTheme(requestedTheme).equals(normalizeTheme(generatedTheme));
	}

	private static String normalizeTheme(String theme) {
		return Normalizer.normalize(theme.strip(), Normalizer.Form.NFD)
			.replaceAll("\\p{M}", "")
			.toLowerCase(java.util.Locale.FRENCH)
			.replaceAll("[^\\p{L}\\p{N}]+", " ")
			.strip();
	}

	private static boolean matchesTheme(String theme, CoursePassage passage) {
		List<String> themeTerms = new ArrayList<>();
		for (String term : normalizeTheme(theme).split(" ")) {
			String normalizedTerm = normalizeThemeTerm(term);
			if (normalizedTerm.length() > 2 && !GENERIC_THEME_TERMS.contains(normalizedTerm)) {
				themeTerms.add(normalizedTerm);
			}
		}
		if (themeTerms.isEmpty()) {
			return true;
		}

		String passageText = normalizeTheme(passage.text() + " " + passage.chapter());
		Set<String> passageTerms = new HashSet<>();
		for (String term : passageText.split(" ")) {
			passageTerms.add(normalizeThemeTerm(term));
		}
		return themeTerms.stream().anyMatch(passageTerms::contains);
	}

	private static String normalizeThemeTerm(String term) {
		return term.length() > 4 && term.endsWith("s") ? term.substring(0, term.length() - 1) : term;
	}

	private Sheet saveKnowledgeOnly(
			String theme,
			Subject subject,
			SheetVariantDefinition variant,
			List<SheetGeneralKnowledgeDraft> draftKnowledge,
			List<String> draftLimitations) {
		boolean standaloneMathSheet = subject == Subject.MATHEMATICS && "MATH".equals(variant.sheetType());
		List<SheetGeneralKnowledge> generalKnowledge = standaloneMathSheet
			? validateModelOnlyMathKnowledge(draftKnowledge)
			: switch (subject) {
				case MATHEMATICS, PHYSICS_CHEMISTRY, LIFE_AND_EARTH_SCIENCES, TECHNOLOGY ->
					validateMathGeneralKnowledge(draftKnowledge);
				default -> validateGeneralKnowledge(draftKnowledge);
			};
		if (generalKnowledge.isEmpty()) {
			throw new IllegalStateException("Le modèle n'a généré aucune connaissance pour le thème demandé.");
		}
		if (generalKnowledge.size() < 5) {
			throw new IllegalStateException("Le modèle doit fournir au moins cinq éléments utiles pour la fiche.");
		}
		List<String> limitations = new ArrayList<>(
			requiredList(draftLimitations, "Les limites sont absentes."));
		limitations.add("Aucun passage de cours pertinent n'a été utilisé. Vérifiez le contenu généré avant de l'utiliser.");

		Instant generatedAt = Instant.now();
		GenericSheetContent genericContent = new GenericSheetContent(List.of(), List.of());
		Sheet sheet = new GenericSheet(
			UUID.randomUUID(),
			subject,
			requiredText(theme, "Le thème généré est vide."),
			variant.sheetType(),
			variant.schemaVersion(),
			List.of(),
			List.of(),
			List.of(),
			generalKnowledge,
			List.copyOf(limitations),
			List.of(),
			SheetStatus.TO_VERIFY,
			generatedAt);
		save(sheet, emptyVariantContent(variant.sheetType(), genericContent));
		events.publishEvent(new SheetGenerated(sheet.id(), sheet.subject(), sheet.theme(), sheet.generatedAt()));
		return sheet;
	}

	private static Object emptyVariantContent(String sheetType, GenericSheetContent genericContent) {
		return switch (sheetType) {
			case "GENERIC" -> genericContent;
			case "HISTORY_GEOGRAPHY" -> new HistoryGeographySheetContent(
				List.of(), List.of(), List.of(), List.of());
			case "MATH" -> new MathSheetContent(
				List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
			case "FRENCH_GRAMMAR" -> new FrenchGrammarSheetContent(null, List.of(), List.of(), List.of());
			case "FRENCH_WORK" -> new FrenchWorkSheetContent(null, List.of(), List.of(), List.of(), List.of());
			case "FRENCH_METHOD" -> new FrenchMethodSheetContent(List.of(), List.of());
			case "PHYSICS_CHEMISTRY" -> new PhysicsChemistrySheetContent(List.of(), List.of(), List.of());
			case "LIFE_EARTH_SCIENCES" -> new LifeEarthSheetContent(
				List.of(), List.of(), List.of(), List.of(), List.of());
			case "TECHNOLOGY" -> new TechnologySheetContent(
				List.of(), null, List.of(), List.of(), List.of());
			default -> throw new IllegalArgumentException("Type de fiche inconnu : " + sheetType);
		};
	}

	private static boolean hasNoCourseContent(Object content) {
		return switch (content) {
			case SheetCourseContent value ->
				isEmpty(value.keyConcepts()) && isEmpty(value.definitions()) && isEmpty(value.landmarks());
			case HistoryGeographyCourseContent value ->
				isEmpty(value.keyConcepts()) && isEmpty(value.chronology()) && isEmpty(value.characters())
					&& isEmpty(value.definitions()) && isEmpty(value.spatialLandmarks());
			case MathCourseContent value ->
				isEmpty(value.keyConcepts()) && isEmpty(value.definitions()) && isEmpty(value.properties())
					&& isEmpty(value.theorems()) && isEmpty(value.formulas()) && isEmpty(value.methods())
					&& isEmpty(value.commonErrors()) && isEmpty(value.examples());
			case FrenchGrammarCourseContent value ->
				value.rule() == null && isEmpty(value.examples()) && isEmpty(value.exceptions()) && isEmpty(value.pitfalls());
			case FrenchWorkCourseContent value ->
				value.summary() == null && isEmpty(value.characters()) && isEmpty(value.themes())
					&& isEmpty(value.writingTechniques()) && isEmpty(value.quotes());
			case FrenchMethodCourseContent value -> isEmpty(value.steps()) && isEmpty(value.tips());
			case PhysicsChemistryCourseContent value ->
				isEmpty(value.keyConcepts()) && isEmpty(value.definitions()) && isEmpty(value.laws())
					&& isEmpty(value.formulasAndEquations());
			case LifeEarthCourseContent value ->
				isEmpty(value.keyConcepts()) && isEmpty(value.definitions()) && isEmpty(value.structures())
					&& isEmpty(value.processes()) && isEmpty(value.observations()) && isEmpty(value.conclusions());
			case TechnologyCourseContent value ->
				isEmpty(value.keyConcepts()) && isEmpty(value.definitions()) && value.purpose() == null
					&& isEmpty(value.functions()) && isEmpty(value.components()) && isEmpty(value.operatingPrinciple());
			case null -> true;
			default -> false;
		};
	}

	private static boolean isEmpty(List<?> values) {
		return values == null || values.isEmpty();
	}

	private static Map<String, SheetSource> validateTechnologyCourseContent(
			TechnologyCourseContent content, Map<String, SheetSource> sourceCatalog) {
		Map<String, SheetSource> citedSources = new LinkedHashMap<>();
		addCitations(content.keyConcepts(), sourceCatalog, citedSources);
		addDefinitionCitations(content.definitions(), sourceCatalog, citedSources);
		SheetStatement purpose = requiredValue(content.purpose(), "Le besoin ou le but est absent.");
		requiredText(purpose.text(), "Le besoin ou le but est vide.");
		addCitationIds(purpose.sourceIds(), sourceCatalog, citedSources);
		for (TechnologyFunction function : requiredList(content.functions(), "Les fonctions sont absentes.")) {
			requiredText(function.name(), "Le nom d'une fonction est vide.");
			requiredText(function.description(), "La description d'une fonction est vide.");
			addCitationIds(function.sourceIds(), sourceCatalog, citedSources);
		}
		for (TechnologyComponent component : requiredList(content.components(), "Les composants sont absents.")) {
			requiredText(component.name(), "Le nom d'un composant est vide.");
			requiredText(component.role(), "Le rôle d'un composant est vide.");
			addCitationIds(component.sourceIds(), sourceCatalog, citedSources);
		}
		List<SheetStatement> operatingPrinciple = requiredList(
			content.operatingPrinciple(), "Le principe de fonctionnement est absent.");
		if (operatingPrinciple.isEmpty()) {
			throw new IllegalStateException("Le principe de fonctionnement doit contenir au moins une étape.");
		}
		addCitations(operatingPrinciple, sourceCatalog, citedSources);
		requireCitedScienceSources(citedSources);
		return citedSources;
	}

	private static List<String> scienceLimitations(
			List<String> draftLimitations,
			Map<String, String> sourcePassages,
			Map<String, SheetSource> sourceCatalog) {
		List<String> limitations = new ArrayList<>(requiredList(draftLimitations, "Les limites sont absentes."));
		if (sourcePassages.entrySet().stream()
				.anyMatch(entry -> isCourseSource(entry.getKey(), sourceCatalog)
					&& containsDiagramReference(entry.getValue()))
				&& limitations.stream().noneMatch(SheetGenerationServiceImpl::containsDiagramReference)) {
			limitations.add("Un passage dépend d'un schéma ou d'une illustration, dont la lecture n'est pas prise en charge ; "
				+ "vérifiez-le dans le cours.");
		}
		if (sourcePassages.entrySet().stream()
				.anyMatch(entry -> isCourseSource(entry.getKey(), sourceCatalog)
					&& containsFormulaWarning(entry.getValue()))
				&& limitations.stream().noneMatch(SheetGenerationServiceImpl::containsFormulaWarning)) {
			limitations.add(
				"Le cours contient [formule à vérifier] : vérifiez la transcription avant de l'utiliser.");
		}
		return List.copyOf(limitations);
	}

	private static boolean containsDiagramReference(String passage) {
		return passage.toLowerCase(java.util.Locale.FRENCH)
			.matches("(?s).*\\b(?:schéma|schema|figure|diagramme|illustration)s?\\b.*");
	}

	private static void requireCitedScienceSources(Map<String, SheetSource> citedSources) {
		if (citedSources.isEmpty()) {
			throw new IllegalStateException("La fiche est refusée : elle ne cite aucune source.");
		}
	}

	private static void requireVerbatimCourseText(
			String text,
			List<String> sourceIds,
			Map<String, SheetSource> sourceCatalog,
			Map<String, String> sourcePassages,
			String failureMessage) {
		boolean copiedFromCourse = sourceIds.stream()
			.filter(sourceId -> isCourseSource(sourceId, sourceCatalog))
			.map(sourcePassages::get)
			.filter(java.util.Objects::nonNull)
			.anyMatch(passage -> passage.contains(text));
		if (!copiedFromCourse) {
			throw new IllegalStateException("La fiche est refusée : " + failureMessage);
		}
	}

	private static List<SheetGeneralKnowledge> validateMathGeneralKnowledge(
			List<SheetGeneralKnowledgeDraft> generalKnowledge) {
		return validateMathGeneralKnowledge(generalKnowledge, false);
	}

	private static List<SheetGeneralKnowledge> validateModelOnlyMathKnowledge(
			List<SheetGeneralKnowledgeDraft> generalKnowledge) {
		List<SheetGeneralKnowledge> validated = validateMathGeneralKnowledge(generalKnowledge, true);
		return validated;
	}

	private static List<SheetGeneralKnowledge> validateMathGeneralKnowledge(
			List<SheetGeneralKnowledgeDraft> generalKnowledge, boolean requireNumericVerification) {
		List<SheetGeneralKnowledge> validated = new ArrayList<>();
		for (SheetGeneralKnowledgeDraft item : requiredList(
				generalKnowledge, "Le complément de connaissances générales est absent.")) {
			String text = requiredText(item.text(), "Un élément du complément de connaissances générales est vide.");
			if (containsFormula(text) && !text.toLowerCase(java.util.Locale.FRENCH).contains("à vérifier")) {
				text = text + " (à vérifier)";
			}
			if (requireNumericVerification && text.matches("(?s).*\\d.*")
					&& !text.toLowerCase(java.util.Locale.FRENCH).contains("à vérifier")) {
				text = text + " (à vérifier)";
			}
			validated.add(new SheetGeneralKnowledge(text, SheetKnowledgeOrigin.GENERAL_KNOWLEDGE));
		}
		return List.copyOf(validated);
	}

	private static boolean containsFormula(String text) {
		return text.contains("$")
			|| text.contains("\\(")
			|| text.contains("\\[")
			|| text.matches("(?s).*\\b[A-Za-z][A-Za-z0-9]*(?:\\^?\\d|[²³])?\\s*[=<>≤≥]\\s*[-+]?\\w.*");
	}

	private static boolean isCourseSource(String sourceId, Map<String, SheetSource> sourceCatalog) {
		SheetSource source = sourceCatalog.get(sourceId);
		return source != null && "COURSE".equals(source.origin());
	}

	private static boolean containsFormulaWarning(String passage) {
		return passage.contains("[formule à vérifier]");
	}

	private record MathValidatedContent(
			List<MathFormula> formulas,
			List<MathExample> examples,
			List<SheetSource> sources,
			boolean examplesOmitted) {
	}

	private record PhysicsValidatedContent(
			List<PhysicsChemistryFormula> formulas, List<SheetSource> sources) {
	}

	private static List<SheetGeneralKnowledge> validateGeneralKnowledge(
			List<SheetGeneralKnowledgeDraft> generalKnowledge) {
		List<SheetGeneralKnowledge> validated = new ArrayList<>();
		for (SheetGeneralKnowledgeDraft item : requiredList(
				generalKnowledge, "Le complément de connaissances générales est absent.")) {
			requiredText(item.text(), "Un élément du complément de connaissances générales est vide.");
			validated.add(new SheetGeneralKnowledge(item.text().strip(), SheetKnowledgeOrigin.GENERAL_KNOWLEDGE));
		}
		return List.copyOf(validated);
	}

	private static void addCitations(
			List<SheetStatement> statements,
			Map<String, SheetSource> sourceCatalog,
			Map<String, SheetSource> citedSources) {
		for (SheetStatement statement : requiredList(statements, "Un élément de la fiche est absent.")) {
			requiredText(statement.text(), "Un élément de la fiche est vide.");
			addCitationIds(statement.sourceIds(), sourceCatalog, citedSources);
		}
	}

	private static void addDefinitionCitations(
			List<SheetDefinition> definitions,
			Map<String, SheetSource> sourceCatalog,
			Map<String, SheetSource> citedSources) {
		for (SheetDefinition definition : requiredList(definitions, "Une définition de la fiche est absente.")) {
			requiredText(definition.term(), "Un terme de définition est vide.");
			requiredText(definition.definition(), "Une définition est vide.");
			addCitationIds(definition.sourceIds(), sourceCatalog, citedSources);
		}
	}

	private static void addCitationIds(
			List<String> sourceIds,
			Map<String, SheetSource> sourceCatalog,
			Map<String, SheetSource> citedSources) {
		if (sourceIds == null || sourceIds.isEmpty()) {
			throw new SheetGenerationException(
				"La fiche est refusée : chaque élément doit citer au moins une source.");
		}
		for (String sourceId : sourceIds) {
			SheetSource source = sourceCatalog.get(sourceId);
			if (source == null) {
				throw new SheetGenerationException(
					"La fiche est refusée : l'identifiant de source '" + sourceId + "' ne correspond à aucun passage fourni.");
			}
			citedSources.put(sourceId, source);
		}
	}

	private void save(Sheet sheet, Object variantContent) {
		List<SheetDefinition> legacyDefinitions = variantContent instanceof GenericSheetContent genericContent
			? genericContent.definitions()
			: List.of();
		List<SheetStatement> legacyLandmarks = variantContent instanceof GenericSheetContent genericContent
			? genericContent.landmarks()
			: List.of();
		try {
			int updatedRows = jdbcTemplate.update("""
				INSERT INTO sheet
					(id, subject, theme, sheet_type, schema_version, variant_data, key_concepts,
					 definitions, landmarks, general_knowledge, limitations, sources, status, generated_at)
				VALUES (?, ?, ?, ?, ?, ?::jsonb, ?::jsonb, ?::jsonb, ?::jsonb, ?::jsonb, ?::jsonb,
					?::jsonb, ?, ?)
				""",
				sheet.id(),
				sheet.subject().name(),
				sheet.theme(),
				sheet.sheetType(),
				sheet.schemaVersion(),
				jsonMapper.writeValueAsString(variantContent),
				jsonMapper.writeValueAsString(sheet.keyConcepts()),
				jsonMapper.writeValueAsString(legacyDefinitions),
				jsonMapper.writeValueAsString(legacyLandmarks),
				jsonMapper.writeValueAsString(sheet.generalKnowledge()),
				jsonMapper.writeValueAsString(sheet.limitations()),
				jsonMapper.writeValueAsString(sheet.sources()),
				sheet.status().name(),
				Timestamp.from(sheet.generatedAt()));
			if (updatedRows != 1) {
				throw new IllegalStateException("La fiche n'a pas été enregistrée en base.");
			}
		}
		catch (tools.jackson.core.JacksonException exception) {
			throw new IllegalStateException("Impossible d'enregistrer le contenu structuré de la fiche.", exception);
		}
	}

	private static String readPrompt(Resource resource) {
		try (var input = resource.getInputStream()) {
			return new String(input.readAllBytes(), StandardCharsets.UTF_8);
		}
		catch (java.io.IOException exception) {
			throw new IllegalStateException("Impossible de lire le prompt de génération de fiche.", exception);
		}
	}

	private static String subjectLabel(Subject subject) {
		return switch (subject) {
			case MATHEMATICS -> "mathématiques";
			case FRENCH -> "français";
			case HISTORY_GEOGRAPHY -> "histoire-géographie";
			case PHYSICS_CHEMISTRY -> "sciences physiques";
			case LIFE_AND_EARTH_SCIENCES -> "SVT";
			case TECHNOLOGY -> "technologie";
		};
	}

	private static String requiredText(String value, String message) {
		if (value == null || value.isBlank()) {
			throw new IllegalStateException(message);
		}
		return value.strip();
	}

	private static <T> T requiredValue(T value, String message) {
		if (value == null) {
			throw new IllegalStateException(message);
		}
		return value;
	}

	private static <T> List<T> requiredList(List<T> values, String message) {
		if (values == null) {
			throw new IllegalStateException(message);
		}
		return List.copyOf(values);
	}

}
