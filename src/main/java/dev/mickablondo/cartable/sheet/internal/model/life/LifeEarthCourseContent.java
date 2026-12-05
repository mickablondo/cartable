package dev.mickablondo.cartable.sheet.internal.model.life;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.life.LifeEarthProcess;
import dev.mickablondo.cartable.sheet.model.life.LifeEarthStructure;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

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
