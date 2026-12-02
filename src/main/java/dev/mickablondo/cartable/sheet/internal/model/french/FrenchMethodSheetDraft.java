package dev.mickablondo.cartable.sheet.internal.model.french;

import java.util.List;

import dev.mickablondo.cartable.sheet.internal.model.common.SheetGeneralKnowledgeDraft;

/**
 * Fiche de méthode structurée retournée par le modèle.
 */
public record FrenchMethodSheetDraft(
		String theme,
		FrenchMethodCourseContent courseContent,
		List<SheetGeneralKnowledgeDraft> generalKnowledge,
		List<String> limitations) {
}
