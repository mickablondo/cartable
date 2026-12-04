package dev.mickablondo.cartable.sheet;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.Subject;

/**
 * Fiche spécialisée de sciences de la vie et de la Terre.
 */
public record LifeEarthSciencesSheet(
		UUID id,
		Subject subject,
		String theme,
		String sheetType,
		int schemaVersion,
		List<SheetStatement> keyConcepts,
		List<SheetDefinition> definitions,
		List<LifeEarthStructure> structures,
		List<LifeEarthProcess> processes,
		List<SheetStatement> observations,
		List<SheetStatement> conclusions,
		List<SheetGeneralKnowledge> generalKnowledge,
		List<String> limitations,
		List<SheetSource> sources,
		SheetStatus status,
		Instant generatedAt) implements Sheet {

	public LifeEarthSciencesSheet {
		keyConcepts = List.copyOf(keyConcepts);
		definitions = List.copyOf(definitions);
		structures = List.copyOf(structures);
		processes = List.copyOf(processes);
		observations = List.copyOf(observations);
		conclusions = List.copyOf(conclusions);
		generalKnowledge = List.copyOf(generalKnowledge);
		limitations = List.copyOf(limitations);
		sources = List.copyOf(sources);
	}

}
