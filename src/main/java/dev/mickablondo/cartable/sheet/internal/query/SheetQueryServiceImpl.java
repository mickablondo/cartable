package dev.mickablondo.cartable.sheet.internal.query;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;
import dev.mickablondo.cartable.sheet.model.GenericSheet;
import dev.mickablondo.cartable.sheet.model.FrenchGrammarSheet;
import dev.mickablondo.cartable.sheet.model.FrenchMethodSheet;
import dev.mickablondo.cartable.sheet.model.FrenchWorkSheet;
import dev.mickablondo.cartable.sheet.model.HistoryGeographySheet;
import dev.mickablondo.cartable.sheet.model.LifeEarthSciencesSheet;
import dev.mickablondo.cartable.sheet.model.MathSheet;
import dev.mickablondo.cartable.sheet.model.PhysicsChemistrySheet;
import dev.mickablondo.cartable.sheet.model.Sheet;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.api.SheetQueryService;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;
import dev.mickablondo.cartable.sheet.model.SheetSummary;
import dev.mickablondo.cartable.sheet.model.TechnologySheet;
import dev.mickablondo.cartable.sheet.model.UnavailableSheet;
import dev.mickablondo.cartable.sheet.model.VerifiedSheetCourseContent;
import dev.mickablondo.cartable.sheet.internal.model.generic.GenericSheetContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchGrammarSheetContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchMethodSheetContent;
import dev.mickablondo.cartable.sheet.internal.model.french.FrenchWorkSheetContent;
import dev.mickablondo.cartable.sheet.internal.model.history.HistoryGeographySheetContent;
import dev.mickablondo.cartable.sheet.internal.model.life.LifeEarthSheetContent;
import dev.mickablondo.cartable.sheet.internal.model.math.MathSheetContent;
import dev.mickablondo.cartable.sheet.internal.model.physics.PhysicsChemistrySheetContent;
import dev.mickablondo.cartable.sheet.internal.model.technology.TechnologySheetContent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.model.SheetSource;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatus;

@Service
class SheetQueryServiceImpl implements SheetQueryService {

	private static final TypeReference<List<SheetStatement>> STATEMENTS_TYPE = new TypeReference<>() {
	};
	private static final TypeReference<List<String>> STRINGS_TYPE = new TypeReference<>() {
	};
	private static final TypeReference<List<SheetSource>> SOURCES_TYPE = new TypeReference<>() {
	};
	private static final TypeReference<List<SheetGeneralKnowledge>> GENERAL_KNOWLEDGE_TYPE = new TypeReference<>() {
	};
	private static final TypeReference<Map<String, Object>> VARIANT_FIELDS_TYPE = new TypeReference<>() {
	};
	private static final Set<String> GENERIC_FIELDS = Set.of("definitions", "landmarks");
	private static final Set<String> HISTORY_GEOGRAPHY_FIELDS =
		Set.of("chronology", "characters", "definitions", "spatialLandmarks");
	private static final Set<String> MATH_FIELDS =
		Set.of("definitions", "properties", "theorems", "formulas", "methods", "commonErrors", "examples");
	private static final Set<String> FRENCH_GRAMMAR_FIELDS = Set.of("rule", "examples", "exceptions", "pitfalls");
	private static final Set<String> FRENCH_WORK_FIELDS =
		Set.of("summary", "characters", "themes", "writingTechniques", "quotes");
	private static final Set<String> FRENCH_METHOD_FIELDS = Set.of("steps", "tips");
	private static final Set<String> PHYSICS_CHEMISTRY_FIELDS =
		Set.of("definitions", "laws", "formulasAndEquations");
	private static final Set<String> LIFE_EARTH_SCIENCES_FIELDS =
		Set.of("definitions", "structures", "processes", "observations", "conclusions");
	private static final Set<String> TECHNOLOGY_FIELDS =
		Set.of("definitions", "purpose", "functions", "components", "operatingPrinciple");
	private static final String GENERIC_TYPE = "GENERIC";
	private static final String HISTORY_GEOGRAPHY_TYPE = "HISTORY_GEOGRAPHY";
	private static final String MATH_TYPE = "MATH";
	private static final String FRENCH_GRAMMAR_TYPE = "FRENCH_GRAMMAR";
	private static final String FRENCH_WORK_TYPE = "FRENCH_WORK";
	private static final String FRENCH_METHOD_TYPE = "FRENCH_METHOD";
	private static final String PHYSICS_CHEMISTRY_TYPE = "PHYSICS_CHEMISTRY";
	private static final String LIFE_EARTH_SCIENCES_TYPE = "LIFE_EARTH_SCIENCES";
	private static final String TECHNOLOGY_TYPE = "TECHNOLOGY";
	private static final int GENERIC_SCHEMA_VERSION = 1;
	private static final int HISTORY_GEOGRAPHY_SCHEMA_VERSION = 1;
	private static final int MATH_SCHEMA_VERSION = 1;
	private static final int FRENCH_SCHEMA_VERSION = 1;
	private static final int SCIENCE_SCHEMA_VERSION = 1;

