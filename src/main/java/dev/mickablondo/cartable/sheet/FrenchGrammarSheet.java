package dev.mickablondo.cartable.sheet;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.Subject;

/**
 * Fiche spécialisée de grammaire et de conjugaison.
 */
public record FrenchGrammarSheet(
		UUID id,
		Subject subject,
		String theme,
		String sheetType,
		int schemaVersion,
		List<SheetStatement> keyConcepts,
		SheetStatement rule,
		List<FrenchExample> examples,
		List<SheetStatement> exceptions,
		List<SheetStatement> pitfalls,
		List<SheetGeneralKnowledge> generalKnowledge,
		List<String> limitations,
		List<SheetSource> sources,
		SheetStatus status,
		Instant generatedAt) implements Sheet {

	public FrenchGrammarSheet {
		keyConcepts = List.copyOf(keyConcepts);
		examples = List.copyOf(examples);
		exceptions = List.copyOf(exceptions);
		pitfalls = List.copyOf(pitfalls);
		generalKnowledge = List.copyOf(generalKnowledge);
		limitations = List.copyOf(limitations);
		sources = List.copyOf(sources);
	}

}
