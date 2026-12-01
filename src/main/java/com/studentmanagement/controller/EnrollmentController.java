package com.studentmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.EnrollmentConflictException;
import com.studentmanagement.service.AcademicCatalogService;
import com.studentmanagement.service.EnrollmentService;
import com.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

@Controller
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final StudentService studentService;
    private final AcademicCatalogService catalogService;

    public EnrollmentController(EnrollmentService enrollmentService,
                                StudentService studentService,
                                AcademicCatalogService catalogService) {
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.catalogService = catalogService;
    }

    @GetMapping("/students/{studentId}/enrollments")
    public String enrollments(@PathVariable Integer studentId, Model model) {
        populatePage(studentId, model);
        return "enrollments";
    }

    @PostMapping("/students/{studentId}/enrollments")
    public String addEnrollment(@PathVariable Integer studentId,
                                @Valid @ModelAttribute("enrollmentForm") EnrollmentForm form,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populatePage(studentId, model);
            return "enrollments";
        }
        try {
            enrollmentService.enroll(studentId, form.getProgramId(), form.getAcademicPeriodId());
        } catch (EnrollmentConflictException exception) {
            result.reject("enrollment", exception.getMessage());
            populatePage(studentId, model);
            return "enrollments";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Enrollment added.");
        return "redirect:/students/" + studentId + "/enrollments";
    }

    private void populatePage(Integer studentId, Model model) {
        Student student = studentService.getStudentById(studentId);
        model.addAttribute("studentId", student.getId());
        model.addAttribute("studentName", student.getName());
        model.addAttribute("studentNumber", student.getStudentNumber());
        model.addAttribute("enrollments", enrollmentService.getStudentEnrollments(studentId));
        model.addAttribute("programs", catalogService.getActivePrograms());
        model.addAttribute("academicPeriods", catalogService.getActiveAcademicPeriods());
        if (!model.containsAttribute("enrollmentForm")) {
            model.addAttribute("enrollmentForm", new EnrollmentForm());
        }
    }
}
