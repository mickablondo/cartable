package dev.mickablondo.cartable.revision.internal.generation;

import java.io.IOException;
import java.text.Normalizer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import dev.mickablondo.cartable.revision.api.QuestionGenerationException;
import dev.mickablondo.cartable.revision.api.QuestionGenerationService;
import dev.mickablondo.cartable.revision.internal.generation.QuestionDraftValidator.QuestionValidation;
import dev.mickablondo.cartable.revision.internal.generation.model.GeneratedQuestionSet;
import dev.mickablondo.cartable.revision.internal.persistence.QuestionRepository;
import dev.mickablondo.cartable.revision.model.Question;
import dev.mickablondo.cartable.revision.model.QuestionGenerationResult;
import dev.mickablondo.cartable.revision.model.QuestionReadResult;
import dev.mickablondo.cartable.revision.model.MultipleChoiceQuestion;
import dev.mickablondo.cartable.revision.model.RejectedQuestion;
import dev.mickablondo.cartable.revision.model.ShortAnswerQuestion;
import dev.mickablondo.cartable.revision.model.TrueFalseQuestion;
import dev.mickablondo.cartable.sheet.api.SheetQueryService;
import dev.mickablondo.cartable.sheet.model.Sheet;
import dev.mickablondo.cartable.sheet.model.SheetCourseElement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import dev.mickablondo.cartable.sheet.model.VerifiedSheetCourseContent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Service
class QuestionGenerationServiceImpl implements QuestionGenerationService {

	private static final String PROMPT_RESOURCE = "classpath:prompts/revision-question-generation.st";
	private static final int QUESTIONS_PER_GENERATION = 5;

	private final ChatClient chatClient;
	private final SheetQueryService sheets;
	private final QuestionRepository questions;
	private final ResourceLoader resourceLoader;
	private final JsonMapper jsonMapper;
	private final QuestionDraftValidator validator = new QuestionDraftValidator();

	@Autowired
	QuestionGenerationServiceImpl(
			ChatClient.Builder chatClientBuilder,
			SheetQueryService sheets,
			QuestionRepository questions,
			ResourceLoader resourceLoader,
			JsonMapper jsonMapper) {
		this(chatClientBuilder.build(), sheets, questions, resourceLoader, jsonMapper);
	}

	QuestionGenerationServiceImpl(
			ChatClient chatClient,
			SheetQueryService sheets,
			QuestionRepository questions,
			ResourceLoader resourceLoader,
			JsonMapper jsonMapper) {
		this.chatClient = chatClient;
		this.sheets = sheets;
		this.questions = questions;
		this.resourceLoader = resourceLoader;
		this.jsonMapper = jsonMapper;
	}

	@Override
	@Transactional
	public QuestionGenerationResult generateForSheet(UUID sheetId) {
		if (sheetId == null) {
			throw new IllegalArgumentException("L'identifiant de la fiche est obligatoire.");
		}
		Sheet sheet = sheets.findById(sheetId)
			.orElseThrow(() -> new QuestionGenerationException("La fiche demandée n'existe pas."));
		if (sheet.status() != SheetStatus.VERIFIED) {
			throw new QuestionGenerationException("La fiche doit être vérifiée avant de générer des questions.");
		}
		VerifiedSheetCourseContent courseContent = sheets.findVerifiedCourseContent(sheetId)
			.orElseThrow(() -> new QuestionGenerationException(
				"Le contenu issu du cours de cette fiche vérifiée n'est pas disponible."));
		if (courseContent.elements().isEmpty()) {
			throw new QuestionGenerationException("La fiche ne contient aucun élément exploitable issu du cours.");
		}
		if (!courseContent.sheetId().equals(sheet.id())
				|| courseContent.subject() != sheet.subject()
				|| !courseContent.theme().equals(sheet.theme())) {
			throw new IllegalStateException("Les métadonnées du contenu vérifié ne correspondent pas à la fiche.");
		}

		questions.acquireGenerationLock(sheetId);
		List<Question> existingQuestions = questions.findBySheet(sheetId).stream()
			.map(QuestionReadResult::question)
			.filter(question -> question != null)
			.toList();

		GeneratedQuestionSet generated = generate(courseContent, existingQuestions);
		if (generated.questions() == null) {
			throw new IllegalStateException("Le modèle n'a retourné aucune liste de questions structurée.");
		}
		VerifiedSheetCourseContent currentCourseContent = sheets.findVerifiedCourseContent(sheetId)
			.orElseThrow(() -> new QuestionGenerationException(
				"La fiche n'est plus vérifiée ; les questions n'ont pas été enregistrées."));
		if (!courseContent.equals(currentCourseContent)) {
			throw new QuestionGenerationException(
				"Le contenu vérifié de la fiche a changé ; les questions n'ont pas été enregistrées.");
		}
		Map<String, SheetCourseElement> elementsByReference =
			courseContent.elements().stream().collect(Collectors.toMap(
				element -> element.reference(), Function.identity()));
		var accepted = new ArrayList<Question>();
		var rejected = new ArrayList<RejectedQuestion>();
		Set<String> knownPrompts = new HashSet<>();
		existingQuestions.stream()
			.map(QuestionGenerationServiceImpl::promptOf)
			.map(QuestionGenerationServiceImpl::normalizePrompt)
			.forEach(knownPrompts::add);
		for (var draft : generated.questions()) {
			if (accepted.size() >= QUESTIONS_PER_GENERATION) {
				break;
			}
			QuestionValidation validation = validator.validate(draft, courseContent, elementsByReference);
			if (validation.accepted()) {
				Question question = validation.question();
				if (knownPrompts.add(normalizePrompt(promptOf(question)))) {
					accepted.add(question);
				}
				else {
					rejected.add(new RejectedQuestion(
						promptOf(question), "Cette question a déjà été générée pour cette fiche."));
				}
			}
			else {
				rejected.add(new RejectedQuestion(validation.prompt(), validation.reason()));
			}
		}

		accepted.forEach(questions::save);
		return new QuestionGenerationResult(accepted, rejected);
	}

