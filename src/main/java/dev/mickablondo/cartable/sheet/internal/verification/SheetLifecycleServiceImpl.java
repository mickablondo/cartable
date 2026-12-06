package dev.mickablondo.cartable.sheet.internal.verification;

import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.sheet.api.SheetLifecycleService;
import dev.mickablondo.cartable.sheet.event.SheetInvalidated;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SheetLifecycleServiceImpl implements SheetLifecycleService {

	private final JdbcTemplate jdbcTemplate;
	private final ApplicationEventPublisher events;

	SheetLifecycleServiceImpl(JdbcTemplate jdbcTemplate, ApplicationEventPublisher events) {
		this.jdbcTemplate = jdbcTemplate;
		this.events = events;
	}

	@Override
	@Transactional
	public void revokeVerification(UUID sheetId) {
		requireSheetId(sheetId);
		int updatedRows = jdbcTemplate.update(
			"UPDATE sheet SET status = ? WHERE id = ? AND status = ?",
			SheetStatus.TO_VERIFY.name(), sheetId, SheetStatus.VERIFIED.name());
		if (updatedRows != 1) {
			throw new IllegalStateException("La fiche n'existe pas ou n'est pas validée.");
		}
		events.publishEvent(new SheetInvalidated(sheetId));
	}

	@Override
	@Transactional
	public void delete(UUID sheetId) {
		requireSheetId(sheetId);
		List<UUID> sheets = jdbcTemplate.query(
			"SELECT id FROM sheet WHERE id = ? FOR UPDATE",
			(resultSet, rowNumber) -> resultSet.getObject("id", UUID.class),
			sheetId);
		if (sheets.isEmpty()) {
			throw new IllegalArgumentException("Aucune fiche ne correspond à cet identifiant.");
		}
		int deletedRows = jdbcTemplate.update("DELETE FROM sheet WHERE id = ?", sheetId);
		if (deletedRows != 1) {
			throw new IllegalStateException("La fiche n'a pas pu être supprimée.");
		}
		events.publishEvent(new SheetInvalidated(sheetId));
	}

	private static void requireSheetId(UUID sheetId) {
		if (sheetId == null) {
			throw new IllegalArgumentException("L'identifiant de la fiche est obligatoire.");
		}
	}

}
