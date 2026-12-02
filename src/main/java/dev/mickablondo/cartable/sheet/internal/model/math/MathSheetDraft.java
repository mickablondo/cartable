package dev.mickablondo.cartable.sheet.internal.model.math;

import java.util.List;

import dev.mickablondo.cartable.sheet.internal.model.common.SheetGeneralKnowledgeDraft;

/**
 * Fiche de mathématiques structurée retournée par le modèle.
 */
public record MathSheetDraft(
		String theme,
		MathCourseContent courseContent,
		List<SheetGeneralKnowledgeDraft> generalKnowledge,
		List<String> limitations) {
}
