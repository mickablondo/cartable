package dev.mickablondo.cartable.sheet.internal.model.french;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.french.FrenchMethodStep;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

/**
 * Étapes et conseils de méthode étayés par les passages fournis.
 */
public record FrenchMethodCourseContent(List<FrenchMethodStep> steps, List<SheetStatement> tips) {
}
