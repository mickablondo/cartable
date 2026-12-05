package dev.mickablondo.cartable.sheet.internal.model.math;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.math.MathCommonError;
import dev.mickablondo.cartable.sheet.model.math.MathExample;
import dev.mickablondo.cartable.sheet.model.math.MathFormula;
import dev.mickablondo.cartable.sheet.model.math.MathMethod;
import dev.mickablondo.cartable.sheet.model.math.MathProperty;
import dev.mickablondo.cartable.sheet.model.math.MathTheorem;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;
import dev.mickablondo.cartable.sheet.model.SheetDefinition;

/**
 * Contenu spécialisé de mathématiques stocké dans variant_data.
 */
public record MathSheetContent(
		List<SheetDefinition> definitions,
		List<MathProperty> properties,
		List<MathTheorem> theorems,
		List<MathFormula> formulas,
		List<MathMethod> methods,
		List<MathCommonError> commonErrors,
		List<MathExample> examples) {
}
