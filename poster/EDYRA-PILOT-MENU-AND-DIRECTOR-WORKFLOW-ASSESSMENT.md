# EDYRA PILOT: Menu and Director Workflow Assessment

**Assessment date:** 2 November 2026  
**Audience:** School leadership, product owner, implementation team  
**Scope:** Published PILOT navigation, registered Vaadin routes, and representative views/workflows. This is a product
and operational assessment, not an end-to-end acceptance test.

## Executive decision

**PILOT is broad enough to start a controlled operational pilot for core school administration and coordination. It is
not yet enough to serve as a complete director’s operating system or a dependable strategy-and-marketing cockpit.**

The menu covers most major school domains: academic organization, student life, finance and resources, analysis,
communication, and settings. Several useful workflows are present, including calendar events, timetables, performance
panels, report generation, staff records, attendance, incident tracking, transport assignments, and canteen lists.

The gap is end-to-end decision support. Important journeys stop at data entry, a summary screen, or a basic CRUD
workflow. The published menu sometimes describes capabilities more fully than the implementation evidence supports. A
director can use PILOT to consult and maintain many operational records, but should not yet rely on it alone for
marketing return, academic intervention decisions, capacity investment, compliance assurance, or automated follow-up.

## Menu coverage and readiness

The application registry contains **36 navigation entries** across overview and six collapsible sections. The earlier
published navigation document omitted the registered **Recipient Groups** menu item; it has been added in the revised
navigation specification. Continue to keep the menu aligned with `EdyraPilotNavRegistry` and clearly distinguish
available, limited, and planned capabilities.

| Menu area                  | What the application currently supports                                                                                                                                                                                            | Director’s assessment                                                                                                                                                                                                                                                                                  |
|----------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Overview**               | Dashboard statistics/shortcuts and a substantive event calendar with day, week, and month views and event dialogs.                                                                                                                 | Good entry point and scheduling foundation. The dashboard does not evidence customizable widgets or threshold alerts.                                                                                                                                                                                  |
| **Academic organization**  | Student, parent, class, teacher, subject, timetable, room, and enrollment pages. Timetable management has meaningful version and lifecycle operations; many other screens are primarily reference-data/list/detail/edit workflows. | Useful for maintaining the school’s core records. Verify that class capacity, student history, teacher qualifications/availability, timetable conflict detection, and re-enrollment journeys work end to end before promising them.                                                                    |
| **School life**            | Attendance, discipline, operational health records, trips, class councils; transport assignments, location map and circuit-count summary; canteen overview, menus, reservations and billing entries.                               | Covers important daily work, but transport and canteen are limited operating records rather than complete services. The menu documentation correctly notes the absence of routing/fleet management, family menu distribution, balances, invoices, provider reconciliation, and accounting integration. |
| **Strategic management**   | Administration/configuration, resource inventory, budget, staff, and compliance screens.                                                                                                                                           | Valuable foundations for administration. Validate budget forecasting and allocation, personnel workload/training, resource lifecycle, compliance evidence, and remediation workflows; menu claims exceed what a route alone proves.                                                                    |
| **Analysis and decisions** | Reports with generation actions, performance overview/class/subject/trend panels, projects, and a KPI page.                                                                                                                        | Performance and reports offer meaningful analytical starting points. KPI configuration appears narrower than the menu’s promise of formulas, thresholds, alerts, and dashboard widgets; project screens should be assessed for ownership, milestones, budget, and benefits tracking.                   |
| **Communication**          | Messages, recipient groups, and surveys.                                                                                                                                                                                           | Supports authoring/configuration. Delivery channels, scheduling, recipient consent, delivery/read tracking, reminders, survey response analysis, and anonymization need confirmation or development.                                                                                                   |
| **Settings and profile**   | Settings panels for notifications, security, integrations and reporting preferences; profile route.                                                                                                                                | Configuration fields do not prove external systems are connected or monitored. Integration health, role administration, delegation and auditability need operational validation.                                                                                                                       |

**Important interpretation:** route and UI presence is evidence of a screen, not proof of complete workflow, production
integration, security configuration, or successful end-to-end operation. Pilot acceptance should validate each
high-value path with the actual roles and data used by the school.

## Is it enough for the director to work?

### Adequate for a limited pilot

With role access and data quality verified, a director or delegated administrator can use PILOT to:

- Maintain core student, class, teacher, parent, subject, room, enrollment, and staff records.
- Review operational dashboard statistics and navigate to performance, budget, staff, classes, and messages.
- Plan institutional events, meetings, trips, and class councils.
- Review performance views by overview, class, subject, and trend where the underlying data is available.
- Manage timetable versions, attendance records, incidents, operational health records, transport assignments, and
  canteen records.
- Create reports and maintain projects, compliance records, communications, recipient groups, and surveys.

### Not yet sufficient for full institutional leadership

The director still needs dependable end-to-end support for:

- **A daily exception-and-action routine:** a trustworthy list of urgent absences/incidents, overdue actions, owners,
  deadlines, and resolution status.
- **Marketing and admissions decisions:** prospect source, campaign, funnel stages, visit/application/offer/confirmation
  outcomes, acquisition costs, and attribution.
- **Academic improvement decisions:** validated longitudinal results, cohort comparisons, agreed benchmarks,
  intervention ownership, and follow-up outcomes.
- **Capacity and investment decisions:** scheduled room/seat capacity, staffing demand, utilization, forecast
  enrollment, and financial scenarios.
- **Financial control:** period-consistent budget, actual/committed spend, forecast, cash collection/arrears, and cost
  per student where cost allocation is supportable.
- **Assurance:** regulatory obligations, evidence, audit history, retention, access controls, and traceable remediation.
- **Reliable communication:** delivery status, acknowledgements, retry/escalation, and survey results converted into
  owned improvement actions.

