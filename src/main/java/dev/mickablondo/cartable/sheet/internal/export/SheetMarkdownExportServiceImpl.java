package dev.mickablondo.cartable.sheet.internal.export;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.sheet.model.Sheet;
import dev.mickablondo.cartable.sheet.model.GenericSheet;
import dev.mickablondo.cartable.sheet.model.FrenchGrammarSheet;
import dev.mickablondo.cartable.sheet.model.FrenchMethodSheet;
import dev.mickablondo.cartable.sheet.model.french.FrenchMethodStep;
import dev.mickablondo.cartable.sheet.model.french.FrenchWorkCharacter;
import dev.mickablondo.cartable.sheet.model.french.FrenchWorkQuote;
import dev.mickablondo.cartable.sheet.model.FrenchWorkSheet;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyCharacter;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyEvent;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyLandmark;
import dev.mickablondo.cartable.sheet.model.HistoryGeographySheet;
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
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.api.SheetMarkdownExportService;
import dev.mickablondo.cartable.sheet.api.SheetQueryService;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyComponent;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyFunction;
import dev.mickablondo.cartable.sheet.model.TechnologySheet;
import org.springframework.stereotype.Service;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;

@Service
class SheetMarkdownExportServiceImpl implements SheetMarkdownExportService {

	private final SheetQueryService sheetQueryService;

	SheetMarkdownExportServiceImpl(SheetQueryService sheetQueryService) {
		this.sheetQueryService = sheetQueryService;
	}

	@Override
	public String exportMarkdown(UUID sheetId) {
		if (sheetId == null) {
			throw new IllegalArgumentException("L'identifiant de la fiche est obligatoire.");
		}

		Sheet sheet = sheetQueryService.findById(sheetId)
			.orElseThrow(() -> new IllegalArgumentException("Aucune fiche ne correspond à cet identifiant."));
		return render(sheet);
	}

	private static String render(Sheet sheet) {
		StringBuilder markdown = new StringBuilder("# ").append(sheet.theme()).append("\n\n");
		if (sheet.status() == SheetStatus.TO_VERIFY) {
			markdown.append("> **⚠️ Cette fiche n'a pas encore été vérifiée. Vérifiez son contenu avant de l'utiliser.**\n\n");
		}
		markdown.append("**Matière :** ").append(subjectLabel(sheet.subject())).append("  \n")
			.append("**Type de fiche :** ").append(sheet.sheetType()).append("  \n")
			.append("**Statut :** ").append(sheet.status() == SheetStatus.VERIFIED ? "Vérifiée" : "À vérifier")
			.append("\n\n");

		Map<String, SheetSource> sources = indexSources(sheet.sources());
		appendCourseContent(markdown, sheet, sources);
		if (sheet.degradationMessage() != null) {
			markdown.append("## Contenu partiellement indisponible\n\n")
				.append(sheet.degradationMessage()).append("\n\n");
		}
		appendGeneralKnowledge(markdown, sheet.generalKnowledge());
		appendLimitations(markdown, sheet.limitations());
		appendSources(markdown, sheet.sources());
		return markdown.toString();
	}

	private static void appendCourseContent(
			StringBuilder markdown, Sheet sheet, Map<String, SheetSource> sources) {
			if (sheet instanceof PhysicsChemistrySheet physicsChemistrySheet) {
				appendPhysicsChemistryContent(markdown, physicsChemistrySheet, sources);
				return;
			}
			if (sheet instanceof LifeEarthSciencesSheet lifeEarthSciencesSheet) {
				appendLifeEarthSciencesContent(markdown, lifeEarthSciencesSheet, sources);
				return;
			}
			if (sheet instanceof TechnologySheet technologySheet) {
				appendTechnologyContent(markdown, technologySheet, sources);
				return;
			}
			if (sheet instanceof FrenchGrammarSheet frenchGrammarSheet) {
				appendFrenchGrammarContent(markdown, frenchGrammarSheet, sources);
				return;
			}
			if (sheet instanceof FrenchWorkSheet frenchWorkSheet) {
				appendFrenchWorkContent(markdown, frenchWorkSheet, sources);
				return;
			}
			if (sheet instanceof FrenchMethodSheet frenchMethodSheet) {
				appendFrenchMethodContent(markdown, frenchMethodSheet, sources);
				return;
			}
			if (sheet instanceof MathSheet mathSheet) {
				appendMathContent(markdown, mathSheet, sources);
				return;
			}
			if (sheet instanceof HistoryGeographySheet historyGeographySheet) {
			appendHistoryGeographyContent(markdown, historyGeographySheet, sources);
			return;
		}
		List<SheetDefinition> definitions = sheet instanceof GenericSheet genericSheet
			? genericSheet.definitions()
			: List.of();
		List<SheetStatement> landmarks = sheet instanceof GenericSheet genericSheet
			? genericSheet.landmarks()
			: List.of();
		if (sheet.keyConcepts().isEmpty() && definitions.isEmpty() && landmarks.isEmpty()) {
			return;
		}
		markdown.append("## Contenu issu du cours et du référentiel — avec sources\n\n");
		appendStatements(markdown, "### Notions clés", sheet.keyConcepts(), sources);
		appendDefinitions(markdown, definitions, sources);
		appendStatements(markdown, "### Repères", landmarks, sources);
	}

