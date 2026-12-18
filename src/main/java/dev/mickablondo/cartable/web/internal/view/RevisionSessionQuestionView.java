package dev.mickablondo.cartable.web.internal.view;

import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.revision.model.AnswerOption;
import dev.mickablondo.cartable.revision.model.RevisionSessionQuestion;
import dev.mickablondo.cartable.revision.model.ShortAnswerQuestion;
import dev.mickablondo.cartable.revision.model.TrueFalseQuestion;

public record RevisionSessionQuestionView(
		RevisionSessionQuestion item,
		String prompt,
		List<AnswerOption> options,
		String expectedAnswer,
		boolean shortAnswer,
		boolean trueFalse,
		UUID sourceSheetId) {

	public RevisionSessionQuestionView(RevisionSessionQuestion item) {
		this(
			item,
			promptOf(item),
			item.question() instanceof dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion question
				? question.options() : List.of(),
			expectedAnswerOf(item),
			item.question() instanceof ShortAnswerQuestion,
			item.question() instanceof TrueFalseQuestion,
			item.question().sourceSheetId());
	}

	private static String promptOf(RevisionSessionQuestion item) {
		return switch (item.question()) {
			case dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion question -> question.prompt();
			case TrueFalseQuestion question -> question.statement();
			case ShortAnswerQuestion question -> question.prompt();
		};
	}

	private static String expectedAnswerOf(RevisionSessionQuestion item) {
		return switch (item.question()) {
			case dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion question ->
				question.options().stream().filter(AnswerOption::correct).findFirst().orElseThrow().text();
			case TrueFalseQuestion question -> question.expectedAnswer() ? "Vrai" : "Faux";
			case ShortAnswerQuestion question -> question.expectedAnswer();
		};
	}

}
