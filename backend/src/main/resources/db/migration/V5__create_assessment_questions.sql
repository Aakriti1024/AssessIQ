
CREATE TABLE assessment_questions (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    assessment_id BIGINT NOT NULL,

    question_id BIGINT NOT NULL,

    question_order INT NOT NULL,

    created_at TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_aq_assessment
        FOREIGN KEY (assessment_id)
        REFERENCES assessments(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_aq_question
        FOREIGN KEY (question_id)
        REFERENCES questions(id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_assessment_question
        UNIQUE (assessment_id, question_id),

    CONSTRAINT uq_assessment_order
        UNIQUE (assessment_id, question_order),

    CONSTRAINT chk_question_order
        CHECK (question_order > 0),

    INDEX idx_aq_question (question_id)

);
