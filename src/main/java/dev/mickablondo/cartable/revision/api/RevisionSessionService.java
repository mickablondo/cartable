package dev.mickablondo.cartable.revision.api;

import java.util.UUID;
import java.util.List;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.model.RevisionSession;

public interface RevisionSessionService {

	RevisionSession startSession(Subject subject, String theme, Integer questionCount);

	RevisionSession findSession(UUID sessionId);

	List<RevisionSession> findInProgressSessions();

	RevisionSession repeatMissedQuestions(UUID sessionId);

	RevisionSession submitAnswer(UUID sessionId, int position, String answer);

	RevisionSession submitSelfAssessment(UUID sessionId, int position, boolean correct);

}
