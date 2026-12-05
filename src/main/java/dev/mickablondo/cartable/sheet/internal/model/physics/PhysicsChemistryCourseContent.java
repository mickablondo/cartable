package dev.mickablondo.cartable.sheet.internal.model.physics;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

/**
 * Contenu de sciences physiques étayé par des passages.
 */
public record PhysicsChemistryCourseContent(
		List<SheetStatement> keyConcepts,
		List<SheetDefinition> definitions,
		List<SheetStatement> laws,
		List<PhysicsChemistryFormulaDraft> formulasAndEquations) {
}
