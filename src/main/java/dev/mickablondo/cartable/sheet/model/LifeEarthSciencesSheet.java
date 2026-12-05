package dev.mickablondo.cartable.sheet.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import dev.mickablondo.cartable.sheet.model.life.LifeEarthProcess;
import dev.mickablondo.cartable.sheet.model.life.LifeEarthStructure;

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
