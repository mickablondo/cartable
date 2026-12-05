package dev.mickablondo.cartable.sheet.internal.model.history;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyCharacter;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyEvent;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyLandmark;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;

/**
 * Contenu propre à la variante, stocké dans variant_data.
 */
public record HistoryGeographySheetContent(
		List<HistoryGeographyEvent> chronology,
		List<HistoryGeographyCharacter> characters,
		List<SheetDefinition> definitions,
		List<HistoryGeographyLandmark> spatialLandmarks) {
}
