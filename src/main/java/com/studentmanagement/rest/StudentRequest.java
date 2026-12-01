package com.studentmanagement.rest;

import java.time.LocalDate;

import com.studentmanagement.entity.Student;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record StudentRequest(
        @NotBlank(message = "Student name is required") String name,
        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email") String email,
        @NotBlank(message = "Phone number is required") String phone,
        @NotBlank(message = "Gender is required") String gender,
        @NotBlank(message = "Course is required") String course,
        @NotBlank(message = "Address is required") String address,
        @NotNull(message = "Date of Birth is required") LocalDate dateOfBirth,
        @NotNull(message = "Admission Date is required") LocalDate admissionDate,
        @NotBlank(message = "Status is required") String status,
        @Pattern(regexp = "[A-Za-z0-9]{2,8}",
                message = "Branch code must be 2 to 8 letters or numbers")
        String branchCode) {

    public Student toStudent(Integer id) {
        Student student = new Student(id, name, email, phone, gender, course, address,
                dateOfBirth, admissionDate, status);
        student.setBranchCode(branchCode);
        return student;
    }
}
