package dev.mickablondo.cartable.sheet.internal.model.life;

import java.util.List;

import dev.mickablondo.cartable.sheet.LifeEarthProcess;
import dev.mickablondo.cartable.sheet.LifeEarthStructure;
import dev.mickablondo.cartable.sheet.SheetDefinition;
import dev.mickablondo.cartable.sheet.SheetStatement;

/**
 * Contenu de SVT étayé par des passages.
 */
public record LifeEarthCourseContent(
		List<SheetStatement> keyConcepts,
		List<SheetDefinition> definitions,
		List<LifeEarthStructure> structures,
		List<LifeEarthProcess> processes,
		List<SheetStatement> observations,
		List<SheetStatement> conclusions) {
}
