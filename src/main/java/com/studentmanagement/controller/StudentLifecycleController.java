package com.studentmanagement.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.LifecycleConflictException;
import com.studentmanagement.service.AdmissionService;
import com.studentmanagement.service.EnrollmentService;
import com.studentmanagement.service.EnrollmentView;
import com.studentmanagement.service.LifecycleTransitionResult;
import com.studentmanagement.service.LifecycleTransitionService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.service.StudentStatusAdminService;

import jakarta.validation.Valid;

@Controller
public class StudentLifecycleController {

    private final LifecycleTransitionService transitionService;
    private final StudentStatusAdminService statusAdminService;
    private final StudentService studentService;
    private final EnrollmentService enrollmentService;
    private final AdmissionService admissionService;

    public StudentLifecycleController(LifecycleTransitionService transitionService,
                                      StudentStatusAdminService statusAdminService,
                                      StudentService studentService,
                                      EnrollmentService enrollmentService,
                                      AdmissionService admissionService) {
        this.transitionService = transitionService;
        this.statusAdminService = statusAdminService;
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
        this.admissionService = admissionService;
    }

    @GetMapping("/students/{studentId}/lifecycle-history")
    public String lifecycle(@PathVariable Integer studentId, Model model) {
        populateLifecyclePage(studentId, model);
        return "student-lifecycle";
    }

