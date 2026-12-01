package com.studentmanagement.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.studentmanagement.config.SecurityConfig;
import com.studentmanagement.entity.Student;
import com.studentmanagement.security.CustomUserDetailsService;
import com.studentmanagement.service.AcademicCatalogService;
import com.studentmanagement.service.AccountView;
import com.studentmanagement.service.EnrollmentService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.service.UserAccountService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {
        StudentController.class,
        AcademicCatalogController.class,
        UserAccountController.class,
        EnrollmentController.class
})
@Import(SecurityConfig.class)
class StudentLifecycleSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private AcademicCatalogService catalogService;

    @MockitoBean
    private EnrollmentService enrollmentService;

    @MockitoBean
    private UserAccountService accountService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "REGISTRAR")
    void registrarCanManageStudentProfilesAndEnrollmentsButNotCatalogsOrAccounts()
            throws Exception {
        mockMvc.perform(get("/students/add"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/students/save")
                        .with(csrf())
                        .param("name", "Test Student")
                        .param("email", "student@example.com")
                        .param("phone", "5551234567")
                        .param("gender", "Female")
                        .param("course", "Computer Science")
                        .param("branchCode", "CS")
                        .param("address", "123 Main Street")
                        .param("dateOfBirth", "2005-04-12")
                        .param("admissionDate", "2026-08-01")
                        .param("status", "Active"))
                .andExpect(status().is3xxRedirection());
        verify(studentService).saveStudent(any(Student.class));

        mockMvc.perform(post("/students/1/enrollments")
                        .with(csrf())
                        .param("programId", "2")
                        .param("academicPeriodId", "3"))
                .andExpect(status().is3xxRedirection());
        verify(enrollmentService).enroll(1, 2, 3);

        mockMvc.perform(get("/admin/programs"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/accounts"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void regularUserCannotCreateProfilesOrEnrollments() throws Exception {
        mockMvc.perform(get("/students/add"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/students/1/enrollments")
                        .with(csrf())
                        .param("programId", "2")
                        .param("academicPeriodId", "3"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void administratorCanOpenAccountAdministration() throws Exception {
        when(accountService.getAccounts()).thenReturn(List.<AccountView>of());

        mockMvc.perform(get("/admin/accounts"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/admin/accounts")
                        .with(csrf())
                        .param("username", "registrar")
                        .param("password", "initial-password")
                        .param("role", "REGISTRAR"))
                .andExpect(status().is3xxRedirection());
        verify(accountService).addAccount("registrar", "initial-password", "REGISTRAR");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void administratorCanRenderCatalogAndEnrollmentPages() throws Exception {
        when(catalogService.getPrograms()).thenReturn(List.of());
        when(catalogService.getAcademicPeriods()).thenReturn(List.of());
        mockMvc.perform(get("/admin/programs"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/admin/academic-periods"))
                .andExpect(status().isOk());

        Student student = new Student();
        student.setId(1);
        student.setName("Test Student");
        when(studentService.getStudentById(1)).thenReturn(student);
        when(enrollmentService.getStudentEnrollments(1)).thenReturn(List.of());
        when(catalogService.getActivePrograms()).thenReturn(List.of());
        when(catalogService.getActiveAcademicPeriods()).thenReturn(List.of());

        mockMvc.perform(get("/students/1/enrollments"))
                .andExpect(status().isOk());
    }
}
