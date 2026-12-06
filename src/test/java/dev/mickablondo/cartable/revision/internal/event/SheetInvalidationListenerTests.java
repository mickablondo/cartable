package dev.mickablondo.cartable.revision.internal.event;

import java.util.UUID;

import dev.mickablondo.cartable.revision.internal.persistence.QuestionRepository;
import dev.mickablondo.cartable.sheet.event.SheetInvalidated;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SheetInvalidationListenerTests {

	@Test
	void disablesQuestionsWhenTheirSourceSheetIsInvalidated() {
		QuestionRepository repository = mock(QuestionRepository.class);
		UUID sheetId = UUID.randomUUID();

		new SheetInvalidationListener(repository).onSheetInvalidated(new SheetInvalidated(sheetId));

		verify(repository).disableForSheet(sheetId);
	}

}
