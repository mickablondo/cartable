package dev.mickablondo.cartable.sheet.model.physics;

import java.util.List;

/**
 * Formule de sciences physiques rattachée aux passages qui la justifient.
 */
public record PhysicsChemistryFormula(
		String name,
		String expression,
		String explanation,
		List<PhysicsChemistryQuantity> quantities,
		List<String> sourceIds,
		boolean requiresVerification) {

	public PhysicsChemistryFormula {
		quantities = List.copyOf(quantities);
		sourceIds = List.copyOf(sourceIds);
	}

}
