package dev.mickablondo.cartable.sheet.api;

/**
 * Signale qu'une réponse du modèle ne permet pas de créer une fiche fiable.
 */
public final class SheetGenerationException extends IllegalStateException {

	public SheetGenerationException(String message) {
		super(message);
	}

	public SheetGenerationException(String message, Throwable cause) {
		super(message, cause);
	}

}
