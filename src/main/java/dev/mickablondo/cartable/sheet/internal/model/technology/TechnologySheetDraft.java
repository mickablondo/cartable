package dev.mickablondo.cartable.sheet.internal.model.technology;

import java.util.List;

import dev.mickablondo.cartable.sheet.internal.model.common.SheetGeneralKnowledgeDraft;

/**
 * Fiche de technologie structurée retournée par le modèle.
 */
public record TechnologySheetDraft(
		String theme,
		TechnologyCourseContent courseContent,
		List<SheetGeneralKnowledgeDraft> generalKnowledge,
		List<String> limitations) {
}
