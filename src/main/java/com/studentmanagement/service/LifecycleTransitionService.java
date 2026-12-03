package com.studentmanagement.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import com.studentmanagement.entity.Admission;
import com.studentmanagement.entity.Enrollment;
import com.studentmanagement.entity.EnrollmentLifecycleHistory;
import com.studentmanagement.entity.EnrollmentStatusTransitionRule;
import com.studentmanagement.entity.LifecycleTransitionAction;
import com.studentmanagement.entity.LifecycleTransitionActionEvent;
import com.studentmanagement.entity.Student;
import com.studentmanagement.entity.StudentLifecycleHistory;
import com.studentmanagement.entity.StudentStatusDefinition;
import com.studentmanagement.entity.StudentStatusTransitionRule;
import com.studentmanagement.entity.User;
import com.studentmanagement.exception.LifecycleConflictException;
import com.studentmanagement.exception.StudentNotFoundException;
import com.studentmanagement.repository.AdmissionRepository;
import com.studentmanagement.repository.EnrollmentLifecycleHistoryRepository;
import com.studentmanagement.repository.EnrollmentRepository;
import com.studentmanagement.repository.EnrollmentStatusManualReviewRepository;
import com.studentmanagement.repository.EnrollmentStatusTransitionRuleRepository;
import com.studentmanagement.repository.LifecycleTransitionActionEventRepository;
import com.studentmanagement.repository.LifecycleTransitionActionRepository;
import com.studentmanagement.repository.StudentLifecycleHistoryRepository;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.repository.StudentStatusDefinitionRepository;
import com.studentmanagement.repository.StudentStatusManualReviewRepository;
import com.studentmanagement.repository.StudentStatusTransitionRuleRepository;

@Service
public class LifecycleTransitionService {

    private static final List<String> OPEN_ACTION_STATES =
            List.of("PENDING_APPROVAL", "SCHEDULED");
    private static final List<String> CASCADE_ENROLLMENT_STATUSES =
            List.of("ACTIVE", "ON_HOLD");

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AdmissionRepository admissionRepository;
    private final StudentStatusDefinitionRepository statusRepository;
    private final StudentStatusTransitionRuleRepository studentRuleRepository;
    private final EnrollmentStatusTransitionRuleRepository enrollmentRuleRepository;
    private final StudentLifecycleHistoryRepository studentHistoryRepository;
    private final EnrollmentLifecycleHistoryRepository enrollmentHistoryRepository;
    private final LifecycleTransitionActionRepository actionRepository;
    private final LifecycleTransitionActionEventRepository actionEventRepository;
    private final StudentStatusManualReviewRepository statusReviewRepository;
    private final EnrollmentStatusManualReviewRepository enrollmentStatusReviewRepository;
    private final CurrentActor currentActor;
    private final InstitutionClock institutionClock;

    public LifecycleTransitionService(
            StudentRepository studentRepository,
            EnrollmentRepository enrollmentRepository,
            AdmissionRepository admissionRepository,
            StudentStatusDefinitionRepository statusRepository,
            StudentStatusTransitionRuleRepository studentRuleRepository,
            EnrollmentStatusTransitionRuleRepository enrollmentRuleRepository,
            StudentLifecycleHistoryRepository studentHistoryRepository,
            EnrollmentLifecycleHistoryRepository enrollmentHistoryRepository,
            LifecycleTransitionActionRepository actionRepository,
            LifecycleTransitionActionEventRepository actionEventRepository,
            StudentStatusManualReviewRepository statusReviewRepository,
            EnrollmentStatusManualReviewRepository enrollmentStatusReviewRepository,
            CurrentActor currentActor,
            InstitutionClock institutionClock) {
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.admissionRepository = admissionRepository;
        this.statusRepository = statusRepository;
        this.studentRuleRepository = studentRuleRepository;
        this.enrollmentRuleRepository = enrollmentRuleRepository;
        this.studentHistoryRepository = studentHistoryRepository;
        this.enrollmentHistoryRepository = enrollmentHistoryRepository;
        this.actionRepository = actionRepository;
        this.actionEventRepository = actionEventRepository;
        this.statusReviewRepository = statusReviewRepository;
        this.enrollmentStatusReviewRepository = enrollmentStatusReviewRepository;
        this.currentActor = currentActor;
        this.institutionClock = institutionClock;
    }

