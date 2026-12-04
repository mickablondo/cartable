package dev.mickablondo.cartable.sheet;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.Subject;

/**
 * Fiche spécialisée de sciences physiques.
 */
public record PhysicsChemistrySheet(
		UUID id,
		Subject subject,
		String theme,
		String sheetType,
		int schemaVersion,
		List<SheetStatement> keyConcepts,
		List<SheetDefinition> definitions,
		List<SheetStatement> laws,
		List<PhysicsChemistryFormula> formulasAndEquations,
		List<SheetGeneralKnowledge> generalKnowledge,
		List<String> limitations,
		List<SheetSource> sources,
		SheetStatus status,
		Instant generatedAt) implements Sheet {

	public PhysicsChemistrySheet {
		keyConcepts = List.copyOf(keyConcepts);
		definitions = List.copyOf(definitions);
		laws = List.copyOf(laws);
		formulasAndEquations = List.copyOf(formulasAndEquations);
		generalKnowledge = List.copyOf(generalKnowledge);
		limitations = List.copyOf(limitations);
		sources = List.copyOf(sources);
	}

}
