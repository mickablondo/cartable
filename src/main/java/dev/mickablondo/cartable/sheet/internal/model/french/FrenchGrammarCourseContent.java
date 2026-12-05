package dev.mickablondo.cartable.sheet.internal.model.french;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.french.FrenchExample;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

/**
 * Contenu de grammaire ou de conjugaison étayé par des passages.
 */
public record FrenchGrammarCourseContent(
		SheetStatement rule,
		List<FrenchExample> examples,
		List<SheetStatement> exceptions,
		List<SheetStatement> pitfalls) {
}
