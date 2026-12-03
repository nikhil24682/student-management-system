# 13 — Decision Log and Open Questions

## 1. Purpose

The supplied project resources establish the current technology and basic student-management scope, but they do not establish several product rules. These must be answered before implementing dependent features.

Do not silently choose defaults for institution-specific rules.

## 2. Decisions required before detailed implementation

| ID | Question | Why it matters | Proposed default pending approval |
|---|---|---|---|
| D-001 | Is the product for schools, colleges/universities, or both? | Determines class/grade vs semester/credit model, guardian needs and exam rules | Resolved for the initial increment: college/university; decide separately before adding school-specific workflows |
| D-002 | Single institution, multiple campuses, or SaaS for multiple institutions? | Changes tenant and data-isolation design | Single institution first; avoid tenant complexity until confirmed |
| D-003 | What is the student identifier format and uniqueness scope? | Required for admissions, imports and integrations | Resolved for the initial increment in D-020; institution-specific expansion remains open |
| D-004 | Can a student have multiple active programs/enrollments? | Affects enrollment model | Resolved for the initial increment: at most one enrollment per student per academic period |
| D-005 | What are the student lifecycle states and allowed transitions? | Drives transfers, withdrawals and re-admissions | Define state machine with institution |
| D-006 | What grading model is required? | Marks, grades, GPA/CGPA and transcripts differ | Configurable grade scale after institution confirmation |
| D-007 | What attendance statuses and eligibility threshold apply? | Impacts reports and exam eligibility | Configurable; no hard-coded threshold |
| D-008 | What fee rules apply? | Installments, taxes, concessions, refunds and currencies vary | Confirm jurisdiction and institution policy |
| D-009 | Which payment gateway/bank providers are required? | Determines integration and reconciliation design | Provider-neutral adapter until selected |
| D-010 | Which notification channels are approved? | Consent, cost and provider requirements | In-app first; email/SMS after selection |
| D-011 | What document types and retention periods apply? | Privacy and storage design | Define a document policy before production |
| D-012 | Are parent accounts required, and how are guardians verified? | Controls access to minors'/students' records | Explicit verified relationship required |
| D-013 | Is payroll in scope? | Payroll has significant legal/accounting scope | Keep outside initial staff module |
| D-014 | Is LMS functionality required or should an external LMS be integrated? | Avoid duplicating a mature LMS | Decide after core academic module |
| D-015 | Which hosting environment is intended? | Determines secrets, storage, monitoring and deployment | Keep environment-neutral until selected |

## 3. Technical decisions to record

For each decision, record:
- ID and date.
- Context/problem.
- Options considered.
- Decision.
- Consequences/trade-offs.
- Owner/approver.
- Documents and modules affected.

Technical choices requiring confirmation:
- Flyway versus Liquibase.
- File storage provider.
- API authentication approach.
- OpenAPI tooling.
- Email/SMS providers.
- Payment gateway.
- Deployment platform and container strategy.
- Logging/metrics/monitoring stack.
- Whether a separate frontend/mobile client is planned.

### D-016 — Initial schema migration tool
- Status: Proposed; Flyway is implemented as the repository default pending project-owner review.
- Date: 2026-11-26
- Context: Student lifecycle work requires reproducible schema creation and controlled upgrades from existing MySQL installations.
- Options: Flyway or Liquibase.
- Decision: Use Flyway versioned SQL migrations. Fresh databases apply the initial schema migration; non-empty legacy databases baseline at version 1 and then apply later migrations. Hibernate validates the result without updating it.
- Rationale: SQL migrations are explicit and reviewed alongside application changes; the existing deployment uses MySQL and Spring Boot supports Flyway integration.
- Consequences: Existing databases must be backed up and inventoried before startup. The username constraint migration intentionally fails on blank or duplicate usernames. Rollback uses an approved forward migration or restoration of a verified backup, not deletion/editing of Flyway history.
- Owner: Project owner to confirm.
- Affected documents/modules: `pom.xml`, `src/main/resources/db/migration/`, `application.properties`, database migration guide.

### D-017 — Interim student route authorization
- Status: Interim implementation; institution-specific permission approval remains open.
- Date: 2026-11-26
- Context: Existing ADMIN and USER accounts had equivalent access to student data and mutations.
- Options: Deny all student routes pending a full permission model, or apply a narrow baseline to existing roles.
- Decision: Require authentication for student reads; permit student mutations and write forms only to ADMIN. Require authentication on all API routes and CSRF on session-authenticated state-changing requests.
- Rationale: Preserve existing read workflows while limiting student-record changes to the higher-privilege existing role.
- Consequences: USER is read-only. API clients must use the application session and CSRF token; select a dedicated API authentication strategy before serving third-party clients. This does not replace a full institution role/data-scope design.
- Owner: Project owner to confirm.
- Affected documents/modules: `SecurityConfig`, student controllers/templates, REST DTOs, security tests, README.

### D-018 — Initial institution and academic enrollment model
- Status: Approved by the project owner in conversation.
- Context: The first student-lifecycle increment needs a bounded academic catalog and enrollment model.
- Decision: Start with a college/university model using programs and academic periods (academic year/term). Do not model individual subjects in this increment. Allow at most one enrollment per student per academic period.
- Consequences: The database enforces unique `(student_id, academic_period_id)`. Programs and periods can be deactivated without deleting historical enrollments. School-specific concepts remain a future decision.
- Owner: Project owner.
- Affected documents/modules: V3 migration, `Program`, `AcademicPeriod`, `Enrollment`, catalog and enrollment workflows.

