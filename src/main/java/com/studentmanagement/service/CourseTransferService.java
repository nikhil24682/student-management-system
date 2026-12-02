package com.studentmanagement.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.studentmanagement.entity.AcademicPeriod;
import com.studentmanagement.entity.Admission;
import com.studentmanagement.entity.CourseTransfer;
import com.studentmanagement.entity.Enrollment;
import com.studentmanagement.entity.EnrollmentLifecycleHistory;
import com.studentmanagement.entity.Program;
import com.studentmanagement.entity.ProgramAcademicPeriod;
import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.LifecycleConflictException;
import com.studentmanagement.exception.StudentNotFoundException;
import com.studentmanagement.repository.AdmissionRepository;
import com.studentmanagement.repository.CourseTransferRepository;
import com.studentmanagement.repository.EnrollmentLifecycleHistoryRepository;
import com.studentmanagement.repository.EnrollmentRepository;
import com.studentmanagement.repository.LifecycleTransitionActionRepository;
import com.studentmanagement.repository.ProgramAcademicPeriodRepository;
import com.studentmanagement.repository.ProgramRepository;
import com.studentmanagement.repository.StudentRepository;

@Service
public class CourseTransferService {

    private static final List<String> BLOCKING_ENROLLMENT_STATUSES =
            List.of("ACTIVE", "ON_HOLD", "COMPLETED");
    private static final List<String> WITHDRAWABLE_ENROLLMENT_STATUSES =
            List.of("ACTIVE", "ON_HOLD");

    private final StudentRepository studentRepository;
    private final AdmissionRepository admissionRepository;
    private final ProgramRepository programRepository;
    private final ProgramAcademicPeriodRepository programAcademicPeriodRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentLifecycleHistoryRepository enrollmentHistoryRepository;
    private final CourseTransferRepository courseTransferRepository;
    private final LifecycleTransitionActionRepository actionRepository;
    private final CurrentActor currentActor;
    private final InstitutionClock institutionClock;

    public CourseTransferService(StudentRepository studentRepository,
                                 AdmissionRepository admissionRepository,
                                 ProgramRepository programRepository,
                                 ProgramAcademicPeriodRepository programAcademicPeriodRepository,
                                 EnrollmentRepository enrollmentRepository,
                                 EnrollmentLifecycleHistoryRepository enrollmentHistoryRepository,
                                 CourseTransferRepository courseTransferRepository,
                                 LifecycleTransitionActionRepository actionRepository,
                                 CurrentActor currentActor,
                                 InstitutionClock institutionClock) {
        this.studentRepository = studentRepository;
        this.admissionRepository = admissionRepository;
        this.programRepository = programRepository;
        this.programAcademicPeriodRepository = programAcademicPeriodRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.enrollmentHistoryRepository = enrollmentHistoryRepository;
        this.courseTransferRepository = courseTransferRepository;
        this.actionRepository = actionRepository;
        this.currentActor = currentActor;
        this.institutionClock = institutionClock;
    }

