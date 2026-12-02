package dev.mickablondo.cartable.sheet.internal.model.french;

import java.util.List;

import dev.mickablondo.cartable.sheet.internal.model.common.SheetGeneralKnowledgeDraft;

/**
 * Fiche de grammaire structurée retournée par le modèle.
 */
public record FrenchGrammarSheetDraft(
		String theme,
		FrenchGrammarCourseContent courseContent,
		List<SheetGeneralKnowledgeDraft> generalKnowledge,
		List<String> limitations) {
}