	private static void appendPhysicsChemistryContent(
			StringBuilder markdown, PhysicsChemistrySheet sheet, Map<String, SheetSource> sources) {
		if (sheet.keyConcepts().isEmpty() && sheet.definitions().isEmpty() && sheet.laws().isEmpty()
				&& sheet.formulasAndEquations().isEmpty()) {
			return;
		}
		markdown.append("## Contenu issu du cours et du référentiel — avec sources\n\n");
		appendStatements(markdown, "### Notions clés", sheet.keyConcepts(), sources);
		appendDefinitions(markdown, sheet.definitions(), sources);
		appendStatements(markdown, "### Lois et principes", sheet.laws(), sources);
		if (!sheet.formulasAndEquations().isEmpty()) {
			markdown.append("### Formules et équations\n\n");
			for (PhysicsChemistryFormula formula : sheet.formulasAndEquations()) {
				markdown.append("- **").append(requiredText(formula.name())).append("** : ")
					.append(requiredText(formula.expression()));
				if (formula.requiresVerification()) {
					markdown.append(" [formule à vérifier]");
				}
				markdown.append(" — ").append(requiredText(formula.explanation())).append(" ")
					.append(citations(formula.sourceIds(), sources)).append('\n');
				for (PhysicsChemistryQuantity quantity : formula.quantities()) {
					markdown.append("  - **").append(requiredText(quantity.symbol())).append("** (")
						.append(requiredText(quantity.name())).append("), unité : ")
						.append(requiredText(quantity.unit())).append(" ")
						.append(citations(quantity.sourceIds(), sources)).append('\n');
				}
			}
			markdown.append('\n');
		}
	}

	private static void appendLifeEarthSciencesContent(
			StringBuilder markdown, LifeEarthSciencesSheet sheet, Map<String, SheetSource> sources) {
		if (sheet.keyConcepts().isEmpty() && sheet.definitions().isEmpty() && sheet.structures().isEmpty()
				&& sheet.processes().isEmpty() && sheet.observations().isEmpty() && sheet.conclusions().isEmpty()) {
			return;
		}
		markdown.append("## Contenu issu du cours et du référentiel — avec sources\n\n");
		appendStatements(markdown, "### Notions clés", sheet.keyConcepts(), sources);
		appendDefinitions(markdown, sheet.definitions(), sources);
		if (!sheet.structures().isEmpty()) {
			markdown.append("### Structures\n\n");
			for (LifeEarthStructure structure : sheet.structures()) {
				markdown.append("- **").append(requiredText(structure.name())).append("** — ")
					.append(requiredText(structure.role())).append(" ")
					.append(citations(structure.sourceIds(), sources)).append('\n');
			}
			markdown.append('\n');
		}
		if (!sheet.processes().isEmpty()) {
			markdown.append("### Processus\n\n");
			for (LifeEarthProcess process : sheet.processes()) {
				markdown.append("**").append(requiredText(process.name())).append("** ")
					.append(citations(process.sourceIds(), sources)).append("\n\n");
				for (int index = 0; index < process.steps().size(); index++) {
					SheetStatement step = process.steps().get(index);
					markdown.append(index + 1).append(". ").append(requiredText(step.text())).append(" ")
						.append(citations(step.sourceIds(), sources)).append('\n');
				}
				markdown.append('\n');
			}
		}
		appendStatements(markdown, "### Observations", sheet.observations(), sources);
		appendStatements(markdown, "### Conclusions", sheet.conclusions(), sources);
	}

