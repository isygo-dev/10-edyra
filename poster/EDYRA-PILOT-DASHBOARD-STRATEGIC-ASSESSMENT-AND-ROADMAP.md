# EDYRA PILOT Dashboard: Strategic Assessment and Development Roadmap

**Assessment date:** 2 November 2026  
**Audience:** School leadership, product owner, implementation team  
**Assessment basis:** EDYRA PILOT strategic cockpit specification and the currently available Vaadin dashboard and
JPA-backed statistics flow.

## Executive assessment

The current dashboard is a credible first operational overview, but it is **not yet sufficient as a strategic decision
cockpit or as a marketing-performance tool**. It gives leaders a useful snapshot of population, attendance, enrollment
status, finance, basic resources, projects, and geographic distribution. The responsive layout and concurrent loading of
dashboard sections are good foundations.

The key limitation is not chart design; it is decision-grade data. Several measures lack a consistent period, target,
owner, or visible freshness indicator. Some labels can imply more than the underlying records establish. Several
capabilities in the specification—academic outcomes, cohort retention, marketing attribution, forecasting, configurable
dashboards, alerts, and automated reports—are explicitly future objectives, not functions that should be presumed
available today.

**Recommendation:** retain the current dashboard as a V1 operational view, correct the metric definitions and period
presentation before relying on it for executive decisions, then build admissions/marketing and academic-outcome
capabilities only after the necessary source data and governance are in place.

## What the current view supports

| Area                  | Available view                                                                                                      | Management value                                                                                        |
|-----------------------|---------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------|
| Executive overview    | Student, teacher and class counts; 30-day student attendance; pending enrollment statuses; active incidents         | Basic scale and a short-term attendance/attention snapshot                                              |
| Enrollment            | Status distribution, enrollment confirmation ratio, comparison with the matching prior-year period, counts by level | Enrollment mix and a limited year-over-year signal                                                      |
| Academic operations   | Subjects, active timetables, rooms and active enrollments                                                           | Operational inventory, not learning effectiveness                                                       |
| Finance and resources | Revenue and prior-year comparison; budget totals and annual planned-versus-actual trend; staff headcount            | A starting point for financial and staffing review                                                      |
| Operations            | Room status-based occupancy proxy, active projects and average project progress; activity panel                     | Basic operational status, with important data gaps                                                      |
| Geography             | Student, teacher and staff distribution by location                                                                 | Describes the current population footprint; does not yet measure local demand or campaign effectiveness |

This coverage aligns with a subset of the specification’s “pilotage” and resource-management aims. It does not satisfy
the wider target-state list on its own.

## Gaps and management risks

