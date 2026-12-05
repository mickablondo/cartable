package dev.mickablondo.cartable.sheet.internal.generation;

import java.util.List;
import java.util.function.Consumer;

import dev.mickablondo.cartable.course.model.CoursePassage;
import dev.mickablondo.cartable.course.api.CourseSearchService;
import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.reference.api.ReferenceSearchService;
import dev.mickablondo.cartable.sheet.model.french.FrenchWorkQuote;
import dev.mickablondo.cartable.sheet.internal.generation.configuration.SheetVariantRegistry;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchWorkCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchWorkSheetDraft;
import dev.mickablondo.cartable.sheet.internal.model.common.SheetGeneralKnowledgeDraft;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.PromptSystemSpec;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

class FrenchQuoteLengthTests {

	@Test
	void rejectsCourseQuoteLongerThanThirtyWordsWithoutCallingARealModel() {
		String overlongQuote = String.join(" ", java.util.Collections.nCopies(31, "mot"));
		CourseSearchService courseSearchService = mock(CourseSearchService.class);
		ReferenceSearchService referenceSearchService = mock(ReferenceSearchService.class);
		when(courseSearchService.search(anyString(), eq(Subject.FRENCH)))
			.thenReturn(List.of(new CoursePassage(overlongQuote, "francais.docx", "Œuvre")));
		when(referenceSearchService.search(anyString(), eq(Subject.FRENCH))).thenReturn(List.of());

		ChatClient chatClient = fixedChatClient(overlongQuote);
		SheetGenerationServiceImpl service = new SheetGenerationServiceImpl(
			courseSearchService,
			referenceSearchService,
			chatClient,
			new ClassPathResource("prompts/sheet-generation-common.st"),
			new DefaultResourceLoader(),
			new SheetVariantRegistry(),
			mock(JdbcTemplate.class),
			JsonMapper.builder().build(),
			mock(ApplicationEventPublisher.class),
			30);

		IllegalStateException exception = assertThrows(IllegalStateException.class,
			() -> service.generate("Œuvre", Subject.FRENCH, "FRENCH_WORK"));

		assertTrue(exception.getMessage().contains("dépasse la limite de 30 mots"));
	}

	private static ChatClient fixedChatClient(String overlongQuote) {
		ChatClient chatClient = mock(ChatClient.class);
		ChatClient.ChatClientRequestSpec request = mock(ChatClient.ChatClientRequestSpec.class);
		ChatClient.CallResponseSpec call = mock(ChatClient.CallResponseSpec.class);
		when(chatClient.prompt()).thenReturn(request);
		when(request.system(org.mockito.ArgumentMatchers.<Consumer<PromptSystemSpec>>any())).thenReturn(request);
		when(request.call()).thenReturn(call);
		when(call.entity(FrenchWorkSheetDraft.class)).thenReturn(new FrenchWorkSheetDraft(
			"Œuvre",
			new FrenchWorkCourseContent(
				new SheetStatement("Résumé sourcé.", List.of("C1")),
				List.of(),
				List.of(),
				List.of(),
				List.of(new FrenchWorkQuote(overlongQuote, List.of("C1")))),
			List.<SheetGeneralKnowledgeDraft>of(),
			List.of()));
		return chatClient;
	}

}