    @Transactional
    public LifecycleTransitionResult requestStudentTransition(
            Integer studentId, String targetStatusCode, String submittedReason,
            LocalDateTime requestedEffectiveAt) {
        currentActor.requireAdminOrRegistrar();
        User actor = currentActor.requireUser();
        LocalDateTime now = institutionClock.nowUtc();
        LocalDateTime effectiveAt = institutionClock.toUtc(requestedEffectiveAt);
        if (effectiveAt.isBefore(now)) {
            throw new LifecycleConflictException("A transition cannot be scheduled in the past.");
        }

        Student student = studentRepository.findByIdForUpdate(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        String currentCode = requireResolvedStudentStatus(student);
        StudentStatusDefinition target = statusRepository.findById(targetStatusCode)
                .filter(StudentStatusDefinition::isActive)
                .orElseThrow(() -> new LifecycleConflictException(
                        "Select an active student status."));
        StudentStatusTransitionRule rule = studentRuleRepository
                .findRule(currentCode, targetStatusCode)
                .filter(StudentStatusTransitionRule::isActive)
                .orElseThrow(() -> new LifecycleConflictException(
                        "That student status transition is not permitted."));
        validateStudentTransition(currentCode, targetStatusCode, rule);
        String reason = normalizeReason(submittedReason, rule.isReasonRequired());
        if (actionRepository.existsByStudent_IdAndSubjectTypeAndStateIn(
                studentId, "STUDENT", OPEN_ACTION_STATES)) {
            throw new LifecycleConflictException(
                    "A student status request or scheduled transition is already pending.");
        }

        boolean requiresApproval = "REQUEST".equals(rule.getTransitionMode())
                && !currentActor.isAdmin();
        if (requiresApproval) {
            return createAction("STUDENT", student, null, currentAdmission(studentId),
                    currentCode, targetStatusCode, effectiveAt, actor, reason,
                    "APPROVAL_REQUEST", "PENDING_APPROVAL", now);
        }
        if ("AUTOMATIC".equals(rule.getTransitionMode())) {
            throw new LifecycleConflictException(
                    "Student completion is deferred to the future automatic-completion feature.");
        }
        if (institutionClock.isFuture(effectiveAt)) {
            return createAction("STUDENT", student, null, currentAdmission(studentId),
                    currentCode, targetStatusCode, effectiveAt, actor, reason,
                    "SCHEDULED", "SCHEDULED", now);
        }

        applyStudentTransition(student, target, reason, "DIRECT", effectiveAt,
                actor, null, null, null, null);
        return new LifecycleTransitionResult("EXECUTED", null);
    }

    @Transactional
    public LifecycleTransitionResult requestEnrollmentTransition(
            Integer enrollmentId, String targetStatusCode, String submittedReason,
            LocalDateTime requestedEffectiveAt) {
        currentActor.requireAdminOrRegistrar();
        User actor = currentActor.requireUser();
        LocalDateTime now = institutionClock.nowUtc();
        LocalDateTime effectiveAt = institutionClock.toUtc(requestedEffectiveAt);
        if (effectiveAt.isBefore(now)) {
            throw new LifecycleConflictException("A transition cannot be scheduled in the past.");
        }

        Enrollment enrollment = enrollmentRepository.findByIdForUpdate(enrollmentId)
                .orElseThrow(() -> new LifecycleConflictException("Enrollment not found."));
        if (enrollment.getStatus() == null) {
            throw new LifecycleConflictException(
                    "Review the unresolved legacy enrollment status before transitioning it.");
        }
        if (enrollment.getStudent().getStatus() == null) {
            throw new LifecycleConflictException(
                    "Review the unresolved student status before transitioning an enrollment.");
        }
        String currentCode = enrollment.getStatus();
        EnrollmentStatusTransitionRule rule = enrollmentRuleRepository
                .findRule(currentCode, targetStatusCode)
                .filter(EnrollmentStatusTransitionRule::isActive)
                .orElseThrow(() -> new LifecycleConflictException(
                        "That enrollment status transition is not permitted."));
        String reason = normalizeReason(submittedReason, rule.isReasonRequired());
        if (actionRepository.existsByEnrollment_IdAndStateIn(
                enrollmentId, OPEN_ACTION_STATES)) {
            throw new LifecycleConflictException(
                    "A scheduled enrollment transition is already pending.");
        }

        if (institutionClock.isFuture(effectiveAt)) {
            return createAction("ENROLLMENT", enrollment.getStudent(), enrollment,
                    enrollment.getAdmission(), currentCode, targetStatusCode,
                    effectiveAt, actor, reason, "SCHEDULED", "SCHEDULED", now);
        }
        applyEnrollmentTransition(enrollment, targetStatusCode, reason, "DIRECT",
                effectiveAt, actor, null, null, null, null);
        return new LifecycleTransitionResult("EXECUTED", null);
    }

    @Transactional
    public void approve(Long actionId, String decisionReason) {
        currentActor.requireAdmin();
        User approver = currentActor.requireUser();
        LifecycleTransitionAction action = requirePendingAction(actionId);
        LocalDateTime now = institutionClock.nowUtc();
        validateActionStillPermitted(action);
        String resultingState = institutionClock.isFuture(action.getEffectiveAtUtc())
                ? "SCHEDULED" : "EXECUTED";
        action.approve(approver, now, normalizeReason(decisionReason, false), resultingState);
        actionEventRepository.save(new LifecycleTransitionActionEvent(
                action, "APPROVED", approver, null, action.getEffectiveAtUtc(), decisionReason));
        if ("EXECUTED".equals(resultingState)) {
            applyAction(action);
            action.markExecuted(now);
            actionEventRepository.save(new LifecycleTransitionActionEvent(
                    action, "EXECUTED", approver, action.getEffectiveAtUtc(),
                    action.getEffectiveAtUtc(), null));
        }
    }

    @Transactional
    public void reject(Long actionId, String decisionReason) {
        currentActor.requireAdmin();
        User approver = currentActor.requireUser();
        String reason = normalizeReason(decisionReason, true);
        LifecycleTransitionAction action = requirePendingAction(actionId);
        LocalDateTime now = institutionClock.nowUtc();
        action.reject(approver, now, reason);
        actionEventRepository.save(new LifecycleTransitionActionEvent(
                action, "REJECTED", approver, null, null, reason));
    }

    @Transactional
    public void reschedule(Long actionId, LocalDateTime newEffectiveAt, String newReason) {
        currentActor.requireAdminOrRegistrar();
        User actor = currentActor.requireUser();
        LifecycleTransitionAction action = requireScheduledAction(actionId);
        LocalDateTime now = institutionClock.nowUtc();
        if (!action.getEffectiveAtUtc().isAfter(now)) {
            throw new LifecycleConflictException(
                    "A scheduled transition can only be changed before its effective time.");
        }
        LocalDateTime normalizedEffectiveAt = institutionClock.toUtc(newEffectiveAt);
        if (!normalizedEffectiveAt.isAfter(now)) {
            throw new LifecycleConflictException(
                    "The revised effective time must be in the future.");
        }
        String reason = normalizeReason(newReason,
                requiresReason(action.getSubjectType(), action.getPreviousStatusCode(),
                        action.getTargetStatusCode()));
        validateActionStillPermitted(action);
        LocalDateTime oldEffectiveAt = action.getEffectiveAtUtc();
        action.reschedule(normalizedEffectiveAt, reason);
        actionEventRepository.save(new LifecycleTransitionActionEvent(
                action, "RESCHEDULED", actor, oldEffectiveAt, normalizedEffectiveAt,
                "Schedule time or reason changed."));
    }

    @Transactional
    public void cancel(Long actionId) {
        currentActor.requireAdminOrRegistrar();
        User actor = currentActor.requireUser();
        LifecycleTransitionAction action = requireScheduledAction(actionId);
        LocalDateTime now = institutionClock.nowUtc();
        if (!action.getEffectiveAtUtc().isAfter(now)) {
            throw new LifecycleConflictException(
                    "A transition cannot be cancelled at or after its effective time.");
        }
        action.cancel();
        actionEventRepository.save(new LifecycleTransitionActionEvent(
                action, "CANCELLED", actor, action.getEffectiveAtUtc(), null, null));
    }

    @Transactional
    public void executeScheduled(Long actionId) {
        LifecycleTransitionAction action = actionRepository.findByIdForUpdate(actionId)
                .orElseThrow(() -> new LifecycleConflictException("Scheduled action not found."));
        LocalDateTime now = institutionClock.nowUtc();
        if (!"SCHEDULED".equals(action.getState())
                || action.getEffectiveAtUtc().isAfter(now)) {
            return;
        }
        String failure = actionFailure(action);
        if (failure != null) {
            action.markFailed(failure);
            actionEventRepository.save(new LifecycleTransitionActionEvent(
                    action, "FAILED", null, action.getEffectiveAtUtc(), null, failure));
            return;
        }
        applyAction(action);
        action.markExecuted(now);
        actionEventRepository.save(new LifecycleTransitionActionEvent(
                action, "EXECUTED", null, action.getEffectiveAtUtc(),
                action.getEffectiveAtUtc(), null));
    }

    @Transactional
    public void reviewStudentStatus(Integer studentId, String statusCode, String submittedReason) {
        currentActor.requireAdminOrRegistrar();
        if (statusCode == null || "COMPLETED".equals(statusCode)) {
            throw new LifecycleConflictException(
                    "Student completion is reserved for the future automatic-completion feature.");
        }
        User actor = currentActor.requireUser();
        Student student = studentRepository.findByIdForUpdate(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        if (student.getStatus() != null) {
            throw new LifecycleConflictException("This student status does not need review.");
        }
        StudentStatusDefinition status = statusRepository.findById(statusCode)
                .filter(StudentStatusDefinition::isActive)
                .orElseThrow(() -> new LifecycleConflictException(
                        "Select an active student status."));
        String reason = normalizeReason(submittedReason, true);
        student.setStatus(status.getCode());
        statusReviewRepository.save(new com.studentmanagement.entity.StudentStatusManualReview(
                student, status, actor, reason));
    }

    @Transactional
    public void reviewEnrollmentStatus(Integer enrollmentId, String statusCode,
                                       String submittedReason) {
        currentActor.requireAdminOrRegistrar();
        if (statusCode == null) {
            throw new LifecycleConflictException("Select a valid enrollment status.");
        }
        User actor = currentActor.requireUser();
        Enrollment enrollment = enrollmentRepository.findByIdForUpdate(enrollmentId)
                .orElseThrow(() -> new LifecycleConflictException("Enrollment not found."));
        if (enrollment.getStatus() != null) {
            throw new LifecycleConflictException("This enrollment status does not need review.");
        }
        if (!List.of("ACTIVE", "ON_HOLD", "COMPLETED", "WITHDRAWN", "CANCELLED")
                .contains(statusCode)) {
            throw new LifecycleConflictException("Select a valid enrollment status.");
        }
        if (List.of("ACTIVE", "ON_HOLD", "COMPLETED").contains(statusCode)
                && enrollmentRepository.existsByStudent_IdAndAcademicPeriod_IdAndStatusIn(
                        enrollment.getStudent().getId(),
                        enrollment.getAcademicPeriod().getId(),
                        List.of("ACTIVE", "ON_HOLD", "COMPLETED"))) {
            throw new LifecycleConflictException(
                    "Another blocking enrollment exists for this student and period.");
        }
        try {
            enrollment.setStatus(statusCode);
            enrollmentRepository.flush();
            enrollmentStatusReviewRepository.saveAndFlush(
                    new com.studentmanagement.entity.EnrollmentStatusManualReview(
                            enrollment, statusCode, actor,
                            normalizeReason(submittedReason, true)));
        } catch (DataIntegrityViolationException exception) {
            throw new LifecycleConflictException(
                    "Another blocking enrollment exists for this student and period.");
        }
    }

    @Transactional(readOnly = true)
    public List<StudentLifecycleHistory> getStudentHistory(Integer studentId) {
        return studentHistoryRepository.findByStudent_IdOrderByRecordedAtUtcDescIdDesc(studentId);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentStatusTransitionRule> getEnrollmentTransitionsFrom(String statusCode) {
        return enrollmentRuleRepository.findByActiveTrue().stream()
                .filter(rule -> rule.getFromStatusCode().equals(statusCode))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<com.studentmanagement.entity.EnrollmentLifecycleHistory> getEnrollmentHistory(
            Integer studentId) {
        return enrollmentHistoryRepository
                .findByStudent_IdOrderByRecordedAtUtcDescIdDesc(studentId);
    }

    @Transactional(readOnly = true)
    public List<LifecycleTransitionAction> getActions(String state) {
        currentActor.requireAdminOrRegistrar();
        return actionRepository.findByStateOrderByRequestedAtUtcAsc(state);
    }

    @Transactional(readOnly = true)
    public List<Long> getDueActionIds() {
        LocalDateTime now = institutionClock.nowUtc();
        return actionRepository.findByStateOrderByRequestedAtUtcAsc("SCHEDULED").stream()
                .filter(action -> !action.getEffectiveAtUtc().isAfter(now))
                .map(LifecycleTransitionAction::getId)
                .toList();
    }

    private LifecycleTransitionResult createAction(
            String subjectType, Student student, Enrollment enrollment, Admission admission,
            String previousStatus, String targetStatus, LocalDateTime effectiveAt,
            User actor, String reason, String actionType, String state, LocalDateTime now) {
        LifecycleTransitionAction action = actionRepository.saveAndFlush(
                new LifecycleTransitionAction(subjectType, student, enrollment, admission,
                        previousStatus, targetStatus, effectiveAt, actor, reason, actionType, state));
        actionEventRepository.save(new LifecycleTransitionActionEvent(
                action, "CREATED", actor, null, effectiveAt, state));
        return new LifecycleTransitionResult(state, action.getId());
    }

    private void applyAction(LifecycleTransitionAction action) {
        User actor = action.getRequestedBy();
        User approver = action.getApprovedBy();
        LocalDateTime approvedAt = action.getApprovedAtUtc();
        String approvalReason = action.getDecisionReason();
        String actionType = action.getActionType();
        if ("STUDENT".equals(action.getSubjectType())) {
            Student student = studentRepository.findByIdForUpdate(action.getStudent().getId())
                    .orElseThrow(() -> new LifecycleConflictException("Student no longer exists."));
            StudentStatusDefinition target = statusRepository.findById(action.getTargetStatusCode())
                    .filter(StudentStatusDefinition::isActive)
                    .orElseThrow(() -> new LifecycleConflictException(
                            "The scheduled destination status is no longer active."));
            applyStudentTransition(student, target, action.getReason(), actionType,
                    action.getEffectiveAtUtc(), actor, action.getId(), approver,
                    approvedAt, approvalReason);
        } else {
            Enrollment enrollment = enrollmentRepository
                    .findByIdForUpdate(action.getEnrollment().getId())
                    .orElseThrow(() -> new LifecycleConflictException(
                            "Enrollment no longer exists."));
            applyEnrollmentTransition(enrollment, action.getTargetStatusCode(),
                    action.getReason(), actionType, action.getEffectiveAtUtc(),
                    actor, action.getId(), approver, approvedAt, approvalReason);
        }
    }

    private void applyStudentTransition(Student student, StudentStatusDefinition target,
                                        String reason, String actionType,
                                        LocalDateTime effectiveAt, User actor,
                                        Long actionId, User approver,
                                        LocalDateTime approvedAt, String approvalReason) {
        String previousCode = requireResolvedStudentStatus(student);
        StudentStatusDefinition previous = statusRepository.findById(previousCode)
                .orElseThrow(() -> new LifecycleConflictException(
                        "The current student status is not configured."));
        student.setStatus(target.getCode());
        studentHistoryRepository.save(new StudentLifecycleHistory(
                student, currentAdmission(student.getId()), previousCode, previous.getName(),
                target.getCode(), target.getName(), effectiveAt, actor, reason, actionType,
                actionId, approver, approvedAt, approvalReason, student.getLegacyStatus()));

        if ("WITHDRAWN".equals(target.getCode()) || "DISCONTINUED".equals(target.getCode())) {
            for (Enrollment enrollment : enrollmentRepository.findByStudent_IdAndStatusIn(
                    student.getId(), CASCADE_ENROLLMENT_STATUSES)) {
                String enrollmentPrevious = enrollment.getStatus();
                enrollment.setStatus("WITHDRAWN");
                enrollmentHistoryRepository.save(new EnrollmentLifecycleHistory(
                        enrollment, enrollmentPrevious, enrollmentPrevious, "WITHDRAWN",
                        "WITHDRAWN", effectiveAt, actor, reason, actionType, actionId,
                        approver, approvedAt, approvalReason));
            }
        }
    }

    private void applyEnrollmentTransition(Enrollment enrollment, String targetStatusCode,
                                           String reason, String actionType,
                                           LocalDateTime effectiveAt, User actor, Long actionId,
                                           User approver, LocalDateTime approvedAt,
                                           String approvalReason) {
        if (enrollment.getStatus() == null) {
            throw new LifecycleConflictException(
                    "Review the unresolved legacy enrollment status before transitioning it.");
        }
        if (enrollment.getStudent().getStatus() == null) {
            throw new LifecycleConflictException(
                    "Review the unresolved student status before transitioning an enrollment.");
        }
        String previousCode = enrollment.getStatus();
        EnrollmentStatusTransitionRule rule = enrollmentRuleRepository
                .findRule(previousCode, targetStatusCode)
                .filter(EnrollmentStatusTransitionRule::isActive)
                .orElseThrow(() -> new LifecycleConflictException(
                        "That enrollment status transition is no longer permitted."));
        normalizeReason(reason, rule.isReasonRequired());
        enrollment.setStatus(targetStatusCode);
        enrollmentHistoryRepository.save(new EnrollmentLifecycleHistory(
                enrollment, previousCode, previousCode, targetStatusCode, targetStatusCode,
                effectiveAt, actor, reason, actionType, actionId, approver,
                approvedAt, approvalReason));
    }

    private void validateStudentTransition(String fromCode, String toCode,
                                           StudentStatusTransitionRule rule) {
        if (fromCode.equals(toCode)) {
            throw new LifecycleConflictException("The student already has that status.");
        }
        if ("COMPLETED".equals(fromCode)) {
            throw new LifecycleConflictException(
                    "A COMPLETED student can only become ACTIVE through a new Admission.");
        }
        if ("COMPLETED".equals(toCode) || "AUTOMATIC".equals(rule.getTransitionMode())) {
            throw new LifecycleConflictException(
                    "Student completion is deferred to the future automatic-completion feature.");
        }
    }

    private void validateActionStillPermitted(LifecycleTransitionAction action) {
        String failure = actionFailure(action);
        if (failure != null) {
            throw new LifecycleConflictException(failure);
        }
    }

    private String actionFailure(LifecycleTransitionAction action) {
        if ("STUDENT".equals(action.getSubjectType())) {
            Optional<Student> current = studentRepository.findByIdForUpdate(
                    action.getStudent().getId());
            if (current.isEmpty() || !action.getPreviousStatusCode()
                    .equals(current.get().getStatus())) {
                return "The student's current status changed before this transition could run.";
            }
            Optional<StudentStatusDefinition> target =
                    statusRepository.findById(action.getTargetStatusCode());
            Optional<StudentStatusTransitionRule> rule =
                    studentRuleRepository.findRule(action.getPreviousStatusCode(),
                            action.getTargetStatusCode());
            if (target.isEmpty() || !target.get().isActive()
                    || rule.isEmpty() || !rule.get().isActive()) {
                return "The scheduled student status transition is no longer active.";
            }
            if ("COMPLETED".equals(action.getTargetStatusCode())) {
                return "Student completion is deferred to the future automatic-completion feature.";
            }
            return null;
        }

        Optional<Enrollment> current = enrollmentRepository.findByIdForUpdate(
                action.getEnrollment().getId());
        if (current.isEmpty() || !action.getPreviousStatusCode()
                .equals(current.get().getStatus())) {
            return "The enrollment status changed before this transition could run.";
        }
        if (current.get().getStudent().getStatus() == null) {
            return "The student's unresolved legacy status must be reviewed first.";
        }
        return enrollmentRuleRepository.findRule(action.getPreviousStatusCode(),
                action.getTargetStatusCode()).filter(EnrollmentStatusTransitionRule::isActive)
                .isEmpty() ? "The scheduled enrollment status transition is no longer active."
                        : null;
    }

    private boolean requiresReason(String subjectType, String fromStatus, String toStatus) {
        if ("STUDENT".equals(subjectType)) {
            return studentRuleRepository.findRule(fromStatus, toStatus)
                    .map(StudentStatusTransitionRule::isReasonRequired).orElse(false);
        }
        return enrollmentRuleRepository.findRule(fromStatus, toStatus)
                .map(EnrollmentStatusTransitionRule::isReasonRequired).orElse(false);
    }

    private String requireResolvedStudentStatus(Student student) {
        if (student.getStatus() == null) {
            throw new LifecycleConflictException(
                    "Review the unresolved legacy student status before transitioning it.");
        }
        return student.getStatus();
    }

    private Admission currentAdmission(Integer studentId) {
        return admissionRepository.findFirstByStudent_IdOrderByCreatedAtUtcDescIdDesc(studentId)
                .orElse(null);
    }

    private LifecycleTransitionAction requirePendingAction(Long actionId) {
        LifecycleTransitionAction action = actionRepository.findByIdForUpdate(actionId)
                .orElseThrow(() -> new LifecycleConflictException("Lifecycle action not found."));
        if (!"PENDING_APPROVAL".equals(action.getState())) {
            throw new LifecycleConflictException("This action is not awaiting approval.");
        }
        return action;
    }

    private LifecycleTransitionAction requireScheduledAction(Long actionId) {
        LifecycleTransitionAction action = actionRepository.findByIdForUpdate(actionId)
                .orElseThrow(() -> new LifecycleConflictException("Lifecycle action not found."));
        if (!"SCHEDULED".equals(action.getState())) {
            throw new LifecycleConflictException("This action is not scheduled.");
        }
        return action;
    }

    private String normalizeReason(String submittedReason, boolean required) {
        String reason = submittedReason == null ? "" : submittedReason.trim();
        if (required && reason.isEmpty()) {
            throw new LifecycleConflictException("A reason is required for this transition.");
        }
        return reason.isEmpty() ? null : reason;
    }
}
