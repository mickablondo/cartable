package dev.mickablondo.cartable.sheet.internal.model.generic;

import java.util.List;

import dev.mickablondo.cartable.sheet.SheetDefinition;
import dev.mickablondo.cartable.sheet.SheetStatement;

/**
 * Contenu de la fiche étayé par des passages de cours ou du référentiel.
 */
public record SheetCourseContent(
		List<SheetStatement> keyConcepts,
		List<SheetDefinition> definitions,
		List<SheetStatement> landmarks) {
}
