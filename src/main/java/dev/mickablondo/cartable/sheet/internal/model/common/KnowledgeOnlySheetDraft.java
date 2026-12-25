package dev.mickablondo.cartable.sheet.internal.model.common;

import java.util.List;

/**
 * Fiche produite à partir des connaissances du modèle quand aucun passage pertinent n'est disponible.
 */
public record KnowledgeOnlySheetDraft(
		String theme,
		List<SheetGeneralKnowledgeDraft> generalKnowledge,
		List<String> limitations) {
}
