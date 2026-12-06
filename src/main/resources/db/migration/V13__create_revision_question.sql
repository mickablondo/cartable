CREATE TABLE revision_question (
    id UUID PRIMARY KEY,
    question_type VARCHAR(32) NOT NULL CHECK (
        question_type IN ('MULTIPLE_CHOICE', 'TRUE_FALSE', 'SHORT_ANSWER')
    ),
    subject VARCHAR(32) NOT NULL CHECK (subject IN (
        'MATHEMATICS',
        'FRENCH',
        'HISTORY_GEOGRAPHY',
        'PHYSICS_CHEMISTRY',
        'LIFE_AND_EARTH_SCIENCES',
        'TECHNOLOGY'
    )),
    theme TEXT NOT NULL,
    source_sheet_id UUID NOT NULL,
    source_reference TEXT NOT NULL,
    status VARCHAR(16) NOT NULL CHECK (status IN ('ACTIVE', 'FLAGGED', 'DISABLED')),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    schema_version INTEGER NOT NULL CHECK (schema_version > 0),
    content JSONB NOT NULL CHECK (jsonb_typeof(content) = 'object')
);

CREATE INDEX revision_question_source_sheet_status_idx
    ON revision_question (source_sheet_id, status);
