# EDYRA — Functional Specification

> **Status**: Version 1.0 — Pending stakeholder validation
> **Version**: 1.0
> **Scope**: 6 modules (VUE, STUDIO, PILOT, RADAR, SPARK, HUB) — 4 user profiles
> **Contents**: stakeholder needs, module specs, data model, roles &
> permissions, key user flows, non-functional requirements, HUB API surface,
> success metrics

---

## 1. Overview

EDYRA is a unified digital ecosystem connecting the four stakeholders of a
school — **Leadership**, **Teachers**, **Students**, and **Families** —
around shared, reliable data, enhanced with predictive analytics and
integration capabilities.

The architecture distinguishes between:

- **4 business applications** (VUE, STUDIO, PILOT, SPARK) — dedicated user
  experiences for each stakeholder.
- **2 strategic capabilities** (RADAR, HUB) — cross-cutting platforms that
  power the entire ecosystem.

All data (students, classes, grades, attendance, communications) flows
through a single shared database, eliminating duplicate entry and
conflicting information.

```
┌─────────────────────────────┐
│           EDYRA              │
│  Because every journey       │
│         matters.             │
└──────────────┬──────────────┘
               │
  ┌────────────┼────────────┬────────────┬────────────┐
  │            │             │            │            │
┌─▼──┐    ┌────▼────┐   ┌────▼───┐   ┌────▼────┐  ┌────▼────┐
│VUE │    │ STUDIO  │   │ PILOT  │   │  RADAR  │  │  SPARK  │
│Under│    │ Support │   │ Decide │   │Anticipate│ │  Act    │
│stand│    │         │   │        │   │          │ │         │
└─┬──┘    └────┬────┘   └───┬────┘   └────┬────┘  └────┬────┘
  │            │             │            │            │
  └────────────┴─────────────┼────────────┴────────────┘
                              │
                        ┌─────▼─────┐
                        │    HUB    │
                        │  Connect  │
                        └───────────┘
```

---

## 2. Stakeholders

| Stakeholder       | Primary role           | Key verb                | Main module(s) |
|-------------------|------------------------|-------------------------|----------------|
| **Leadership**    | Steer the school       | *Decide / Anticipate*   | PILOT, RADAR   |
| **Teachers**      | Teach, assess, support | *Support*               | STUDIO         |
| **Students**      | Track their schooling  | *Progress / Understand* | VUE            |
| **Families**      | Support their child    | *Understand / Follow*   | VUE            |
| **IT / Partners** | Integrate and connect  | *Connect*               | HUB            |

All stakeholders can also use **EDYRA SPARK** (lightweight mobile version)
alongside their primary module.

### 2.1 Leadership

- **Who**: Head of school, deputy heads, administrative office, student
  life staff
- **Goal**: gain a global, reliable view to make decisions and anticipate
  risks
- **Current pain point**: data scattered across multiple tools, lack of
  real-time visibility, no predictive analysis

### 2.2 Teachers

- **Who**: Teachers, homeroom teachers
- **Goal**: spend less time on administrative tasks, more on teaching and
  personalized support
- **Current pain point**: tedious grade entry, poorly supported competency
  tracking, fragmented tools

### 2.3 Students

- **Who**: Students of all levels
- **Goal**: track their progress, understand their results, and plan ahead
- **Current pain point**: limited and delayed access to their own
  information, lack of visibility into their academic journey

### 2.4 Families

- **Who**: Parents / legal guardians
- **Goal**: stay informed and communicate easily with the school
- **Current pain point**: scattered information (paper, email, phone
  calls), slow responsiveness, feeling "out of the loop"

---

## 3. Modules — Detailed descriptions

### 3.1 EDYRA VUE — *Understand*

**Stakeholder(s)**: Students, Families (parents)
**Promise verb**: **Understand**
**Type**: Application

**Module objective**: Provide full transparency into the academic journey,
giving students and their families a clear, up-to-date view of schooling.

#### Key features

| Feature                        | Description                                           | Priority |
|--------------------------------|-------------------------------------------------------|----------|
| Grade consultation             | Detailed view by subject, with averages and comments  | Must     |
| Periodic report cards          | Consolidated, printable version per term/semester     | Must     |
| Absence and tardiness tracking | History and justifications                            | Must     |
| Shared calendar                | Timetable, homework, upcoming events                  | Must     |
| Secure messaging               | Direct communication with teachers and administration | Should   |
| Notifications                  | Alerts on new grades, absences, messages              | Should   |
| Electronic signature           | Document validation (permission slips, notes)         | Could    |

