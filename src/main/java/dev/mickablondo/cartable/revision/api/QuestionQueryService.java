package dev.mickablondo.cartable.revision.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionAttempt;
import dev.mickablondo.cartable.revision.model.QuestionReadResult;

public interface QuestionQueryService {

	List<Question> findAvailableForSheet(UUID sheetId);

	List<Question> findAvailableForSubject(Subject subject, String theme);

	List<QuestionReadResult> findBySheet(UUID sheetId);

	Optional<Question> findQuestion(UUID questionId);

	List<QuestionAttempt> findHistory(UUID questionId);

}
