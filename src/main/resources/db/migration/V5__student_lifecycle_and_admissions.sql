CREATE TABLE student_status_definitions (
    code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NOT NULL,
    active BIT NOT NULL DEFAULT b'1',
    built_in BIT NOT NULL DEFAULT b'0',
    PRIMARY KEY (code),
    CONSTRAINT uk_student_status_definitions_name UNIQUE (name)
) ENGINE=InnoDB;

INSERT INTO student_status_definitions (code, name, description, active, built_in)
VALUES
    ('ACTIVE', 'ACTIVE', 'Student is active.', b'1', b'1'),
    ('INACTIVE', 'INACTIVE', 'Student is inactive.', b'1', b'1'),
    ('WITHDRAWN', 'WITHDRAWN', 'Student has withdrawn.', b'1', b'1'),
    ('DISCONTINUED', 'DISCONTINUED', 'Student has discontinued.', b'1', b'1'),
    ('COMPLETED', 'COMPLETED', 'Student has completed the program.', b'1', b'1');

ALTER TABLE students
    RENAME COLUMN status TO legacy_status,
    ADD COLUMN status VARCHAR(50) NULL;

ALTER TABLE students
    MODIFY COLUMN legacy_status VARCHAR(255) NULL;

UPDATE students SET status = 'ACTIVE'
WHERE BINARY legacy_status = BINARY 'Active';

UPDATE students SET status = 'INACTIVE'
WHERE BINARY legacy_status = BINARY 'Inactive';

ALTER TABLE students
    ADD CONSTRAINT fk_students_lifecycle_status
        FOREIGN KEY (status) REFERENCES student_status_definitions (code);

CREATE TABLE student_status_transition_rules (
    from_status_code VARCHAR(50) NOT NULL,
    to_status_code VARCHAR(50) NOT NULL,
    reason_required BIT NOT NULL DEFAULT b'0',
    transition_mode VARCHAR(20) NOT NULL,
    active BIT NOT NULL DEFAULT b'1',
    built_in BIT NOT NULL DEFAULT b'0',
    PRIMARY KEY (from_status_code, to_status_code),
    CONSTRAINT fk_student_status_rule_from
        FOREIGN KEY (from_status_code) REFERENCES student_status_definitions (code),
    CONSTRAINT fk_student_status_rule_to
        FOREIGN KEY (to_status_code) REFERENCES student_status_definitions (code)
) ENGINE=InnoDB;

INSERT INTO student_status_transition_rules
    (from_status_code, to_status_code, reason_required, transition_mode, active, built_in)
VALUES
    ('ACTIVE', 'INACTIVE', b'0', 'DIRECT', b'1', b'1'),
    ('ACTIVE', 'WITHDRAWN', b'1', 'DIRECT', b'1', b'1'),
    ('ACTIVE', 'DISCONTINUED', b'1', 'REQUEST', b'1', b'1'),
    ('INACTIVE', 'ACTIVE', b'0', 'DIRECT', b'1', b'1'),
    ('WITHDRAWN', 'ACTIVE', b'1', 'REQUEST', b'1', b'1'),
    ('DISCONTINUED', 'ACTIVE', b'1', 'REQUEST', b'1', b'1'),
    ('ACTIVE', 'COMPLETED', b'0', 'AUTOMATIC', b'1', b'1');

CREATE TABLE enrollment_status_definitions (
    code VARCHAR(24) NOT NULL,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (code),
    CONSTRAINT uk_enrollment_status_definitions_name UNIQUE (name)
) ENGINE=InnoDB;

INSERT INTO enrollment_status_definitions (code, name)
VALUES
    ('ACTIVE', 'ACTIVE'),
    ('ON_HOLD', 'ON_HOLD'),
    ('COMPLETED', 'COMPLETED'),
    ('WITHDRAWN', 'WITHDRAWN'),
    ('CANCELLED', 'CANCELLED');

