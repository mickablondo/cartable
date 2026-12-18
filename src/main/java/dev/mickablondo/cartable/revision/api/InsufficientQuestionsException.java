package dev.mickablondo.cartable.revision.api;

public final class InsufficientQuestionsException extends RevisionSessionException {

	private final int availableQuestionCount;
	private final int requestedQuestionCount;

	public InsufficientQuestionsException(int availableQuestionCount, int requestedQuestionCount) {
		super("Il n'y a pas assez de questions : " + availableQuestionCount
			+ (availableQuestionCount == 1 ? " question disponible" : " questions disponibles")
			+ " pour " + requestedQuestionCount
			+ (requestedQuestionCount == 1 ? " question demandée." : " questions demandées."));
		this.availableQuestionCount = availableQuestionCount;
		this.requestedQuestionCount = requestedQuestionCount;
	}

	public int availableQuestionCount() {
		return availableQuestionCount;
	}

	public int requestedQuestionCount() {
		return requestedQuestionCount;
	}

}
