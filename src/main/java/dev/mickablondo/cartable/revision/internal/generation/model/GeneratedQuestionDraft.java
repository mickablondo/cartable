package dev.mickablondo.cartable.revision.internal.generation.model;

import java.util.List;

public record GeneratedQuestionDraft(
		String type,
		String prompt,
		String sourceReference,
		List<GeneratedAnswerOption> options,
		Boolean expectedAnswer,
		String expectedAnswerText,
		String explanation) {
}
