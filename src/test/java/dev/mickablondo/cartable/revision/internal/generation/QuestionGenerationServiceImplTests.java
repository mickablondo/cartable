package dev.mickablondo.cartable.revision.internal.generation;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.revision.internal.generation.model.GeneratedAnswerOption;
import dev.mickablondo.cartable.revision.internal.generation.model.GeneratedQuestionDraft;
import dev.mickablondo.cartable.revision.internal.generation.model.GeneratedQuestionSet;
import dev.mickablondo.cartable.revision.internal.persistence.QuestionRepository;
import dev.mickablondo.cartable.revision.model.AnswerOption;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionGenerationResult;
import dev.mickablondo.cartable.revision.model.QuestionReadResult;
import dev.mickablondo.cartable.revision.model.QuestionStatus;
import dev.mickablondo.cartable.revision.model.ShortAnswerQuestion;
import dev.mickablondo.cartable.revision.model.TrueFalseQuestion;
import dev.mickablondo.cartable.revision.api.QuestionGenerationException;
import dev.mickablondo.cartable.sheet.api.SheetQueryService;
import dev.mickablondo.cartable.sheet.model.GenericSheet;
import dev.mickablondo.cartable.sheet.model.Sheet;
import dev.mickablondo.cartable.sheet.model.SheetCourseElement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import dev.mickablondo.cartable.sheet.model.VerifiedSheetCourseContent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.DefaultResourceLoader;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QuestionGenerationServiceImplTests {

	private static final UUID SHEET_ID = UUID.randomUUID();
	private static final String SOURCE_REFERENCE = "keyConcepts/0";
	private static final String SOURCE_TEXT = "Une fraction représente le quotient de deux nombres.";

	private ChatClient chatClient;
    private ChatClient.CallResponseSpec response;
	private ChatClient.PromptSystemSpec promptSystem;
	private final Map<String, Object> promptParameters = new HashMap<>();
	private SheetQueryService sheets;
	private QuestionRepository questions;
	private QuestionGenerationServiceImpl service;

	@BeforeEach
	void setUp() {
		chatClient = mock(ChatClient.class);
        ChatClient.ChatClientRequestSpec request = mock(ChatClient.ChatClientRequestSpec.class);
		response = mock(ChatClient.CallResponseSpec.class);
		promptSystem = mock(ChatClient.PromptSystemSpec.class);
		sheets = mock(SheetQueryService.class);
		questions = mock(QuestionRepository.class);
		when(promptSystem.text(anyString())).thenReturn(promptSystem);
		when(promptSystem.param(anyString(), any())).thenAnswer(invocation -> {
			promptParameters.put(invocation.getArgument(0), invocation.getArgument(1));
			return promptSystem;
		});
		when(chatClient.prompt()).thenReturn(request);
		doAnswer(invocation -> {
			Consumer<ChatClient.PromptSystemSpec> system = invocation.getArgument(0);
			system.accept(promptSystem);
			return request;
		}).when(request).system(org.mockito.ArgumentMatchers.<Consumer<ChatClient.PromptSystemSpec>>any());
		when(request.call()).thenReturn(response);
		when(questions.findBySheet(SHEET_ID)).thenReturn(List.of());
		when(sheets.findById(SHEET_ID)).thenReturn(Optional.of(sheet(SheetStatus.VERIFIED)));
		when(sheets.findVerifiedCourseContent(SHEET_ID)).thenReturn(Optional.of(courseContent(Subject.MATHEMATICS)));
		service = new QuestionGenerationServiceImpl(
			chatClient, sheets, questions, new DefaultResourceLoader(), JsonMapper.builder().build());
	}

	@Test
	void generatesStructuredQuestionsWithSubjectAndThemeFromTheVerifiedSheet() {
		when(response.entity(GeneratedQuestionSet.class)).thenReturn(new GeneratedQuestionSet(List.of(
			validMultipleChoice("Que représente une fraction ?", "quotient de deux nombres"),
			validMultipleChoice("Comment définir une fraction ?", "quotient de deux nombres"),
			validMultipleChoice("Quelle notion décrit une fraction ?", "quotient de deux nombres"),
			validMultipleChoice("Que donne la définition d'une fraction ?", "quotient de deux nombres"),
			validMultipleChoice("Quelle réponse correspond à une fraction ?", "quotient de deux nombres"))));

		QuestionGenerationResult result = service.generateForSheet(SHEET_ID);

		assertEquals(5, result.questions().size());
		assertTrue(result.rejectedQuestions().isEmpty());
		MultipleChoiceQuestion generated = assertInstanceOf(MultipleChoiceQuestion.class, result.questions().getFirst());
		assertEquals(Subject.MATHEMATICS, generated.subject());
		assertEquals("Fractions", generated.theme());
		assertEquals(SHEET_ID, generated.sourceSheetId());
		assertEquals(SOURCE_REFERENCE, generated.sourceReference());
		assertEquals(5, promptParameters.get("questionCount"));
		assertEquals("[]", promptParameters.get("previousQuestions"));
		assertTrue(promptParameters.get("courseElements").toString().contains(SOURCE_TEXT));
		verify(response).entity(GeneratedQuestionSet.class);
		verify(questions, org.mockito.Mockito.times(5)).save(any());
	}

	@Test
	void generatesTrueFalseAndShortAnswerQuestionsFromTheCourse() {
		when(response.entity(GeneratedQuestionSet.class)).thenReturn(new GeneratedQuestionSet(List.of(
			new GeneratedQuestionDraft("TRUE_FALSE", SOURCE_TEXT, SOURCE_REFERENCE, null, true, null, SOURCE_TEXT),
			new GeneratedQuestionDraft("SHORT_ANSWER", "Que représente une fraction ?", SOURCE_REFERENCE,
				null, null, "quotient de deux nombres", SOURCE_TEXT))));

		QuestionGenerationResult result = service.generateForSheet(SHEET_ID);

		assertEquals(2, result.questions().size());
		assertInstanceOf(TrueFalseQuestion.class, result.questions().get(0));
		assertInstanceOf(ShortAnswerQuestion.class, result.questions().get(1));
		assertTrue(result.rejectedQuestions().isEmpty());
	}

	@Test
	void refusesToGenerateQuestionsFromAnUnverifiedSheet() {
		when(sheets.findById(SHEET_ID)).thenReturn(Optional.of(sheet(SheetStatus.TO_VERIFY)));

		assertThrows(QuestionGenerationException.class, () -> service.generateForSheet(SHEET_ID));

		verify(sheets, never()).findVerifiedCourseContent(SHEET_ID);
		verify(chatClient, never()).prompt();
		verify(questions, never()).save(any());
	}

	@Test
	void rejectsMultipleChoiceQuestionWithoutExactlyOneCorrectOption() {
		var draft = new GeneratedQuestionDraft("MULTIPLE_CHOICE", "Que représente une fraction ?",
			SOURCE_REFERENCE, List.of(
				new GeneratedAnswerOption("quotient de deux nombres", true),
				new GeneratedAnswerOption("quotient de deux nombres", true),
				new GeneratedAnswerOption("une addition", false)), null, null, null);
		assertRejected(draft, "exactement une bonne réponse");
	}

	@Test
	void rejectsDuplicateMultipleChoiceOptions() {
		var draft = new GeneratedQuestionDraft("MULTIPLE_CHOICE", "Que représente une fraction ?",
			SOURCE_REFERENCE, List.of(
				new GeneratedAnswerOption("quotient de deux nombres", true),
				new GeneratedAnswerOption("Une addition", false),
				new GeneratedAnswerOption(" une   addition ", false)), null, null, null);
		assertRejected(draft, "distinctes");
	}

	@Test
	void rejectsAQuestionWhoseCorrectAnswerIsNotInTheCitedCourseElement() {
		var draft = new GeneratedQuestionDraft("MULTIPLE_CHOICE", "Que représente une fraction ?",
			SOURCE_REFERENCE, List.of(
				new GeneratedAnswerOption("une racine carrée", true),
				new GeneratedAnswerOption("une addition", false),
				new GeneratedAnswerOption("une soustraction", false)), null, null, null);
		assertRejected(draft, "ne correspond pas au contenu");
	}

	@Test
	void rejectsAnExplanationThatAddsInformationNotInTheCourse() {
		var draft = new GeneratedQuestionDraft("SHORT_ANSWER", "Que représente une fraction ?",
			SOURCE_REFERENCE, null, null, "quotient de deux nombres",
			"Une fraction représente le quotient et une autre propriété inventée.");
		assertRejected(draft, "ne reprend pas un élément exact du cours");
	}

	@Test
	void rejectsAQuestionWhoseCourseReferenceDoesNotExist() {
		var draft = new GeneratedQuestionDraft("MULTIPLE_CHOICE", "Que représente une fraction ?",
			"variant.definitions/99", List.of(
				new GeneratedAnswerOption("quotient de deux nombres", true),
				new GeneratedAnswerOption("une addition", false),
				new GeneratedAnswerOption("une soustraction", false)), null, null, null);
		assertRejected(draft, "n'existe pas dans la fiche");
	}

	@Test
	void rejectsMathQuestionsThatAskTheStudentToCalculate() {
		var draft = new GeneratedQuestionDraft("SHORT_ANSWER", "Calcule 2 + 3.",
			SOURCE_REFERENCE, null, null, "quotient de deux nombres", "quotient de deux nombres");
		assertRejected(draft, "ne doivent demander aucun calcul");
	}

	@Test
	void rejectsNumbersAbsentFromTheCourseInMathQuestions() {
		var draft = new GeneratedQuestionDraft("SHORT_ANSWER", "Que représente le nombre 7 ?",
			SOURCE_REFERENCE, null, null, "quotient de deux nombres", "quotient de deux nombres");
		assertRejected(draft, "n'apparaît pas dans la partie issue du cours");
	}

	@Test
	void generatesAnotherSeriesWithoutRepeatingQuestionsAlreadyStoredForTheSheet() {
		var stored = new MultipleChoiceQuestion(
			UUID.randomUUID(), Subject.MATHEMATICS, "Fractions", SHEET_ID, SOURCE_REFERENCE,
			QuestionStatus.ACTIVE, Instant.parse("2026-12-06T12:00:00Z"), "Que représente une fraction ?",
			List.of(new AnswerOption("A", true), new AnswerOption("B", false), new AnswerOption("C", false)));
		when(questions.findBySheet(SHEET_ID)).thenReturn(List.of(QuestionReadResult.available(stored)));
		when(response.entity(GeneratedQuestionSet.class)).thenReturn(new GeneratedQuestionSet(List.of(
			validMultipleChoice("Que représente une fraction ?", "quotient de deux nombres"),
			validMultipleChoice("Comment définir une fraction ?", "quotient de deux nombres"))));

		QuestionGenerationResult result = service.generateForSheet(SHEET_ID);

		assertEquals(1, result.questions().size());
		assertEquals(1, result.rejectedQuestions().size());
		assertEquals("Que représente une fraction ?", result.rejectedQuestions().getFirst().prompt());
		assertTrue(result.rejectedQuestions().getFirst().reason().contains("déjà été générée"));
		assertTrue(promptParameters.get("previousQuestions").toString().contains(stored.prompt()));
		verify(response).entity(GeneratedQuestionSet.class);
		verify(questions).save(any());
	}

	@Test
	void doesNotStoreQuestionsIfTheSheetIsInvalidatedDuringGeneration() {
		when(response.entity(GeneratedQuestionSet.class)).thenReturn(new GeneratedQuestionSet(
			List.of(validMultipleChoice("quotient de deux nombres"))));
		when(sheets.findVerifiedCourseContent(SHEET_ID))
			.thenReturn(Optional.of(courseContent(Subject.MATHEMATICS)), Optional.empty());

		assertThrows(QuestionGenerationException.class, () -> service.generateForSheet(SHEET_ID));

		verify(questions, never()).save(any());
	}

	private void assertRejected(GeneratedQuestionDraft draft, String expectedReason) {
		when(response.entity(GeneratedQuestionSet.class)).thenReturn(new GeneratedQuestionSet(List.of(draft)));

		QuestionGenerationResult result = service.generateForSheet(SHEET_ID);

		assertTrue(result.questions().isEmpty());
		assertEquals(1, result.rejectedQuestions().size());
		assertTrue(result.rejectedQuestions().getFirst().reason().contains(expectedReason));
		verify(questions, never()).save(any());
	}

	private static GeneratedQuestionDraft validMultipleChoice(String correctAnswer) {
		return validMultipleChoice("Que représente une fraction ?", correctAnswer);
	}

	private static GeneratedQuestionDraft validMultipleChoice(String prompt, String correctAnswer) {
		return new GeneratedQuestionDraft("MULTIPLE_CHOICE", prompt,
			SOURCE_REFERENCE, List.of(
				new GeneratedAnswerOption(correctAnswer, true),
				new GeneratedAnswerOption("une addition", false),
				new GeneratedAnswerOption("une soustraction", false)), null, null, null);
	}

	private static Sheet sheet(SheetStatus status) {
		return new GenericSheet(SHEET_ID, Subject.MATHEMATICS, "Fractions", "GENERIC", 1,
			List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), status, Instant.now());
	}

	private static VerifiedSheetCourseContent courseContent(Subject subject) {
		return new VerifiedSheetCourseContent(
			SHEET_ID, subject, "Fractions", List.of(new SheetCourseElement(SOURCE_REFERENCE, SOURCE_TEXT)));
	}

}