    @PostMapping("/students/{studentId}/lifecycle-transitions")
    public String transitionStudent(
            @PathVariable Integer studentId,
            @Valid @ModelAttribute("studentTransitionForm") LifecycleTransitionForm form,
            BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populateLifecyclePage(studentId, model);
            return "student-lifecycle";
        }
        try {
            LifecycleTransitionResult outcome = transitionService.requestStudentTransition(
                    studentId, form.getTargetStatusCode(), form.getReason(), form.getEffectiveAt());
            redirectAttributes.addFlashAttribute("successMessage",
                    transitionMessage(outcome.state()));
        } catch (LifecycleConflictException exception) {
            result.reject("transition", exception.getMessage());
            populateLifecyclePage(studentId, model);
            return "student-lifecycle";
        }
        return "redirect:/students/" + studentId + "/lifecycle-history";
    }

    @PostMapping("/students/{studentId}/status-review")
    public String reviewStudentStatus(
            @PathVariable Integer studentId,
            @Valid @ModelAttribute("studentReviewForm") StatusReviewForm form,
            BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populateLifecyclePage(studentId, model);
            return "student-lifecycle";
        }
        try {
            transitionService.reviewStudentStatus(
                    studentId, form.getStatusCode(), form.getReason());
        } catch (LifecycleConflictException exception) {
            result.reject("review", exception.getMessage());
            populateLifecyclePage(studentId, model);
            return "student-lifecycle";
        }
        redirectAttributes.addFlashAttribute("successMessage",
                "Student status reviewed. No lifecycle transition history was fabricated.");
        return "redirect:/students/" + studentId + "/lifecycle-history";
    }

    @PostMapping("/students/{studentId}/enrollments/{enrollmentId}/lifecycle-transitions")
    public String transitionEnrollment(
            @PathVariable Integer studentId, @PathVariable Integer enrollmentId,
            @Valid @ModelAttribute("enrollmentTransitionForm")
                    LifecycleTransitionForm form,
            BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populateLifecyclePage(studentId, model);
            return "student-lifecycle";
        }
        try {
            LifecycleTransitionResult outcome = transitionService.requestEnrollmentTransition(
                    enrollmentId, form.getTargetStatusCode(),
                    form.getReason(), form.getEffectiveAt());
            redirectAttributes.addFlashAttribute("successMessage",
                    transitionMessage(outcome.state()));
        } catch (LifecycleConflictException exception) {
            result.reject("transition", exception.getMessage());
            populateLifecyclePage(studentId, model);
            return "student-lifecycle";
        }
        return "redirect:/students/" + studentId + "/lifecycle-history";
    }

    @PostMapping("/students/{studentId}/enrollments/{enrollmentId}/status-review")
    public String reviewEnrollmentStatus(
            @PathVariable Integer studentId, @PathVariable Integer enrollmentId,
            @Valid @ModelAttribute("enrollmentReviewForm") StatusReviewForm form,
            BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populateLifecyclePage(studentId, model);
            return "student-lifecycle";
        }
        try {
            transitionService.reviewEnrollmentStatus(
                    enrollmentId, form.getStatusCode(), form.getReason());
        } catch (LifecycleConflictException exception) {
            result.reject("review", exception.getMessage());
            populateLifecyclePage(studentId, model);
            return "student-lifecycle";
        }
        redirectAttributes.addFlashAttribute("successMessage",
                "Enrollment status reviewed without fabricating lifecycle history.");
        return "redirect:/students/" + studentId + "/lifecycle-history";
    }

    @GetMapping("/lifecycle/actions")
    public String actions(Model model) {
        model.addAttribute("pendingActions", transitionService.getActions("PENDING_APPROVAL"));
        model.addAttribute("scheduledActions", transitionService.getActions("SCHEDULED"));
        model.addAttribute("failedActions", transitionService.getActions("FAILED"));
        return "lifecycle-actions";
    }

    @PostMapping("/lifecycle/actions/{actionId}/approve")
    public String approve(@PathVariable Long actionId, @RequestParam(required = false) String reason,
                          RedirectAttributes redirectAttributes) {
        try {
            transitionService.approve(actionId, reason);
            redirectAttributes.addFlashAttribute("successMessage", "Lifecycle request approved.");
        } catch (LifecycleConflictException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/lifecycle/actions";
    }

    @PostMapping("/lifecycle/actions/{actionId}/reject")
    public String reject(@PathVariable Long actionId, @RequestParam String reason,
                         RedirectAttributes redirectAttributes) {
        try {
            transitionService.reject(actionId, reason);
            redirectAttributes.addFlashAttribute("successMessage", "Lifecycle request rejected.");
        } catch (LifecycleConflictException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/lifecycle/actions";
    }

    @PostMapping("/lifecycle/actions/{actionId}/cancel")
    public String cancel(@PathVariable Long actionId, RedirectAttributes redirectAttributes) {
        try {
            transitionService.cancel(actionId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Scheduled transition cancelled.");
        } catch (LifecycleConflictException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/lifecycle/actions";
    }

    @PostMapping("/lifecycle/actions/{actionId}/reschedule")
    public String reschedule(
            @PathVariable Long actionId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
                    LocalDateTime effectiveAt,
            @RequestParam(required = false) String reason,
            RedirectAttributes redirectAttributes) {
        try {
            transitionService.reschedule(actionId, effectiveAt, reason);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Scheduled transition updated and audited.");
        } catch (LifecycleConflictException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/lifecycle/actions";
    }

    private void populateLifecyclePage(Integer studentId, Model model) {
        Student student = studentService.getStudentById(studentId);
        List<EnrollmentView> enrollments = enrollmentService.getStudentEnrollments(studentId);
        model.addAttribute("student", student);
        model.addAttribute("studentId", studentId);
        model.addAttribute("admissions", admissionService.getAdmissions(studentId));
        model.addAttribute("studentHistory", transitionService.getStudentHistory(studentId));
        model.addAttribute("enrollmentHistory",
                transitionService.getEnrollmentHistory(studentId));
        model.addAttribute("enrollments", enrollments);
        model.addAttribute("enrollmentTransitions", enrollments.stream()
                .filter(enrollment -> enrollment.getStatus() != null)
                .collect(Collectors.toMap(
                        EnrollmentView::getId,
                        enrollment -> transitionService.getEnrollmentTransitionsFrom(
                                enrollment.getStatus()))));
        model.addAttribute("activeStatuses", statusAdminService.getActiveStatuses());
        model.addAttribute("studentTransitions",
                statusAdminService.getTransitionsFrom(student.getStatus()));
        if (!model.containsAttribute("studentTransitionForm")) {
            model.addAttribute("studentTransitionForm", new LifecycleTransitionForm());
        }
        if (!model.containsAttribute("studentReviewForm")) {
            model.addAttribute("studentReviewForm", new StatusReviewForm());
        }
        if (!model.containsAttribute("enrollmentTransitionForm")) {
            model.addAttribute("enrollmentTransitionForm", new LifecycleTransitionForm());
        }
        if (!model.containsAttribute("enrollmentReviewForm")) {
            model.addAttribute("enrollmentReviewForm", new StatusReviewForm());
        }
    }

    private String transitionMessage(String state) {
        return switch (state) {
            case "PENDING_APPROVAL" -> "Transition request submitted for ADMIN approval.";
            case "SCHEDULED" -> "Lifecycle transition scheduled.";
            default -> "Lifecycle status updated.";
        };
    }
}