### D-019 — Initial lifecycle roles and profile/enrollment workflow
- Status: Approved by the project owner in conversation; supersedes the ADMIN-only student-write policy in D-017.
- Context: The first workflow needs delegated student record operations without granting access to catalog or account administration.
- Decision: ADMIN manages catalogs and accounts. ADMIN may create USER/REGISTRAR accounts and disable only non-ADMIN accounts. REGISTRAR may create/update student profiles and add enrollments; USER remains read-only. Create student profiles first, then add enrollments separately. Neither the account UI nor service may create or disable ADMIN accounts.
- Consequences: Student deletion and catalog/account management remain ADMIN-only. Student deletion is blocked while enrollment records exist. Database backup and target-schema verification remain prerequisites to applying V3.
- Owner: Project owner.
- Affected documents/modules: `SecurityConfig`, student/catalog/account/enrollment controllers and services, templates, tests, and current-state documentation.

### D-020 — Initial student-number generation
- Status: Core format and scope approved by the project owner; branch-code syntax is an initial implementation default.
- Date: 2026-11-29
- Context: Student profiles need a readable unique identifier that is assigned at profile creation without assuming a fixed institution department catalog.
- Options: Use the database key, assign an institution-wide manual number, or generate a number from admission year, a Registrar-entered branch code, and a counter.
- Decision: Generate `YYYY{branchCode}{sequence}` using the year from the admission date, a Registrar-entered branch code, and a counter that restarts for each year/branch pair. Use at least two sequence digits (`2026CS01`) and grow the number of digits as needed. Normalize branch codes to uppercase; the initial input rule is 2–8 alphanumeric characters.
- Rationale: The year and branch make the identifier useful to staff, while entering the branch code avoids locking the application to a university-specific department catalog. A scoped counter is straightforward to reason about and can be allocated transactionally.
- Consequences: The service, not the user, assigns the number. A database unique constraint protects assigned numbers, and the counter is incremented atomically with student creation/legacy assignment. Once assigned, both number and branch code remain unchanged on profile edits. Existing rows remain nullable after migration; ADMIN/REGISTRAR can assign a number by editing a legacy profile. REST creates require `branchCode`; updates to already-numbered profiles may omit it.
- Owner: Project owner (format, year source, branch source, and counter scope); implementation default (syntax, case normalization, minimum suffix width).
- Affected documents/modules: V4 migration, `Student`, `StudentServiceImpl`, `StudentNumberSequenceRepository`, student forms/list, REST DTOs, tests, and current-state documentation.

### D-021 — Atomic course transfer
- Status: Approved by the project owner in conversation.
- Date: 2026-12-02
- Context: A program transfer can affect the current Admission and several student/period enrollments; partial completion would leave inconsistent academic history.
- Decision: A transfer must include at least one explicitly selected destination academic period. Every selected period and its Program–period association must be active and belong to the active destination Program. Validate all conflicts before modifying records. In one transaction, withdraw the applicable source enrollments, create the selected destination enrollments, update the current Admission to the destination Program, and record transfer history. Any failure must roll back the entire transfer.
- Rationale: Prevents implicit period selection, invalid destination combinations, and partially applied transfers.
- Consequences: Do not start transfer writes until all selections and conflicts have passed validation. Keep the existing Program, period, and enrollment model; do not introduce a separate transfer framework.
- Owner: Project owner.
- Affected documents/modules: Part 4 of the student lifecycle plan, `CourseTransferService`, transfer controller/forms, Admission and Enrollment entities, V5 migration, and workflow verification.

### D-022 — Student completion is automatic-only and deferred
- Status: Approved by the project owner in conversation.
- Date: 2026-12-03
- Context: The built-in student status `COMPLETED` was seeded as an automatic transition even though no curriculum or academic-period completion criteria exist yet.
- Decision: Keep `COMPLETED` as a reserved built-in student status, but do not expose or allow `ACTIVE → COMPLETED` as a manual transition. Neither ADMIN nor REGISTRAR may manually mark a student completed or request that transition for approval. No manual-transition permission or reason policy applies at this stage. Enrollment `ACTIVE → COMPLETED` remains independently permitted. Student completion will be implemented automatically in a future phase after the curriculum and required academic-period foundation exists.
- Rationale: Student completion must reflect academic requirements, not an arbitrary status change; enrollment completion is a separate status.
- Consequences: Do not seed an executable student transition to `COMPLETED`; omit it from student lifecycle controls and reject attempts to set it through legacy status review. Retain the built-in status definition. Do not remove the enrollment completion transition.
- Owner: Project owner.
- Affected documents/modules: Part 4 plan, V5 student transition seed data, student lifecycle service and UI, enrollment transition rules, and future curriculum/academic-period completion work.

## 4. Decision status template

```markdown
### D-XXX — Decision title
- Status: Proposed / Approved / Rejected / Superseded
- Date:
- Context:
- Options:
- Decision:
- Rationale:
- Consequences:
- Owner:
- Affected documents/modules:
```

## 5. Assumptions to avoid

- Do not assume the project is specifically a school or a university.
- Do not assume a particular grading, promotion or attendance policy.
- Do not assume fee/tax rules or currency.
- Do not assume a payment provider or messaging provider.
- Do not assume biometric or GPS tracking is permitted.
- Do not assume multi-tenancy is needed.
- Do not assume payroll or full accounting is required.
- Do not introduce AI-related capabilities.
