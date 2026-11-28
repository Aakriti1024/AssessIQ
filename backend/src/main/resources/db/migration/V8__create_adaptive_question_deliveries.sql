CREATE TABLE adaptive_question_deliveries (
    id BIGINT NOT NULL AUTO_INCREMENT,

    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,

    delivery_order INT NOT NULL,

    delivered_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6),

    answered_at DATETIME(6) NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_adaptive_delivery_attempt
        FOREIGN KEY (attempt_id)
        REFERENCES exam_attempts(id),

    CONSTRAINT fk_adaptive_delivery_question
        FOREIGN KEY (question_id)
        REFERENCES questions(id),

    CONSTRAINT uq_adaptive_attempt_question
        UNIQUE (attempt_id, question_id),

    CONSTRAINT uq_adaptive_attempt_order
        UNIQUE (attempt_id, delivery_order),

    INDEX idx_adaptive_delivery_attempt (attempt_id)
);
