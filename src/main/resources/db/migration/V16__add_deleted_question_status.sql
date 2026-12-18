ALTER TABLE revision_question
    DROP CONSTRAINT revision_question_status_check;

ALTER TABLE revision_question
    ADD CONSTRAINT revision_question_status_check
        CHECK (status IN ('ACTIVE', 'FLAGGED', 'DISABLED', 'DELETED'));
