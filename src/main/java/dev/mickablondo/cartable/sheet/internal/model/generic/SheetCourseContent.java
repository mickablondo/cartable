package dev.mickablondo.cartable.sheet.internal.model.generic;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

/**
 * Contenu de la fiche étayé par des passages de cours ou du référentiel.
 */
public record SheetCourseContent(
		List<SheetStatement> keyConcepts,
		List<SheetDefinition> definitions,
		List<SheetStatement> landmarks) {
}
