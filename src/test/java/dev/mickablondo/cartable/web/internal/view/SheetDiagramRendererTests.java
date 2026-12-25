package dev.mickablondo.cartable.web.internal.view;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.sheet.model.GenericSheet;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.model.SheetKnowledgeOrigin;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SheetDiagramRendererTests {

	private final SheetDiagramRenderer renderer = new SheetDiagramRenderer();

	@Test
	void rendersAnEscapedSvgFromTheCurrentSheetConcepts() {
		GenericSheet sheet = new GenericSheet(
			UUID.randomUUID(),
			Subject.HISTORY_GEOGRAPHY,
			"Histoire & société",
			"GENERIC",
			1,
			List.of(new SheetStatement("Les <institutions> évoluent.", List.of())),
			List.of(),
			List.of(),
			List.of(new SheetGeneralKnowledge("Les décisions transforment la vie collective.", SheetKnowledgeOrigin.GENERAL_KNOWLEDGE)),
			List.of(),
			List.of(),
			SheetStatus.TO_VERIFY,
			Instant.now());

		String svg = renderer.render(sheet);

		assertTrue(svg.startsWith("<svg"));
		assertTrue(svg.contains("Histoire &amp; société"));
		assertTrue(svg.contains("Les &lt;institutions&gt; évoluent."));
		assertTrue(svg.contains("Les décisions transforment la vie collective."));
		assertFalse(svg.contains("<institutions>"));
	}
}
