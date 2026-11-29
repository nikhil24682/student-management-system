package com.studentmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;

import com.studentmanagement.service.StudentService;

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

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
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

        return "student-form";
    }

    @PostMapping("/students/save")
    public String saveStudent(@Valid @ModelAttribute("student") Student student,
                              BindingResult result) {

        if (!StringUtils.hasText(student.getBranchCode())) {
            result.rejectValue("branchCode", "required", "Branch code is required.");
        }
        if (result.hasErrors()) {
            return "student-form";
        }

        studentService.saveStudent(student);

        return "redirect:/students";
    }
    
    @GetMapping("/students/edit/{id}")
    public String showEditStudentForm(@PathVariable Integer id, Model model) {

        Student student = studentService.getStudentById(id);

        model.addAttribute("student", student);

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
    
}