package dev.mickablondo.cartable.revision.api;

import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.revision.model.Question;

public interface QuestionManagementService {

	void flagQuestion(UUID questionId);

	List<Question> findFlaggedQuestions();

	void reactivateQuestion(UUID questionId);

	void disableQuestion(UUID questionId);

	void deleteQuestion(UUID questionId);

}
