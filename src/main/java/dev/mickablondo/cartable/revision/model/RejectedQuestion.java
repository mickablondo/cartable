package dev.mickablondo.cartable.revision.model;

public record RejectedQuestion(String prompt, String reason) {

	public RejectedQuestion {
		Question.requiredText(prompt, "L'énoncé de la question rejetée");
		Question.requiredText(reason, "La raison du rejet");
	}

}
