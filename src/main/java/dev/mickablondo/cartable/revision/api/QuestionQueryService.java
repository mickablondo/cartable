package dev.mickablondo.cartable.revision.api;

import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionReadResult;

public interface QuestionQueryService {

	List<Question> findAvailableForSheet(UUID sheetId);

	List<QuestionReadResult> findBySheet(UUID sheetId);

}
