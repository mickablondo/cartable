package dev.mickablondo.cartable.sheet.internal.model.generic;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

/**
 * Données propres à la variante générique, stockées dans variant_data.
 */
public record GenericSheetContent(List<SheetDefinition> definitions, List<SheetStatement> landmarks) {
}
