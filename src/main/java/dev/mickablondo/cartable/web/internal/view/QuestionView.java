package dev.mickablondo.cartable.web.internal.view;

import java.util.List;

public record QuestionView(
		String type,
		String prompt,
		String sourceReference,
		List<QuestionOptionView> options,
		String expectedAnswer,
		String explanation) {

	public QuestionView {
		options = List.copyOf(options);
	}

}
