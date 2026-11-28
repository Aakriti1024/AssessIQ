
CREATE TABLE student_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_option_id BIGINT NOT NULL,

    answered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_answer_attempt
        FOREIGN KEY (attempt_id)
        REFERENCES exam_attempts(id),

    CONSTRAINT fk_answer_question
        FOREIGN KEY (question_id)
        REFERENCES questions(id),

    CONSTRAINT fk_answer_option
        FOREIGN KEY (selected_option_id)
        REFERENCES question_options(id),

    CONSTRAINT uq_attempt_question
        UNIQUE (attempt_id, question_id)
);
