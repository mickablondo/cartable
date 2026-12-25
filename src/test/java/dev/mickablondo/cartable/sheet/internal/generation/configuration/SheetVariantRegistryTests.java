package dev.mickablondo.cartable.sheet.internal.generation.configuration;

import java.util.List;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.sheet.model.SheetTypeOption;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SheetVariantRegistryTests {

	private final SheetVariantRegistry registry = new SheetVariantRegistry();

	@Test
	void offersOnlyTypesConfiguredForTheSelectedSubject() {
		assertEquals(List.of(
			new SheetTypeOption("GENERIC", "Fiche générique"),
			new SheetTypeOption("HISTORY_GEOGRAPHY", "Fiche d'histoire-géographie")),
			registry.availableTypes(Subject.HISTORY_GEOGRAPHY));
	}

	@Test
	void offersAllFrenchTypesAfterTheGenericType() {
		assertEquals(List.of(
			new SheetTypeOption("GENERIC", "Fiche générique"),
			new SheetTypeOption("FRENCH_WORK", "Analyse d'œuvre"),
			new SheetTypeOption("FRENCH_GRAMMAR", "Grammaire et conjugaison"),
			new SheetTypeOption("FRENCH_METHOD", "Méthode")),
			registry.availableTypes(Subject.FRENCH));
	}

}
