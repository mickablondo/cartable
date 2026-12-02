package dev.mickablondo.cartable.sheet.internal.model.french;

import java.util.List;

import dev.mickablondo.cartable.sheet.FrenchMethodStep;
import dev.mickablondo.cartable.sheet.SheetStatement;

/**
 * Contenu spécialisé de méthode conservé dans variant_data.
 */
public record FrenchMethodSheetContent(List<FrenchMethodStep> steps, List<SheetStatement> tips) {
}
