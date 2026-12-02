package com.studentmanagement.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.studentmanagement.entity.AcademicPeriod;
import com.studentmanagement.entity.Admission;
import com.studentmanagement.entity.Enrollment;
import com.studentmanagement.entity.EnrollmentLifecycleHistory;
import com.studentmanagement.entity.ProgramAcademicPeriod;
import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.EnrollmentConflictException;
import com.studentmanagement.exception.StudentNotFoundException;
import com.studentmanagement.repository.AcademicPeriodRepository;
import com.studentmanagement.repository.AdmissionRepository;
import com.studentmanagement.repository.EnrollmentLifecycleHistoryRepository;
import com.studentmanagement.repository.EnrollmentRepository;
import com.studentmanagement.repository.ProgramAcademicPeriodRepository;
import com.studentmanagement.repository.StudentRepository;

@Service
public class EnrollmentService {

    private static final List<String> BLOCKING_STATUSES =
            List.of("ACTIVE", "ON_HOLD", "COMPLETED");

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final AcademicPeriodRepository academicPeriodRepository;
    private final AdmissionRepository admissionRepository;
    private final ProgramAcademicPeriodRepository programAcademicPeriodRepository;
    private final EnrollmentLifecycleHistoryRepository historyRepository;
    private final CurrentActor currentActor;
    private final InstitutionClock institutionClock;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             AcademicPeriodRepository academicPeriodRepository,
                             AdmissionRepository admissionRepository,
                             ProgramAcademicPeriodRepository programAcademicPeriodRepository,
                             EnrollmentLifecycleHistoryRepository historyRepository,
                             CurrentActor currentActor,
                             InstitutionClock institutionClock) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.academicPeriodRepository = academicPeriodRepository;
        this.admissionRepository = admissionRepository;
        this.programAcademicPeriodRepository = programAcademicPeriodRepository;
        this.historyRepository = historyRepository;
        this.currentActor = currentActor;
        this.institutionClock = institutionClock;
    }

    @Transactional(readOnly = true)
    public List<EnrollmentView> getStudentEnrollments(Integer studentId) {
        return enrollmentRepository.findByStudent_IdOrderByEnrolledOnDesc(studentId).stream()
                .map(enrollment -> new EnrollmentView(
                        enrollment.getId(),
                        enrollment.getAdmission() == null
                                ? null : enrollment.getAdmission().getAdmissionNumber(),
                        enrollment.getProgram().getCode(),
                        enrollment.getProgram().getName(),
                        enrollment.getAcademicPeriod().getName(),
                        enrollment.getEnrolledOn(),
                        enrollment.getStatus()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AcademicPeriod> getAvailablePeriods(Integer studentId) {
        Admission admission = admissionRepository
                .findFirstByStudent_IdOrderByCreatedAtUtcDescIdDesc(studentId)
                .orElse(null);
        if (admission == null) {
            return List.of();
        }
        return programAcademicPeriodRepository
                .findByProgram_IdAndActiveTrueAndProgram_ActiveTrueAndAcademicPeriod_ActiveTrueOrderByAcademicPeriod_NameDesc(
                        admission.getProgram().getId())
                .stream()
                .map(ProgramAcademicPeriod::getAcademicPeriod)
                .toList();
    }

    @Transactional
    public void enroll(Integer studentId, Integer academicPeriodId) {
        currentActor.requireAdminOrRegistrar();
        Student student = studentRepository.findByIdForUpdate(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        if (!"ACTIVE".equals(student.getStatus())) {
            throw new EnrollmentConflictException(
                    "Only an ACTIVE student may receive a new enrollment.");
        }
        Admission admission = admissionRepository
                .findFirstByStudent_IdOrderByCreatedAtUtcDescIdDesc(studentId)
                .orElseThrow(() -> new EnrollmentConflictException(
                        "A verified Admission is required before creating an enrollment."));
        if (!admission.getProgram().isActive()) {
            throw new EnrollmentConflictException(
                    "New enrollments require an active program.");
        }
        ProgramAcademicPeriod association = programAcademicPeriodRepository
                .findByProgram_IdAndAcademicPeriod_Id(
                        admission.getProgram().getId(), academicPeriodId)
                .orElseThrow(() -> new EnrollmentConflictException(
                        "Choose an active academic period associated with this Admission's program."));
        AcademicPeriod period = academicPeriodRepository.findById(academicPeriodId)
                .orElseThrow(() -> new EnrollmentConflictException(
                        "Choose an active academic period associated with this Admission's program."));
        if (!association.isActive() || !period.isActive()) {
            throw new EnrollmentConflictException(
                    "New enrollments require an active program-period association.");
        }
        for (Enrollment existing : enrollmentRepository
                .findByStudent_IdOrderByEnrolledOnDesc(studentId)) {
            if (!existing.getAcademicPeriod().getId().equals(academicPeriodId)) {
                continue;
            }
            if (existing.getStatus() == null) {
                throw new EnrollmentConflictException(
                        "Review the unresolved legacy enrollment status for this period first.");
            }
            if (BLOCKING_STATUSES.contains(existing.getStatus())) {
                throw new EnrollmentConflictException(
                        "An ACTIVE, ON_HOLD, or COMPLETED enrollment already exists for that period.");
            }
        }

        Enrollment enrollment = new Enrollment(
                student, admission.getProgram(), period, admission,
                institutionClock.todayAtInstitution());
        try {
            Enrollment saved = enrollmentRepository.saveAndFlush(enrollment);
            historyRepository.save(new EnrollmentLifecycleHistory(
                    saved, null, null, "ACTIVE", "ACTIVE",
                    institutionClock.nowUtc(), currentActor.requireUser(), null,
                    "INITIAL_ENROLLMENT", null, null, null, null));
        } catch (DataIntegrityViolationException exception) {
            throw new EnrollmentConflictException(
                    "An ACTIVE, ON_HOLD, or COMPLETED enrollment already exists for that period.");
        }
    }

    @Transactional
    public void enroll(Integer studentId, Integer requestedProgramId, Integer academicPeriodId) {
        currentActor.requireAdminOrRegistrar();
        Admission admission = admissionRepository
                .findFirstByStudent_IdOrderByCreatedAtUtcDescIdDesc(studentId)
                .orElseThrow(() -> new EnrollmentConflictException(
                        "A verified Admission is required before creating an enrollment."));
        if (!admission.getProgram().getId().equals(requestedProgramId)) {
            throw new EnrollmentConflictException(
                    "Enrollments must use the program on the current Admission.");
        }
        enroll(studentId, academicPeriodId);
    }
}
