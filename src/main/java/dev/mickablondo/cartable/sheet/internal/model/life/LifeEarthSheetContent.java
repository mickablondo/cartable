package dev.mickablondo.cartable.sheet.internal.model.life;

import java.util.List;

import dev.mickablondo.cartable.sheet.LifeEarthProcess;
import dev.mickablondo.cartable.sheet.LifeEarthStructure;
import dev.mickablondo.cartable.sheet.SheetDefinition;
import dev.mickablondo.cartable.sheet.SheetStatement;

/**
 * Contenu spécialisé de SVT conservé dans variant_data.
 */
public record LifeEarthSheetContent(
		List<SheetDefinition> definitions,
		List<LifeEarthStructure> structures,
		List<LifeEarthProcess> processes,
		List<SheetStatement> observations,
		List<SheetStatement> conclusions) {
}
