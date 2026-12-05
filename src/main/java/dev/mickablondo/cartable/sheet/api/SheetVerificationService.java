package dev.mickablondo.cartable.sheet.api;

import java.util.UUID;
import dev.mickablondo.cartable.sheet.event.SheetVerified;

/**
 * Valide explicitement une fiche de révision.
 */
public interface SheetVerificationService {

	/**
	 * Fait passer une fiche de TO_VERIFY à VERIFIED et publie SheetVerified.
	 * @param sheetId identifiant de la fiche à valider
	 * @throws IllegalArgumentException si la fiche n'existe pas
	 * @throws IllegalStateException si la fiche a déjà été validée
	 */
	void verify(UUID sheetId);

}