CREATE TABLE enrollment_status_transition_rules (
    from_status_code VARCHAR(24) NOT NULL,
    to_status_code VARCHAR(24) NOT NULL,
    reason_required BIT NOT NULL DEFAULT b'0',
    active BIT NOT NULL DEFAULT b'1',
    built_in BIT NOT NULL DEFAULT b'1',
    PRIMARY KEY (from_status_code, to_status_code),
    CONSTRAINT fk_enrollment_status_rule_from
        FOREIGN KEY (from_status_code) REFERENCES enrollment_status_definitions (code),
    CONSTRAINT fk_enrollment_status_rule_to
        FOREIGN KEY (to_status_code) REFERENCES enrollment_status_definitions (code)
) ENGINE=InnoDB;

INSERT INTO enrollment_status_transition_rules
    (from_status_code, to_status_code, reason_required, active, built_in)
VALUES
    ('ACTIVE', 'ON_HOLD', b'1', b'1', b'1'),
    ('ACTIVE', 'COMPLETED', b'0', b'1', b'1'),
    ('ACTIVE', 'WITHDRAWN', b'1', b'1', b'1'),
    ('ACTIVE', 'CANCELLED', b'1', b'1', b'1'),
    ('ON_HOLD', 'ACTIVE', b'1', b'1', b'1'),
    ('ON_HOLD', 'COMPLETED', b'0', b'1', b'1'),
    ('ON_HOLD', 'WITHDRAWN', b'1', b'1', b'1'),
    ('ON_HOLD', 'CANCELLED', b'1', b'1', b'1');

ALTER TABLE programs
    ADD COLUMN branch_code VARCHAR(8) NULL;

CREATE TABLE program_academic_periods (
    id INT NOT NULL AUTO_INCREMENT,
    program_id INT NOT NULL,
    academic_period_id INT NOT NULL,
    active BIT NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    CONSTRAINT uk_program_academic_period UNIQUE (program_id, academic_period_id),
    CONSTRAINT fk_program_academic_period_program
        FOREIGN KEY (program_id) REFERENCES programs (id),
    CONSTRAINT fk_program_academic_period_period
        FOREIGN KEY (academic_period_id) REFERENCES academic_periods (id)
) ENGINE=InnoDB;

CREATE TABLE admission_number_sequences (
    admission_year INT NOT NULL,
    branch_code VARCHAR(8) NOT NULL,
    last_sequence INT NOT NULL,
    PRIMARY KEY (admission_year, branch_code)
) ENGINE=InnoDB;

CREATE TABLE admissions (
    id INT NOT NULL AUTO_INCREMENT,
    student_id INT NOT NULL,
    admission_number VARCHAR(32) NOT NULL,
    admission_date DATE NOT NULL,
    branch_code VARCHAR(8) NOT NULL,
    program_id INT NOT NULL,
    created_at_utc DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_admissions_admission_number UNIQUE (admission_number),
    CONSTRAINT fk_admissions_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_admissions_program FOREIGN KEY (program_id) REFERENCES programs (id)
) ENGINE=InnoDB;

CREATE INDEX ix_admissions_student_created
    ON admissions (student_id, created_at_utc, id);

CREATE TABLE student_lifecycle_histories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id INT NOT NULL,
    admission_id INT NULL,
    previous_status_code VARCHAR(50) NULL,
    previous_status_name VARCHAR(100) NULL,
    new_status_code VARCHAR(50) NOT NULL,
    new_status_name VARCHAR(100) NOT NULL,
    effective_at_utc DATETIME(6) NOT NULL,
    recorded_at_utc DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    actor_user_id INT NULL,
    reason TEXT NULL,
    action_type VARCHAR(30) NOT NULL,
    transition_action_id BIGINT NULL,
    approver_user_id INT NULL,
    approved_at_utc DATETIME(6) NULL,
    approval_reason TEXT NULL,
    legacy_status_snapshot VARCHAR(255) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_student_history_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_student_history_admission FOREIGN KEY (admission_id) REFERENCES admissions (id),
    CONSTRAINT fk_student_history_actor FOREIGN KEY (actor_user_id) REFERENCES users (id),
    CONSTRAINT fk_student_history_approver FOREIGN KEY (approver_user_id) REFERENCES users (id),
    INDEX ix_student_history_student_time (student_id, recorded_at_utc)
) ENGINE=InnoDB;

