# Application architecture and flows

**Status:** current implementation plus clearly marked Part 4 work in progress. Java 17 compilation and V1–V5 fresh-schema startup/schema validation passed on disposable MySQL; lifecycle workflows remain functionally unverified, and V5 has not been applied to the local Compose or a deployment database. The future modular platform and feature proposals are in [`../planning/`](../planning/).

## Deployment and runtime topology

```mermaid
flowchart LR
    Staff[Staff browser]
    ApiClient[Authenticated API client]
    BootstrapCDN[Bootstrap CSS CDN]

    subgraph Compose["Docker Compose deployment"]
        App["Spring Boot application<br/>Spring MVC + Spring Security<br/>Thymeleaf + JPA"]
        MySQL[(MySQL 8.4)]
    end

    Staff -->|"HTTP :8080<br/>HTML forms and pages"| App
    Staff -->|"CSS request"| BootstrapCDN
    Staff -->|"local CSS / JavaScript"| App
    ApiClient -->|"HTTP :8080<br/>JSON /api/students"| App
    App -->|"JPA + JDBC"| MySQL
```

Compose publishes the application on host port 8080. The MySQL service is reachable by the app on the Compose network; the checked-in Compose file does not publish the database port to the host.

## Component and data-flow diagram

```mermaid
flowchart TB
    Browser[Browser]
    Client[REST client]
    Security[Spring Security<br/>form login / role checks / CSRF]
    MVC["MVC controllers<br/>Student, catalog, account, enrollment,<br/>admission, transfer, lifecycle"]
    REST["REST controller<br/>StudentRestController"]
    Views["Thymeleaf templates"]
    Assets["Local CSS and vanilla JS"]
    DTO["REST DTOs<br/>StudentRequest / StudentResponse"]
    StudentService["StudentService / StudentServiceImpl"]
    LifecycleServices["AcademicCatalogService<br/>EnrollmentService<br/>AdmissionService<br/>CourseTransferService<br/>LifecycleTransitionService<br/>UserAccountService"]
    StudentRepo[StudentRepository]
    NumberSequenceRepo[StudentNumberSequenceRepository]
    LifecycleRepos["Catalog/enrollment repositories<br/>Admission/transfer repositories<br/>Lifecycle/history/action repositories"]
    UserDetails[CustomUserDetailsService]
    UserRepo[UserRepository]
    DB[(MySQL<br/>V1–V4 schema plus draft V5 lifecycle tables)]

    Browser --> Security
    Client --> Security
    Security --> MVC
    Security --> REST
    MVC -->|"view + model"| Views
    Views --> Browser
    Browser --> Assets
    MVC --> StudentService
    MVC --> LifecycleServices
    REST --> DTO
    DTO --> REST
    REST --> StudentService
    StudentService --> StudentRepo
    StudentService --> NumberSequenceRepo
    LifecycleServices --> StudentRepo
    LifecycleServices --> LifecycleRepos
    StudentRepo --> DB
    NumberSequenceRepo --> DB
    LifecycleRepos --> DB
    Security --> UserDetails
    UserDetails --> UserRepo
    UserRepo --> DB
```

Controllers coordinate HTTP and rendering. The shared student service is the application path for MVC and REST. Repositories use Spring Data JPA; entities map to the tables described in [Database structure](./database-structure.md). REST uses explicit request/response DTOs. Login is served by MVC, while credential authentication is processed by Spring Security using `CustomUserDetailsService` and `UserRepository`.

## Browser sign-in and page flow

