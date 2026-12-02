package com.studentmanagement.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.studentmanagement.entity.AcademicPeriod;
import com.studentmanagement.entity.Program;
import com.studentmanagement.entity.ProgramAcademicPeriod;
import com.studentmanagement.exception.DuplicateValueException;
import com.studentmanagement.repository.AcademicPeriodRepository;
import com.studentmanagement.repository.ProgramAcademicPeriodRepository;
import com.studentmanagement.repository.ProgramRepository;

@Service
public class AcademicCatalogService {

    private final ProgramRepository programRepository;
    private final AcademicPeriodRepository academicPeriodRepository;
    private final ProgramAcademicPeriodRepository programAcademicPeriodRepository;

    public AcademicCatalogService(ProgramRepository programRepository,
                                  AcademicPeriodRepository academicPeriodRepository,
                                  ProgramAcademicPeriodRepository programAcademicPeriodRepository) {
        this.programRepository = programRepository;
        this.academicPeriodRepository = academicPeriodRepository;
        this.programAcademicPeriodRepository = programAcademicPeriodRepository;
    }

    @Transactional(readOnly = true)
    public List<Program> getPrograms() {
        return programRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Program> getActivePrograms() {
        return programRepository.findByActiveTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Program> getAvailableAdmissionPrograms() {
        return programRepository.findByActiveTrueAndBranchCodeIsNotNullOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<AcademicPeriod> getAcademicPeriods() {
        return academicPeriodRepository.findAllByOrderByNameDesc();
    }

    @Transactional(readOnly = true)
    public List<AcademicPeriod> getActiveAcademicPeriods() {
        return academicPeriodRepository.findByActiveTrueOrderByNameDesc();
    }

    @Transactional
    public void addProgram(String code, String name) {
        addProgram(code, name, null);
    }

    @Transactional
    public void addProgram(String code, String name, String branchCode) {
        String normalizedCode = code.trim();
        if (programRepository.existsByCode(normalizedCode)) {
            throw new DuplicateValueException("code", "That program code is already in use.");
        }
        Program program = new Program(normalizedCode, name.trim());
        program.setBranchCode(normalizeBranchCode(branchCode));
        try {
            programRepository.saveAndFlush(program);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateValueException("code", "That program code is already in use.");
        }
    }

    @Transactional
    public void updateProgramBranchCode(Integer id, String branchCode) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        program.setBranchCode(normalizeBranchCode(branchCode));
    }

    @Transactional(readOnly = true)
    public List<ProgramAcademicPeriod> getProgramAcademicPeriods(Integer programId) {
        return programAcademicPeriodRepository
                .findByProgram_IdOrderByAcademicPeriod_NameDesc(programId);
    }

    @Transactional(readOnly = true)
    public List<ProgramAcademicPeriod> getAllProgramAcademicPeriods() {
        return programAcademicPeriodRepository
                .findAllByOrderByProgram_NameAscAcademicPeriod_NameDesc();
    }

    @Transactional
    public void addProgramAcademicPeriod(Integer programId, Integer academicPeriodId) {
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        AcademicPeriod academicPeriod = academicPeriodRepository.findById(academicPeriodId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (programAcademicPeriodRepository
                .findByProgram_IdAndAcademicPeriod_Id(programId, academicPeriodId).isPresent()) {
            throw new DuplicateValueException(
                    "academicPeriodId", "That program is already associated with this period.");
        }
        try {
            programAcademicPeriodRepository.saveAndFlush(
                    new ProgramAcademicPeriod(program, academicPeriod));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateValueException(
                    "academicPeriodId", "That program is already associated with this period.");
        }
    }

    @Transactional
    public void toggleProgramAcademicPeriod(Integer associationId) {
        ProgramAcademicPeriod association = programAcademicPeriodRepository.findById(associationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        association.setActive(!association.isActive());
    }

    @Transactional
    public void addAcademicPeriod(String name) {
        String normalizedName = name.trim();
        if (academicPeriodRepository.existsByName(normalizedName)) {
            throw new DuplicateValueException("name", "That academic period already exists.");
        }
        try {
            academicPeriodRepository.saveAndFlush(new AcademicPeriod(normalizedName));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateValueException("name", "That academic period already exists.");
        }
    }

    @Transactional
    public void toggleProgramActive(Integer id) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        program.setActive(!program.isActive());
    }

    @Transactional
    public void toggleAcademicPeriodActive(Integer id) {
        AcademicPeriod period = academicPeriodRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        period.setActive(!period.isActive());
    }

    private String normalizeBranchCode(String branchCode) {
        if (branchCode == null || branchCode.isBlank()) {
            return null;
        }
        String normalized = branchCode.trim().toUpperCase(java.util.Locale.ROOT);
        if (!normalized.matches("[A-Z0-9]{2,8}")) {
            throw new DuplicateValueException(
                    "branchCode", "Branch code must be 2 to 8 letters or numbers.");
        }
        return normalized;
    }
}
