package dev.mickablondo.cartable.sheet.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import dev.mickablondo.cartable.sheet.model.french.FrenchExample;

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
