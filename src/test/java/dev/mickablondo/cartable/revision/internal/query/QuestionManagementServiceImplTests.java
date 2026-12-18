package dev.mickablondo.cartable.revision.internal.query;

import java.util.UUID;

import dev.mickablondo.cartable.revision.api.QuestionManagementException;
import dev.mickablondo.cartable.revision.internal.persistence.QuestionRepository;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QuestionManagementServiceImplTests {

	private static final UUID QUESTION_ID = UUID.randomUUID();

	private QuestionRepository questions;
	private QuestionManagementServiceImpl service;

	@BeforeEach
	void setUp() {
		questions = mock(QuestionRepository.class);
		service = new QuestionManagementServiceImpl(questions);
	}

	@Test
	void flagsAnActiveQuestionAndTreatsRepeatedReportsAsIdempotent() {
		when(questions.changeStatus(QUESTION_ID, QuestionStatus.ACTIVE, QuestionStatus.FLAGGED))
			.thenReturn(true);
		service.flagQuestion(QUESTION_ID);
		verify(questions).changeStatus(QUESTION_ID, QuestionStatus.ACTIVE, QuestionStatus.FLAGGED);

		when(questions.changeStatus(QUESTION_ID, QuestionStatus.ACTIVE, QuestionStatus.FLAGGED))
			.thenReturn(false);
		when(questions.findStatus(QUESTION_ID)).thenReturn(QuestionStatus.FLAGGED);
		service.flagQuestion(QUESTION_ID);
	}

	@Test
	void allowsOnlyFlaggedQuestionsToBeReactivatedDisabledOrDeleted() {
		when(questions.changeStatus(QUESTION_ID, QuestionStatus.FLAGGED, QuestionStatus.ACTIVE)).thenReturn(true);
		service.reactivateQuestion(QUESTION_ID);

		when(questions.changeStatus(QUESTION_ID, QuestionStatus.FLAGGED, QuestionStatus.DISABLED)).thenReturn(true);
		service.disableQuestion(QUESTION_ID);

		when(questions.changeStatus(QUESTION_ID, QuestionStatus.FLAGGED, QuestionStatus.DELETED)).thenReturn(true);
		service.deleteQuestion(QUESTION_ID);

		verify(questions).changeStatus(QUESTION_ID, QuestionStatus.FLAGGED, QuestionStatus.ACTIVE);
		verify(questions).changeStatus(QUESTION_ID, QuestionStatus.FLAGGED, QuestionStatus.DISABLED);
		verify(questions).changeStatus(QUESTION_ID, QuestionStatus.FLAGGED, QuestionStatus.DELETED);
	}

	@Test
	void rejectsManagementActionsForQuestionsThatAreNoLongerFlagged() {
		when(questions.changeStatus(QUESTION_ID, QuestionStatus.FLAGGED, QuestionStatus.DELETED)).thenReturn(false);

		assertThrows(QuestionManagementException.class, () -> service.deleteQuestion(QUESTION_ID));
	}

}
