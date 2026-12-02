package dev.mickablondo.cartable.sheet.internal.model.history;

import java.util.List;

import dev.mickablondo.cartable.sheet.internal.model.common.SheetGeneralKnowledgeDraft;

/**
 * Contenu structuré de la fiche d'histoire-géographie retourné par le modèle.
 */
public record HistoryGeographySheetDraft(
		String theme,
		HistoryGeographyCourseContent courseContent,
		List<SheetGeneralKnowledgeDraft> generalKnowledge,
		List<String> limitations) {
}
