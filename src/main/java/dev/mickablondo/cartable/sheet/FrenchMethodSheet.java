package dev.mickablondo.cartable.sheet;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.Subject;

/**
 * Fiche de méthode en français.
 */
public record FrenchMethodSheet(
		UUID id,
		Subject subject,
		String theme,
		String sheetType,
		int schemaVersion,
		List<SheetStatement> keyConcepts,
		List<FrenchMethodStep> steps,
		List<SheetStatement> tips,
		List<SheetGeneralKnowledge> generalKnowledge,
		List<String> limitations,
		List<SheetSource> sources,
		SheetStatus status,
		Instant generatedAt) implements Sheet {

	public FrenchMethodSheet {
		keyConcepts = List.copyOf(keyConcepts);
		steps = List.copyOf(steps);
		tips = List.copyOf(tips);
		generalKnowledge = List.copyOf(generalKnowledge);
		limitations = List.copyOf(limitations);
		sources = List.copyOf(sources);
	}

}
