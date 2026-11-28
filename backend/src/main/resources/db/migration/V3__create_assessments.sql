CREATE TABLE assessments (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    organization_id BIGINT NOT NULL,

    created_by BIGINT NOT NULL,

    title VARCHAR(200) NOT NULL,

    description TEXT,

    duration_minutes INT NOT NULL,

    total_marks INT NOT NULL DEFAULT 0,

    status ENUM('DRAFT', 'PUBLISHED', 'CLOSED')
        NOT NULL DEFAULT 'DRAFT',

    start_time DATETIME NULL,

    end_time DATETIME NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_assessment_organization
        FOREIGN KEY (organization_id)
        REFERENCES organizations(id),

    CONSTRAINT fk_assessment_creator
        FOREIGN KEY (created_by)
        REFERENCES users(id),

    CONSTRAINT chk_assessment_duration
        CHECK (duration_minutes > 0),

    CONSTRAINT chk_assessment_total_marks
        CHECK (total_marks >= 0),

    CONSTRAINT chk_assessment_time_range
        CHECK (
            start_time IS NULL
            OR end_time IS NULL
            OR end_time > start_time
        ),

    INDEX idx_assessments_organization (organization_id),

    INDEX idx_assessments_creator (created_by)

);