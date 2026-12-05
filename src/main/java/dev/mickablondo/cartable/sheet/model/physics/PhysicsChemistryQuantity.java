package dev.mickablondo.cartable.sheet.model.physics;

import java.util.List;

/**
 * Grandeur physique avec le symbole, le nom et l'unité donnés par la source.
 */
public record PhysicsChemistryQuantity(
		String symbol, String name, String unit, List<String> sourceIds) {

	public PhysicsChemistryQuantity {
		sourceIds = List.copyOf(sourceIds);
	}

}
