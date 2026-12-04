package dev.mickablondo.cartable.sheet.internal.model.physics;

import java.util.List;

import dev.mickablondo.cartable.sheet.internal.model.common.SheetGeneralKnowledgeDraft;

/**
 * Fiche de sciences physiques structurée retournée par le modèle.
 */
public record PhysicsChemistrySheetDraft(
		String theme,
		PhysicsChemistryCourseContent courseContent,
		List<SheetGeneralKnowledgeDraft> generalKnowledge,
		List<String> limitations) {
}
