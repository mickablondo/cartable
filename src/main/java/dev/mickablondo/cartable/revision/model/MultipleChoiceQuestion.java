package dev.mickablondo.cartable.revision.model;

import java.text.Normalizer;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;

public record MultipleChoiceQuestion(
		UUID id,
		Subject subject,
		String theme,
		UUID sourceSheetId,
		String sourceReference,
		QuestionStatus status,
		Instant createdAt,
		String prompt,
		List<AnswerOption> options) implements Question {

	public MultipleChoiceQuestion {
		Question.validateCommon(id, subject, theme, sourceSheetId, sourceReference, status, createdAt);
		Question.requiredText(prompt, "L'énoncé de la question");
		if (options == null || options.stream().anyMatch(option -> option == null)) {
			throw new IllegalArgumentException("Les propositions d'un QCM doivent être non nulles.");
		}
		options = List.copyOf(options);
		if (options.size() < 3 || options.size() > 4) {
			throw new IllegalArgumentException("Un QCM doit contenir trois ou quatre propositions.");
		}
		if (options.stream().filter(AnswerOption::correct).count() != 1) {
			throw new IllegalArgumentException("Un QCM doit avoir exactement une bonne réponse.");
		}
		var distinctOptions = new HashSet<String>();
		for (AnswerOption option : options) {
			String normalized = Normalizer.normalize(option.text(), Normalizer.Form.NFKC)
				.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
			if (!distinctOptions.add(normalized)) {
				throw new IllegalArgumentException("Les propositions d'un QCM doivent être distinctes et non nulles.");
			}
		}
	}

}
