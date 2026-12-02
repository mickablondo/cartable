package dev.mickablondo.cartable.sheet.internal.model.french;

import java.util.List;

import dev.mickablondo.cartable.sheet.FrenchMethodStep;
import dev.mickablondo.cartable.sheet.SheetStatement;

/**
 * Étapes et conseils de méthode étayés par les passages fournis.
 */
public record FrenchMethodCourseContent(List<FrenchMethodStep> steps, List<SheetStatement> tips) {
}
