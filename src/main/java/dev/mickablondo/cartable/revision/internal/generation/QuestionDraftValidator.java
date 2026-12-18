package dev.mickablondo.cartable.revision.internal.generation;

import java.text.Normalizer;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.internal.generation.model.GeneratedQuestionDraft;
import dev.mickablondo.cartable.revision.model.AnswerOption;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import dev.mickablondo.cartable.revision.model.ShortAnswerQuestion;
import dev.mickablondo.cartable.revision.model.TrueFalseQuestion;
import dev.mickablondo.cartable.sheet.model.SheetCourseElement;
import dev.mickablondo.cartable.sheet.model.VerifiedSheetCourseContent;

final class QuestionDraftValidator {

	private static final Pattern NUMBER = Pattern.compile("\\p{N}+");
	private static final Pattern CALCULATION_REQUEST = Pattern.compile(
		"\\b(calcul\\w*|resou\\w*|effectu\\w*|trouv\\w*\\s+(?:la\\s+)?valeur"
			+ "|combien\\s+(?:fait|font|vaut|valent)|determin\\w*\\s+la\\s+valeur"
			+ "|appliqu\\w*\\s+la\\s+formule|resultat\\w*|convert\\w*)\\b");
	private static final Pattern NUMERIC_OPERATION = Pattern.compile(
		"\\p{N}+\\s*(?:[+\\-×*/÷=]|plus|moins|fois|multiplie\\s+par|divise\\s+par)\\s*\\p{N}+");

	QuestionValidation validate(
			GeneratedQuestionDraft draft,
			VerifiedSheetCourseContent sheet,
			Map<String, SheetCourseElement> courseElements) {
		if (draft == null) {
			return rejected("Question vide.", null);
		}
		if (draft.prompt() == null || draft.prompt().isBlank()) {
			return rejected("L'énoncé est vide.", draft.prompt());
		}
		if (draft.sourceReference() == null || draft.sourceReference().isBlank()) {
			return rejected("La référence de l'élément du cours est absente.", draft.prompt());
		}
		SheetCourseElement source = courseElements.get(draft.sourceReference());
		if (source == null) {
			return rejected("La référence « " + draft.sourceReference() + " » n'existe pas dans la fiche.",
				draft.prompt());
		}

		String type = draft.type() == null ? "" : draft.type().strip().toUpperCase(Locale.ROOT);
		String evidence;
		String explanationEvidence = null;
		Question question;
		try {
			switch (type) {
				case "MULTIPLE_CHOICE" -> {
					if (draft.options() == null || draft.options().size() < 3 || draft.options().size() > 4) {
						return rejected("Un QCM doit contenir trois ou quatre propositions.", draft.prompt());
					}
					if (draft.options().stream().anyMatch(option -> option == null || option.correct() == null)) {
						return rejected("Chaque proposition du QCM doit avoir un texte et un statut correct/incorrect.",
							draft.prompt());
					}
					List<AnswerOption> options = draft.options().stream()
						.map(option -> new AnswerOption(option.text(), option.correct()))
						.toList();
					if (options.stream().filter(AnswerOption::correct).count() != 1) {
						return rejected("Un QCM doit avoir exactement une bonne réponse.", draft.prompt());
					}
					if (hasDuplicateOptions(options)) {
						return rejected("Les propositions du QCM doivent être distinctes.", draft.prompt());
					}
					evidence = options.stream()
						.filter(AnswerOption::correct)
						.findFirst()
						.orElseThrow()
						.text();
					question = new MultipleChoiceQuestion(
						UUID.randomUUID(), sheet.subject(), sheet.theme(), sheet.sheetId(), draft.sourceReference(),
						QuestionStatus.ACTIVE, Instant.now(), draft.prompt(), options);
				}
				case "TRUE_FALSE" -> {
					if (draft.expectedAnswer() == null) {
						return rejected("La réponse vrai/faux est absente.", draft.prompt());
					}
					if (draft.explanation() == null || draft.explanation().isBlank()) {
						return rejected("L'explication de la réponse vrai/faux est absente.", draft.prompt());
					}
					evidence = draft.expectedAnswer() ? draft.prompt() : draft.explanation();
					explanationEvidence = draft.explanation();
					question = new TrueFalseQuestion(
						UUID.randomUUID(), sheet.subject(), sheet.theme(), sheet.sheetId(), draft.sourceReference(),
						QuestionStatus.ACTIVE, Instant.now(), draft.prompt(), draft.expectedAnswer(), draft.explanation());
				}
				case "SHORT_ANSWER" -> {
					if (draft.expectedAnswerText() == null || draft.expectedAnswerText().isBlank()) {
						return rejected("La réponse attendue est absente.", draft.prompt());
					}
					if (draft.explanation() == null || draft.explanation().isBlank()) {
						return rejected("L'explication de la réponse courte est absente.", draft.prompt());
					}
					evidence = draft.expectedAnswerText();
					explanationEvidence = draft.explanation();
					question = new ShortAnswerQuestion(
						UUID.randomUUID(), sheet.subject(), sheet.theme(), sheet.sheetId(), draft.sourceReference(),
						QuestionStatus.ACTIVE, Instant.now(), draft.prompt(), draft.expectedAnswerText(),
						draft.explanation());
				}
				default -> {
					return rejected("Type de question non pris en charge : « " + type + " ».", draft.prompt());
				}
			}
		}
		catch (IllegalArgumentException exception) {
			return rejected(exception.getMessage(), draft.prompt());
		}

		if (!containsEvidence(source.text(), evidence)) {
			return rejected("La bonne réponse ne correspond pas au contenu de l'élément cité.", draft.prompt());
		}
		if (explanationEvidence != null && !containsEvidence(source.text(), explanationEvidence)) {
			return rejected("L'explication ne reprend pas un élément exact du cours cité.", draft.prompt());
		}
		if (isScientificSubject(sheet.subject())) {
			String questionText = questionText(draft);
			if (containsCalculationRequest(questionText)) {
				return rejected("Les questions de mathématiques et de sciences ne doivent demander aucun calcul.",
					draft.prompt());
			}
			String unsupportedNumber = findUnsupportedNumber(questionText, sheet.elements());
			if (unsupportedNumber != null) {
				return rejected("Le chiffre « " + unsupportedNumber + " » n'apparaît pas dans la partie issue du cours.",
					draft.prompt());
			}
		}
		return QuestionValidation.accepted(question);
	}

