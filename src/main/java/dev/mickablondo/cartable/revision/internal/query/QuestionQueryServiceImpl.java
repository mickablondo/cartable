package dev.mickablondo.cartable.revision.internal.query;

import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.Optional;
import java.util.stream.Collectors;

import dev.mickablondo.cartable.revision.api.QuestionQueryService;
import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.internal.persistence.QuestionRepository;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionAttempt;
import dev.mickablondo.cartable.revision.model.QuestionReadResult;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import dev.mickablondo.cartable.sheet.api.SheetQueryService;
import dev.mickablondo.cartable.sheet.model.VerifiedSheetCourseContent;
import org.springframework.stereotype.Service;

@Service
class QuestionQueryServiceImpl implements QuestionQueryService {

	private final QuestionRepository questions;
	private final SheetQueryService sheets;

	QuestionQueryServiceImpl(QuestionRepository questions, SheetQueryService sheets) {
		this.questions = questions;
		this.sheets = sheets;
	}

	@Override
	public List<Question> findAvailableForSheet(UUID sheetId) {
		VerifiedSheetCourseContent sheet = sheets.findVerifiedCourseContent(sheetId).orElse(null);
		if (sheet == null) {
			return List.of();
		}
		Set<String> references = sheet.elements().stream()
			.map(element -> element.reference())
			.collect(Collectors.toSet());
		return questions.findBySheet(sheetId).stream()
			.map(QuestionReadResult::question)
			.filter(question -> question != null && question.status() == QuestionStatus.ACTIVE)
			.filter(question -> question.sourceSheetId().equals(sheet.sheetId()))
			.filter(question -> question.subject() == sheet.subject() && question.theme().equals(sheet.theme()))
			.filter(question -> references.contains(question.sourceReference()))
			.toList();
	}

	@Override
	public List<Question> findAvailableForSubject(Subject subject, String theme) {
		if (subject == null) {
			throw new IllegalArgumentException("La matière est obligatoire.");
		}
		List<Question> candidates = questions.findBySubject(subject, theme).stream()
			.map(QuestionReadResult::question)
			.filter(question -> question != null)
			.toList();
		Set<UUID> sheetIds = candidates.stream()
			.map(Question::sourceSheetId)
			.collect(Collectors.toCollection(LinkedHashSet::new));
		return sheetIds.stream()
			.flatMap(sheetId -> findAvailableForSheet(sheetId).stream())
			.filter(question -> question.subject() == subject)
			.filter(question -> theme == null || question.theme().equals(theme))
			.toList();
	}

	@Override
	public List<QuestionReadResult> findBySheet(UUID sheetId) {
		return questions.findBySheet(sheetId);
	}

	@Override
	public Optional<Question> findQuestion(UUID questionId) {
		QuestionReadResult result = questions.findById(questionId);
		return result == null ? Optional.empty() : Optional.ofNullable(result.question());
	}

	@Override
	public List<QuestionAttempt> findHistory(UUID questionId) {
		return questions.findHistory(questionId);
	}

}
