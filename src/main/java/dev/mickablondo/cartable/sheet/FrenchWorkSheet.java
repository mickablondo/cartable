package dev.mickablondo.cartable.sheet;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.Subject;

/**
 * Fiche d'analyse d'une œuvre étudiée en français.
 */
public record FrenchWorkSheet(
		UUID id,
		Subject subject,
		String theme,
		String sheetType,
		int schemaVersion,
		List<SheetStatement> keyConcepts,
		SheetStatement summary,
		List<FrenchWorkCharacter> characters,
		List<SheetStatement> themes,
		List<SheetStatement> writingTechniques,
		List<FrenchWorkQuote> quotes,
		List<SheetGeneralKnowledge> generalKnowledge,
		List<String> limitations,
		List<SheetSource> sources,
		SheetStatus status,
		Instant generatedAt) implements Sheet {

	public FrenchWorkSheet {
		keyConcepts = List.copyOf(keyConcepts);
		characters = List.copyOf(characters);
		themes = List.copyOf(themes);
		writingTechniques = List.copyOf(writingTechniques);
		quotes = List.copyOf(quotes);
		generalKnowledge = List.copyOf(generalKnowledge);
		limitations = List.copyOf(limitations);
		sources = List.copyOf(sources);
	}

}
