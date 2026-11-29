package com.studentmanagement.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.InvalidBranchCodeException;
import com.studentmanagement.exception.StudentNotFoundException;
import com.studentmanagement.exception.StudentHasEnrollmentsException;
import com.studentmanagement.repository.EnrollmentRepository;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.repository.StudentNumberSequenceRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentNumberSequenceRepository studentNumberSequenceRepository;

    public StudentServiceImpl(StudentRepository studentRepository,
                              EnrollmentRepository enrollmentRepository,
                              StudentNumberSequenceRepository studentNumberSequenceRepository) {
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentNumberSequenceRepository = studentNumberSequenceRepository;
    }

    @Override
    @Transactional
    public Student saveStudent(Student student) {
        if (student.getId() != null) {
            return updateStudent(student);
        }
        assignStudentNumber(student, student.getBranchCode());
        return studentRepository.saveAndFlush(student);
    }

    @Override
    @Transactional
    public Student updateStudent(Student student) {
        Student existing = getStudentById(student.getId());
        existing.setName(student.getName());
        existing.setEmail(student.getEmail());
        existing.setPhone(student.getPhone());
        existing.setGender(student.getGender());
        existing.setCourse(student.getCourse());
        existing.setAddress(student.getAddress());
        existing.setDateOfBirth(student.getDateOfBirth());
        existing.setAdmissionDate(student.getAdmissionDate());
        existing.setStatus(student.getStatus());
        if (existing.getStudentNumber() == null) {
            assignStudentNumber(existing, student.getBranchCode());
        }
        return studentRepository.saveAndFlush(existing);
    }

    @Override
    @Transactional
    public void deleteStudent(Integer id) {
        if (enrollmentRepository.existsByStudent_Id(id)) {
            throw new StudentHasEnrollmentsException(id);
        }
        studentRepository.delete(getStudentById(id));
    }

    @Override
    public Student getStudentById(Integer id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    @Override
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Override
    public Page<Student> getAllStudents(Pageable pageable) {
        return studentRepository.findAll(pageable);
    }

    @Override
    public List<Student> searchStudents(String name) {
        return studentRepository.findByNameContainingIgnoreCase(name);
    }
    
    @Override
    public List<Student> getAllStudents(Sort sort) {
        return studentRepository.findAll(sort);
    }
    
    @Override
    public long countByStatus(String status) {
        return studentRepository.countByStatus(status);
    }
    
    @Override
    public long getTotalStudents() {
        return studentRepository.count();
    }
    
    @Override
    public long getActiveStudents() {
        return studentRepository.countByStatus("Active");
    }
    
    @Override
    public long getInactiveStudents() {
        return studentRepository.countByStatus("Inactive");
    }

    private void assignStudentNumber(Student student, String submittedBranchCode) {
        if (submittedBranchCode == null
                || !submittedBranchCode.trim().matches("[A-Za-z0-9]{2,8}")) {
            throw new InvalidBranchCodeException();
        }

        String branchCode = submittedBranchCode.trim().toUpperCase(Locale.ROOT);
        int admissionYear = student.getAdmissionDate().getYear();
        String studentNumber;
        do {
            int sequence = studentNumberSequenceRepository.nextSequence(admissionYear, branchCode);
            studentNumber = String.format(Locale.ROOT, "%04d%s%02d",
                    admissionYear, branchCode, sequence);
        } while (studentRepository.existsByStudentNumber(studentNumber));

        student.setBranchCode(branchCode);
        student.setStudentNumber(studentNumber);
    }

}