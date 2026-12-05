package dev.mickablondo.cartable.sheet.internal.model.physics;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.physics.PhysicsChemistryQuantity;

/**
 * Formule produite par le modèle avant vérification de sa fidélité à la source.
 */
public record PhysicsChemistryFormulaDraft(
		String name,
		String expression,
		String explanation,
		List<PhysicsChemistryQuantity> quantities,
		List<String> sourceIds) {
}
