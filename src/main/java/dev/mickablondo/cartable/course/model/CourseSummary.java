package dev.mickablondo.cartable.course.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Informations affichables sur un cours importé.
 * @param id identifiant du cours
 * @param fileName nom du fichier d'origine
 * @param subject matière choisie à l'import
 * @param importedAt date d'import
 * @param status état courant du cours
 * @param requiresImageReading indique si la lecture des images reste à effectuer
 */
public record CourseSummary(
		UUID id,
		String fileName,
		Subject subject,
		Instant importedAt,
		CourseStatus status,
		boolean requiresImageReading,
		int totalPages,
		int processedPages,
		String failureMessage) {

	public CourseSummary(
			UUID id,
			String fileName,
			Subject subject,
			Instant importedAt,
			CourseStatus status,
			boolean requiresImageReading) {
		this(id, fileName, subject, importedAt, status, requiresImageReading, 0, 0, null);
	}
}