| Priority   | Gap                                                                                                                                                                                                                                                                                    | Why it matters                                                                                                                              | Recommended treatment                                                                                                                                                                                             |
|------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **High**   | **Time windows are inconsistent and not clearly selectable.** Enrollment and revenue default to year-to-date; attendance uses a rolling 30 days; headcounts are current snapshots; budget totals aggregate across budget years. The dashboard does not expose a common period control. | Leaders may compare values that do not refer to the same period or budget year.                                                             | Add a shared period selector where meaningful, show the selected period and “as of” time on every section, and separate snapshot metrics from period metrics. Scope budget execution to the selected fiscal year. |
| **High**   | **Enrollment “conversion” is not a full admissions funnel.** The current ratio is confirmed/partially-paid/paid enrollment records divided by enrollment records in the period. There is no prospect or inquiry stage in this calculation.                                             | Calling it marketing conversion could lead to false conclusions about campaign performance.                                                 | Label it “enrollment confirmation ratio” until prospect-stage records and attribution are available.                                                                                                              |
| **High**   | **Recent activity is not populated.** The operations service currently returns an empty activity list.                                                                                                                                                                                 | The screen suggests operational monitoring, but users cannot see whether there are actions requiring follow-up.                             | Connect a permitted activity source with clear event definitions, or remove the panel until the feed is implemented.                                                                                              |
| **High**   | **Room occupancy is a status proxy.** It is calculated from rooms marked occupied versus available, not seat capacity, scheduled hours, or timetable utilization.                                                                                                                      | It cannot support reliable space-planning or investment decisions.                                                                          | Keep the label explicitly qualified, and plan a capacity-and-schedule-based utilization measure.                                                                                                                  |
| **High**   | **No learning-outcome or retention measures.** Current academic cards are counts; the reviewed model does not provide a complete assessment-results or cohort-retention basis for these KPIs.                                                                                          | Leaders cannot evaluate progress, identify outcome gaps, or assess persistence from this dashboard.                                         | Define academic-period and cohort data requirements before adding success, progress, or retention indicators.                                                                                                     |
| **High**   | **No marketing attribution or acquisition-cost data.** There is no complete prospect-to-enrollment funnel, campaign/source attribution, or campaign-cost basis.                                                                                                                        | The geographic map describes existing community distribution, not which channels attract or convert families or whether spend is effective. | Add a governed admissions/campaign data model and event capture before reporting channel ROI or cost per acquisition.                                                                                             |
| **Medium** | **Targets, thresholds, owners, and data freshness are not prominent.** Current values are mostly presented without an agreed target or accountable owner.                                                                                                                              | A value alone does not tell the director whether intervention is needed or who should act.                                                  | Add an approved KPI catalogue, target/threshold, owner, source, refresh schedule, and explanatory tooltip for each published measure.                                                                             |
| **Medium** | **Staff workload is not visible in the dashboard.** Workload data is available in the statistics flow but the current resources view displays headcount only.                                                                                                                          | Staffing decisions cannot be informed by workload balance or capacity.                                                                      | Validate the workload calculation and show it by department or role, with suitable access controls.                                                                                                               |
| **Medium** | **Exports, configurable views, alerting, projections, and automated reports are not present.** The specification describes these as objectives or future capabilities.                                                                                                                 | Users may assume promised functions exist when they do not.                                                                                 | Treat these as separate roadmap items, gated by KPI quality, authorization, auditability, and historical data.                                                                                                    |

## Recommended KPI definitions

Publish a KPI only after its definition, population, owner, source, period, exclusions, refresh schedule, and
limitations are agreed.

| KPI                           | Proposed definition                                                                                                  | Important qualification                                                                                                    |
|-------------------------------|----------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------|
| Student attendance rate       | Present or late eligible attendance records ÷ all non-excused eligible attendance records for the selected period    | Show the date window; provide trend and breakdowns only when source coverage is reliable.                                  |
| Enrollment confirmation ratio | Confirmed, partially paid, or paid enrollment records ÷ all enrollment records registered in the same period         | This is not lead-to-enrollment conversion and should not be used to rank marketing channels.                               |
| Funnel conversion by stage    | Unique prospects reaching the next stage ÷ unique prospects entering the prior stage in the same cohort              | Requires stage history, stable prospect identity, and a defined attribution rule.                                          |
| Year-over-year revenue change | (Revenue in selected period − revenue in the matching prior-year period) ÷ prior-year revenue                        | Show “not available” when the comparison baseline is zero; state whether revenue means invoiced, collected, or recognized. |
| Budget execution              | Actual spend ÷ approved budget for the same fiscal year and scope                                                    | Do not compare an all-years total with a current-period revenue figure.                                                    |
| Room utilization              | Scheduled room-hours or occupied seat-hours ÷ available room-hours or seat-hours                                     | Requires capacity and timetable data; until then, report room-status occupancy as a proxy only.                            |
| Cohort retention              | Eligible members of an entering cohort still enrolled at a defined follow-up point ÷ eligible members of that cohort | Requires cohort entry and status history, with exclusions approved by the institution.                                     |
| Cost per confirmed enrollment | Attributable campaign spend ÷ confirmed enrollments attributed under an agreed window and rule                       | Requires validated spend, source attribution, and protection against double counting.                                      |

## Professional development plan

The following is a proposed 12-week sequence. Workstreams can overlap only after their data and privacy dependencies are
satisfied; the product owner should approve exact staffing and dates.

