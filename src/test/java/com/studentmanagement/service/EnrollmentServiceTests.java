package com.studentmanagement.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.studentmanagement.entity.AcademicPeriod;
import com.studentmanagement.entity.Program;
import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.EnrollmentConflictException;
import com.studentmanagement.repository.AcademicPeriodRepository;
import com.studentmanagement.repository.EnrollmentRepository;
import com.studentmanagement.repository.ProgramRepository;
import com.studentmanagement.repository.StudentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTests {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ProgramRepository programRepository;

    @Mock
    private AcademicPeriodRepository academicPeriodRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @Test
    void inactiveProgramCannotBeUsedForEnrollment() {
        Student student = new Student();
        Program program = new Program("CS", "Computer Science");
        program.setActive(false);
        AcademicPeriod period = new AcademicPeriod("2026 Semester 1");

        when(studentRepository.findById(1)).thenReturn(Optional.of(student));
        when(programRepository.findById(2)).thenReturn(Optional.of(program));
        when(academicPeriodRepository.findById(3)).thenReturn(Optional.of(period));

        assertThrows(EnrollmentConflictException.class,
                () -> enrollmentService.enroll(1, 2, 3));

        verify(enrollmentRepository, never()).saveAndFlush(any());
    }

    @Test
    void duplicateStudentAndPeriodIsRejected() {
        Student student = new Student();
        Program program = new Program("CS", "Computer Science");
        AcademicPeriod period = new AcademicPeriod("2026 Semester 1");

        when(studentRepository.findById(1)).thenReturn(Optional.of(student));
        when(programRepository.findById(2)).thenReturn(Optional.of(program));
        when(academicPeriodRepository.findById(3)).thenReturn(Optional.of(period));
        when(enrollmentRepository.existsByStudent_IdAndAcademicPeriod_Id(1, 3))
                .thenReturn(true);

        assertThrows(EnrollmentConflictException.class,
                () -> enrollmentService.enroll(1, 2, 3));

        verify(enrollmentRepository, never()).saveAndFlush(any());
    }
}
