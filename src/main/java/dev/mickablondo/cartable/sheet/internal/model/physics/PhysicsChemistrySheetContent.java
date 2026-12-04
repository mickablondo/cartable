package dev.mickablondo.cartable.sheet.internal.model.physics;

import java.util.List;

import dev.mickablondo.cartable.sheet.PhysicsChemistryFormula;
import dev.mickablondo.cartable.sheet.SheetDefinition;
import dev.mickablondo.cartable.sheet.SheetStatement;

/**
 * Contenu spécialisé de sciences physiques conservé dans variant_data.
 */
public record PhysicsChemistrySheetContent(
		List<SheetDefinition> definitions,
		List<SheetStatement> laws,
		List<PhysicsChemistryFormula> formulasAndEquations) {
}
