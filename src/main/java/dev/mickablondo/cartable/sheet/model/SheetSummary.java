package dev.mickablondo.cartable.sheet.model;

import java.time.Instant;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;

/**
 * Informations nécessaires pour retrouver une fiche sans charger son contenu détaillé.
 */
public record SheetSummary(
		UUID id,
		Subject subject,
		String theme,
		String sheetType,
		SheetStatus status,
		Instant generatedAt) {
}
