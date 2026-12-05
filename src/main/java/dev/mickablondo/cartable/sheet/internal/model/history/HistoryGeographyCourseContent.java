package dev.mickablondo.cartable.sheet.internal.model.history;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyCharacter;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyEvent;
import dev.mickablondo.cartable.sheet.model.history.HistoryGeographyLandmark;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

/**
 * Contenu d'histoire-géographie étayé par des passages.
 */
public record HistoryGeographyCourseContent(
		List<SheetStatement> keyConcepts,
		List<HistoryGeographyEvent> chronology,
		List<HistoryGeographyCharacter> characters,
		List<SheetDefinition> definitions,
		List<HistoryGeographyLandmark> spatialLandmarks) {
}