```mermaid
sequenceDiagram
    actor Staff
    participant Security as Spring Security
    participant UserDetails as CustomUserDetailsService
    participant Users as UserRepository
    participant DB as MySQL users
    participant MVC as MVC controller
    participant Service as StudentService
    participant Students as StudentRepository
    participant View as Thymeleaf

    Staff->>Security: POST /login (username, password)
    Security->>UserDetails: loadUserByUsername
    UserDetails->>Users: findByUsername
    Users->>DB: SELECT user row
    DB-->>Users: user row
    Users-->>UserDetails: persisted User
    UserDetails-->>Security: Spring UserDetails (hash, role, enabled)
    Security-->>Staff: authenticated session; redirect to /dashboard
    Staff->>Security: authenticated GET /dashboard or /students
    Security->>MVC: authorize and dispatch
    MVC->>Service: read counts, page, or search
    Service->>Students: repository query
    Students->>DB: SELECT students
    DB-->>Students: result rows
    Students-->>Service: result data
    Service-->>MVC: result data
    MVC->>View: view name + model
    View-->>Staff: rendered HTML
```

Login credentials are never handled by a custom controller endpoint. Spring Security verifies the supplied password against the stored encoded password. The dashboard reads total and exact `Active`/`Inactive` counts from the service. Student list paging is currently fixed at five records per page.

## Student mutation flow

```mermaid
sequenceDiagram
    actor Staff
    participant Security as Spring Security
    participant Controller as StudentController or StudentRestController
    participant Validator as Jakarta Validation
    participant Service as StudentService
    participant Repository as StudentRepository
    participant Sequence as StudentNumberSequenceRepository
    participant DB as MySQL students

    Staff->>Security: POST form /students/save or JSON POST /api/students
    Note over Security: Authenticated; ADMIN or REGISTRAR for profile writes; CSRF required
    Security->>Controller: authorize and dispatch
    Controller->>Validator: validate submitted fields
    Validator-->>Controller: binding result or validation error
    Controller->>Service: saveStudent / updateStudent / deleteStudent
    opt New profile or legacy profile without a number
        Service->>Sequence: atomically increment admission-year/branch counter
        Sequence-->>Service: next sequence
        Service->>Repository: check whether generated number is already used
    end
    Service->>Repository: repository operation
    Repository->>DB: INSERT / UPDATE / DELETE
    DB-->>Repository: persisted result
    Repository-->>Service: entity result
    Service-->>Controller: operation result
    Controller-->>Staff: redirect + HTML, or JSON DTO
```

The MVC form uses POST for mutations and browser session CSRF protection. API reads require authentication; API profile writes allow ADMIN and REGISTRAR, while deletes remain ADMIN-only. API writes are validated against `StudentRequest`; API output is mapped through `StudentResponse`. On creation, the service uses the admission-date year and normalized registrar-entered branch code to assign a unique student number (for example `2026CS01`). The initial Admission gets a separate number using the selected Program's configured branch code. Counters restart per year/branch, allocate under the student transaction, and have database uniqueness constraints in the draft V5 schema. Assigned student numbers and branch codes are not changed by profile edits; legacy profiles without numbers can be assigned one during an authorized edit. Missing students are handled by safe browser 404 and REST Problem Details responses. Student deletion is rejected when enrollment records exist.

## Catalog, account, and enrollment flows

```mermaid
flowchart LR
    Admin[ADMIN]
    Registrar[REGISTRAR]
    CatalogPages[Program and academic-period pages]
    AccountPages[Account administration page]
    EnrollmentPage[Student enrollment page]
    CatalogService[AcademicCatalogService]
    AccountService[UserAccountService]
    EnrollmentService[EnrollmentService]
    CatalogTables[(programs / academic_periods)]
    EnrollmentTable[(enrollments)]
    UserTable[(users)]

    Admin --> CatalogPages --> CatalogService --> CatalogTables
    Admin --> AccountPages --> AccountService --> UserTable
    Admin --> EnrollmentPage
    Registrar --> EnrollmentPage --> EnrollmentService
    EnrollmentService --> CatalogTables
    EnrollmentService --> EnrollmentTable
```

ADMIN manages catalogs and user accounts. The account UI creates only USER or REGISTRAR accounts and cannot disable ADMIN accounts. ADMIN and REGISTRAR can add enrollments for existing students; the service requires active catalog entries and checks the student/period uniqueness rule enforced again by the database. Inactive catalog records remain available to display historical enrollments.

