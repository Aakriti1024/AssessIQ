CREATE TABLE questions (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    organization_id BIGINT NOT NULL,

    created_by BIGINT NOT NULL,

    question_text TEXT NOT NULL,

    difficulty ENUM('EASY', 'MEDIUM', 'HARD')
        NOT NULL DEFAULT 'MEDIUM',

    marks INT NOT NULL DEFAULT 1,

    created_at TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_question_organization
        FOREIGN KEY (organization_id)
        REFERENCES organizations(id),

    CONSTRAINT fk_question_creator
        FOREIGN KEY (created_by)
        REFERENCES users(id),

    CONSTRAINT chk_question_marks
        CHECK (marks > 0),

    INDEX idx_questions_organization (organization_id)

);


CREATE TABLE question_options (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    question_id BIGINT NOT NULL,

    option_text TEXT NOT NULL,

    is_correct BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_option_question
        FOREIGN KEY (question_id)
        REFERENCES questions(id)
        ON DELETE CASCADE,

    INDEX idx_options_question (question_id)

);