package com.studentmanagement.service;

import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.studentmanagement.entity.StudentStatusDefinition;
import com.studentmanagement.entity.StudentStatusTransitionRule;
import com.studentmanagement.exception.LifecycleConflictException;
import com.studentmanagement.repository.StudentStatusDefinitionRepository;
import com.studentmanagement.repository.StudentStatusTransitionRuleRepository;

@Service
public class StudentStatusAdminService {

    private final StudentStatusDefinitionRepository statusRepository;
    private final StudentStatusTransitionRuleRepository ruleRepository;
    private final CurrentActor currentActor;

    public StudentStatusAdminService(StudentStatusDefinitionRepository statusRepository,
                                     StudentStatusTransitionRuleRepository ruleRepository,
                                     CurrentActor currentActor) {
        this.statusRepository = statusRepository;
        this.ruleRepository = ruleRepository;
        this.currentActor = currentActor;
    }

    @Transactional(readOnly = true)
    public List<StudentStatusDefinition> getStatuses() {
        return statusRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<StudentStatusTransitionRule> getRules() {
        return ruleRepository.findAllWithStatuses();
    }

    @Transactional(readOnly = true)
    public List<StudentStatusDefinition> getActiveStatuses() {
        return statusRepository.findByActiveTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<StudentStatusTransitionRule> getTransitionsFrom(String statusCode) {
        if (statusCode == null) {
            return List.of();
        }
        return ruleRepository.findFromStatus(statusCode).stream()
                .filter(StudentStatusTransitionRule::isActive)
                .filter(rule -> rule.getToStatus().isActive())
                .toList();
    }

    @Transactional
    public void addCustomStatus(String submittedName, String submittedDescription) {
        currentActor.requireAdmin();
        String name = submittedName.trim();
        String description = submittedDescription.trim();
        String code = name.toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        if (code.length() < 2 || code.length() > 50) {
            throw new LifecycleConflictException(
                    "The status name must produce a code between 2 and 50 letters, numbers, or underscores.");
        }
        if (statusRepository.existsById(code)
                || statusRepository.existsByNameIgnoreCase(name)) {
            throw new LifecycleConflictException(
                    "That status name or generated code is already in use.");
        }
        try {
            statusRepository.saveAndFlush(
                    new StudentStatusDefinition(code, name, description));
        } catch (DataIntegrityViolationException exception) {
            throw new LifecycleConflictException(
                    "That status name or generated code is already in use.");
        }
    }

    @Transactional
    public void addCustomTransition(String fromStatusCode, String toStatusCode,
                                    boolean reasonRequired) {
        currentActor.requireAdmin();
        if (fromStatusCode.equals(toStatusCode)) {
            throw new LifecycleConflictException(
                    "A status transition must change the student's status.");
        }
        if ("COMPLETED".equals(fromStatusCode) || "COMPLETED".equals(toStatusCode)) {
            throw new LifecycleConflictException(
                    "COMPLETED status can only be left through a new Admission.");
        }
        StudentStatusDefinition from = statusRepository.findById(fromStatusCode)
                .filter(StudentStatusDefinition::isActive)
                .orElseThrow(() -> new LifecycleConflictException("Select a valid source status."));
        StudentStatusDefinition to = statusRepository.findById(toStatusCode)
                .filter(StudentStatusDefinition::isActive)
                .orElseThrow(() -> new LifecycleConflictException(
                        "Select an active destination status."));
        if (ruleRepository.findRule(fromStatusCode, toStatusCode).isPresent()) {
            throw new LifecycleConflictException(
                    "A rule already exists for that status transition.");
        }
        try {
            ruleRepository.saveAndFlush(
                    new StudentStatusTransitionRule(from, to, reasonRequired));
        } catch (DataIntegrityViolationException exception) {
            throw new LifecycleConflictException(
                    "A rule already exists for that status transition.");
        }
    }

    @Transactional
    public void deactivateStatus(String statusCode) {
        currentActor.requireAdmin();
        StudentStatusDefinition status = statusRepository.findById(statusCode)
                .orElseThrow(() -> new LifecycleConflictException("Status not found."));
        if (status.isBuiltIn()) {
            throw new LifecycleConflictException("Built-in statuses cannot be deactivated.");
        }
        status.setActive(false);
    }

    @Transactional
    public void deactivateTransition(String fromStatusCode, String toStatusCode) {
        currentActor.requireAdmin();
        StudentStatusTransitionRule rule = ruleRepository
                .findRule(fromStatusCode, toStatusCode)
                .orElseThrow(() -> new LifecycleConflictException(
                        "Status transition rule not found."));
        if (rule.isBuiltIn()) {
            throw new LifecycleConflictException(
                    "Built-in status transition rules cannot be modified.");
        }
        rule.setActive(false);
    }
}
