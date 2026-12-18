package dev.mickablondo.cartable.web.internal.view;

import java.util.UUID;

import dev.mickablondo.cartable.revision.model.RevisionSession;

public record RevisionSessionResumeView(
		UUID id,
		String subjectLabel,
		String theme,
		long answeredQuestionCount,
		int totalQuestionCount) {

	public RevisionSessionResumeView(RevisionSession session) {
		this(
			session.id(),
			SubjectOptions.label(session.subject()),
			session.theme(),
			session.questions().stream().filter(question -> question.correct() != null).count(),
			session.questions().size());
	}

}
