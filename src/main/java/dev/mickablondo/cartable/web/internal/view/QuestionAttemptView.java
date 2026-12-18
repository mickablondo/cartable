package dev.mickablondo.cartable.web.internal.view;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import dev.mickablondo.cartable.revision.model.QuestionAttempt;

public record QuestionAttemptView(QuestionAttempt attempt, String formattedDate) {

	private static final DateTimeFormatter DATE_FORMAT =
		DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());

	public QuestionAttemptView(QuestionAttempt attempt) {
		this(attempt, DATE_FORMAT.format(attempt.answeredAt()));
	}

}
