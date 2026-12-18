package dev.mickablondo.cartable.revision.internal.session;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.internal.persistence.QuestionAttemptSummary;
import dev.mickablondo.cartable.revision.model.AnswerOption;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestionSelectionPolicyTests {

	private final QuestionSelectionPolicy policy = new QuestionSelectionPolicy();

	@Test
	void reservesAboutSeventyPercentForFrequentlyMissedAndTheRestForNewQuestions() {
		List<Question> missed = questions(7);
		List<Question> newQuestions = questions(10);
		Map<UUID, QuestionAttemptSummary> history = new HashMap<>();
		missed.forEach(question -> history.put(question.id(), new QuestionAttemptSummary(2, 2)));
		List<Question> candidates = new ArrayList<>(missed);
		candidates.addAll(newQuestions);

		List<Question> selected = policy.select(candidates, history, 10, new Random(1));

		assertEquals(10, selected.size());
		assertEquals(7, selected.stream().filter(missed::contains).count());
		assertEquals(3, selected.stream().filter(newQuestions::contains).count());
	}

	@Test
	void choosesANewQuestionWhenOnlyOnePlaceIsAvailable() {
		Question oftenMissed = question();
		Question neverAnswered = question();

		List<Question> selected = policy.select(
			List.of(oftenMissed, neverAnswered),
			Map.of(oftenMissed.id(), new QuestionAttemptSummary(3, 3)),
			1,
			new Random(1));

		assertEquals(List.of(neverAnswered), selected);
	}

	@Test
	void prioritizesTheQuestionWithTheMostIncorrectAttemptsWhenNoNewQuestionExists() {
		Question missedTwice = question();
		Question missedThreeTimes = question();

		List<Question> selected = policy.select(
			List.of(missedTwice, missedThreeTimes),
			Map.of(
				missedTwice.id(), new QuestionAttemptSummary(3, 2),
				missedThreeTimes.id(), new QuestionAttemptSummary(4, 3)),
			1,
			new Random(1));

		assertEquals(List.of(missedThreeTimes), selected);
	}

	@Test
	void fillsFromTheRemainingPoolWithoutDuplicatesWhenOneGroupIsSmall() {
		Question missed = question();
		Question newQuestion = question();
		Question previouslyAnswered = question();

		List<Question> selected = policy.select(
			List.of(missed, newQuestion, previouslyAnswered),
			Map.of(
				missed.id(), new QuestionAttemptSummary(2, 2),
				previouslyAnswered.id(), new QuestionAttemptSummary(1, 0)),
			10,
			new Random(1));

		assertEquals(3, selected.size());
		assertEquals(3, selected.stream().map(Question::id).distinct().count());
		assertTrue(selected.containsAll(List.of(missed, newQuestion, previouslyAnswered)));
	}

	private static List<Question> questions(int count) {
		List<Question> questions = new ArrayList<>();
		for (int index = 0; index < count; index++) {
			questions.add(question());
		}
		return questions;
	}

	private static Question question() {
		return new MultipleChoiceQuestion(
			UUID.randomUUID(), Subject.MATHEMATICS, "Fractions", UUID.randomUUID(), "keyConcepts/0",
			QuestionStatus.ACTIVE, Instant.parse("2026-12-18T12:00:00Z"), "Question ?",
			List.of(new AnswerOption("A", true), new AnswerOption("B", false), new AnswerOption("C", false)));
	}

}
