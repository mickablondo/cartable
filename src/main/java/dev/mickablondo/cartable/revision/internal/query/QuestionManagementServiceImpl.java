package dev.mickablondo.cartable.revision.internal.query;

import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.revision.api.QuestionManagementException;
import dev.mickablondo.cartable.revision.api.QuestionManagementService;
import dev.mickablondo.cartable.revision.internal.persistence.QuestionRepository;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionReadResult;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class QuestionManagementServiceImpl implements QuestionManagementService {

	private final QuestionRepository questions;

	QuestionManagementServiceImpl(QuestionRepository questions) {
		this.questions = questions;
	}

	@Override
	@Transactional
	public void flagQuestion(UUID questionId) {
		requireQuestionId(questionId);
		if (questions.changeStatus(questionId, QuestionStatus.ACTIVE, QuestionStatus.FLAGGED)) {
			return;
		}
		if (questions.findStatus(questionId) == QuestionStatus.FLAGGED) {
			return;
		}
		throw new QuestionManagementException("Cette question n'est plus disponible pour être signalée.");
	}

	@Override
	@Transactional(readOnly = true)
	public List<Question> findFlaggedQuestions() {
		return questions.findFlagged().stream()
			.map(QuestionReadResult::question)
			.filter(question -> question != null && question.status() == QuestionStatus.FLAGGED)
			.toList();
	}

	@Override
	@Transactional
	public void reactivateQuestion(UUID questionId) {
		changeFlaggedQuestion(questionId, QuestionStatus.ACTIVE);
	}

	@Override
	@Transactional
	public void disableQuestion(UUID questionId) {
		changeFlaggedQuestion(questionId, QuestionStatus.DISABLED);
	}

	@Override
	@Transactional
	public void deleteQuestion(UUID questionId) {
		changeFlaggedQuestion(questionId, QuestionStatus.DELETED);
	}

	private void changeFlaggedQuestion(UUID questionId, QuestionStatus target) {
		requireQuestionId(questionId);
		if (!questions.changeStatus(questionId, QuestionStatus.FLAGGED, target)) {
			throw new QuestionManagementException(
				"Cette question n'est plus signalée ou n'existe pas.");
		}
	}

	private static void requireQuestionId(UUID questionId) {
		if (questionId == null) {
			throw new QuestionManagementException("L'identifiant de la question est obligatoire.");
		}
	}

}
