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
import com.studentmanagement.exception.DuplicateValueException;
import com.studentmanagement.repository.AcademicPeriodRepository;
import com.studentmanagement.repository.ProgramRepository;

@Service
public class AcademicCatalogService {

    private final ProgramRepository programRepository;
    private final AcademicPeriodRepository academicPeriodRepository;

    public AcademicCatalogService(ProgramRepository programRepository,
                                  AcademicPeriodRepository academicPeriodRepository) {
        this.programRepository = programRepository;
        this.academicPeriodRepository = academicPeriodRepository;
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
    public List<AcademicPeriod> getAcademicPeriods() {
        return academicPeriodRepository.findAllByOrderByNameDesc();
    }

    @Transactional(readOnly = true)
    public List<AcademicPeriod> getActiveAcademicPeriods() {
        return academicPeriodRepository.findByActiveTrueOrderByNameDesc();
    }

    @Transactional
    public void addProgram(String code, String name) {
        String normalizedCode = code.trim();
        if (programRepository.existsByCode(normalizedCode)) {
            throw new DuplicateValueException("code", "That program code is already in use.");
        }
        try {
            programRepository.saveAndFlush(new Program(normalizedCode, name.trim()));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateValueException("code", "That program code is already in use.");
        }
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
}