CREATE TABLE lifecycle_transition_actions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    subject_type VARCHAR(20) NOT NULL,
    student_id INT NOT NULL,
    enrollment_id INT NULL,
    admission_id INT NULL,
    previous_status_code VARCHAR(50) NOT NULL,
    target_status_code VARCHAR(50) NOT NULL,
    effective_at_utc DATETIME(6) NOT NULL,
    requested_by_user_id INT NOT NULL,
    requested_at_utc DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    reason TEXT NULL,
    action_type VARCHAR(30) NOT NULL,
    state VARCHAR(30) NOT NULL,
    approved_by_user_id INT NULL,
    approved_at_utc DATETIME(6) NULL,
    decision_reason TEXT NULL,
    executed_at_utc DATETIME(6) NULL,
    failure_reason TEXT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_lifecycle_action_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_lifecycle_action_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollments (id),
    CONSTRAINT fk_lifecycle_action_admission FOREIGN KEY (admission_id) REFERENCES admissions (id),
    CONSTRAINT fk_lifecycle_action_requester FOREIGN KEY (requested_by_user_id) REFERENCES users (id),
    CONSTRAINT fk_lifecycle_action_approver FOREIGN KEY (approved_by_user_id) REFERENCES users (id),
    INDEX ix_lifecycle_actions_due (state, effective_at_utc, id),
    INDEX ix_lifecycle_actions_student (student_id, state)
) ENGINE=InnoDB;

CREATE TABLE lifecycle_transition_action_events (
    id BIGINT NOT NULL AUTO_INCREMENT,
    transition_action_id BIGINT NOT NULL,
    event_type VARCHAR(30) NOT NULL,
    actor_user_id INT NULL,
    event_at_utc DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    old_effective_at_utc DATETIME(6) NULL,
    new_effective_at_utc DATETIME(6) NULL,
    details TEXT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_lifecycle_action_event_action
        FOREIGN KEY (transition_action_id) REFERENCES lifecycle_transition_actions (id),
    CONSTRAINT fk_lifecycle_action_event_actor FOREIGN KEY (actor_user_id) REFERENCES users (id),
    INDEX ix_lifecycle_action_events_action (transition_action_id, event_at_utc)
) ENGINE=InnoDB;

CREATE TABLE enrollment_lifecycle_histories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    enrollment_id INT NOT NULL,
    student_id INT NOT NULL,
    admission_id INT NULL,
    program_id INT NOT NULL,
    academic_period_id INT NOT NULL,
    program_code_snapshot VARCHAR(50) NOT NULL,
    program_name_snapshot VARCHAR(255) NOT NULL,
    academic_period_snapshot VARCHAR(255) NOT NULL,
    previous_status_code VARCHAR(24) NULL,
    previous_status_name VARCHAR(100) NULL,
    new_status_code VARCHAR(24) NOT NULL,
    new_status_name VARCHAR(100) NOT NULL,
    effective_at_utc DATETIME(6) NOT NULL,
    recorded_at_utc DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    actor_user_id INT NULL,
    reason TEXT NULL,
    action_type VARCHAR(30) NOT NULL,
    transition_action_id BIGINT NULL,
    approver_user_id INT NULL,
    approved_at_utc DATETIME(6) NULL,
    approval_reason TEXT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_enrollment_history_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollments (id),
    CONSTRAINT fk_enrollment_history_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_enrollment_history_admission FOREIGN KEY (admission_id) REFERENCES admissions (id),
    CONSTRAINT fk_enrollment_history_program FOREIGN KEY (program_id) REFERENCES programs (id),
    CONSTRAINT fk_enrollment_history_period FOREIGN KEY (academic_period_id) REFERENCES academic_periods (id),
    CONSTRAINT fk_enrollment_history_actor FOREIGN KEY (actor_user_id) REFERENCES users (id),
    CONSTRAINT fk_enrollment_history_approver FOREIGN KEY (approver_user_id) REFERENCES users (id),
    INDEX ix_enrollment_history_student_time (student_id, recorded_at_utc),
    INDEX ix_enrollment_history_enrollment_time (enrollment_id, recorded_at_utc)
) ENGINE=InnoDB;

