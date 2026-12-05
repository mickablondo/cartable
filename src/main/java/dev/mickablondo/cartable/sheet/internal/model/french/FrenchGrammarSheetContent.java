package dev.mickablondo.cartable.sheet.internal.model.french;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.french.FrenchExample;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

/**
 * Contenu spécialisé de grammaire conservé dans variant_data.
 */
public record FrenchGrammarSheetContent(
		SheetStatement rule,
		List<FrenchExample> examples,
		List<SheetStatement> exceptions,
		List<SheetStatement> pitfalls) {
}
