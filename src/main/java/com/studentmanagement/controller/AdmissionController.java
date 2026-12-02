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
import com.studentmanagement.exception.LifecycleConflictException;
import com.studentmanagement.service.AcademicCatalogService;
import com.studentmanagement.service.AdmissionService;
import com.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

@Controller
public class AdmissionController {

    private final AdmissionService admissionService;
    private final AcademicCatalogService catalogService;
    private final StudentService studentService;

    public AdmissionController(AdmissionService admissionService,
                               AcademicCatalogService catalogService,
                               StudentService studentService) {
        this.admissionService = admissionService;
        this.catalogService = catalogService;
        this.studentService = studentService;
    }

    @GetMapping("/students/{studentId}/admissions")
    public String admissions(@PathVariable Integer studentId, Model model) {
        populatePage(studentId, model);
        return "admissions";
    }

    @PostMapping("/students/{studentId}/admissions")
    public String addAdmission(@PathVariable Integer studentId,
                               @Valid @ModelAttribute("admissionForm") AdmissionForm form,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populatePage(studentId, model);
            return "admissions";
        }
        try {
            admissionService.createReadmission(
                    studentId, form.getProgramId(), form.getAdmissionDate());
        } catch (LifecycleConflictException exception) {
            result.reject("admission", exception.getMessage());
            populatePage(studentId, model);
            return "admissions";
        }
        redirectAttributes.addFlashAttribute("successMessage",
                "New Admission created; the student is ACTIVE.");
        return "redirect:/students/" + studentId + "/admissions";
    }

    private void populatePage(Integer studentId, Model model) {
        Student student = studentService.getStudentById(studentId);
        model.addAttribute("studentId", studentId);
        model.addAttribute("student", student);
        model.addAttribute("admissions", admissionService.getAdmissions(studentId));
        model.addAttribute("programs", catalogService.getAvailableAdmissionPrograms());
        if (!model.containsAttribute("admissionForm")) {
            model.addAttribute("admissionForm", new AdmissionForm());
        }
    }
}
