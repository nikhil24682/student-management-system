ALTER TABLE students
    ADD COLUMN branch_code VARCHAR(8) NULL,
    ADD COLUMN student_number VARCHAR(32) NULL,
    ADD CONSTRAINT uk_students_student_number UNIQUE (student_number);

CREATE TABLE student_number_sequences (
    admission_year INT NOT NULL,
    branch_code VARCHAR(8) NOT NULL,
    last_sequence INT NOT NULL,
    PRIMARY KEY (admission_year, branch_code)
) ENGINE=InnoDB;