    @Transactional(readOnly = true)
    public List<Program> getEligiblePrograms(Integer studentId, Integer admissionId) {
        currentActor.requireAdminOrRegistrar();
        Admission admission = requireCurrentAdmission(studentId, admissionId);
        Set<Integer> previouslyUsedProgramIds = new HashSet<>();
        admissionRepository.findByStudent_IdOrderByCreatedAtUtcDescIdDesc(studentId)
                .forEach(previous -> previouslyUsedProgramIds.add(previous.getProgram().getId()));
        enrollmentRepository.findByStudent_IdOrderByEnrolledOnDesc(studentId)
                .forEach(enrollment -> previouslyUsedProgramIds.add(
                        enrollment.getProgram().getId()));
        return programRepository.findByActiveTrueAndBranchCodeIsNotNullOrderByNameAsc().stream()
                .filter(program -> !program.getId().equals(admission.getProgram().getId()))
                .filter(program -> !previouslyUsedProgramIds.contains(program.getId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AcademicPeriod> getEligiblePeriods(Integer programId) {
        currentActor.requireAdminOrRegistrar();
        return programAcademicPeriodRepository
                .findByProgram_IdAndActiveTrueAndProgram_ActiveTrueAndAcademicPeriod_ActiveTrueOrderByAcademicPeriod_NameDesc(
                        programId)
                .stream()
                .map(ProgramAcademicPeriod::getAcademicPeriod)
                .toList();
    }

    @Transactional
    public void transfer(Integer studentId, Integer admissionId, Integer destinationProgramId,
                         List<Integer> selectedAcademicPeriodIds, String submittedReason) {
        currentActor.requireAdminOrRegistrar();
        String reason = submittedReason == null ? "" : submittedReason.trim();
        if (reason.isEmpty()) {
            throw new LifecycleConflictException("A course-transfer reason is required.");
        }
        if (selectedAcademicPeriodIds == null || selectedAcademicPeriodIds.isEmpty()) {
            throw new LifecycleConflictException(
                    "Select at least one destination academic period for the transfer.");
        }
        Set<Integer> selectedPeriods = new HashSet<>(selectedAcademicPeriodIds);
        if (selectedPeriods.size() != selectedAcademicPeriodIds.size()
                || selectedPeriods.contains(null)) {
            throw new LifecycleConflictException(
                    "Select each destination academic period only once.");
        }
        if (destinationProgramId == null) {
            throw new LifecycleConflictException(
                    "Select an active destination program with a configured branch code.");
        }

        Student student = studentRepository.findByIdForUpdate(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        if (!"ACTIVE".equals(student.getStatus())) {
            throw new LifecycleConflictException(
                    "Only an ACTIVE student may be transferred between programs.");
        }
        if (actionRepository.existsByStudent_IdAndSubjectTypeAndStateIn(
                studentId, "STUDENT", List.of("PENDING_APPROVAL", "SCHEDULED"))) {
            throw new LifecycleConflictException(
                    "Resolve pending student status actions before transferring the course.");
        }
        Admission admission = requireCurrentAdmission(studentId, admissionId);
        Program destinationProgram = programRepository.findById(destinationProgramId)
                .filter(Program::isActive)
                .filter(program -> program.getBranchCode() != null)
                .orElseThrow(() -> new LifecycleConflictException(
                        "Select an active destination program with a configured branch code."));
        if (destinationProgram.getId().equals(admission.getProgram().getId())) {
            throw new LifecycleConflictException(
                    "The destination program must differ from the current program.");
        }
        String destinationBranchCode = destinationProgram.getBranchCode().trim()
                .toUpperCase(java.util.Locale.ROOT);
        if (!destinationBranchCode.matches("[A-Z0-9]{2,8}")) {
            throw new LifecycleConflictException(
                    "The destination program has an invalid branch code.");
        }
        if (admissionRepository.existsByStudent_IdAndProgram_Id(
                studentId, destinationProgramId)
                || enrollmentRepository.existsByStudent_IdAndProgram_Id(
                        studentId, destinationProgramId)) {
            throw new LifecycleConflictException(
                    "A student cannot transfer back to a previously attended program.");
        }

        List<ProgramAcademicPeriod> destinationAssociations = new ArrayList<>();
        for (Integer periodId : selectedPeriods) {
            ProgramAcademicPeriod association = programAcademicPeriodRepository
                    .findByProgram_IdAndAcademicPeriod_Id(destinationProgramId, periodId)
                    .filter(ProgramAcademicPeriod::isActive)
                    .filter(item -> item.getProgram().isActive())
                    .filter(item -> item.getAcademicPeriod().isActive())
                    .orElseThrow(() -> new LifecycleConflictException(
                            "Every selected period must be active and associated with the destination program."));
            destinationAssociations.add(association);
        }

        List<Enrollment> studentEnrollments =
                enrollmentRepository.findByStudent_IdOrderByEnrolledOnDesc(studentId);
        List<Enrollment> currentAdmissionEnrollments = studentEnrollments.stream()
                .filter(enrollment -> enrollment.getAdmission() != null)
                .filter(enrollment -> admissionId.equals(enrollment.getAdmission().getId()))
                .toList();
        if (currentAdmissionEnrollments.stream().anyMatch(
                enrollment -> enrollment.getStatus() == null)) {
            throw new LifecycleConflictException(
                    "Review unresolved enrollment statuses for this Admission before transfer.");
        }
        List<Enrollment> sourceEnrollments = currentAdmissionEnrollments.stream()
                .filter(enrollment -> WITHDRAWABLE_ENROLLMENT_STATUSES.contains(
                        enrollment.getStatus()))
                .toList();
        for (Enrollment source : sourceEnrollments) {
            if (actionRepository.existsByEnrollment_IdAndStateIn(
                    source.getId(), List.of("PENDING_APPROVAL", "SCHEDULED"))) {
                throw new LifecycleConflictException(
                        "Resolve scheduled enrollment transitions before transferring the course.");
            }
        }

        for (ProgramAcademicPeriod association : destinationAssociations) {
            Integer periodId = association.getAcademicPeriod().getId();
            boolean unresolved = studentEnrollments.stream()
                    .filter(enrollment -> enrollment.getAcademicPeriod().getId().equals(periodId))
                    .anyMatch(enrollment -> enrollment.getStatus() == null);
            if (unresolved) {
                throw new LifecycleConflictException(
                        "Review the unresolved enrollment status for a selected period first.");
            }
            boolean conflicting = studentEnrollments.stream()
                    .filter(enrollment -> enrollment.getAcademicPeriod().getId().equals(periodId))
                    .filter(enrollment -> BLOCKING_ENROLLMENT_STATUSES.contains(
                            enrollment.getStatus()))
                    .anyMatch(enrollment -> !sourceEnrollments.contains(enrollment));
            if (conflicting) {
                throw new LifecycleConflictException(
                        "An ACTIVE, ON_HOLD, or COMPLETED enrollment already exists for a selected period.");
            }
        }

        Program sourceProgram = admission.getProgram();
        com.studentmanagement.entity.User actor = currentActor.requireUser();
        CourseTransfer transfer = courseTransferRepository.saveAndFlush(new CourseTransfer(
                admission, student, sourceProgram, destinationProgram,
                institutionClock.todayAtInstitution(), reason, actor));

        for (Enrollment source : sourceEnrollments) {
            String previousStatus = source.getStatus();
            source.setStatus("WITHDRAWN");
            enrollmentHistoryRepository.save(new EnrollmentLifecycleHistory(
                    source, previousStatus, previousStatus, "WITHDRAWN", "WITHDRAWN",
                    institutionClock.nowUtc(), actor,
                    "Course transfer: " + reason, "COURSE_TRANSFER",
                    null, null, null, null));
        }
        enrollmentRepository.flush();

        for (ProgramAcademicPeriod association : destinationAssociations) {
            Enrollment destination = new Enrollment(
                    student, destinationProgram, association.getAcademicPeriod(),
                    admission, transfer, institutionClock.todayAtInstitution());
            Enrollment saved;
            try {
                saved = enrollmentRepository.saveAndFlush(destination);
            } catch (org.springframework.dao.DataIntegrityViolationException exception) {
                throw new LifecycleConflictException(
                        "A blocking enrollment already exists for a selected period.");
            }
            enrollmentHistoryRepository.save(new EnrollmentLifecycleHistory(
                    saved, null, null, "ACTIVE", "ACTIVE",
                    institutionClock.nowUtc(), actor, reason,
                    "COURSE_TRANSFER", null, null, null, null));
        }
        admission.setProgram(destinationProgram);
    }

    private Admission requireCurrentAdmission(Integer studentId, Integer admissionId) {
        Admission admission = admissionRepository
                .findFirstByStudent_IdOrderByCreatedAtUtcDescIdDesc(studentId)
                .orElseThrow(() -> new LifecycleConflictException(
                        "A verified current Admission is required before transfer."));
        if (!admission.getId().equals(admissionId)) {
            throw new LifecycleConflictException(
                    "The selected Admission is no longer the student's current Admission.");
        }
        return admission;
    }
}
