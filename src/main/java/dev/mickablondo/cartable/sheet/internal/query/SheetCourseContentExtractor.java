package dev.mickablondo.cartable.sheet.internal.query;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import dev.mickablondo.cartable.sheet.model.FrenchGrammarSheet;
import dev.mickablondo.cartable.sheet.model.FrenchMethodSheet;
import dev.mickablondo.cartable.sheet.model.FrenchWorkSheet;
import dev.mickablondo.cartable.sheet.model.GenericSheet;
import dev.mickablondo.cartable.sheet.model.HistoryGeographySheet;
import dev.mickablondo.cartable.sheet.model.LifeEarthSciencesSheet;
import dev.mickablondo.cartable.sheet.model.MathSheet;
import dev.mickablondo.cartable.sheet.model.PhysicsChemistrySheet;
import dev.mickablondo.cartable.sheet.model.Sheet;
import dev.mickablondo.cartable.sheet.model.SheetCourseElement;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.TechnologySheet;
import dev.mickablondo.cartable.sheet.model.VerifiedSheetCourseContent;
import dev.mickablondo.cartable.sheet.model.french.FrenchExample;
import dev.mickablondo.cartable.sheet.model.french.FrenchMethodStep;
import dev.mickablondo.cartable.sheet.model.french.FrenchWorkCharacter;
import dev.mickablondo.cartable.sheet.model.french.FrenchWorkQuote;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyCharacter;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyEvent;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyLandmark;
import dev.mickablondo.cartable.sheet.model.life.LifeEarthProcess;
import dev.mickablondo.cartable.sheet.model.life.LifeEarthStructure;
import dev.mickablondo.cartable.sheet.model.math.MathCommonError;
import dev.mickablondo.cartable.sheet.model.math.MathExample;
import dev.mickablondo.cartable.sheet.model.math.MathFormula;
import dev.mickablondo.cartable.sheet.model.math.MathMethod;
import dev.mickablondo.cartable.sheet.model.math.MathProperty;
import dev.mickablondo.cartable.sheet.model.math.MathTheorem;
import dev.mickablondo.cartable.sheet.model.physics.PhysicsChemistryFormula;
import dev.mickablondo.cartable.sheet.model.physics.PhysicsChemistryQuantity;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyComponent;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyFunction;

final class SheetCourseContentExtractor {

	private static final String COURSE_ORIGIN = "COURSE";

	private SheetCourseContentExtractor() {
	}

	static VerifiedSheetCourseContent extract(Sheet sheet) {
		Map<String, SheetSource> sources = sheet.sources()
			.stream()
			.collect(Collectors.toMap(SheetSource::id, Function.identity()));
		List<SheetCourseElement> elements = new ArrayList<>();

		addStatements(elements, sources, "keyConcepts", sheet.keyConcepts());
		if (sheet instanceof GenericSheet value) {
			addDefinitions(elements, sources, "variant.definitions", value.definitions());
			addStatements(elements, sources, "variant.landmarks", value.landmarks());
		}
		else if (sheet instanceof MathSheet value) {
			addDefinitions(elements, sources, "variant.definitions", value.definitions());
			addMathProperties(elements, sources, "variant.properties", value.properties());
			addMathTheorems(elements, sources, "variant.theorems", value.theorems());
			addMathFormulas(elements, sources, "variant.formulas", value.formulas());
			addMathMethods(elements, sources, "variant.methods", value.methods());
			addMathErrors(elements, sources, "variant.commonErrors", value.commonErrors());
			addMathExamples(elements, sources, "variant.examples", value.examples());
		}
		else if (sheet instanceof FrenchGrammarSheet value) {
			addStatement(elements, sources, "variant.rule", value.rule());
			addFrenchExamples(elements, sources, "variant.examples", value.examples());
			addStatements(elements, sources, "variant.exceptions", value.exceptions());
			addStatements(elements, sources, "variant.pitfalls", value.pitfalls());
		}
		else if (sheet instanceof FrenchWorkSheet value) {
			addStatement(elements, sources, "variant.summary", value.summary());
			addFrenchCharacters(elements, sources, "variant.characters", value.characters());
			addStatements(elements, sources, "variant.themes", value.themes());
			addStatements(elements, sources, "variant.writingTechniques", value.writingTechniques());
			addFrenchQuotes(elements, sources, "variant.quotes", value.quotes());
		}
		else if (sheet instanceof FrenchMethodSheet value) {
			addFrenchSteps(elements, sources, "variant.steps", value.steps());
			addStatements(elements, sources, "variant.tips", value.tips());
		}
		else if (sheet instanceof HistoryGeographySheet value) {
			addHistoryEvents(elements, sources, "variant.chronology", value.chronology());
			addHistoryCharacters(elements, sources, "variant.characters", value.characters());
			addDefinitions(elements, sources, "variant.definitions", value.definitions());
			addHistoryLandmarks(elements, sources, "variant.spatialLandmarks", value.spatialLandmarks());
		}
		else if (sheet instanceof LifeEarthSciencesSheet value) {
			addDefinitions(elements, sources, "variant.definitions", value.definitions());
			addLifeStructures(elements, sources, "variant.structures", value.structures());
			addLifeProcesses(elements, sources, "variant.processes", value.processes());
			addStatements(elements, sources, "variant.observations", value.observations());
			addStatements(elements, sources, "variant.conclusions", value.conclusions());
		}
		else if (sheet instanceof PhysicsChemistrySheet value) {
			addDefinitions(elements, sources, "variant.definitions", value.definitions());
			addStatements(elements, sources, "variant.laws", value.laws());
			addPhysicsFormulas(elements, sources, "variant.formulasAndEquations", value.formulasAndEquations());
		}
		else if (sheet instanceof TechnologySheet value) {
			addDefinitions(elements, sources, "variant.definitions", value.definitions());
			addStatement(elements, sources, "variant.purpose", value.purpose());
			addTechnologyFunctions(elements, sources, "variant.functions", value.functions());
			addTechnologyComponents(elements, sources, "variant.components", value.components());
			addStatements(elements, sources, "variant.operatingPrinciple", value.operatingPrinciple());
		}

		return new VerifiedSheetCourseContent(sheet.id(), sheet.subject(), sheet.theme(), elements);
	}