CREATE TABLE course_transfers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    admission_id INT NOT NULL,
    student_id INT NOT NULL,
    from_program_id INT NOT NULL,
    to_program_id INT NOT NULL,
    transfer_date DATE NOT NULL,
    reason TEXT NOT NULL,
    actor_user_id INT NOT NULL,
    recorded_at_utc DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_course_transfer_admission FOREIGN KEY (admission_id) REFERENCES admissions (id),
    CONSTRAINT fk_course_transfer_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_course_transfer_from_program FOREIGN KEY (from_program_id) REFERENCES programs (id),
    CONSTRAINT fk_course_transfer_to_program FOREIGN KEY (to_program_id) REFERENCES programs (id),
    CONSTRAINT fk_course_transfer_actor FOREIGN KEY (actor_user_id) REFERENCES users (id),
    INDEX ix_course_transfer_admission (admission_id, recorded_at_utc)
) ENGINE=InnoDB;

ALTER TABLE enrollments
    DROP INDEX uk_enrollments_student_period,
    ADD COLUMN admission_id INT NULL,
    ADD COLUMN course_transfer_id BIGINT NULL,
    ADD COLUMN status VARCHAR(24) NULL,
    ADD COLUMN legacy_status VARCHAR(255) NULL,
    ADD COLUMN active_enrollment_guard TINYINT
        GENERATED ALWAYS AS (
            CASE
                WHEN status IN ('ACTIVE', 'ON_HOLD', 'COMPLETED') THEN 1
                ELSE NULL
            END
        ) STORED,
    ADD CONSTRAINT fk_enrollments_admission FOREIGN KEY (admission_id) REFERENCES admissions (id),
    ADD CONSTRAINT fk_enrollments_course_transfer FOREIGN KEY (course_transfer_id) REFERENCES course_transfers (id),
    ADD CONSTRAINT uk_enrollment_active_student_period
        UNIQUE (student_id, academic_period_id, active_enrollment_guard);

CREATE TABLE student_status_manual_reviews (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id INT NOT NULL,
    legacy_status_snapshot VARCHAR(255) NULL,
    reviewed_status_code VARCHAR(50) NOT NULL,
    reviewed_by_user_id INT NOT NULL,
    reason TEXT NOT NULL,
    reviewed_at_utc DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_student_status_review_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_student_status_review_status
        FOREIGN KEY (reviewed_status_code) REFERENCES student_status_definitions (code),
    CONSTRAINT fk_student_status_review_actor FOREIGN KEY (reviewed_by_user_id) REFERENCES users (id),
    INDEX ix_student_status_review_student (student_id, reviewed_at_utc)
) ENGINE=InnoDB;

CREATE TABLE enrollment_status_manual_reviews (
    id BIGINT NOT NULL AUTO_INCREMENT,
    enrollment_id INT NOT NULL,
    legacy_status_snapshot VARCHAR(255) NULL,
    reviewed_status_code VARCHAR(24) NOT NULL,
    reviewed_by_user_id INT NOT NULL,
    reason TEXT NOT NULL,
    reviewed_at_utc DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_enrollment_status_review_enrollment
        FOREIGN KEY (enrollment_id) REFERENCES enrollments (id),
    CONSTRAINT fk_enrollment_status_review_code
        FOREIGN KEY (reviewed_status_code) REFERENCES enrollment_status_definitions (code),
    CONSTRAINT fk_enrollment_status_review_actor FOREIGN KEY (reviewed_by_user_id) REFERENCES users (id),
    INDEX ix_enrollment_status_review_enrollment (enrollment_id, reviewed_at_utc)
) ENGINE=InnoDB;

ALTER TABLE enrollments
    ADD CONSTRAINT fk_enrollments_lifecycle_status
        FOREIGN KEY (status) REFERENCES enrollment_status_definitions (code);
