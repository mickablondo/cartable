package dev.mickablondo.cartable.sheet.internal.model.life;

import java.util.List;

import dev.mickablondo.cartable.sheet.internal.model.common.SheetGeneralKnowledgeDraft;

/**
 * Fiche de SVT structurée retournée par le modèle.
 */
public record LifeEarthSheetDraft(
		String theme,
		LifeEarthCourseContent courseContent,
		List<SheetGeneralKnowledgeDraft> generalKnowledge,
		List<String> limitations) {
}
