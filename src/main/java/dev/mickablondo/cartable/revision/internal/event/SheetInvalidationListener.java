package dev.mickablondo.cartable.revision.internal.event;

import java.util.UUID;

import dev.mickablondo.cartable.revision.internal.persistence.QuestionRepository;
import dev.mickablondo.cartable.sheet.event.SheetInvalidated;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class SheetInvalidationListener {

	private final QuestionRepository questions;

	SheetInvalidationListener(QuestionRepository questions) {
		this.questions = questions;
	}

	@ApplicationModuleListener
	void onSheetInvalidated(SheetInvalidated event) {
		UUID sheetId = event.sheetId();
		if (sheetId == null) {
			throw new IllegalArgumentException("L'identifiant de la fiche invalidée est obligatoire.");
		}
		questions.disableForSheet(sheetId);
	}

}
