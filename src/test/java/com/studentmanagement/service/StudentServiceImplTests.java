package com.studentmanagement.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.InvalidBranchCodeException;
import com.studentmanagement.exception.StudentHasEnrollmentsException;
import com.studentmanagement.repository.EnrollmentRepository;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.repository.StudentNumberSequenceRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTests {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentNumberSequenceRepository studentNumberSequenceRepository;

    @InjectMocks
    private StudentServiceImpl studentService;

    @Test
    void studentWithEnrollmentHistoryCannotBeDeleted() {
        when(enrollmentRepository.existsByStudent_Id(1)).thenReturn(true);

        assertThrows(StudentHasEnrollmentsException.class,
                () -> studentService.deleteStudent(1));

        verify(studentRepository, never()).delete(org.mockito.ArgumentMatchers.any(Student.class));
    }

    @Test
    void newStudentGetsNumberFromAdmissionYearAndUppercaseBranch() {
        when(studentNumberSequenceRepository.nextSequence(2026, "CS")).thenReturn(1);
        when(studentRepository.saveAndFlush(org.mockito.ArgumentMatchers.any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student student = new Student();
        student.setAdmissionDate(LocalDate.of(2026, 8, 1));
        student.setBranchCode("cs");

        Student saved = studentService.saveStudent(student);

        assertEquals("2026CS01", saved.getStudentNumber());
        assertEquals("CS", saved.getBranchCode());
    }

    @Test
    void numberGenerationSkipsNumbersAlreadyUsedByLegacyRecords() {
        when(studentNumberSequenceRepository.nextSequence(2026, "CS")).thenReturn(1, 2);
        when(studentRepository.existsByStudentNumber("2026CS01")).thenReturn(true);
        when(studentRepository.saveAndFlush(org.mockito.ArgumentMatchers.any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        Student student = new Student();
        student.setAdmissionDate(LocalDate.of(2026, 8, 1));
        student.setBranchCode("CS");

        Student saved = studentService.saveStudent(student);

        assertEquals("2026CS02", saved.getStudentNumber());
        verify(studentNumberSequenceRepository, org.mockito.Mockito.times(2))
                .nextSequence(2026, "CS");
    }

    @Test
    void sequenceNumberGrowsBeyondTwoDigits() {
        when(studentNumberSequenceRepository.nextSequence(2026, "CS")).thenReturn(100);
        when(studentRepository.saveAndFlush(org.mockito.ArgumentMatchers.any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        Student student = new Student();
        student.setAdmissionDate(LocalDate.of(2026, 8, 1));
        student.setBranchCode("CS");

        Student saved = studentService.saveStudent(student);

        assertEquals("2026CS100", saved.getStudentNumber());
    }

    @Test
    void invalidBranchCodeIsRejectedBeforeAllocatingSequence() {
        Student student = new Student();
        student.setAdmissionDate(LocalDate.of(2026, 8, 1));
        student.setBranchCode("C-S");

        assertThrows(InvalidBranchCodeException.class,
                () -> studentService.saveStudent(student));

        verify(studentNumberSequenceRepository, never())
                .nextSequence(org.mockito.ArgumentMatchers.anyInt(),
                        org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void legacyProfileGetsNumberWhenBranchCodeIsProvidedOnEdit() {
        Student existing = new Student();
        existing.setId(2);
        existing.setAdmissionDate(LocalDate.of(2025, 8, 1));
        when(studentRepository.findById(2)).thenReturn(Optional.of(existing));
        when(studentNumberSequenceRepository.nextSequence(2025, "ME")).thenReturn(1);
        when(studentRepository.saveAndFlush(org.mockito.ArgumentMatchers.any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        Student edited = new Student();
        edited.setId(2);
        edited.setAdmissionDate(LocalDate.of(2025, 8, 1));
        edited.setBranchCode("me");

        Student saved = studentService.updateStudent(edited);

        assertEquals("2025ME01", saved.getStudentNumber());
        assertEquals("ME", saved.getBranchCode());
    }

    @Test
    void assignedNumberAndBranchStayUnchangedWhenProfileIsEdited() {
        Student existing = new Student();
        existing.setId(1);
        existing.setAdmissionDate(LocalDate.of(2026, 8, 1));
        existing.setBranchCode("CS");
        existing.setStudentNumber("2026CS01");
        when(studentRepository.findById(1)).thenReturn(Optional.of(existing));
        when(studentRepository.saveAndFlush(org.mockito.ArgumentMatchers.any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student edited = new Student();
        edited.setId(1);
        edited.setAdmissionDate(LocalDate.of(2027, 8, 1));
        edited.setBranchCode("ME");

        Student saved = studentService.updateStudent(edited);

        assertEquals("2026CS01", saved.getStudentNumber());
        assertEquals("CS", saved.getBranchCode());
    }
}
