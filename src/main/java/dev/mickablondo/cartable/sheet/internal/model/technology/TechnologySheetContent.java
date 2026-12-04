package dev.mickablondo.cartable.sheet.internal.model.technology;

import java.util.List;

import dev.mickablondo.cartable.sheet.SheetDefinition;
import dev.mickablondo.cartable.sheet.SheetStatement;
import dev.mickablondo.cartable.sheet.TechnologyComponent;
import dev.mickablondo.cartable.sheet.TechnologyFunction;

/**
 * Contenu spécialisé de technologie conservé dans variant_data.
 */
public record TechnologySheetContent(
		List<SheetDefinition> definitions,
		SheetStatement purpose,
		List<TechnologyFunction> functions,
		List<TechnologyComponent> components,
		List<SheetStatement> operatingPrinciple) {
}