	private static boolean hasDuplicateOptions(List<AnswerOption> options) {
		var distinctOptions = new HashSet<String>();
		for (AnswerOption option : options) {
			if (!distinctOptions.add(normalize(option.text()))) {
				return true;
			}
		}
		return false;
	}

	private static boolean containsEvidence(String source, String evidence) {
		String normalizedSource = normalize(source);
		String normalizedEvidence = normalize(evidence);
		if (normalizedEvidence.isBlank()) {
			return false;
		}
		Pattern evidencePattern = Pattern.compile(
			"(?<![\\p{L}\\p{N}])" + Pattern.quote(normalizedEvidence) + "(?![\\p{L}\\p{N}])");
		return evidencePattern.matcher(normalizedSource).find();
	}

	private static String normalize(String value) {
		return Normalizer.normalize(value, Normalizer.Form.NFKC)
			.toLowerCase(Locale.ROOT)
			.replaceAll("\\s+", " ")
			.strip();
	}

	private static boolean isScientificSubject(Subject subject) {
		return switch (subject) {
			case MATHEMATICS, PHYSICS_CHEMISTRY, LIFE_AND_EARTH_SCIENCES, TECHNOLOGY -> true;
			case FRENCH, HISTORY_GEOGRAPHY -> false;
		};
	}

	private static String questionText(GeneratedQuestionDraft draft) {
		StringBuilder text = new StringBuilder(draft.prompt());
		if (draft.expectedAnswerText() != null) {
			text.append(' ').append(draft.expectedAnswerText());
		}
		if (draft.explanation() != null) {
			text.append(' ').append(draft.explanation());
		}
		if (draft.options() != null) {
			draft.options().stream()
				.filter(option -> option != null && option.text() != null)
				.forEach(option -> text.append(' ').append(option.text()));
		}
		return text.toString();
	}

	private static boolean containsCalculationRequest(String text) {
		String unaccented = Normalizer.normalize(text, Normalizer.Form.NFD)
			.replaceAll("\\p{M}", "")
			.toLowerCase(Locale.ROOT);
		return CALCULATION_REQUEST.matcher(unaccented).find() || NUMERIC_OPERATION.matcher(text).find();
	}

	private static String findUnsupportedNumber(String text, List<SheetCourseElement> elements) {
		var courseNumbers = new HashSet<String>();
		for (SheetCourseElement element : elements) {
			var matcher = NUMBER.matcher(element.text());
			while (matcher.find()) {
				courseNumbers.add(matcher.group());
			}
		}
		var generatedNumbers = NUMBER.matcher(text);
		while (generatedNumbers.find()) {
			String number = generatedNumbers.group();
			if (!courseNumbers.contains(number)) {
				return number;
			}
		}
		return null;
	}

	private static QuestionValidation rejected(String reason, String prompt) {
		String visiblePrompt = prompt == null || prompt.isBlank() ? "Question sans énoncé" : prompt;
		String visibleReason = reason == null || reason.isBlank() ? "Le contenu de la question est invalide." : reason;
		return QuestionValidation.rejected(visiblePrompt, visibleReason);
	}

	record QuestionValidation(Question question, String prompt, String reason) {

		static QuestionValidation accepted(Question question) {
			return new QuestionValidation(question, null, null);
		}

		static QuestionValidation rejected(String prompt, String reason) {
			return new QuestionValidation(null, prompt, reason);
		}

		boolean accepted() {
			return question != null;
		}

	}

}
