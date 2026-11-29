CREATE TABLE programs (
    id INT NOT NULL AUTO_INCREMENT,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    active BIT NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    CONSTRAINT uk_programs_code UNIQUE (code)
) ENGINE=InnoDB;

CREATE TABLE academic_periods (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    active BIT NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    CONSTRAINT uk_academic_periods_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE enrollments (
    id INT NOT NULL AUTO_INCREMENT,
    student_id INT NOT NULL,
    program_id INT NOT NULL,
    academic_period_id INT NOT NULL,
    enrolled_on DATE NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_enrollments_student_period UNIQUE (student_id, academic_period_id),
    CONSTRAINT fk_enrollments_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_enrollments_program FOREIGN KEY (program_id) REFERENCES programs (id),
    CONSTRAINT fk_enrollments_period FOREIGN KEY (academic_period_id) REFERENCES academic_periods (id)
) ENGINE=InnoDB;
