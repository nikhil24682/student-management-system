package com.studentmanagement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.studentmanagement.entity.Student;
import com.studentmanagement.repository.StudentNumberSequenceRepository;
import com.studentmanagement.service.StudentService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertAll;

@SpringBootTest
class StudentManagementSystemApplicationTests {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private StudentNumberSequenceRepository studentNumberSequenceRepository;

	@Autowired
	private StudentService studentService;

	@Test
	void contextLoads() {
	}

	@Test
	void usernameMigrationWasApplied() {
		Integer appliedMigrationCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM flyway_schema_history WHERE version = '2' AND success = 1",
				Integer.class);
		Integer uniqueUsernameIndexCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM information_schema.statistics "
						+ "WHERE table_schema = DATABASE() AND table_name = 'users' "
						+ "AND index_name = 'uk_users_username' AND non_unique = 0",
				Integer.class);

		assertEquals(1, appliedMigrationCount);
		assertEquals(1, uniqueUsernameIndexCount);
	}

	@Test
	void academicCatalogAndEnrollmentMigrationWasApplied() {
		Integer appliedMigrationCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM flyway_schema_history WHERE version = '3' AND success = 1",
				Integer.class);
		Integer lifecycleTableCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM information_schema.tables "
						+ "WHERE table_schema = DATABASE() AND table_name IN "
						+ "('programs', 'academic_periods', 'enrollments')",
				Integer.class);

		assertEquals(1, appliedMigrationCount);
		assertEquals(3, lifecycleTableCount);
	}

	@Test
	void studentNumberMigrationWasApplied() {
		Integer appliedMigrationCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM flyway_schema_history WHERE version = '4' AND success = 1",
				Integer.class);
		Integer studentNumberColumns = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM information_schema.columns "
						+ "WHERE table_schema = DATABASE() AND table_name = 'students' "
						+ "AND column_name IN ('branch_code', 'student_number')",
				Integer.class);
		Integer sequenceTableCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM information_schema.tables "
						+ "WHERE table_schema = DATABASE() "
						+ "AND table_name = 'student_number_sequences'",
				Integer.class);
		Integer uniqueStudentNumberIndexCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM information_schema.statistics "
						+ "WHERE table_schema = DATABASE() AND table_name = 'students' "
						+ "AND index_name = 'uk_students_student_number' AND non_unique = 0",
				Integer.class);

		assertAll(
				() -> assertEquals(1, appliedMigrationCount),
				() -> assertEquals(2, studentNumberColumns),
				() -> assertEquals(1, sequenceTableCount),
				() -> assertEquals(1, uniqueStudentNumberIndexCount));
	}

	@Test
	@Transactional
	void numberSequenceRestartsForEachAdmissionYearAndBranch() {
		assertAll(
				() -> assertEquals(1,
						studentNumberSequenceRepository.nextSequence(2097, "CS")),
				() -> assertEquals(2,
						studentNumberSequenceRepository.nextSequence(2097, "CS")),
				() -> assertEquals(1,
						studentNumberSequenceRepository.nextSequence(2097, "ME")),
				() -> assertEquals(1,
						studentNumberSequenceRepository.nextSequence(2098, "CS")));
	}

	@Test
	@Transactional
	void studentCreationPersistsGeneratedNumberAndNormalizedBranch() {
		Student student = new Student();
		student.setName("Numbered Student");
		student.setEmail("numbered.student@example.com");
		student.setPhone("5551234567");
		student.setGender("Female");
		student.setCourse("Computer Science");
		student.setBranchCode("cs");
		student.setAddress("123 Main Street");
		student.setDateOfBirth(java.time.LocalDate.of(2005, 4, 12));
		student.setAdmissionDate(java.time.LocalDate.of(2088, 8, 1));
		student.setStatus("Active");

		Student saved = studentService.saveStudent(student);
		Student reloaded = studentService.getStudentById(saved.getId());

		assertAll(
				() -> assertEquals("2088CS01", saved.getStudentNumber()),
				() -> assertEquals("CS", saved.getBranchCode()),
				() -> assertEquals("2088CS01", reloaded.getStudentNumber()));
	}

}