	private static void appendTechnologyContent(
			StringBuilder markdown, TechnologySheet sheet, Map<String, SheetSource> sources) {
		if (sheet.keyConcepts().isEmpty() && sheet.definitions().isEmpty() && sheet.purpose() == null
				&& sheet.functions().isEmpty() && sheet.components().isEmpty()
				&& sheet.operatingPrinciple().isEmpty()) {
			return;
		}
		markdown.append("## Contenu issu du cours et du référentiel — avec sources\n\n");
		appendStatements(markdown, "### Notions clés", sheet.keyConcepts(), sources);
		appendDefinitions(markdown, sheet.definitions(), sources);
		if (sheet.purpose() != null) {
			appendStatements(markdown, "### Besoin ou but", List.of(sheet.purpose()), sources);
		}
		if (!sheet.functions().isEmpty()) {
			markdown.append("### Fonctions\n\n");
			for (TechnologyFunction function : sheet.functions()) {
				markdown.append("- **").append(requiredText(function.name())).append("** — ")
					.append(requiredText(function.description())).append(" ")
					.append(citations(function.sourceIds(), sources)).append('\n');
			}
			markdown.append('\n');
		}
		if (!sheet.components().isEmpty()) {
			markdown.append("### Composants\n\n");
			for (TechnologyComponent component : sheet.components()) {
				markdown.append("- **").append(requiredText(component.name())).append("** — ")
					.append(requiredText(component.role())).append(" ")
					.append(citations(component.sourceIds(), sources)).append('\n');
			}
			markdown.append('\n');
		}
		appendOrderedStatements(markdown, "### Principe de fonctionnement", sheet.operatingPrinciple(), sources);
	}

	private static void appendFrenchGrammarContent(
			StringBuilder markdown, FrenchGrammarSheet sheet, Map<String, SheetSource> sources) {
		if (sheet.rule() == null && sheet.examples().isEmpty() && sheet.exceptions().isEmpty()
				&& sheet.pitfalls().isEmpty()) {
			return;
		}
		markdown.append("## Contenu issu du cours et du référentiel — avec sources\n\n");
		if (sheet.rule() != null) {
			appendStatements(markdown, "### Règle", List.of(sheet.rule()), sources);
		}
		if (!sheet.examples().isEmpty()) {
			markdown.append("### Exemples du cours\n\n");
			sheet.examples().forEach(example -> markdown.append("- ").append(requiredText(example.text()))
				.append(" ").append(citations(example.sourceIds(), sources)).append('\n'));
			markdown.append('\n');
		}
		appendStatements(markdown, "### Exceptions", sheet.exceptions(), sources);
		appendStatements(markdown, "### Pièges", sheet.pitfalls(), sources);
	}

	private static void appendFrenchWorkContent(
			StringBuilder markdown, FrenchWorkSheet sheet, Map<String, SheetSource> sources) {
		if (sheet.summary() == null && sheet.characters().isEmpty() && sheet.themes().isEmpty()
				&& sheet.writingTechniques().isEmpty() && sheet.quotes().isEmpty()) {
			return;
		}
		markdown.append("## Contenu issu du cours et du référentiel — avec sources\n\n");
		if (sheet.summary() != null) {
			appendStatements(markdown, "### Résumé", List.of(sheet.summary()), sources);
		}
		if (!sheet.characters().isEmpty()) {
			markdown.append("### Personnages\n\n");
			for (FrenchWorkCharacter character : sheet.characters()) {
				markdown.append("- **").append(requiredText(character.name())).append("** — ")
					.append(requiredText(character.description())).append(" ")
					.append(citations(character.sourceIds(), sources)).append('\n');
			}
			markdown.append('\n');
		}
		appendStatements(markdown, "### Thèmes", sheet.themes(), sources);
		appendStatements(markdown, "### Procédés d'écriture", sheet.writingTechniques(), sources);
		if (!sheet.quotes().isEmpty()) {
			markdown.append("### Citations courtes\n\n");
			for (FrenchWorkQuote quote : sheet.quotes()) {
				markdown.append("- « ").append(requiredText(quote.text())).append(" » ")
					.append(citations(quote.sourceIds(), sources)).append('\n');
			}
			markdown.append('\n');
		}
	}

