package com.studentmanagement.rest;

import java.time.LocalDate;

import com.studentmanagement.entity.Student;

public record StudentResponse(
        Integer id,
        String name,
        String email,
        String phone,
        String gender,
        String course,
        String branchCode,
        String studentNumber,
        String address,
        LocalDate dateOfBirth,
        LocalDate admissionDate,
        String status,
        String admissionNumber) {

    public static StudentResponse from(Student student) {
        return from(student, null);
    }

    public static StudentResponse from(Student student, String admissionNumber) {
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getPhone(),
                student.getGender(),
                student.getCourse(),
                student.getBranchCode(),
                student.getStudentNumber(),
                student.getAddress(),
                student.getDateOfBirth(),
                student.getAdmissionDate(),
                student.getStatus(),
                admissionNumber);
    }
}
