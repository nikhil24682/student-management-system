package com.studentmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.studentmanagement.entity.Admission;
import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.LifecycleConflictException;
import com.studentmanagement.service.AdmissionService;
import com.studentmanagement.service.CourseTransferService;
import com.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

@Controller
public class CourseTransferController {

    private final CourseTransferService courseTransferService;
    private final AdmissionService admissionService;
    private final StudentService studentService;

    public CourseTransferController(CourseTransferService courseTransferService,
                                    AdmissionService admissionService,
                                    StudentService studentService) {
        this.courseTransferService = courseTransferService;
        this.admissionService = admissionService;
        this.studentService = studentService;
    }

    @GetMapping("/students/{studentId}/transfers/new")
    public String newTransfer(@PathVariable Integer studentId,
                              @RequestParam Integer admissionId,
                              @RequestParam(required = false) Integer destinationProgramId,
                              Model model) {
        CourseTransferForm form = new CourseTransferForm();
        form.setDestinationProgramId(destinationProgramId);
        model.addAttribute("transferForm", form);
        populatePage(studentId, admissionId, destinationProgramId, model);
        return "course-transfer-form";
    }

    @PostMapping("/students/{studentId}/transfers")
    public String transfer(@PathVariable Integer studentId,
                           @RequestParam Integer admissionId,
                           @Valid @ModelAttribute("transferForm") CourseTransferForm form,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populatePage(studentId, admissionId, form.getDestinationProgramId(), model);
            return "course-transfer-form";
        }
        try {
            courseTransferService.transfer(studentId, admissionId,
                    form.getDestinationProgramId(), form.getAcademicPeriodIds(), form.getReason());
        } catch (LifecycleConflictException exception) {
            result.reject("transfer", exception.getMessage());
            populatePage(studentId, admissionId, form.getDestinationProgramId(), model);
            return "course-transfer-form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Course transfer completed.");
        return "redirect:/students/" + studentId + "/enrollments";
    }

    private void populatePage(Integer studentId, Integer admissionId,
                              Integer destinationProgramId, Model model) {
        Student student = studentService.getStudentById(studentId);
        Admission currentAdmission = admissionService.getAdmissions(studentId).stream()
                .findFirst().orElse(null);
        if (currentAdmission == null || !currentAdmission.getId().equals(admissionId)) {
            throw new LifecycleConflictException(
                    "The selected Admission is no longer current.");
        }
        model.addAttribute("student", student);
        model.addAttribute("admission", currentAdmission);
        model.addAttribute("eligiblePrograms",
                courseTransferService.getEligiblePrograms(studentId, admissionId));
        model.addAttribute("eligiblePeriods", destinationProgramId == null
                ? java.util.List.of()
                : courseTransferService.getEligiblePeriods(destinationProgramId));
        model.addAttribute("admissionId", admissionId);
        if (destinationProgramId != null) {
            model.addAttribute("selectedProgramId", destinationProgramId);
        }
    }
}
