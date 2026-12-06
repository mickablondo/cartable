package dev.mickablondo.cartable.sheet.internal.query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.sheet.model.GenericSheet;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.model.SheetKnowledgeOrigin;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SheetCourseContentExtractorTests {

	@Test
	void extractsStableReferencesOnlyForElementsSupportedByCourseSources() {
		var sheet = new GenericSheet(
			UUID.randomUUID(),
			Subject.MATHEMATICS,
			"Fractions",
			"GENERIC",
			1,
			List.of(
				new SheetStatement("Cours", List.of("C1")),
				new SheetStatement("Référentiel seulement", List.of("R1"))),
			List.of(new SheetDefinition("Fraction", "Un quotient.", List.of("C1"))),
			List.of(new SheetStatement("Élément partagé", List.of("C1", "R1"))),
			List.of(new SheetGeneralKnowledge("Complément à vérifier.", SheetKnowledgeOrigin.GENERAL_KNOWLEDGE)),
			List.of(),
			List.of(
				new SheetSource("C1", "COURSE", "maths.pdf", "Fractions", null, null, null),
				new SheetSource("R1", "OFFICIAL_REFERENCE", null, null, "Programme", "https://example.test", null)),
			SheetStatus.VERIFIED,
			Instant.parse("2026-12-06T12:00:00Z"));

		var content = SheetCourseContentExtractor.extract(sheet);

		assertEquals(List.of("keyConcepts/0", "variant.definitions/0", "variant.landmarks/0"),
			content.elements().stream().map(element -> element.reference()).toList());
		assertEquals(List.of("Cours", "Fraction : Un quotient.", "Élément partagé"),
			content.elements().stream().map(element -> element.text()).toList());
	}

}
