package com.studentmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;

import com.studentmanagement.service.StudentService;
import com.studentmanagement.service.AcademicCatalogService;
import com.studentmanagement.service.AdmissionService;
import com.studentmanagement.exception.LifecycleConflictException;
import com.studentmanagement.exception.InvalidBranchCodeException;

import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import com.studentmanagement.entity.Student;

import org.springframework.web.bind.annotation.PathVariable;

import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import org.springframework.web.bind.annotation.RequestParam;



@Controller
public class StudentController {

    private final StudentService studentService;
    private final AcademicCatalogService catalogService;
    private final AdmissionService admissionService;

    public StudentController(StudentService studentService,
                              AcademicCatalogService catalogService,
                              AdmissionService admissionService) {
        this.studentService = studentService;
        this.catalogService = catalogService;
        this.admissionService = admissionService;
    }

    @GetMapping("/students")
    public String viewStudents(
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<Student> studentPage =
                studentService.getAllStudents(PageRequest.of(page, 5));

        model.addAttribute("studentPage", studentPage);
        model.addAttribute("students", studentPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", studentPage.getTotalPages());

        return "students";
    }
    
    @GetMapping("/students/add")
    public String showAddStudentForm(Model model) {

        model.addAttribute("student", new Student());
        populateAdmissionOptions(model);

        return "student-form";
    }

    @PostMapping("/students/save")
    public String saveStudent(@Valid @ModelAttribute("student") Student student,
                              BindingResult result,
                              @RequestParam(required = false) Integer programId,
                              Model model) {

        if (student.getId() == null && programId == null) {
            result.reject("program", "Select an active program with a configured branch code.");
        }
        if ((student.getId() == null || student.getStudentNumber() == null)
                && !StringUtils.hasText(student.getBranchCode())) {
            result.rejectValue("branchCode", "required",
                    "Enter a branch code to assign the student number.");
        }
        if (result.hasErrors()) {
            populateStudentFormOptions(model, student);
            return "student-form";
        }

        try {
            studentService.saveStudent(student, programId);
        } catch (LifecycleConflictException exception) {
            result.reject("student", exception.getMessage());
            populateStudentFormOptions(model, student);
            return "student-form";
        } catch (InvalidBranchCodeException exception) {
            result.rejectValue("branchCode", "invalid", exception.getMessage());
            populateStudentFormOptions(model, student);
            return "student-form";
        }

        return "redirect:/students";
    }
    
    @GetMapping("/students/edit/{id}")
    public String showEditStudentForm(@PathVariable Integer id, Model model) {

        Student student = studentService.getStudentById(id);

        model.addAttribute("student", student);
        populateStudentFormOptions(model, student);

        return "student-form";
    }

    @PostMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Integer id) {

        studentService.deleteStudent(id);

        return "redirect:/students";
    }
    
    @GetMapping("/students/search")
    public String searchStudents(String name, Model model) {

        model.addAttribute("students", studentService.searchStudents(name));

        return "students";
    }

    private void populateAdmissionOptions(Model model) {
        model.addAttribute("programs", catalogService.getAvailableAdmissionPrograms());
    }

    private void populateStudentFormOptions(Model model, Student student) {
        populateAdmissionOptions(model);
        if (student.getId() != null) {
            model.addAttribute("currentAdmission",
                    admissionService.getAdmissions(student.getId()).stream()
                            .findFirst().orElse(null));
        }
    }
    
}