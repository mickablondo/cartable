package dev.mickablondo.cartable.sheet.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;

/**
 * Partie commune aux fiches, indépendamment du contenu propre à leur variante.
 */
public sealed interface Sheet permits GenericSheet, HistoryGeographySheet, MathSheet, FrenchGrammarSheet,
		FrenchWorkSheet, FrenchMethodSheet, PhysicsChemistrySheet, LifeEarthSciencesSheet, TechnologySheet,
		UnavailableSheet {

	UUID id();

	Subject subject();

	String theme();

	String sheetType();

	int schemaVersion();

	List<SheetStatement> keyConcepts();

	List<SheetGeneralKnowledge> generalKnowledge();

	List<String> limitations();

	List<SheetSource> sources();

	SheetStatus status();

	Instant generatedAt();

	default String degradationMessage() {
		return null;
	}

}
