package dev.mickablondo.cartable.sheet.internal.model.physics;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.physics.PhysicsChemistryFormula;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

/**
 * Contenu spécialisé de sciences physiques conservé dans variant_data.
 */
public record PhysicsChemistrySheetContent(
		List<SheetDefinition> definitions,
		List<SheetStatement> laws,
		List<PhysicsChemistryFormula> formulasAndEquations) {
}