#### Business rules

- Students see only their own data. Parents see the data of their
  child(ren).
- Viewing rights can be restricted by grade level (e.g., a primary school
  student does not see the same level of detail as a high schooler).
- Communications are logged and archived.

---

### 3.2 EDYRA STUDIO — *Support*

**Stakeholder(s)**: Teachers
**Promise verb**: **Support**
**Type**: Application

**Module objective**: Provide a daily workspace that reduces administrative
load and lets teachers focus on what matters most: helping students grow.

#### Key features

| Feature                     | Description                                              | Priority |
|-----------------------------|----------------------------------------------------------|----------|
| Gradebook                   | Fast entry, automatic average and statistics calculation | Must     |
| Competency-based assessment | Customizable grids and skill-tracking                    | Must     |
| Lesson management           | Creation and publication of lesson content (class log)   | Must     |
| Individual comments         | Personalized per-student comment entry                   | Must     |
| Attendance taking           | Mark absences and tardiness (classroom mode)             | Must     |
| Guided messaging            | Communication with families via the VUE module           | Should   |
| Progress tracking           | Summary view by student or class                         | Should   |

#### Business rules

- Competency grids are configurable by school and by subject.
- Attendance can be taken offline (deferred synchronization).
- Comments can be published immediately or saved as drafts.

---

### 3.3 EDYRA PILOT — *Decide*

**Stakeholder(s)**: Leadership (head of school, deputy heads, student life
staff)
**Promise verb**: **Decide**
**Type**: Application

**Module objective**: Provide a 360° strategic cockpit to run the school,
with reliable data and integrated management tools.

#### Key features

| Feature             | Description                                                     | Priority |
|---------------------|-----------------------------------------------------------------|----------|
| Dashboards          | Customizable overview (enrollment, results, absenteeism)        | Must     |
| Class management    | Creation, modification, student assignment                      | Must     |
| Resource management | Rooms, timetables, staff                                        | Must     |
| Exportable reports  | PDF / Excel generation per indicator                            | Must     |
| Automatic alerts    | Configurable thresholds (absenteeism, dropout risk, data entry) | Should   |
| Rights management   | Role and permission assignment                                  | Should   |
| Period comparison   | Trend analysis (Y-1 / Y)                                        | Could    |

#### Business rules

- Dashboards are configurable by profile (e.g., administrative staff do
  not see the same data as the head of school).
- Alerts are sent by email and/or within the module.

---

### 3.4 EDYRA RADAR — *Anticipate*

**Stakeholder(s)**: Leadership, Management, teaching staff (read-only)
**Promise verb**: **Anticipate**
**Type**: Capability (platform)

**Module objective**: Turn school data into a lever for anticipation.
Detect early warning signs (dropout risk, repeated absences, declining
results) before they become critical.

#### Key features

| Feature             | Description                                      | Priority                |
|---------------------|--------------------------------------------------|-------------------------|
| Predictive analysis | Statistical models to identify at-risk students  | Should (V1) / Must (V2) |
| Dropout detection   | Algorithms based on grades, absences, behavior   | Should                  |
| Advanced dashboards | Interactive trend visualizations                 | Must                    |
| Results trends      | Tracking over time by class, subject, or student | Must                    |
| Smart alerts        | Automatic recommendations to leadership          | Should                  |
| Absence analysis    | Correlation with results and pattern detection   | Should                  |

#### Business rules

- RADAR is a capability that draws on data from PILOT, STUDIO, and VUE.
- In V1, RADAR provides advanced reporting. In V2, it will integrate
  AI-based predictive models.
- Alerts are configured by leadership (thresholds, recipients).

---

### 3.5 EDYRA SPARK — *Act*

**Stakeholder(s)**: All (Leadership, Teachers, Students, Families)
**Promise verb**: **Act**
**Type**: Application (mobile / PWA)

**Module objective**: Provide fast mobile access to essential information,
with contextual actions to act at the right moment.

#### Key features