| Phase                                                      |      Timing | Work and deliverables                                                                                                                                                                                                                                           | Exit criteria                                                                                                                                                                                              |
|------------------------------------------------------------|------------:|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **0. Agree the measurement contract**                      |   Weeks 1–2 | Create a KPI catalogue; name a business owner and data steward per metric; classify each measure as snapshot, period, cohort, or forecast; agree attendance, enrollment, finance, and occupancy definitions; establish source and freshness expectations.       | Leadership approves definitions, scope, and known limitations; the dashboard labels any proxy or unavailable value clearly.                                                                                |
| **1. Make V1 decision-safe**                               |   Weeks 2–4 | Add visible period and “data as of” information; align period scopes; scope budget execution to a fiscal year; rename the enrollment ratio; populate or remove the empty activity panel; add per-section error/empty states; verify tenant and role boundaries. | KPI totals reconcile to agreed source records for representative periods; no proxy is presented as a measured outcome; failed or missing data is not displayed as zero.                                    |
| **2. Build admissions and marketing measurement**          |   Weeks 4–8 | Define and implement prospect/inquiry stages and history; capture source, campaign, key dates, and consent/communication preferences; connect campaign expenditure if ROI is required; build funnel and cohort reporting by level, source, and period.          | A pilot cohort has complete enough source and stage data for an approved funnel; duplicate attribution and incomplete records are visible; cost metrics are withheld until spend attribution is validated. |
| **3. Add academic and persistence insight**                |  Weeks 6–10 | Agree assessment and academic-period models; link results to class, subject, and student with appropriate access; define attendance follow-up and retention cohorts; add aggregate trends and carefully governed intervention lists.                            | Academic definitions are approved by pedagogical leadership; results reconcile to source registers; sensitive student-level details are limited to authorized roles.                                       |
| **4. Strengthen capacity, finance, and action management** |  Weeks 8–11 | Model room capacity and scheduled availability; validate staff workload; provide comparable fiscal-year budget and cost-per-student measures where cost allocation is dependable; add action owner, due date, status, and closure for follow-up items.          | Capacity and cost denominators are documented; open actions have owners and due dates; leadership can trace a KPI signal to a permissible operational response.                                            |
| **5. Reporting, adoption, and target-state decisions**     | Weeks 10–12 | Add only approved exports, scheduled reports, threshold alerts, and role-specific views; audit sensitive exports; train directors and administrators; review adoption and data quality; decide whether forecasting or customization is justified.               | Users understand the KPI definitions and limitations; exports and alerts are permission-tested and auditable; forecasting is approved only if historical coverage and back-testing support it.             |

## Governance and acceptance controls

1. Establish one catalogue row per KPI: purpose, formula, numerator/denominator, exclusions, period, level of
   aggregation, source, owner, refresh target, and known limitations.
2. Display the reporting period, last successful refresh, and an unavailable/stale state for every data-backed panel.
3. Keep tenant isolation and role-based authorization in every aggregate and drill-down; avoid exposing individual
   student health, incident, or performance details in broad leadership views.
4. Reconcile results against source registers before release. Define acceptable tolerances with the institution rather
   than assuming a universal threshold.
5. Test zero, missing, stale, partial, and prior-period-baseline cases. Missing data must never look like a genuine
   zero.
6. Confirm accessibility, responsive layouts, localization, and keyboard navigation for charts, filters, and exports.
7. Baseline business outcomes before setting campaign, attendance, retention, or financial targets. Targets should be
   approved by the school and measured against comparable cohorts.

## Final recommendation

The dashboard is **adequate as a visually mature V1 snapshot of selected operational measures**, but **not yet adequate
for high-confidence strategic, academic, or marketing decisions**. Prioritize measurement definitions and period
consistency first, then build a real admissions funnel and academic-outcome foundation. Keep forecasting, cross-school
benchmarking, personalized dashboards, and automated reporting behind explicit data-quality, privacy, and governance
gates.

### Materials reviewed

- `poster/03-EDYRA PILOT - Cockpit stratégique.html`
-

`03-edyra-pilot/04-pilot-starter-ui/src/main/java/eu/isygoit/ui/edyra/pilot/views/dashboard/EdyraPilotStatisticsPanel.java`

- Dashboard overview, academic, enrollment, resource, and operations Vaadin components
- `03-edyra-pilot/03-pilot-starter-parent/src/main/java/eu/isygoit/service/DashboardStatsService.java`
- `03-edyra-pilot/03-pilot-starter-parent/src/main/java/eu/isygoit/controller/DashboardStatsController.java`
- Enrollment and budget repositories in `03-edyra-pilot/01-pilot-jpa`
