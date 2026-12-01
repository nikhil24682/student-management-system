package com.studentmanagement.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.studentmanagement.entity.AcademicPeriod;
import com.studentmanagement.entity.Enrollment;
import com.studentmanagement.entity.Program;
import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.EnrollmentConflictException;
import com.studentmanagement.repository.AcademicPeriodRepository;
import com.studentmanagement.repository.EnrollmentRepository;
import com.studentmanagement.repository.ProgramRepository;
import com.studentmanagement.repository.StudentRepository;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final ProgramRepository programRepository;
    private final AcademicPeriodRepository academicPeriodRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             ProgramRepository programRepository,
                             AcademicPeriodRepository academicPeriodRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.programRepository = programRepository;
        this.academicPeriodRepository = academicPeriodRepository;
    }

    @Transactional(readOnly = true)
    public List<EnrollmentView> getStudentEnrollments(Integer studentId) {
        return enrollmentRepository.findByStudent_IdOrderByEnrolledOnDesc(studentId).stream()
                .map(enrollment -> new EnrollmentView(
                        enrollment.getId(),
                        enrollment.getProgram().getCode(),
                        enrollment.getProgram().getName(),
                        enrollment.getAcademicPeriod().getName(),
                        enrollment.getEnrolledOn()))
                .toList();
    }

    @Transactional
    public void enroll(Integer studentId, Integer programId, Integer academicPeriodId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new EnrollmentConflictException(
                        "Select an available program and academic period."));
        AcademicPeriod academicPeriod = academicPeriodRepository.findById(academicPeriodId)
                .orElseThrow(() -> new EnrollmentConflictException(
                        "Select an available program and academic period."));

        if (!program.isActive() || !academicPeriod.isActive()) {
            throw new EnrollmentConflictException(
                    "New enrollments require an active program and academic period.");
        }
        if (enrollmentRepository.existsByStudent_IdAndAcademicPeriod_Id(
                studentId, academicPeriodId)) {
            throw new EnrollmentConflictException(
                    "This student already has an enrollment for that academic period.");
        }

        try {
            enrollmentRepository.saveAndFlush(new Enrollment(
                    student, program, academicPeriod, LocalDate.now()));
        } catch (DataIntegrityViolationException exception) {
            throw new EnrollmentConflictException(
                    "This student already has an enrollment for that academic period.");
        }
    }
}
