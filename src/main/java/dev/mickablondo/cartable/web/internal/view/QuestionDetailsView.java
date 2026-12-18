package dev.mickablondo.cartable.web.internal.view;

import dev.mickablondo.cartable.revision.model.AnswerOption;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.ShortAnswerQuestion;
import dev.mickablondo.cartable.revision.model.TrueFalseQuestion;

public record QuestionDetailsView(Question question, String prompt, String expectedAnswer) {

	public QuestionDetailsView(Question question) {
		this(question, promptOf(question), expectedAnswerOf(question));
	}

	private static String promptOf(Question question) {
		return switch (question) {
			case MultipleChoiceQuestion multipleChoice -> multipleChoice.prompt();
			case TrueFalseQuestion trueFalse -> trueFalse.statement();
			case ShortAnswerQuestion shortAnswer -> shortAnswer.prompt();
		};
	}

	private static String expectedAnswerOf(Question question) {
		return switch (question) {
			case MultipleChoiceQuestion multipleChoice -> multipleChoice.options().stream()
				.filter(AnswerOption::correct).findFirst().orElseThrow().text();
			case TrueFalseQuestion trueFalse -> trueFalse.expectedAnswer() ? "Vrai" : "Faux";
			case ShortAnswerQuestion shortAnswer -> shortAnswer.expectedAnswer();
		};
	}

}
