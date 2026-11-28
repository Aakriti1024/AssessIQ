CREATE TABLE exam_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    assessment_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',

    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at TIMESTAMP NULL,

    score INT NULL,

    CONSTRAINT fk_attempt_assessment
        FOREIGN KEY (assessment_id)
        REFERENCES assessments(id),

    CONSTRAINT fk_attempt_student
        FOREIGN KEY (student_id)
        REFERENCES users(id),

    CONSTRAINT chk_attempt_status
        CHECK (status IN ('IN_PROGRESS', 'SUBMITTED')),

    CONSTRAINT chk_attempt_score
        CHECK (score IS NULL OR score >= 0),

    INDEX idx_attempt_student (student_id),
    INDEX idx_attempt_assessment (assessment_id)
);