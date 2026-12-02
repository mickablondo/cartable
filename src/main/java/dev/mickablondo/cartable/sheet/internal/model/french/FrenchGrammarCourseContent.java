package dev.mickablondo.cartable.sheet.internal.model.french;

import java.util.List;

import dev.mickablondo.cartable.sheet.FrenchExample;
import dev.mickablondo.cartable.sheet.SheetStatement;

/**
 * Contenu de grammaire ou de conjugaison étayé par des passages.
 */
public record FrenchGrammarCourseContent(
		SheetStatement rule,
		List<FrenchExample> examples,
		List<SheetStatement> exceptions,
		List<SheetStatement> pitfalls) {
}