	private static void addStatements(
			List<SheetCourseElement> target,
			Map<String, SheetSource> sources,
			String reference,
			List<SheetStatement> statements) {
		for (int index = 0; index < statements.size(); index++) {
			addStatement(target, sources, reference + "/" + index, statements.get(index));
		}
	}

	private static void addStatement(
			List<SheetCourseElement> target,
			Map<String, SheetSource> sources,
			String reference,
			SheetStatement statement) {
		if (statement != null) {
			add(target, sources, reference, statement.text(), statement.sourceIds());
		}
	}

	private static void addDefinitions(
			List<SheetCourseElement> target,
			Map<String, SheetSource> sources,
			String reference,
			List<dev.mickablondo.cartable.sheet.model.SheetDefinition> definitions) {
		for (int index = 0; index < definitions.size(); index++) {
			var definition = definitions.get(index);
			add(target, sources, reference + "/" + index,
				definition.term() + " : " + definition.definition(), definition.sourceIds());
		}
	}

	private static void add(
			List<SheetCourseElement> target,
			Map<String, SheetSource> sources,
			String reference,
			String text,
			List<String> sourceIds) {
		if (text == null || text.isBlank() || sourceIds == null || sourceIds.isEmpty()) {
			return;
		}
		List<SheetSource> citedSources = sourceIds.stream().map(sources::get).toList();
		if (citedSources.stream().anyMatch(source -> source == null || source.origin() == null)
				|| citedSources.stream().noneMatch(source -> COURSE_ORIGIN.equals(source.origin()))) {
			return;
		}
		target.add(new SheetCourseElement(reference, text));
	}

	private static void addMathProperties(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<MathProperty> values) {
		for (int i = 0; i < values.size(); i++) {
			MathProperty value = values.get(i);
			add(target, sources, reference + "/" + i, value.name() + " : " + value.statement(), value.sourceIds());
		}
	}

	private static void addMathTheorems(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<MathTheorem> values) {
		for (int i = 0; i < values.size(); i++) {
			MathTheorem value = values.get(i);
			add(target, sources, reference + "/" + i, value.name() + " : " + value.statement(), value.sourceIds());
		}
	}

	private static void addMathFormulas(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<MathFormula> values) {
		for (int i = 0; i < values.size(); i++) {
			MathFormula value = values.get(i);
			add(target, sources, reference + "/" + i,
				value.name() + " : " + value.latex() + " — " + value.explanation(), value.sourceIds());
		}
	}

	private static void addMathMethods(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<MathMethod> values) {
		for (int i = 0; i < values.size(); i++) {
			MathMethod value = values.get(i);
			add(target, sources, reference + "/" + i,
				value.name() + " : " + String.join("; ", value.steps()), value.sourceIds());
		}
	}

