package dev.mickablondo.cartable.sheet.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import dev.mickablondo.cartable.sheet.model.Sheet;
import dev.mickablondo.cartable.sheet.model.SheetSummary;
import dev.mickablondo.cartable.sheet.model.VerifiedSheetCourseContent;

/**
 * Consulte les fiches enregistrées.
 */
public interface SheetQueryService {

	/**
	 * Retourne les résumés de toutes les fiches, de la plus récente à la plus ancienne.
	 * @return les fiches enregistrées, quel que soit leur statut
	 */
	List<SheetSummary> findAll();

	/**
	 * Recherche une fiche par son identifiant.
	 * @param sheetId identifiant de la fiche
	 * @return la fiche si elle existe
	 */
	Optional<Sheet> findById(UUID sheetId);

	/**
	 * Retourne uniquement les éléments justifiés par le cours d'une fiche actuellement validée.
	 * @param sheetId identifiant de la fiche
	 * @return contenu du cours si la fiche existe, est prise en charge et est VERIFIED
	 */
	Optional<VerifiedSheetCourseContent> findVerifiedCourseContent(UUID sheetId);

}