	private GeneratedQuestionSet generate(VerifiedSheetCourseContent sheet, List<Question> existingQuestions) {
		String courseElements = serializeCourseElements(sheet);
		String previousQuestions = serializePreviousQuestions(existingQuestions);
		Resource promptResource = resourceLoader.getResource(PROMPT_RESOURCE);
		String prompt;
		try (var input = promptResource.getInputStream()) {
			prompt = new String(input.readAllBytes(), StandardCharsets.UTF_8);
		}
		catch (IOException exception) {
			throw new IllegalStateException("Le prompt de génération des questions est introuvable.", exception);
		}
		GeneratedQuestionSet generated = chatClient.prompt()
			.system(system -> system.text(prompt)
				.param("subject", sheet.subject().name())
				.param("theme", sheet.theme())
				.param("courseElements", courseElements)
				.param("questionCount", QUESTIONS_PER_GENERATION)
				.param("previousQuestions", previousQuestions))
			.call()
			.entity(GeneratedQuestionSet.class);
		if (generated == null) {
			throw new IllegalStateException("Le modèle n'a retourné aucune réponse structurée.");
		}
		return generated;
	}

	private String serializeCourseElements(VerifiedSheetCourseContent sheet) {
		try {
			return jsonMapper.writeValueAsString(sheet.elements());
		}
		catch (JacksonException exception) {
			throw new IllegalStateException("Les éléments issus du cours n'ont pas pu être préparés.", exception);
		}
	}

	private String serializePreviousQuestions(List<Question> existingQuestions) {
		List<PreviousQuestion> previousQuestions = existingQuestions.stream()
			.map(question -> new PreviousQuestion(typeOf(question), promptOf(question)))
			.toList();
		try {
			return jsonMapper.writeValueAsString(previousQuestions);
		}
		catch (JacksonException exception) {
			throw new IllegalStateException("Les questions déjà générées n'ont pas pu être préparées.", exception);
		}
	}

	private static String typeOf(Question question) {
		return switch (question) {
			case MultipleChoiceQuestion ignored -> "MULTIPLE_CHOICE";
			case TrueFalseQuestion ignored -> "TRUE_FALSE";
			case ShortAnswerQuestion ignored -> "SHORT_ANSWER";
		};
	}

	private static String promptOf(Question question) {
		return switch (question) {
			case MultipleChoiceQuestion value -> value.prompt();
			case TrueFalseQuestion value -> value.statement();
			case ShortAnswerQuestion value -> value.prompt();
		};
	}

	private static String normalizePrompt(String prompt) {
		return Normalizer.normalize(prompt, Normalizer.Form.NFKD)
			.replaceAll("\\p{M}+", "")
			.toLowerCase(Locale.ROOT)
			.replaceAll("[^\\p{L}\\p{N}]+", " ")
			.strip();
	}

	private record PreviousQuestion(String type, String prompt) {
	}

}
