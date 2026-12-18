CREATE TABLE revision_session (
    id UUID PRIMARY KEY,
    subject VARCHAR(64) NOT NULL,
    theme VARCHAR(255),
    requested_question_count INTEGER NOT NULL CHECK (requested_question_count > 0),
    available_question_count INTEGER NOT NULL CHECK (available_question_count > 0),
    status VARCHAR(32) NOT NULL CHECK (status IN ('IN_PROGRESS', 'COMPLETED')),
    score INTEGER,
    created_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ,
    CHECK (score IS NULL OR score >= 0),
    CHECK (
        (status = 'IN_PROGRESS' AND score IS NULL AND completed_at IS NULL)
        OR (status = 'COMPLETED' AND score IS NOT NULL AND completed_at IS NOT NULL)
    )
);

CREATE TABLE revision_session_question (
    session_id UUID NOT NULL REFERENCES revision_session(id) ON DELETE CASCADE,
    position INTEGER NOT NULL CHECK (position > 0),
    question_id UUID NOT NULL REFERENCES revision_question(id),
    answer TEXT,
    is_correct BOOLEAN,
    answered_at TIMESTAMPTZ,
    explanation TEXT NOT NULL,
    PRIMARY KEY (session_id, position),
    UNIQUE (session_id, question_id),
    CHECK ((answer IS NULL AND is_correct IS NULL AND answered_at IS NULL)
        OR (answer IS NOT NULL AND answered_at IS NOT NULL))
);

CREATE INDEX revision_session_question_question_id_idx
    ON revision_session_question (question_id);

CREATE INDEX revision_session_created_at_idx
    ON revision_session (created_at DESC);
