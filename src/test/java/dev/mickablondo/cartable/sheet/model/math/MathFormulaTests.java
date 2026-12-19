package dev.mickablondo.cartable.sheet.model.math;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MathFormulaTests {

	@Test
	void convertsTrigonometricLatexToReadableText() {
		MathFormula formula = new MathFormula(
			"Cosinus",
			"\\cos(\\theta) = \\frac{\\text{côté adjacent}}{\\text{hypoténuse}}",
			"Formule du cours.",
			List.of("C1"),
			false);

		assertEquals("cos(θ) = côté adjacent / hypoténuse", formula.readableExpression());
	}

	@Test
	void keepsNestedFractionsUnambiguous() {
		MathFormula formula = new MathFormula(
			"Fraction",
			"\\frac{a+b}{\\frac{c}{d}}",
			"Fraction imbriquée.",
			List.of("C1"),
			false);

		assertEquals("(a+b) / (c / d)", formula.readableExpression());
	}
}