	private final JdbcTemplate jdbcTemplate;
	private final JsonMapper jsonMapper;

	SheetQueryServiceImpl(JdbcTemplate jdbcTemplate, JsonMapper jsonMapper) {
		this.jdbcTemplate = jdbcTemplate;
		this.jsonMapper = jsonMapper;
	}

	@Override
	public List<SheetSummary> findAll() {
		return jdbcTemplate.query("""
			SELECT id, subject, theme, sheet_type, status, generated_at
			FROM sheet
			ORDER BY generated_at DESC, id
			""",
			(resultSet, rowNumber) -> new SheetSummary(
				resultSet.getObject("id", UUID.class),
				Subject.valueOf(resultSet.getString("subject")),
				resultSet.getString("theme"),
				resultSet.getString("sheet_type"),
				SheetStatus.valueOf(resultSet.getString("status")),
				resultSet.getTimestamp("generated_at").toInstant()));
	}

	@Override
	public Optional<Sheet> findById(UUID sheetId) {
		if (sheetId == null) {
			throw new IllegalArgumentException("L'identifiant de la fiche est obligatoire.");
		}

		List<Sheet> sheets = jdbcTemplate.query("""
			SELECT id, subject, theme, sheet_type, schema_version, variant_data, key_concepts,
			       general_knowledge, limitations, sources, status, generated_at
			FROM sheet
			WHERE id = ?
			""",
			this::toSheet,
			sheetId);
		return sheets.stream().findFirst();
	}

	@Override
	public Optional<VerifiedSheetCourseContent> findVerifiedCourseContent(UUID sheetId) {
		if (sheetId == null) {
			throw new IllegalArgumentException("L'identifiant de la fiche est obligatoire.");
		}
		return findById(sheetId)
			.filter(sheet -> sheet.status() == SheetStatus.VERIFIED && !(sheet instanceof UnavailableSheet))
			.map(SheetCourseContentExtractor::extract);
	}

