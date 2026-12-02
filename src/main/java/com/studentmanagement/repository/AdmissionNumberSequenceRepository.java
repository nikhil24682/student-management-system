package com.studentmanagement.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdmissionNumberSequenceRepository {

    private final JdbcTemplate jdbcTemplate;

    public AdmissionNumberSequenceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int nextSequence(int admissionYear, String branchCode) {
        jdbcTemplate.update(
                "INSERT INTO admission_number_sequences "
                        + "(admission_year, branch_code, last_sequence) VALUES (?, ?, 1) "
                        + "ON DUPLICATE KEY UPDATE last_sequence = last_sequence + 1",
                admissionYear, branchCode);
        return jdbcTemplate.queryForObject(
                "SELECT last_sequence FROM admission_number_sequences "
                        + "WHERE admission_year = ? AND branch_code = ?",
                Integer.class, admissionYear, branchCode);
    }
}