| Feature               | Description                                      | Priority |
|-----------------------|--------------------------------------------------|----------|
| Lightweight interface | Fast loading, intuitive navigation               | Must     |
| Push notifications    | Real-time alerts on key events                   | Must     |
| Daily summary         | Condensed, personalized view ("today at school") | Must     |
| Quick validation      | Absences, tardiness, signatures in one tap       | Should   |
| Offline access        | View last synchronized data                      | Could    |
| Quick replies         | Fast responses to communications                 | Could    |

#### Business rules

- SPARK is a responsive / PWA version, accessible from any mobile browser.
- Features adapt to the user's profile (e.g., a teacher validates
  absences, a parent receives notifications).
- Notifications are configurable by the user.

---

### 3.6 EDYRA HUB — *Connect*

**Stakeholder(s)**: IT department, Partners, Technical administrators
**Promise verb**: **Connect**
**Type**: Capability (integration platform)

**Module objective**: Connect EDYRA to the school's existing ecosystem
(digital workspace/ENT, accounting software, academic messaging, etc.) via
APIs and standard connectors.

#### Key features

| Feature             | Description                                                    | Priority |
|---------------------|----------------------------------------------------------------|----------|
| REST API            | Documented endpoints for all entities (students, grades, etc.) | Must     |
| SSO authentication  | SAML, OAuth2, CAS for integration with existing systems        | Must     |
| Standard connectors | Digital workspace (ENT), accounting software, payment tools    | Should   |
| Webhooks            | Real-time notifications to third-party systems                 | Should   |
| Import / Export     | CSV/Excel flows for one-off migrations                         | Should   |
| Audit log           | Traceability of API calls and data exchanges                   | Could    |

#### Business rules

- The API is secured via access keys and JWT tokens.
- Each school can activate the connectors it needs.
- Exchanged data is encrypted in transit (TLS) and at rest.

---

## 4. Stakeholder × module matrix

| Module     | Leadership  | Teachers    | Students  | Families  | IT        |
|------------|-------------|-------------|-----------|-----------|-----------|
| **VUE**    | —           | ○ Messaging | ● Primary | ● Primary | —         |
| **STUDIO** | ○ Oversight | ● Primary   | —         | —         | —         |
| **PILOT**  | ● Primary   | —           | —         | —         | —         |
| **RADAR**  | ● Primary   | ○ Read-only | —         | —         | —         |
| **SPARK**  | ●           | ●           | ●         | ●         | —         |
| **HUB**    | —           | —           | —         | —         | ● Primary |

`●` full access / primary use — `○` partial or secondary access — `—` not applicable

---

## 5. Recommended launch sequence

| Phase       | Module         | Rationale                                                                     |
|-------------|----------------|-------------------------------------------------------------------------------|
| **Phase 1** | PILOT + STUDIO | Core management layer and essential tool for teachers. Data foundation.       |
| **Phase 2** | VUE            | Adds transparency and builds platform value for families and students.        |
| **Phase 3** | SPARK          | Mobile for all, boosts engagement and daily usage.                            |
| **Phase 4** | HUB            | Opens up to existing systems, essential for already-equipped schools.         |
| **Phase 5** | RADAR          | Strategic added value, competitive differentiation. Builds on collected data. |

---

## 6. Data model (conceptual)

This section defines the core entities shared across modules. It is
deliberately conceptual (not a physical schema) — field-level detail
belongs in the technical specification for the development team.

### 6.1 Core entities

| Entity             | Description                                               | Owned/produced by |
|--------------------|-----------------------------------------------------------|-------------------|
| `School`           | A single establishment (tenant root)                      | PILOT             |
| `AcademicYear`     | A school year, with terms/semesters                       | PILOT             |
| `Class`            | A group of students for a given year                      | PILOT             |
| `Student`          | A learner, linked to one or more `Family` accounts        | PILOT (creation)  |
| `Family`           | A parent/guardian account, linked to 1+ `Student`         | PILOT (creation)  |
| `Teacher`          | A staff member with teaching assignments                  | PILOT (creation)  |
| `Subject`          | A taught discipline (e.g., Math, History)                 | PILOT             |
| `Assignment`       | Link between a `Teacher`, a `Subject`, and a `Class`      | PILOT             |
| `Grade`            | A score entry for a `Student` in a `Subject`              | STUDIO            |
| `Competency`       | A skill within a competency-based grid                    | STUDIO            |
| `CompetencyResult` | A student's evaluation against a `Competency`             | STUDIO            |
| `Attendance`       | An absence/tardiness record for a `Student`               | STUDIO            |
| `LessonEntry`      | A class-log entry (content covered, homework)             | STUDIO            |
| `Comment`          | A teacher's appreciation on a student, period, or subject | STUDIO            |
| `Message`          | A communication thread between actors                     | VUE / STUDIO      |
| `Notification`     | A push/email alert triggered by an event                  | SPARK             |
| `AlertRule`        | A configurable threshold owned by leadership              | PILOT / RADAR     |
| `RiskScore`        | A computed prediction for a `Student`                     | RADAR             |
| `Connector`        | A configured third-party integration                      | HUB               |
| `AuditLogEntry`    | A record of an API call or sensitive action               | HUB               |

