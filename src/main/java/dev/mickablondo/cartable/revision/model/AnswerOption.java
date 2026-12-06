package dev.mickablondo.cartable.revision.model;

public record AnswerOption(String text, boolean correct) {

	public AnswerOption {
		Question.requiredText(text, "Le texte de la proposition");
	}

}