## Part 4 admission, transfer, and lifecycle workflows (in progress)

- Initial student creation creates a separate Admission record; a COMPLETED student can receive a new Admission without overwriting the original profile admission date or student number.
- A transfer requires explicit selection of at least one destination academic period. The service validates the destination Program, every active Program–period association, and enrollment conflicts before making changes. It then withdraws applicable source enrollments, creates the selected destination enrollments, updates the current Admission's Program, and records transfer/enrollment history in one transaction. Failure rolls back the transaction.
- Student and enrollment status changes are explicit operations rather than generic profile edits. The working tree adds rule-driven changes, approval requests, scheduling, audit events, history, and manual review for unresolved legacy statuses. Student `COMPLETED` remains a reserved status and cannot be assigned manually; completion awaits a future curriculum/academic-period foundation. Enrollment completion remains independent (D-022).
- Archive/restore is not implemented. D-022 excludes manual student completion while retaining enrollment completion; the remaining built-in status-transition seeds still need cross-checking against approved policy before V5 is used on a real target. Compilation and disposable fresh-schema migration/schema validation passed; workflow and legacy-data upgrade behavior remain unverified. See [the lifecycle plan](../planning/student-lifecycle-implementation-plan.md) and [decision log](../planning/student_management_future_plan/13-decisions-and-open-questions.md).

## Main interfaces and security boundary

| Interface | Current behavior | Main implementation |
|---|---|---|
| Login | `GET /login`; Spring Security handles login POST and logout POST | `LoginController`, `SecurityConfig`, `CustomUserDetailsService` |
| Dashboard | `GET /dashboard`, totals by student count and exact status string | `LoginController` → `StudentService` |
| Student pages | `/students`, `/students/add`, `/students/edit/{id}`, `/students/save`, `/students/delete/{id}`, `/students/search` | `StudentController` → `StudentService`; ADMIN and REGISTRAR may create/edit, ADMIN alone may delete |
| Enrollment page | `/students/{id}/enrollments` | `EnrollmentController` → `EnrollmentService` and active catalog lookups |
| Admissions | `/students/{id}/admissions` | `AdmissionController` → `AdmissionService`; ADMIN/REGISTRAR |
| Course transfer | `/students/{id}/transfers/new`, `/students/{id}/transfers` | `CourseTransferController` → `CourseTransferService`; ADMIN/REGISTRAR |
| Lifecycle history/actions | `/students/{id}/lifecycle-history`, `/lifecycle/actions` | `StudentLifecycleController` → transition service; ADMIN/REGISTRAR, with ADMIN approval |
| Lifecycle status administration | `/admin/lifecycle/statuses` | `StudentStatusAdminController` → `StudentStatusAdminService`; ADMIN only |
| Academic catalogs | `/admin/programs`, `/admin/academic-periods` | `AcademicCatalogController` → `AcademicCatalogService`; ADMIN only |
| Account administration | `/admin/accounts` | `UserAccountController` → `UserAccountService`; ADMIN only |
| Student API | `/api/students` CRUD and `/api/students/search?name=...` | `StudentRestController` → DTOs → service → repository |
| Static/browser assets | Bootstrap from jsDelivr; app CSS and JavaScript from `/css/**` and `/js/**` | `src/main/resources/static/` and Thymeleaf templates |

Routes other than login and configured static assets require authentication. USER is read-only. ADMIN and REGISTRAR may create/update student profiles and add enrollments; only ADMIN may delete students or manage catalogs/accounts. API reads are available to authenticated roles; API profile writes allow ADMIN and REGISTRAR, while API deletes require ADMIN. Session-authenticated mutations require CSRF tokens. These are the currently approved initial permissions, not a complete institutional authorization model.

## Where to make changes

Use the [project structure and implementation tracker](./project-structure-tracker.md) for ownership, source paths, test locations, and documentation updates. Keep the existing single Spring Boot deployment unless an explicitly approved architecture decision changes it.