	private static void addMathErrors(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<MathCommonError> values) {
		for (int i = 0; i < values.size(); i++) {
			MathCommonError value = values.get(i);
			add(target, sources, reference + "/" + i,
				value.error() + " ; correction : " + value.correction(), value.sourceIds());
		}
	}

	private static void addMathExamples(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<MathExample> values) {
		for (int i = 0; i < values.size(); i++) {
			MathExample value = values.get(i);
			add(target, sources, reference + "/" + i, value.text(), value.sourceIds());
		}
	}

	private static void addFrenchExamples(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<FrenchExample> values) {
		for (int i = 0; i < values.size(); i++) {
			FrenchExample value = values.get(i);
			add(target, sources, reference + "/" + i, value.text(), value.sourceIds());
		}
	}

	private static void addFrenchCharacters(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<FrenchWorkCharacter> values) {
		for (int i = 0; i < values.size(); i++) {
			FrenchWorkCharacter value = values.get(i);
			add(target, sources, reference + "/" + i,
				value.name() + " : " + value.description(), value.sourceIds());
		}
	}

	private static void addFrenchQuotes(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<FrenchWorkQuote> values) {
		for (int i = 0; i < values.size(); i++) {
			FrenchWorkQuote value = values.get(i);
			add(target, sources, reference + "/" + i, value.text(), value.sourceIds());
		}
	}

	private static void addFrenchSteps(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<FrenchMethodStep> values) {
		for (int i = 0; i < values.size(); i++) {
			FrenchMethodStep value = values.get(i);
			add(target, sources, reference + "/" + i, value.instruction(), value.sourceIds());
		}
	}

	private static void addHistoryEvents(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<HistoryGeographyEvent> values) {
		for (int i = 0; i < values.size(); i++) {
			HistoryGeographyEvent value = values.get(i);
			add(target, sources, reference + "/" + i,
				value.date() + " : " + value.event(), value.sourceIds());
		}
	}

	private static void addHistoryCharacters(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<HistoryGeographyCharacter> values) {
		for (int i = 0; i < values.size(); i++) {
			HistoryGeographyCharacter value = values.get(i);
			add(target, sources, reference + "/" + i, value.name() + " : " + value.role(), value.sourceIds());
		}
	}

	private static void addHistoryLandmarks(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<HistoryGeographyLandmark> values) {
		for (int i = 0; i < values.size(); i++) {
			HistoryGeographyLandmark value = values.get(i);
			add(target, sources, reference + "/" + i, value.place(), value.sourceIds());
		}
	}

	private static void addLifeStructures(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<LifeEarthStructure> values) {
		for (int i = 0; i < values.size(); i++) {
			LifeEarthStructure value = values.get(i);
			add(target, sources, reference + "/" + i, value.name() + " : " + value.role(), value.sourceIds());
		}
	}

	private static void addLifeProcesses(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<LifeEarthProcess> values) {
		for (int i = 0; i < values.size(); i++) {
			LifeEarthProcess value = values.get(i);
			add(target, sources, reference + "/" + i, value.name(), value.sourceIds());
			addStatements(target, sources, reference + "/" + i + ".steps", value.steps());
		}
	}

	private static void addPhysicsFormulas(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<PhysicsChemistryFormula> values) {
		for (int i = 0; i < values.size(); i++) {
			PhysicsChemistryFormula value = values.get(i);
			add(target, sources, reference + "/" + i,
				value.name() + " : " + value.expression() + " — " + value.explanation(), value.sourceIds());
			for (int quantityIndex = 0; quantityIndex < value.quantities().size(); quantityIndex++) {
				PhysicsChemistryQuantity quantity = value.quantities().get(quantityIndex);
				add(target, sources, reference + "/" + i + ".quantities/" + quantityIndex,
					quantity.symbol() + " (" + quantity.name() + "), unité : " + quantity.unit(),
					quantity.sourceIds());
			}
		}
	}

	private static void addTechnologyFunctions(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<TechnologyFunction> values) {
		for (int i = 0; i < values.size(); i++) {
			TechnologyFunction value = values.get(i);
			add(target, sources, reference + "/" + i, value.name() + " : " + value.description(), value.sourceIds());
		}
	}

	private static void addTechnologyComponents(List<SheetCourseElement> target, Map<String, SheetSource> sources,
			String reference, List<TechnologyComponent> values) {
		for (int i = 0; i < values.size(); i++) {
			TechnologyComponent value = values.get(i);
			add(target, sources, reference + "/" + i, value.name() + " : " + value.role(), value.sourceIds());
		}
	}

}
