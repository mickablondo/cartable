package dev.mickablondo.cartable.sheet.internal.model.french;

import java.util.List;

import dev.mickablondo.cartable.sheet.FrenchWorkCharacter;
import dev.mickablondo.cartable.sheet.FrenchWorkQuote;
import dev.mickablondo.cartable.sheet.SheetStatement;

/**
 * Contenu spécialisé d'analyse d'œuvre conservé dans variant_data.
 */
public record FrenchWorkSheetContent(
		SheetStatement summary,
		List<FrenchWorkCharacter> characters,
		List<SheetStatement> themes,
		List<SheetStatement> writingTechniques,
		List<FrenchWorkQuote> quotes) {
}
