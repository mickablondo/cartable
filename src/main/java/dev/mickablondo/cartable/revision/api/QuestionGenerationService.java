package dev.mickablondo.cartable.revision.api;

import java.util.UUID;

import dev.mickablondo.cartable.revision.model.QuestionGenerationResult;

public interface QuestionGenerationService {

	QuestionGenerationResult generateForSheet(UUID sheetId);

}
