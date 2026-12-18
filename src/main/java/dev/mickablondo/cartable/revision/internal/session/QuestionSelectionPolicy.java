package dev.mickablondo.cartable.revision.internal.session;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.UUID;

import dev.mickablondo.cartable.revision.internal.persistence.QuestionAttemptSummary;
import dev.mickablondo.cartable.revision.model.Question;

final class QuestionSelectionPolicy {

	private static final int PRIORITIZED_INCORRECT_ATTEMPTS = 2;
	private static final double PRIORITIZED_SHARE = 0.7;

	List<Question> select(
			List<Question> candidates,
			Map<UUID, QuestionAttemptSummary> attemptSummaries,
			int requestedCount,
			Random random) {
		if (candidates == null || attemptSummaries == null || requestedCount < 1 || random == null) {
			throw new IllegalArgumentException("Les questions, leur historique et le tirage sont obligatoires.");
		}

		Map<UUID, Question> uniqueCandidates = new LinkedHashMap<>();
		candidates.forEach(question -> uniqueCandidates.putIfAbsent(question.id(), question));
		TreeMap<Integer, List<Question>> prioritizedByMistakes = new TreeMap<>(Collections.reverseOrder());
		List<Question> newQuestions = new ArrayList<>();
		List<Question> otherQuestions = new ArrayList<>();
		for (Question question : uniqueCandidates.values()) {
			QuestionAttemptSummary summary = attemptSummaries.getOrDefault(
				question.id(), new QuestionAttemptSummary(0, 0));
			if (summary.incorrectCount() >= PRIORITIZED_INCORRECT_ATTEMPTS) {
				prioritizedByMistakes.computeIfAbsent(summary.incorrectCount(), ignored -> new ArrayList<>())
					.add(question);
			}
			else if (summary.attemptCount() == 0) {
				newQuestions.add(question);
			}
			else {
				otherQuestions.add(question);
			}
		}

		List<Question> prioritized = new ArrayList<>();
		prioritizedByMistakes.values().forEach(group -> {
			Collections.shuffle(group, random);
			prioritized.addAll(group);
		});
		Collections.shuffle(newQuestions, random);
		Collections.shuffle(otherQuestions, random);

		int prioritizedCount = requestedCount == 1 && !newQuestions.isEmpty()
			? 0 : (int) Math.round(requestedCount * PRIORITIZED_SHARE);
		LinkedHashSet<UUID> selectedIds = new LinkedHashSet<>();
		List<Question> selected = new ArrayList<>();
		addQuestions(selected, selectedIds, prioritized, prioritizedCount);
		addQuestions(selected, selectedIds, newQuestions, requestedCount);
		addQuestions(selected, selectedIds, otherQuestions, requestedCount);
		addQuestions(selected, selectedIds, prioritized, requestedCount);
		return List.copyOf(selected);
	}

	private static void addQuestions(
			List<Question> selected,
			LinkedHashSet<UUID> selectedIds,
			List<Question> candidates,
			int maximumSize) {
		for (Question question : candidates) {
			if (selected.size() >= maximumSize) {
				return;
			}
			if (selectedIds.add(question.id())) {
				selected.add(question);
			}
		}
	}

}
