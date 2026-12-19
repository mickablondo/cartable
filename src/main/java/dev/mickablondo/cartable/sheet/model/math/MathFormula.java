package dev.mickablondo.cartable.sheet.model.math;

import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Formule mathématique avec son avertissement éventuel de vérification.
 */
public record MathFormula(
		String name, String latex, String explanation, List<String> sourceIds, boolean requiresVerification) {

	private static final Pattern TEXT_GROUP = Pattern.compile(
		"\\\\(?:text|mathrm|mathbf|mathit|operatorname)\\{([^{}]*)\\}");
	private static final Pattern FRACTION = Pattern.compile(
		"\\\\(?:d?frac)\\{([^{}]*)\\}\\{([^{}]*)\\}");
	private static final Pattern SQUARE_ROOT = Pattern.compile("\\\\sqrt\\{([^{}]*)\\}");
	private static final Pattern COMMAND = Pattern.compile("\\\\([A-Za-z]+)");

	public String readableExpression() {
		String expression = latex.strip()
			.replace("\\(", "")
			.replace("\\)", "")
			.replace("$", "")
			.replace("\\\\", " ");
		expression = replaceGroups(expression, TEXT_GROUP, matcher -> matcher.group(1));
		expression = replaceGroups(expression, FRACTION, matcher ->
			formatFraction(matcher.group(1), matcher.group(2)));
		expression = replaceGroups(expression, SQUARE_ROOT, matcher -> "√(" + matcher.group(1).strip() + ")");

		Matcher commands = COMMAND.matcher(expression);
		StringBuffer readable = new StringBuffer();
		while (commands.find()) {
			commands.appendReplacement(readable, Matcher.quoteReplacement(readableCommand(commands.group(1))));
		}
		commands.appendTail(readable);

		return readable.toString()
			.replaceAll("\\\\[ ,;!]", " ")
			.replaceAll("[{}]", "")
			.replaceAll("\\s+", " ")
			.strip();
	}

	private static String replaceGroups(
			String expression, Pattern pattern, Function<Matcher, String> replacement) {
		String previous;
		do {
			previous = expression;
			Matcher matcher = pattern.matcher(expression);
			StringBuffer result = new StringBuffer();
			while (matcher.find()) {
				matcher.appendReplacement(result, Matcher.quoteReplacement(replacement.apply(matcher)));
			}
			matcher.appendTail(result);
			expression = result.toString();
		}
		while (!expression.equals(previous));
		return expression;
	}

	private static String formatFraction(String numerator, String denominator) {
		return formatFractionPart(numerator) + " / " + formatFractionPart(denominator);
	}

	private static String formatFractionPart(String part) {
		String expression = part.strip();
		if (expression.matches("(?s).*[+*/=<>-].*")
				&& !(expression.startsWith("(") && expression.endsWith(")"))) {
			return "(" + expression + ")";
		}
		return expression;
	}

	private static String readableCommand(String command) {
		return switch (command) {
			case "theta" -> "θ";
			case "alpha" -> "α";
			case "beta" -> "β";
			case "gamma" -> "γ";
			case "delta" -> "δ";
			case "lambda" -> "λ";
			case "mu" -> "μ";
			case "pi" -> "π";
			case "sigma" -> "σ";
			case "omega" -> "ω";
			case "times" -> "×";
			case "cdot" -> "·";
			case "div" -> "÷";
			case "pm" -> "±";
			case "neq" -> "≠";
			case "leq" -> "≤";
			case "geq" -> "≥";
			case "infty" -> "∞";
			case "cos", "sin", "tan", "cot", "log", "ln", "exp", "lim" -> command;
			case "left", "right", "displaystyle", "mathbb" -> "";
			default -> command;
		};
	}
}