	private static void appendFrenchMethodContent(
			StringBuilder markdown, FrenchMethodSheet sheet, Map<String, SheetSource> sources) {
		if (sheet.steps().isEmpty() && sheet.tips().isEmpty()) {
			return;
		}
		markdown.append("## Contenu issu du cours et du référentiel — avec sources\n\n");
		if (!sheet.steps().isEmpty()) {
			markdown.append("### Étapes\n\n");
			for (int index = 0; index < sheet.steps().size(); index++) {
				FrenchMethodStep step = sheet.steps().get(index);
				markdown.append(index + 1).append(". ").append(requiredText(step.instruction())).append(" ")
					.append(citations(step.sourceIds(), sources)).append('\n');
			}
			markdown.append('\n');
		}
		appendStatements(markdown, "### Conseils", sheet.tips(), sources);
	}

	private static void appendHistoryGeographyContent(
			StringBuilder markdown, HistoryGeographySheet sheet, Map<String, SheetSource> sources) {
		if (sheet.keyConcepts().isEmpty() && sheet.chronology().isEmpty() && sheet.characters().isEmpty()
				&& sheet.definitions().isEmpty() && sheet.spatialLandmarks().isEmpty()) {
			return;
		}
		markdown.append("## Contenu issu du cours et du référentiel — avec sources\n\n");
		appendStatements(markdown, "### Notions clés", sheet.keyConcepts(), sources);
		appendChronology(markdown, sheet.chronology(), sources);
		appendCharacters(markdown, sheet.characters(), sources);
		appendDefinitions(markdown, "### Notions à définir", sheet.definitions(), sources);
		appendSpatialLandmarks(markdown, sheet.spatialLandmarks(), sources);
	}

	private static void appendMathContent(StringBuilder markdown, MathSheet sheet, Map<String, SheetSource> sources) {
		if (sheet.keyConcepts().isEmpty() && sheet.definitions().isEmpty() && sheet.properties().isEmpty()
				&& sheet.theorems().isEmpty() && sheet.formulas().isEmpty() && sheet.methods().isEmpty()
				&& sheet.commonErrors().isEmpty() && sheet.examples().isEmpty()) {
			return;
		}
		markdown.append("## Contenu issu du cours et du référentiel — avec sources\n\n");
		appendStatements(markdown, "### Notions clés", sheet.keyConcepts(), sources);
		appendDefinitions(markdown, sheet.definitions(), sources);
		appendMathProperties(markdown, sheet.properties(), sources);
		appendMathTheorems(markdown, sheet.theorems(), sources);
		appendMathFormulas(markdown, sheet.formulas(), sources);
		appendMathMethods(markdown, sheet.methods(), sources);
		appendMathErrors(markdown, sheet.commonErrors(), sources);
		appendMathExamples(markdown, sheet.examples(), sources);
	}

