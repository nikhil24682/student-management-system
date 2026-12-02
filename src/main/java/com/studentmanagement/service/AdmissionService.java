package com.studentmanagement.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.studentmanagement.entity.Admission;
import com.studentmanagement.entity.Program;
import com.studentmanagement.entity.Student;
import com.studentmanagement.entity.StudentLifecycleHistory;
import com.studentmanagement.exception.LifecycleConflictException;
import com.studentmanagement.exception.StudentNotFoundException;
import com.studentmanagement.repository.AdmissionNumberSequenceRepository;
import com.studentmanagement.repository.AdmissionRepository;
import com.studentmanagement.repository.ProgramRepository;
import com.studentmanagement.repository.StudentLifecycleHistoryRepository;
import com.studentmanagement.repository.StudentRepository;

@Service
public class AdmissionService {

    private final AdmissionRepository admissionRepository;
    private final AdmissionNumberSequenceRepository sequenceRepository;
    private final ProgramRepository programRepository;
    private final StudentRepository studentRepository;
    private final StudentLifecycleHistoryRepository historyRepository;
    private final CurrentActor currentActor;
    private final InstitutionClock institutionClock;

    public AdmissionService(AdmissionRepository admissionRepository,
                            AdmissionNumberSequenceRepository sequenceRepository,
                            ProgramRepository programRepository,
                            StudentRepository studentRepository,
                            StudentLifecycleHistoryRepository historyRepository,
                            CurrentActor currentActor,
                            InstitutionClock institutionClock) {
        this.admissionRepository = admissionRepository;
        this.sequenceRepository = sequenceRepository;
        this.programRepository = programRepository;
        this.studentRepository = studentRepository;
        this.historyRepository = historyRepository;
        this.currentActor = currentActor;
        this.institutionClock = institutionClock;
    }

    @Transactional
    public Admission createInitialAdmission(Student student, Integer programId) {
        Program program = requireAdmissionProgram(programId);
        if (student.getAdmissionDate() == null) {
            throw new LifecycleConflictException("An admission date is required.");
        }
        String branchCode = normalizeProgramBranchCode(program);
        Admission admission = new Admission(
                student,
                nextAdmissionNumber(student.getAdmissionDate().getYear(), branchCode),
                student.getAdmissionDate(),
                branchCode,
                program);
        Admission saved = admissionRepository.saveAndFlush(admission);
        historyRepository.save(new StudentLifecycleHistory(
                student, saved, null, null, "ACTIVE", "ACTIVE",
                institutionClock.nowUtc(), currentActor.requireUser(), null,
                "INITIAL_ADMISSION", null, null, null, null, student.getLegacyStatus()));
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Admission> getAdmissions(Integer studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new StudentNotFoundException(studentId);
        }
        return admissionRepository.findByStudent_IdOrderByCreatedAtUtcDescIdDesc(studentId);
    }

    @Transactional
    public Admission createReadmission(Integer studentId, Integer programId,
                                       java.time.LocalDate admissionDate) {
        currentActor.requireAdminOrRegistrar();
        if (admissionDate == null) {
            throw new LifecycleConflictException("An admission date is required.");
        }
        Student student = studentRepository.findByIdForUpdate(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        if (!"COMPLETED".equals(student.getStatus())) {
            throw new LifecycleConflictException(
                    "A new admission can only be created for a COMPLETED student.");
        }
        Program program = requireAdmissionProgram(programId);
        String branchCode = normalizeProgramBranchCode(program);
        Admission admission = new Admission(
                student, nextAdmissionNumber(admissionDate.getYear(), branchCode),
                admissionDate, branchCode, program);
        Admission saved = admissionRepository.saveAndFlush(admission);
        student.setStatus("ACTIVE");
        historyRepository.save(new StudentLifecycleHistory(
                student, saved, "COMPLETED", "COMPLETED", "ACTIVE", "ACTIVE",
                institutionClock.nowUtc(), currentActor.requireUser(), null,
                "READMISSION", null, null, null, null, student.getLegacyStatus()));
        return saved;
    }

    private Program requireAdmissionProgram(Integer programId) {
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new LifecycleConflictException(
                        "Select an active program with a configured branch code."));
        if (!program.isActive() || program.getBranchCode() == null) {
            throw new LifecycleConflictException(
                    "Select an active program with a configured branch code.");
        }
        normalizeProgramBranchCode(program);
        return program;
    }

    private String normalizeProgramBranchCode(Program program) {
        String branchCode = program.getBranchCode().trim().toUpperCase(Locale.ROOT);
        if (!branchCode.matches("[A-Z0-9]{2,8}")) {
            throw new LifecycleConflictException(
                    "The selected program has an invalid branch code.");
        }
        return branchCode;
    }

    private String nextAdmissionNumber(int year, String branchCode) {
        String number;
        do {
            int sequence = sequenceRepository.nextSequence(year, branchCode);
            number = String.format(Locale.ROOT, "%04d%s%02d", year, branchCode, sequence);
        } while (admissionRepository.existsByAdmissionNumber(number));
        return number;
    }
}
