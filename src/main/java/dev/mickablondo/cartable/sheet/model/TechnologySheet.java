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
import dev.mickablondo.cartable.sheet.model.technology.TechnologyComponent;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyFunction;

/**
 * Fiche spécialisée de technologie.
 */
public record TechnologySheet(
		UUID id,
		Subject subject,
		String theme,
		String sheetType,
		int schemaVersion,
		List<SheetStatement> keyConcepts,
		List<SheetDefinition> definitions,
		SheetStatement purpose,
		List<TechnologyFunction> functions,
		List<TechnologyComponent> components,
		List<SheetStatement> operatingPrinciple,
		List<SheetGeneralKnowledge> generalKnowledge,
		List<String> limitations,
		List<SheetSource> sources,
		SheetStatus status,
		Instant generatedAt) implements Sheet {

	public TechnologySheet {
		keyConcepts = List.copyOf(keyConcepts);
		definitions = List.copyOf(definitions);
		functions = List.copyOf(functions);
		components = List.copyOf(components);
		operatingPrinciple = List.copyOf(operatingPrinciple);
		generalKnowledge = List.copyOf(generalKnowledge);
		limitations = List.copyOf(limitations);
		sources = List.copyOf(sources);
	}

}
