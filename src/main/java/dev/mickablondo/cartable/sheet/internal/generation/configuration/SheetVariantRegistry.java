package dev.mickablondo.cartable.sheet.internal.generation.configuration;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.sheet.model.SheetTypeOption;
import org.springframework.stereotype.Component;

/**
 * Correspondance explicite entre matière et types proposés à l'utilisateur.
 */
@Component
public class SheetVariantRegistry {

	private static final String GENERIC_TYPE = "GENERIC";
	private static final String HISTORY_GEOGRAPHY_TYPE = "HISTORY_GEOGRAPHY";
	private static final String MATH_TYPE = "MATH";
	private static final String FRENCH_GRAMMAR_TYPE = "FRENCH_GRAMMAR";
	private static final String FRENCH_WORK_TYPE = "FRENCH_WORK";
	private static final String FRENCH_METHOD_TYPE = "FRENCH_METHOD";
	private static final String PHYSICS_CHEMISTRY_TYPE = "PHYSICS_CHEMISTRY";
	private static final String LIFE_EARTH_SCIENCES_TYPE = "LIFE_EARTH_SCIENCES";
	private static final String TECHNOLOGY_TYPE = "TECHNOLOGY";
	private static final SheetVariantDefinition GENERIC_VARIANT =
		new SheetVariantDefinition(GENERIC_TYPE, "Fiche générique", 1, "classpath:prompts/sheet-generation-generic.st");
	private static final SheetVariantDefinition HISTORY_GEOGRAPHY_VARIANT =
		new SheetVariantDefinition(
			HISTORY_GEOGRAPHY_TYPE,
			"Fiche d'histoire-géographie",
			1,
			"classpath:prompts/sheet-generation-history-geography.st");
	private static final SheetVariantDefinition MATH_VARIANT =
		new SheetVariantDefinition(MATH_TYPE, "Fiche de mathématiques", 1, "classpath:prompts/sheet-generation-math.st");
	private static final SheetVariantDefinition FRENCH_GRAMMAR_VARIANT =
		new SheetVariantDefinition(
			FRENCH_GRAMMAR_TYPE, "Grammaire et conjugaison", 1, "classpath:prompts/sheet-generation-french-grammar.st");
	private static final SheetVariantDefinition FRENCH_WORK_VARIANT =
		new SheetVariantDefinition(
			FRENCH_WORK_TYPE, "Analyse d'œuvre", 1, "classpath:prompts/sheet-generation-french-work.st");
	private static final SheetVariantDefinition FRENCH_METHOD_VARIANT =
		new SheetVariantDefinition(
			FRENCH_METHOD_TYPE, "Méthode", 1, "classpath:prompts/sheet-generation-french-method.st");
	private static final SheetVariantDefinition PHYSICS_CHEMISTRY_VARIANT =
		new SheetVariantDefinition(PHYSICS_CHEMISTRY_TYPE, "Sciences physiques", 1,
			"classpath:prompts/sheet-generation-physics-chemistry.st");
	private static final SheetVariantDefinition LIFE_EARTH_SCIENCES_VARIANT =
		new SheetVariantDefinition(LIFE_EARTH_SCIENCES_TYPE, "SVT", 1,
			"classpath:prompts/sheet-generation-life-earth-sciences.st");
	private static final SheetVariantDefinition TECHNOLOGY_VARIANT =
		new SheetVariantDefinition(TECHNOLOGY_TYPE, "Technologie", 1,
			"classpath:prompts/sheet-generation-technology.st");

	private final Map<SheetVariantKey, SheetVariantDefinition> variants;

	public SheetVariantRegistry() {
		Map<SheetVariantKey, SheetVariantDefinition> configured = new LinkedHashMap<>();
		for (Subject subject : Subject.values()) {
			configured.put(new SheetVariantKey(subject, GENERIC_TYPE), GENERIC_VARIANT);
		}
		configured.put(
			new SheetVariantKey(Subject.HISTORY_GEOGRAPHY, HISTORY_GEOGRAPHY_TYPE),
			HISTORY_GEOGRAPHY_VARIANT);
		configured.put(new SheetVariantKey(Subject.MATHEMATICS, MATH_TYPE), MATH_VARIANT);
		configured.put(new SheetVariantKey(Subject.FRENCH, FRENCH_GRAMMAR_TYPE), FRENCH_GRAMMAR_VARIANT);
		configured.put(new SheetVariantKey(Subject.FRENCH, FRENCH_WORK_TYPE), FRENCH_WORK_VARIANT);
		configured.put(new SheetVariantKey(Subject.FRENCH, FRENCH_METHOD_TYPE), FRENCH_METHOD_VARIANT);
		configured.put(new SheetVariantKey(Subject.PHYSICS_CHEMISTRY, PHYSICS_CHEMISTRY_TYPE),
			PHYSICS_CHEMISTRY_VARIANT);
		configured.put(new SheetVariantKey(Subject.LIFE_AND_EARTH_SCIENCES, LIFE_EARTH_SCIENCES_TYPE),
			LIFE_EARTH_SCIENCES_VARIANT);
		configured.put(new SheetVariantKey(Subject.TECHNOLOGY, TECHNOLOGY_TYPE), TECHNOLOGY_VARIANT);
		this.variants = Map.copyOf(configured);
	}

	public SheetVariantDefinition require(Subject subject, String sheetType) {
		SheetVariantDefinition variant = variants.get(new SheetVariantKey(subject, sheetType));
		if (variant == null) {
			throw new IllegalArgumentException("Ce type de fiche n'est pas disponible pour cette matière.");
		}
		return variant;
	}

	public List<SheetTypeOption> availableTypes(Subject subject) {
		if (subject == null) {
			throw new IllegalArgumentException("La matière est obligatoire.");
		}
		return variants.entrySet().stream()
			.filter(entry -> entry.getKey().subject() == subject)
			.map(Map.Entry::getValue)
			.map(variant -> new SheetTypeOption(variant.sheetType(), variant.label()))
			.sorted(Comparator
				.comparing((SheetTypeOption option) -> !GENERIC_TYPE.equals(option.value()))
				.thenComparing(SheetTypeOption::label))
			.toList();
	}

	public String defaultType(Subject subject) {
		return require(subject, GENERIC_TYPE).sheetType();
	}

}
