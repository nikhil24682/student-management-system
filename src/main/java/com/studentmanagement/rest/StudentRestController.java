package com.studentmanagement.rest;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.studentmanagement.entity.Admission;
import com.studentmanagement.entity.Student;
import com.studentmanagement.repository.AdmissionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/students")
public class StudentRestController {

    private final StudentService studentService;
    private final AdmissionRepository admissionRepository;

    public StudentRestController(StudentService studentService,
                                 AdmissionRepository admissionRepository) {
        this.studentService = studentService;
        this.admissionRepository = admissionRepository;
    }

    @GetMapping
    public List<StudentResponse> getAllStudents() {
        List<Student> students = studentService.getAllStudents();
        Map<Integer, String> admissionNumbers = latestAdmissionNumbers(students);
        return students.stream()
                .map(student -> StudentResponse.from(
                        student, admissionNumbers.get(student.getId())))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public StudentResponse getStudentById(@PathVariable Integer id) {
        Student student = studentService.getStudentById(id);
        return StudentResponse.from(student, admissionRepository
                .findFirstByStudent_IdOrderByCreatedAtUtcDescIdDesc(id)
                .map(Admission::getAdmissionNumber).orElse(null));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse saveStudent(@Valid @RequestBody StudentRequest request) {
        if (request.programId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "An initial admission program is required.");
        }
        if (request.branchCode() == null || request.branchCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A branch code is required to generate the student number.");
        }
        Student student = studentService.saveStudent(
                request.toStudent(null), request.programId());
        return StudentResponse.from(student, admissionRepository
                .findFirstByStudent_IdOrderByCreatedAtUtcDescIdDesc(student.getId())
                .map(Admission::getAdmissionNumber).orElse(null));
    }

    @PutMapping("/{id}")
    public StudentResponse updateStudent(@PathVariable Integer id,
                                         @Valid @RequestBody StudentRequest request) {
        Student student = studentService.updateStudent(request.toStudent(id));
        return StudentResponse.from(student, admissionRepository
                .findFirstByStudent_IdOrderByCreatedAtUtcDescIdDesc(id)
                .map(Admission::getAdmissionNumber).orElse(null));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Integer id) {
        studentService.deleteStudent(id);
    }

    @GetMapping("/search")
    public List<StudentResponse> searchStudent(@RequestParam String name) {
        List<Student> students = studentService.searchStudents(name);
        Map<Integer, String> admissionNumbers = latestAdmissionNumbers(students);
        return students.stream()
                .map(student -> StudentResponse.from(
                        student, admissionNumbers.get(student.getId())))
                .collect(Collectors.toList());
    }

    private Map<Integer, String> latestAdmissionNumbers(List<Student> students) {
        List<Integer> studentIds = students.stream().map(Student::getId).toList();
        if (studentIds.isEmpty()) {
            return Map.of();
        }
        return admissionRepository.findLatestAdmissionsByStudentIds(studentIds).stream()
                .collect(Collectors.toMap(
                        admission -> admission.getStudent().getId(),
                        Admission::getAdmissionNumber,
                        (first, ignored) -> first));
    }
}