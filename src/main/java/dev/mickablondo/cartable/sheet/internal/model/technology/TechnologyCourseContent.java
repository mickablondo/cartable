package dev.mickablondo.cartable.sheet.internal.model.technology;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyComponent;
import dev.mickablondo.cartable.sheet.model.technology.TechnologyFunction;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

/**
 * Contenu de technologie étayé par des passages.
 */
public record TechnologyCourseContent(
		List<SheetStatement> keyConcepts,
		List<SheetDefinition> definitions,
		SheetStatement purpose,
		List<TechnologyFunction> functions,
		List<TechnologyComponent> components,
		List<SheetStatement> operatingPrinciple) {
}
