package com.studentmanagement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "admission_number_sequences")
public class AdmissionNumberSequence {

    @EmbeddedId
    private AdmissionNumberSequenceId id;

    @Column(name = "last_sequence", nullable = false)
    private int lastSequence;

    protected AdmissionNumberSequence() {
    }

    public AdmissionNumberSequence(AdmissionNumberSequenceId id) {
        this.id = id;
    }

    public int getLastSequence() {
        return lastSequence;
    }

    public void setLastSequence(int lastSequence) {
        this.lastSequence = lastSequence;
    }

    @Embeddable
    public static class AdmissionNumberSequenceId implements java.io.Serializable {

        @Column(name = "admission_year")
        private int admissionYear;

        @Column(name = "branch_code", length = 8)
        private String branchCode;

        protected AdmissionNumberSequenceId() {
        }

        public AdmissionNumberSequenceId(int admissionYear, String branchCode) {
            this.admissionYear = admissionYear;
            this.branchCode = branchCode;
        }

        public int getAdmissionYear() {
            return admissionYear;
        }

        public String getBranchCode() {
            return branchCode;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof AdmissionNumberSequenceId that)) {
                return false;
            }
            return admissionYear == that.admissionYear
                    && java.util.Objects.equals(branchCode, that.branchCode);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(admissionYear, branchCode);
        }
    }
}
