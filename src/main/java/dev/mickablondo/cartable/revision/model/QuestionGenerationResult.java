package dev.mickablondo.cartable.revision.model;

import java.util.List;

public record QuestionGenerationResult(
		List<Question> questions, List<RejectedQuestion> rejectedQuestions) {

	public QuestionGenerationResult {
		questions = List.copyOf(questions);
		rejectedQuestions = List.copyOf(rejectedQuestions);
	}

}