### 6.2 Key relationships

- A `School` has many `AcademicYear`, `Class`, `Student`, `Teacher`, `Family`.
- A `Student` belongs to one `Class` per `AcademicYear` and is linked to
  1..n `Family` accounts (co-parenting, guardianship).
- A `Grade` and `CompetencyResult` always reference a `Student`, a
  `Subject`, and an `AcademicYear`/term — never a bare score with no
  context.
- `RiskScore` is derived (read-only from the user's perspective): it is
  computed by RADAR from `Grade`, `Attendance`, and `CompetencyResult`
  history and must never be manually overridden, only annotated.
- `AuditLogEntry` is append-only and referenced by `Connector` and by any
  sensitive action across modules (grade changes, rights changes).

### 6.3 Open modeling questions

- [ ] How are split/blended families (two `Family` accounts, shared
  custody) represented — equal rights by default, or configurable?
- [ ] Can a `Student` belong to more than one `Class` at once (e.g.,
  option groups, language sets) or only one homeroom `Class` with
  secondary `Assignment` groupings?
- [ ] Is grading scale (e.g., /20, /100, letter grades) a per-`School`
  setting or per-`Subject`?

---

## 7. Roles & permissions

Expands the summary matrix in Section 4 into concrete access rules, to
seed the technical RBAC design.

| Role                 | Scope                           | Read                                                      | Write                                             | Notes                                                 |
|----------------------|---------------------------------|-----------------------------------------------------------|---------------------------------------------------|-------------------------------------------------------|
| Head of school       | Whole school                    | All entities                                              | `Class`, `AlertRule`, rights, `Connector`         | Full administrative rights                            |
| Deputy head          | Whole school or delegated scope | Most entities                                             | Delegated subset                                  | Configurable delegation                               |
| Administrative staff | Whole school                    | `Student`, `Family`, `Attendance`                         | `Attendance`, admin documents                     | No grade visibility by default                        |
| Teacher              | Own `Assignment`s only          | `Student` (own classes), `Grade`, `Attendance`, `Comment` | `Grade`, `Attendance`, `Comment`, `LessonEntry`   | Cannot see other teachers' comments unless configured |
| Homeroom teacher     | Own `Class`                     | Full class-level view                                     | Same as Teacher + class-level `Comment` synthesis | —                                                     |
| Student              | Own record only                 | Own `Grade`, `Attendance`, `LessonEntry`                  | `Message` (send)                                  | Read-only on academic data                            |
| Family               | Linked `Student`(s) only        | Same as Student, for each linked child                    | `Message` (send), e-signature                     | Multiple children handled via account switcher        |
| IT / Partner         | `Connector`, `AuditLogEntry`    | Technical entities only                                   | `Connector` config                                | No access to student personal data by default         |

### 7.1 Cross-cutting rules

- All write actions on `Grade`, `Attendance`, and rights are logged in
  `AuditLogEntry`.
- Delegation (e.g., a deputy head granted a subset of PILOT rights) must
  be explicit, time-bound where possible, and itself audited.
- RADAR's `RiskScore` is visible to leadership by default; visibility to
  teachers is a configurable opt-in per school (data sensitivity).

---

## 8. Key user flows

High-level flows to be detailed into full user-flow diagrams during the
technical design phase.

### 8.1 Teacher enters grades (STUDIO)

1. Teacher selects `Class` + `Subject` + evaluation.
2. Gradebook loads the student roster with any existing draft entries.
3. Teacher enters scores (bulk entry or per-student).
4. System auto-calculates class average and flags outliers.
5. Teacher publishes (or saves as draft).
6. On publish, VUE and SPARK notifications are triggered for affected
   students/families.

### 8.2 Parent reviews a child's report card (VUE)

1. Parent logs in, selects child (if multiple).
2. Parent opens "Report cards" and selects term.
3. System renders consolidated view (grades, comments, attendance
   summary).
4. Parent can download/print or forward via secure link.

### 8.3 Leadership configures a dropout-risk alert (PILOT + RADAR)

1. Leadership opens `AlertRule` configuration in PILOT.
2. Selects trigger source (RADAR risk score, attendance threshold, grade
   drop).
3. Sets threshold and recipient(s).
4. RADAR evaluates the rule continuously against new data.
5. On breach, a `Notification` is generated and an `AuditLogEntry` is
   written.

### 8.4 IT connects the school's ENT via SSO (HUB)

1. IT admin opens HUB connector catalog.
2. Selects SSO protocol (SAML/OAuth2/CAS) and enters IdP metadata.
3. HUB validates the connection (test handshake).
4. IT maps external user attributes to EDYRA roles.
5. Connector goes live; all subsequent logins are audited via
   `AuditLogEntry`.

---

## 9. Non-functional requirements

| Category                 | Requirement                                                                                            |
|--------------------------|--------------------------------------------------------------------------------------------------------|
| **Availability**         | Target 99.5% uptime during school hours; scheduled maintenance outside school hours                    |
| **Performance**          | Dashboard and gradebook views load in < 2s for a class of up to 40 students                            |
| **Data residency**       | Student data hosted within the required jurisdiction (school/region dependent)                         |
| **Security**             | TLS in transit, encryption at rest for personal data, RBAC enforced at API level                       |
| **Privacy / compliance** | GDPR-aligned (or local equivalent) handling of minors' data; parental consent workflows where required |
| **Auditability**         | All grade, attendance, and rights changes traceable to a user and timestamp                            |
| **Offline support**      | STUDIO attendance-taking and SPARK consultation must degrade gracefully offline                        |
| **Localization**         | UI and generated documents (report cards) support multi-language schools                               |
| **Accessibility**        | VUE and SPARK meet WCAG 2.1 AA for family/student-facing screens                                       |

---

## 10. HUB — API surface (indicative)

Not a full API spec — a starting inventory to seed the technical design.

| Resource      | Operations                                | Consumers                                |
|---------------|-------------------------------------------|------------------------------------------|
| `/students`   | GET, GET by id                            | ENT, external reporting tools            |
| `/classes`    | GET                                       | ENT                                      |
| `/grades`     | GET, POST (via authorized connector only) | Grade-export tools                       |
| `/attendance` | GET, POST                                 | Accounting (subsidized meals, etc.), ENT |
| `/auth/sso`   | SAML/OAuth2/CAS endpoints                 | Academic identity providers              |
| `/webhooks`   | Subscribe/unsubscribe                     | Third-party notification consumers       |
| `/audit-log`  | GET (admin only)                          | Internal compliance tooling              |

All write operations require a scoped API key/JWT tied to a specific
`Connector`, never a shared credential.

---

## 11. Success metrics (indicative)

| Module | Metric                                               | Target signal              |
|--------|------------------------------------------------------|----------------------------|
| VUE    | Weekly active families                               | Adoption / perceived value |
| STUDIO | Time to complete grade entry for a class             | Reduced admin burden       |
| PILOT  | Time-to-decision on flagged issues                   | Faster leadership response |
| RADAR  | Early-warning lead time before a known dropout event | Predictive value           |
| SPARK  | % of actions completed via mobile vs. desktop        | Mobile engagement          |
| HUB    | Number of active connectors per school               | Ecosystem openness         |

---

## 12. Next steps

- [ ] Validate scope and priorities with future users (profile-based workshops)
- [ ] Resolve open data-modeling questions (Section 6.3)
- [ ] Validate the roles & permissions matrix with a security/compliance review
- [ ] Turn Section 8 flows into full user-flow diagrams (per module)
- [ ] Define priority connectors for HUB (ENT, accounting, etc.)
- [ ] Model the physical database schema and validation rules
- [ ] Write technical specifications (API, models, services) for the development team (Spring Boot + Vaadin)