	private static void appendMathProperties(
			StringBuilder markdown, List<MathProperty> properties, Map<String, SheetSource> sources) {
		if (properties.isEmpty()) {
			return;
		}
		markdown.append("### Propriétés\n\n");
		for (MathProperty property : properties) {
			markdown.append("- **").append(requiredText(property.name())).append("** — ")
				.append(requiredText(property.statement())).append(" ")
				.append(citations(property.sourceIds(), sources)).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendMathTheorems(
			StringBuilder markdown, List<MathTheorem> theorems, Map<String, SheetSource> sources) {
		if (theorems.isEmpty()) {
			return;
		}
		markdown.append("### Théorèmes\n\n");
		for (MathTheorem theorem : theorems) {
			markdown.append("- **").append(requiredText(theorem.name())).append("** — ")
				.append(requiredText(theorem.statement())).append(" ")
				.append(citations(theorem.sourceIds(), sources)).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendMathFormulas(
			StringBuilder markdown, List<MathFormula> formulas, Map<String, SheetSource> sources) {
		if (formulas.isEmpty()) {
			return;
		}
		markdown.append("### Formules\n\n");
		for (MathFormula formula : formulas) {
			String expression = formula.readableExpression();
			requiredText(expression);
			markdown.append("- **").append(requiredText(formula.name())).append("** : ")
				.append(expression);
			if (formula.requiresVerification()) {
				markdown.append(" [formule à vérifier]");
			}
			markdown.append(" — ").append(requiredText(formula.explanation())).append(" ")
				.append(citations(formula.sourceIds(), sources)).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendMathMethods(
			StringBuilder markdown, List<MathMethod> methods, Map<String, SheetSource> sources) {
		if (methods.isEmpty()) {
			return;
		}
		markdown.append("### Méthodes\n\n");
		for (MathMethod method : methods) {
			markdown.append("**").append(requiredText(method.name())).append("** ")
				.append(citations(method.sourceIds(), sources)).append("\n\n");
			for (int index = 0; index < method.steps().size(); index++) {
				markdown.append(index + 1).append(". ").append(requiredText(method.steps().get(index))).append('\n');
			}
			markdown.append('\n');
		}
	}

	private static void appendMathErrors(
			StringBuilder markdown, List<MathCommonError> errors, Map<String, SheetSource> sources) {
		if (errors.isEmpty()) {
			return;
		}
		markdown.append("### Erreurs fréquentes\n\n");
		for (MathCommonError error : errors) {
			markdown.append("- **Erreur :** ").append(requiredText(error.error()))
				.append(" **Correction :** ").append(requiredText(error.correction())).append(" ")
				.append(citations(error.sourceIds(), sources)).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendMathExamples(
			StringBuilder markdown, List<MathExample> examples, Map<String, SheetSource> sources) {
		if (examples.isEmpty()) {
			return;
		}
		markdown.append("### Exemples du cours\n\n");
		for (MathExample example : examples) {
			markdown.append("- ").append(requiredText(example.text())).append(" ")
				.append(citations(example.sourceIds(), sources)).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendChronology(
			StringBuilder markdown, List<HistoryGeographyEvent> events, Map<String, SheetSource> sources) {
		if (events.isEmpty()) {
			return;
		}
		markdown.append("### Chronologie\n\n");
		for (HistoryGeographyEvent event : events) {
			markdown.append("- **").append(requiredText(event.date())).append("** — ")
				.append(requiredText(event.event())).append(" ")
				.append(citations(event.sourceIds(), sources)).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendCharacters(
			StringBuilder markdown, List<HistoryGeographyCharacter> characters, Map<String, SheetSource> sources) {
		if (characters.isEmpty()) {
			return;
		}
		markdown.append("### Personnages\n\n");
		for (HistoryGeographyCharacter character : characters) {
			markdown.append("- **").append(requiredText(character.name())).append("** — ")
				.append(requiredText(character.role())).append(" ")
				.append(citations(character.sourceIds(), sources)).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendSpatialLandmarks(
			StringBuilder markdown, List<HistoryGeographyLandmark> landmarks, Map<String, SheetSource> sources) {
		if (landmarks.isEmpty()) {
			return;
		}
		markdown.append("### Repères spatiaux\n\n");
		for (HistoryGeographyLandmark landmark : landmarks) {
			markdown.append("- ").append(requiredText(landmark.place())).append(" ")
				.append(citations(landmark.sourceIds(), sources)).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendGeneralKnowledge(StringBuilder markdown, List<SheetGeneralKnowledge> items) {
		if (items.isEmpty()) {
			return;
		}
		markdown.append("## Complément de connaissances générales — à vérifier\n\n");
		for (SheetGeneralKnowledge item : items) {
			if (item.origin() == null) {
				throw new IllegalStateException("Un élément du complément ne porte pas son origine.");
			}
			markdown.append("- **[").append(item.origin()).append("] — À vérifier** ")
				.append(requiredText(item.text())).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendStatements(
			StringBuilder markdown,
			String heading,
			List<SheetStatement> statements,
			Map<String, SheetSource> sources) {
		if (statements.isEmpty()) {
			return;
		}
		markdown.append(heading).append("\n\n");
		for (SheetStatement statement : statements) {
			markdown.append("- ").append(requiredText(statement.text()))
				.append(" ").append(citations(statement.sourceIds(), sources)).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendOrderedStatements(
			StringBuilder markdown,
			String heading,
			List<SheetStatement> statements,
			Map<String, SheetSource> sources) {
		if (statements.isEmpty()) {
			return;
		}
		markdown.append(heading).append("\n\n");
		for (int index = 0; index < statements.size(); index++) {
			SheetStatement statement = statements.get(index);
			markdown.append(index + 1).append(". ").append(requiredText(statement.text()))
				.append(" ").append(citations(statement.sourceIds(), sources)).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendDefinitions(
			StringBuilder markdown,
			List<SheetDefinition> definitions,
			Map<String, SheetSource> sources) {
		appendDefinitions(markdown, "### Définitions", definitions, sources);
	}

	private static void appendDefinitions(
			StringBuilder markdown,
			String heading,
			List<SheetDefinition> definitions,
			Map<String, SheetSource> sources) {
		if (definitions.isEmpty()) {
			return;
		}
		markdown.append(heading).append("\n\n");
		for (SheetDefinition definition : definitions) {
			markdown.append("- **").append(requiredText(definition.term())).append("** — ")
				.append(requiredText(definition.definition())).append(" ")
				.append(citations(definition.sourceIds(), sources)).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendLimitations(StringBuilder markdown, List<String> limitations) {
		if (limitations.isEmpty()) {
			return;
		}
		markdown.append("## Points à compléter\n\n");
		for (String limitation : limitations) {
			markdown.append("- ").append(requiredText(limitation)).append('\n');
		}
		markdown.append('\n');
	}

	private static void appendSources(StringBuilder markdown, List<SheetSource> sourceList) {
		if (sourceList.isEmpty()) {
			throw new IllegalStateException("La fiche ne contient aucune source à exporter.");
		}
		markdown.append("## Sources\n\n");
		for (SheetSource source : sourceList) {
			markdown.append("- **[").append(requiredText(source.id())).append("]** ");
			String origin = requiredText(source.origin());
			if (origin.equals("COURSE")) {
				markdown.append("Cours — fichier `").append(requiredText(source.sourceFile()))
					.append("`, chapitre « ").append(requiredText(source.chapter())).append(" ».");
			}
			else if (origin.equals("OFFICIAL_REFERENCE")) {
				markdown.append("Référentiel officiel — *").append(requiredText(source.title())).append("*");
				if (source.sourceFile() != null && !source.sourceFile().isBlank()) {
					markdown.append(", fichier `").append(source.sourceFile()).append('`');
				}
				if (source.publicationDate() == null) {
					throw new IllegalStateException("Une référence officielle ne contient pas sa date de publication.");
				}
				markdown.append(", chapitre « ").append(requiredText(source.chapter()))
					.append(" », publié le ").append(source.publicationDate())
					.append(". URL : ").append(requiredText(source.sourceUrl())).append('.');
			}
			else {
				throw new IllegalStateException("Origine inconnue pour la source " + source.id() + ".");
			}
			markdown.append('\n');
		}
	}

	private static Map<String, SheetSource> indexSources(List<SheetSource> sourceList) {
		Map<String, SheetSource> sources = new LinkedHashMap<>();
		for (SheetSource source : sourceList) {
			if (sources.putIfAbsent(requiredText(source.id()), source) != null) {
				throw new IllegalStateException("La source " + source.id() + " est déclarée plusieurs fois.");
			}
		}
		return sources;
	}

	private static String citations(List<String> sourceIds, Map<String, SheetSource> sources) {
		if (sourceIds == null || sourceIds.isEmpty()) {
			throw new IllegalStateException("Un élément de la fiche ne cite aucune source.");
		}
		return sourceIds.stream()
			.map(sourceId -> {
				if (!sources.containsKey(sourceId)) {
					throw new IllegalStateException("La source citée " + sourceId + " est absente de la fiche.");
				}
				return "[" + sourceId + "]";
			})
			.collect(Collectors.joining(" "));
	}

	private static String requiredText(String value) {
		if (value == null || value.isBlank()) {
			throw new IllegalStateException("La fiche contient un texte vide.");
		}
		return value.strip();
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

}
