package dev.mickablondo.cartable.sheet.internal.model.french;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.french.FrenchWorkCharacter;
import dev.mickablondo.cartable.sheet.model.french.FrenchWorkQuote;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

/**
 * Analyse d'œuvre étayée par les passages fournis.
 */
public record FrenchWorkCourseContent(
		SheetStatement summary,
		List<FrenchWorkCharacter> characters,
		List<SheetStatement> themes,
		List<SheetStatement> writingTechniques,
		List<FrenchWorkQuote> quotes) {
}