	private Sheet toSheet(ResultSet resultSet, int rowNumber) throws SQLException {
		try {
			UUID id = resultSet.getObject("id", UUID.class);
			Subject subject = Subject.valueOf(resultSet.getString("subject"));
			String theme = resultSet.getString("theme");
			String sheetType = resultSet.getString("sheet_type");
			int schemaVersion = resultSet.getInt("schema_version");
			List<SheetStatement> keyConcepts = jsonMapper.readValue(
				resultSet.getString("key_concepts"), STATEMENTS_TYPE);
			List<SheetGeneralKnowledge> generalKnowledge = jsonMapper.readValue(
				resultSet.getString("general_knowledge"), GENERAL_KNOWLEDGE_TYPE);
			List<String> limitations = jsonMapper.readValue(resultSet.getString("limitations"), STRINGS_TYPE);
			List<SheetSource> sources = jsonMapper.readValue(resultSet.getString("sources"), SOURCES_TYPE);
			SheetStatus status = SheetStatus.valueOf(resultSet.getString("status"));
			var generatedAt = resultSet.getTimestamp("generated_at").toInstant();

			if (HISTORY_GEOGRAPHY_TYPE.equals(sheetType)) {
				if (schemaVersion != HISTORY_GEOGRAPHY_SCHEMA_VERSION) {
					return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
						limitations, sources, status, generatedAt, "La structure de cette fiche n'est pas prise en charge "
							+ "(version " + schemaVersion + ").");
				}
				return historyGeographySheet(
					resultSet.getString("variant_data"), id, subject, theme, sheetType, schemaVersion,
					keyConcepts, generalKnowledge, limitations, sources, status, generatedAt);
			}
			if (MATH_TYPE.equals(sheetType)) {
				if (schemaVersion != MATH_SCHEMA_VERSION) {
					return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
						limitations, sources, status, generatedAt, "La structure de cette fiche n'est pas prise en charge "
							+ "(version " + schemaVersion + ").");
				}
				return mathSheet(
					resultSet.getString("variant_data"), id, subject, theme, sheetType, schemaVersion,
					keyConcepts, generalKnowledge, limitations, sources, status, generatedAt);
			}
			if (FRENCH_GRAMMAR_TYPE.equals(sheetType)) {
				if (schemaVersion != FRENCH_SCHEMA_VERSION) {
					return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
						limitations, sources, status, generatedAt, "La structure de cette fiche n'est pas prise en charge "
							+ "(version " + schemaVersion + ").");
				}
				return frenchGrammarSheet(
					resultSet.getString("variant_data"), id, subject, theme, sheetType, schemaVersion,
					keyConcepts, generalKnowledge, limitations, sources, status, generatedAt);
			}
			if (FRENCH_WORK_TYPE.equals(sheetType)) {
				if (schemaVersion != FRENCH_SCHEMA_VERSION) {
					return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
						limitations, sources, status, generatedAt, "La structure de cette fiche n'est pas prise en charge "
							+ "(version " + schemaVersion + ").");
				}
				return frenchWorkSheet(
					resultSet.getString("variant_data"), id, subject, theme, sheetType, schemaVersion,
					keyConcepts, generalKnowledge, limitations, sources, status, generatedAt);
			}
			if (FRENCH_METHOD_TYPE.equals(sheetType)) {
				if (schemaVersion != FRENCH_SCHEMA_VERSION) {
					return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
						limitations, sources, status, generatedAt, "La structure de cette fiche n'est pas prise en charge "
							+ "(version " + schemaVersion + ").");
				}
				return frenchMethodSheet(
					resultSet.getString("variant_data"), id, subject, theme, sheetType, schemaVersion,
					keyConcepts, generalKnowledge, limitations, sources, status, generatedAt);
			}
			if (PHYSICS_CHEMISTRY_TYPE.equals(sheetType)) {
				if (schemaVersion != SCIENCE_SCHEMA_VERSION) {
					return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
						limitations, sources, status, generatedAt, "La structure de cette fiche n'est pas prise en charge "
							+ "(version " + schemaVersion + ").");
				}
				return physicsChemistrySheet(
					resultSet.getString("variant_data"), id, subject, theme, sheetType, schemaVersion,
					keyConcepts, generalKnowledge, limitations, sources, status, generatedAt);
			}
			if (LIFE_EARTH_SCIENCES_TYPE.equals(sheetType)) {
				if (schemaVersion != SCIENCE_SCHEMA_VERSION) {
					return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
						limitations, sources, status, generatedAt, "La structure de cette fiche n'est pas prise en charge "
							+ "(version " + schemaVersion + ").");
				}
				return lifeEarthSciencesSheet(
					resultSet.getString("variant_data"), id, subject, theme, sheetType, schemaVersion,
					keyConcepts, generalKnowledge, limitations, sources, status, generatedAt);
			}
			if (TECHNOLOGY_TYPE.equals(sheetType)) {
				if (schemaVersion != SCIENCE_SCHEMA_VERSION) {
					return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
						limitations, sources, status, generatedAt, "La structure de cette fiche n'est pas prise en charge "
							+ "(version " + schemaVersion + ").");
				}
				return technologySheet(
					resultSet.getString("variant_data"), id, subject, theme, sheetType, schemaVersion,
					keyConcepts, generalKnowledge, limitations, sources, status, generatedAt);
			}
			if (!GENERIC_TYPE.equals(sheetType)) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le type de fiche « " + sheetType
						+ " » n'est pas pris en charge par cette version de l'application.");
			}
			if (schemaVersion != GENERIC_SCHEMA_VERSION) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "La structure de cette fiche n'est pas prise en charge "
						+ "(version " + schemaVersion + ").");
			}

			GenericSheetContent content;
			try {
				String variantData = resultSet.getString("variant_data");
				Map<String, Object> variantFields = jsonMapper.readValue(variantData, VARIANT_FIELDS_TYPE);
				if (variantFields == null || !variantFields.keySet().equals(GENERIC_FIELDS)) {
					return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
						limitations, sources, status, generatedAt,
						"Le format JSON de cette fiche n'est pas reconnu.");
				}
				content = jsonMapper.readValue(variantData, GenericSheetContent.class);
			}
			catch (JacksonException exception) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est illisible.");
			}
			if (content == null || content.definitions() == null || content.landmarks() == null) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est incomplet.");
			}
			return new GenericSheet(
				id, subject, theme, sheetType, schemaVersion, keyConcepts,
				content.definitions(), content.landmarks(), generalKnowledge, limitations, sources, status, generatedAt);
		}
		catch (JacksonException exception) {
			throw new SQLException("Impossible de lire le contenu structuré de la fiche.", exception);
		}
	}

	private Sheet historyGeographySheet(
			String variantData,
			UUID id,
			Subject subject,
			String theme,
			String sheetType,
			int schemaVersion,
			List<SheetStatement> keyConcepts,
			List<SheetGeneralKnowledge> generalKnowledge,
			List<String> limitations,
			List<SheetSource> sources,
			SheetStatus status,
			java.time.Instant generatedAt) {
		try {
			Map<String, Object> variantFields = jsonMapper.readValue(variantData, VARIANT_FIELDS_TYPE);
			if (variantFields == null || !variantFields.keySet().equals(HISTORY_GEOGRAPHY_FIELDS)) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le format JSON de cette fiche n'est pas reconnu.");
			}
			HistoryGeographySheetContent content = jsonMapper.readValue(variantData, HistoryGeographySheetContent.class);
			if (content == null || content.chronology() == null || content.characters() == null
					|| content.definitions() == null || content.spatialLandmarks() == null) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est incomplet.");
			}
			return new HistoryGeographySheet(
				id, subject, theme, sheetType, schemaVersion, keyConcepts,
				content.chronology(), content.characters(), content.definitions(), content.spatialLandmarks(),
				generalKnowledge, limitations, sources, status, generatedAt);
		}
		catch (JacksonException exception) {
			return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
				limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est illisible.");
		}
	}

	private Sheet mathSheet(
			String variantData,
			UUID id,
			Subject subject,
			String theme,
			String sheetType,
			int schemaVersion,
			List<SheetStatement> keyConcepts,
			List<SheetGeneralKnowledge> generalKnowledge,
			List<String> limitations,
			List<SheetSource> sources,
			SheetStatus status,
			java.time.Instant generatedAt) {
		try {
			Map<String, Object> variantFields = jsonMapper.readValue(variantData, VARIANT_FIELDS_TYPE);
			if (variantFields == null || !variantFields.keySet().equals(MATH_FIELDS)) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le format JSON de cette fiche n'est pas reconnu.");
			}

			MathSheetContent content = jsonMapper.readValue(variantData, MathSheetContent.class);
			if (content == null || content.definitions() == null || content.properties() == null
					|| content.theorems() == null || content.formulas() == null || content.methods() == null
					|| content.commonErrors() == null || content.examples() == null) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est incomplet.");
			}
			return new MathSheet(
				id, subject, theme, sheetType, schemaVersion, keyConcepts,
				content.definitions(), content.properties(), content.theorems(), content.formulas(),
				content.methods(), content.commonErrors(), content.examples(), generalKnowledge,
				limitations, sources, status, generatedAt);
		}
		catch (JacksonException exception) {
			return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
				limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est illisible.");
		}
	}

	private Sheet frenchGrammarSheet(
			String variantData,
			UUID id,
			Subject subject,
			String theme,
			String sheetType,
			int schemaVersion,
			List<SheetStatement> keyConcepts,
			List<SheetGeneralKnowledge> generalKnowledge,
			List<String> limitations,
			List<SheetSource> sources,
			SheetStatus status,
			java.time.Instant generatedAt) {
		try {
			Map<String, Object> variantFields = jsonMapper.readValue(variantData, VARIANT_FIELDS_TYPE);
			if (variantFields == null || !variantFields.keySet().equals(FRENCH_GRAMMAR_FIELDS)) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le format JSON de cette fiche n'est pas reconnu.");
			}
			FrenchGrammarSheetContent content = jsonMapper.readValue(variantData, FrenchGrammarSheetContent.class);
			if (content == null || (content.rule() == null && !sources.isEmpty())
					|| content.examples() == null || content.exceptions() == null || content.pitfalls() == null) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est incomplet.");
			}
			return new FrenchGrammarSheet(
				id, subject, theme, sheetType, schemaVersion, keyConcepts, content.rule(), content.examples(),
				content.exceptions(), content.pitfalls(), generalKnowledge, limitations, sources, status, generatedAt);
		}
		catch (JacksonException exception) {
			return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
				limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est illisible.");
		}
	}

	private Sheet frenchWorkSheet(
			String variantData,
			UUID id,
			Subject subject,
			String theme,
			String sheetType,
			int schemaVersion,
			List<SheetStatement> keyConcepts,
			List<SheetGeneralKnowledge> generalKnowledge,
			List<String> limitations,
			List<SheetSource> sources,
			SheetStatus status,
			java.time.Instant generatedAt) {
		try {
			Map<String, Object> variantFields = jsonMapper.readValue(variantData, VARIANT_FIELDS_TYPE);
			if (variantFields == null || !variantFields.keySet().equals(FRENCH_WORK_FIELDS)) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le format JSON de cette fiche n'est pas reconnu.");
			}
			FrenchWorkSheetContent content = jsonMapper.readValue(variantData, FrenchWorkSheetContent.class);
			if (content == null || (content.summary() == null && !sources.isEmpty())
					|| content.characters() == null || content.themes() == null
					|| content.writingTechniques() == null || content.quotes() == null) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est incomplet.");
			}
			return new FrenchWorkSheet(
				id, subject, theme, sheetType, schemaVersion, keyConcepts, content.summary(), content.characters(),
				content.themes(), content.writingTechniques(), content.quotes(), generalKnowledge, limitations,
				sources, status, generatedAt);
		}
		catch (JacksonException exception) {
			return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
				limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est illisible.");
		}
	}

	private Sheet frenchMethodSheet(
			String variantData,
			UUID id,
			Subject subject,
			String theme,
			String sheetType,
			int schemaVersion,
			List<SheetStatement> keyConcepts,
			List<SheetGeneralKnowledge> generalKnowledge,
			List<String> limitations,
			List<SheetSource> sources,
			SheetStatus status,
			java.time.Instant generatedAt) {
		try {
			Map<String, Object> variantFields = jsonMapper.readValue(variantData, VARIANT_FIELDS_TYPE);
			if (variantFields == null || !variantFields.keySet().equals(FRENCH_METHOD_FIELDS)) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le format JSON de cette fiche n'est pas reconnu.");
			}

			FrenchMethodSheetContent content = jsonMapper.readValue(variantData, FrenchMethodSheetContent.class);
			if (content == null || content.steps() == null || content.tips() == null) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est incomplet.");
			}
			return new FrenchMethodSheet(
				id, subject, theme, sheetType, schemaVersion, keyConcepts, content.steps(), content.tips(),
				generalKnowledge, limitations, sources, status, generatedAt);
		}
		catch (JacksonException exception) {
			return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
				limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est illisible.");
		}
	}

	private Sheet physicsChemistrySheet(
			String variantData,
			UUID id,
			Subject subject,
			String theme,
			String sheetType,
			int schemaVersion,
			List<SheetStatement> keyConcepts,
			List<SheetGeneralKnowledge> generalKnowledge,
			List<String> limitations,
			List<SheetSource> sources,
			SheetStatus status,
			java.time.Instant generatedAt) {
		try {
			Map<String, Object> variantFields = jsonMapper.readValue(variantData, VARIANT_FIELDS_TYPE);
			if (variantFields == null || !variantFields.keySet().equals(PHYSICS_CHEMISTRY_FIELDS)) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le format JSON de cette fiche n'est pas reconnu.");
			}
			PhysicsChemistrySheetContent content = jsonMapper.readValue(variantData, PhysicsChemistrySheetContent.class);
			if (content == null || content.definitions() == null || content.laws() == null
					|| content.formulasAndEquations() == null) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est incomplet.");
			}
			return new PhysicsChemistrySheet(
				id, subject, theme, sheetType, schemaVersion, keyConcepts, content.definitions(), content.laws(),
				content.formulasAndEquations(), generalKnowledge, limitations, sources, status, generatedAt);
		}
		catch (JacksonException exception) {
			return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
				limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est illisible.");
		}
	}

	private Sheet lifeEarthSciencesSheet(
			String variantData,
			UUID id,
			Subject subject,
			String theme,
			String sheetType,
			int schemaVersion,
			List<SheetStatement> keyConcepts,
			List<SheetGeneralKnowledge> generalKnowledge,
			List<String> limitations,
			List<SheetSource> sources,
			SheetStatus status,
			java.time.Instant generatedAt) {
		try {
			Map<String, Object> variantFields = jsonMapper.readValue(variantData, VARIANT_FIELDS_TYPE);
			if (variantFields == null || !variantFields.keySet().equals(LIFE_EARTH_SCIENCES_FIELDS)) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le format JSON de cette fiche n'est pas reconnu.");
			}
			LifeEarthSheetContent content = jsonMapper.readValue(variantData, LifeEarthSheetContent.class);
			if (content == null || content.definitions() == null || content.structures() == null
					|| content.processes() == null || content.observations() == null || content.conclusions() == null) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est incomplet.");
			}
			return new LifeEarthSciencesSheet(
				id, subject, theme, sheetType, schemaVersion, keyConcepts, content.definitions(), content.structures(),
				content.processes(), content.observations(), content.conclusions(), generalKnowledge, limitations,
				sources, status, generatedAt);
		}
		catch (JacksonException exception) {
			return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
				limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est illisible.");
		}
	}

	private Sheet technologySheet(
			String variantData,
			UUID id,
			Subject subject,
			String theme,
			String sheetType,
			int schemaVersion,
			List<SheetStatement> keyConcepts,
			List<SheetGeneralKnowledge> generalKnowledge,
			List<String> limitations,
			List<SheetSource> sources,
			SheetStatus status,
			java.time.Instant generatedAt) {
		try {
			Map<String, Object> variantFields = jsonMapper.readValue(variantData, VARIANT_FIELDS_TYPE);
			if (variantFields == null || !variantFields.keySet().equals(TECHNOLOGY_FIELDS)) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le format JSON de cette fiche n'est pas reconnu.");
			}
			TechnologySheetContent content = jsonMapper.readValue(variantData, TechnologySheetContent.class);
			if (content == null || (content.purpose() == null && !sources.isEmpty())
					|| content.definitions() == null || content.functions() == null
					|| content.components() == null || content.operatingPrinciple() == null) {
				return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
					limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est incomplet.");
			}
			return new TechnologySheet(
				id, subject, theme, sheetType, schemaVersion, keyConcepts, content.definitions(), content.purpose(),
				content.functions(), content.components(), content.operatingPrinciple(), generalKnowledge, limitations,
				sources, status, generatedAt);
		}
		catch (JacksonException exception) {
			return unavailable(id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge,
				limitations, sources, status, generatedAt, "Le contenu détaillé de cette fiche est illisible.");
		}
	}

	private static UnavailableSheet unavailable(
			UUID id,
			Subject subject,
			String theme,
			String sheetType,
			int schemaVersion,
			List<SheetStatement> keyConcepts,
			List<SheetGeneralKnowledge> generalKnowledge,
			List<String> limitations,
			List<SheetSource> sources,
			SheetStatus status,
			java.time.Instant generatedAt,
			String message) {
		return new UnavailableSheet(
			id, subject, theme, sheetType, schemaVersion, keyConcepts, generalKnowledge, limitations,
			sources, status, generatedAt, message);
	}

}