Accordingly, PILOT is **suitable as an operational record and coordination pilot, subject to acceptance testing; it is
not yet a single source of truth for strategic decisions**.

## Recommended director and user scenarios

| Priority | Scenario                                   | Desired workflow and outcome                                                                                                                                                                                                                                                  |
|----------|--------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **P1**   | **Morning leadership brief**               | Show school-day attendance exceptions, unresolved incidents, urgent deadlines, calendar commitments, critical budget/resource alerts, data freshness, and an owner for each action. Let an authorized user open the underlying case and record follow-up.                     |
| **P1**   | **Weekly attendance and wellbeing review** | Identify repeated or escalating absence/late patterns and unresolved wellbeing/discipline follow-up by class and period; assign an authorized case owner; record contact and outcome. Keep sensitive details restricted and use aggregate views by default.                   |
| **P1**   | **Enrollment and capacity review**         | Track re-enrollment and new enrollment by level/class against approved capacity; show pending stages and waiting lists; flag classes that are near or over limits; record a decision and owner.                                                                               |
| **P2**   | **Admissions campaign review**             | Follow one comparable cohort from inquiry through visit, application, offer, confirmation, and payment. Compare channel/campaign volume, stage conversion, time-to-convert, cost per confirmed enrollment, and later retention—only after source and cost data are validated. |
| **P2**   | **Termly academic review**                 | Compare performance by class, subject, level, and academic period against the school’s approved baseline; surface meaningful changes and groups needing support; link the review to an intervention and measure the next-period result.                                       |
| **P2**   | **Annual budget and staffing decision**    | Compare approved budget, actual and committed spend, revenue collected, staffing/workload, and cost per student for the same fiscal/academic scope; model documented staffing, class-size, or investment scenarios before approval.                                           |
| **P2**   | **Timetable and facilities planning**      | Detect room/teacher/class conflicts; compare scheduled seat-hours with capacity; identify underused or constrained rooms; plan substitutions and changes with notifications to affected users.                                                                                |
| **P2**   | **Canteen and transport exception review** | Reconcile reservations with meals served and billing; identify allergy/eligibility exceptions under restricted access. For transport, compare assignments to route/vehicle capacity and unresolved safety incidents.                                                          |
| **P3**   | **Compliance and audit readiness**         | Maintain a calendar of obligations, accountable owners, evidence, due dates, access history, retention rules, and remediation. Produce a controlled audit pack with export logging.                                                                                           |
| **P3**   | **Family/staff feedback cycle**            | Create a survey, monitor response rates by permitted group, analyze results without exposing respondents unnecessarily, assign improvement actions, and report closure back to participants.                                                                                  |

## Development priorities

1. **Make existing capabilities trustworthy (first).** Reconcile each feature against the menu, mark planned versus
   available functions, establish role-based acceptance tests, and fix key process gaps. For the dashboard, expose
   reporting period and refresh time, clarify the enrollment ratio, scope budget measures consistently, and populate or
   remove the empty activity feed.
2. **Close the operational follow-up loop.** Add case/action owner, due date, status, notifications, and closure for
   attendance, incidents, and compliance. Provide a director’s “exceptions requiring attention” view rather than adding
   more static cards.
3. **Build the admissions data foundation.** Add prospect/inquiry identity, source/campaign, stage history, academic
   year/cohort, and consent rules. Add campaign expenditure only if cost-per-enrollment or ROI is a real decision
   requirement.
4. **Connect academic evidence to action.** Confirm the assessment/results source and academic-period model; then add
   longitudinal, class/subject, and cohort reporting with secure intervention tracking.
5. **Improve planning and integration.** Add capacity-based room and transport planning, validated workload and budget
   forecasts, real integration monitoring, and reconciliation queues.
6. **Add advanced convenience features after governance.** Consider configurable dashboards, automated reports, alerts,
   exports, and forecasts after data definitions, access controls, audit logs, and baseline history are in place.

Do not prioritize predictive analytics, cross-school benchmarking, or drag-and-drop customization ahead of these
foundations. They are attractive, but will not improve decisions if the underlying measures are incomplete or
incomparable.

## Acceptance conditions for a director-ready pilot

- Every menu item is labelled as **available**, **limited**, or **planned**, and the navigation documentation matches
  the application registry.
- The school validates each key scenario using director, teacher, administrator, finance, and school-life roles as
  applicable.
- Every leadership KPI has an agreed definition, owner, source, period, refresh expectation, and explanation of
  limitations.
- Data access is least-privilege; student health, incident, and academic details are not exposed broadly; exports and
  sensitive access are auditable.
- Missing, stale, partial, or zero-valued data are distinguishable; failures do not appear as successful empty results.
- Workflows support an accountable next action—not only viewing a number or editing a record.
- Integration and notification behavior is tested with real providers before it is represented as operational.

## Final recommendation

Proceed with a **controlled pilot focused on core records, calendar, attendance, timetable, incident follow-up, and
report generation**. Do not market the full navigation as a complete “360°” director solution until the operational
action loop, admissions funnel, academic evidence, financial period consistency, permissions, and integrations have
passed acceptance testing.

### Materials reviewed

- `poster/03-EDYRA PILOT - Navigation.html`
- `poster/03-EDYRA PILOT - Cockpit stratégique.html`
- `03-edyra-pilot/04-pilot-starter-ui/src/main/java/eu/isygoit/ui/edyra/pilot/nav/EdyraPilotNavRegistry.java`
- `03-edyra-pilot/04-pilot-starter-ui/src/main/java/eu/isygoit/ui/edyra/pilot/nav/PilotSection.java`
- The PILOT UI route views under `03-edyra-pilot/04-pilot-starter-ui/src/main/java/eu/isygoit/ui/edyra/pilot/views`
