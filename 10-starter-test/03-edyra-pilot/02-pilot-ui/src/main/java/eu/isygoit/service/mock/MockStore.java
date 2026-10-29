package eu.isygoit.service.mock;

import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.*;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Single, shared, in-memory store for every mock service.
 * <p>
 * Seeded for a <b>French primary school</b>: ~200 students, 5 levels × 2 classes,
 * 23 teachers + 12 non-teaching staff, 100 families, four years of school history
 * (SY2023 → SY2027), budgets, enrollments, payments, timetables, events, KPIs,
 * compliance, audits, performances, and full file byte storage across every
 * file/image channel.
 * <p>
 * <b>Determinism (entity data).</b> Every non-calendar entity derives from
 * {@link #SEED_NOW}. Two runs of the {@code test} profile produce byte-identical
 * entity state.
 * <p>
 * <b>Calendar events (dynamic).</b> Calendar events are anchored to the
 * <em>current month</em> at application startup ({@link #TODAY}), spanning
 * {@code TODAY - 7} through {@code TODAY + 50}. This keeps the calendar UI
 * populated regardless of when the mock runs.
 * <p>
 * <b>Relations.</b> Every {@code *Ref} field and every code-based link is
 * populated and verified by {@link #resolveReferences()}.
 */
@Slf4j
@Getter
@Component
@Profile("test")
public class MockStore {

    /* ════════════════════════════════════════════════════════════════
     * Entity data anchor — deterministic across runs
     * ════════════════════════════════════════════════════════════════ */
    public static final LocalDate SEED_TODAY = LocalDate.of(2025, 11, 15);
    public static final LocalDateTime SEED_NOW = SEED_TODAY.atTime(10, 0);

    /* ════════════════════════════════════════════════════════════════
     * Calendar anchor — actual current month at startup (dynamic)
     * ════════════════════════════════════════════════════════════════ */
    public static final LocalDate TODAY = LocalDate.now();
    public static final LocalDate MONTH_START = TODAY.withDayOfMonth(1);
    public static final LocalDate MONTH_END = TODAY.withDayOfMonth(TODAY.lengthOfMonth());

    /* ════════════════════════════════════════════════════════════════
     * School year boundaries
     * ════════════════════════════════════════════════════════════════ */
    public static final LocalDate SY2023_START = LocalDate.of(2023, 9, 4);
    public static final LocalDate SY2023_END = LocalDate.of(2024, 7, 5);
    public static final LocalDate SY2024_START = LocalDate.of(2024, 9, 2);
    public static final LocalDate SY2024_END = LocalDate.of(2025, 7, 4);
    public static final LocalDate SY2025_START = LocalDate.of(2025, 9, 1);
    public static final LocalDate SY2025_END = LocalDate.of(2026, 7, 3);
    public static final LocalDate SY2026_START = LocalDate.of(2026, 9, 1);
    public static final LocalDate SY2026_END = LocalDate.of(2027, 7, 2);
    public static final LocalDate SY2027_START = LocalDate.of(2027, 9, 1);
    public static final LocalDate SY2027_END = LocalDate.of(2028, 7, 4);

    /* ════════════════════════════════════════════════════════════════
     * Configuration
     * ════════════════════════════════════════════════════════════════ */
    private static final int STUDENTS_PER_CLASS = 20;
    private static final int TOTAL_CLASSES = 10;
    private static final int TOTAL_STUDENTS = STUDENTS_PER_CLASS * TOTAL_CLASSES;
    private static final int TOTAL_FAMILIES = 100;
    private static final int TOTAL_PARENTS = TOTAL_FAMILIES * 2;

    private static final Random RNG = new Random(20251115L);

    private static final String[] FATHER_NAMES = {
            "Mohamed", "Ahmed", "Karim", "Hichem", "Ridha", "Slim", "Nabil", "Yassine",
            "Anis", "Sami", "Tarek", "Nizar", "Walid", "Bilel", "Hatem", "Mehdi",
            "Skander", "Amine", "Fares", "Adnen"
    };
    private static final String[] MOTHER_NAMES = {
            "Leila", "Samira", "Fatma", "Nadia", "Ines", "Amina", "Sonia", "Rym",
            "Wafa", "Salma", "Yosra", "Amel", "Hanen", "Emna", "Sabrine", "Nour",
            "Rania", "Khaoula", "Mariem", "Dorra"
    };
    private static final String[] BOY_NAMES = {
            "Youssef", "Omar", "Hedi", "Adam", "Rayan", "Ali", "Ilyes", "Aziz",
            "Malek", "Wassim", "Ayoub", "Bilel", "Khalil", "Yahya", "Zakaria",
            "Anis", "Samir", "Tarek", "Houssem", "Aymen"
    };
    private static final String[] GIRL_NAMES = {
            "Yasmine", "Sarra", "Ines", "Lina", "Maryem", "Aya", "Nour", "Ranim",
            "Eya", "Kenza", "Syrine", "Hiba", "Cyrine", "Farah", "Amira", "Rania",
            "Chaima", "Salma", "Lilia", "Sirine"
    };
    private static final String[] LAST_NAMES = {
            "Trabelsi", "Ben Salah", "Ben Amor", "Khelifi", "Gharbi", "Mansouri",
            "Ferchichi", "Hamdi", "Saidi", "Bouhlel", "Dridi", "Bouazizi",
            "Chaabane", "Jlassi", "Mejri", "Karoui", "Sassi", "Zouari", "Rekik", "Ayari"
    };
    private static final String[] CITIES = {
            "Bordeaux", "Mérignac", "Pessac", "Talence", "Bègles", "Le Bouscat"
    };
    private static final String[] OCCUPATIONS = {
            "Ingénieur", "Enseignant", "Infirmier", "Commerçant", "Fonctionnaire",
            "Artisan", "Cadre bancaire", "Développeur", "Médecin", "Technicien",
            "Consultant", "Chauffeur", "Cuisinier", "Comptable", "Avocat"
    };

    private static final String[] ACTIVE_CLASS_CODES = {
            "CP-A", "CP-B", "CE1-A", "CE1-B", "CE2-A", "CE2-B", "CM1-A", "CM1-B", "CM2-A", "CM2-B"
    };

    /* ════════════════════════════════════════════════════════════════
     * ID generators
     * ════════════════════════════════════════════════════════════════ */
    final AtomicLong institutionIdGen = new AtomicLong(1L);
    final AtomicLong institutionProfileIdGen = new AtomicLong(1L);
    final AtomicLong academicPeriodIdGen = new AtomicLong(1L);
    final AtomicLong schoolYearIdGen = new AtomicLong(1L);
    final AtomicLong schoolLevelIdGen = new AtomicLong(1L);
    final AtomicLong schoolSectionIdGen = new AtomicLong(1L);
    final AtomicLong schoolClassIdGen = new AtomicLong(1L);
    final AtomicLong parentIdGen = new AtomicLong(1L);
    final AtomicLong studentIdGen = new AtomicLong(1L);
    final AtomicLong studentParentLinkIdGen = new AtomicLong(1L);
    final AtomicLong staffIdGen = new AtomicLong(1L);
    final AtomicLong subjectIdGen = new AtomicLong(1L);
    final AtomicLong teacherIdGen = new AtomicLong(1L);
    final AtomicLong roomIdGen = new AtomicLong(1L);
    final AtomicLong resourceIdGen = new AtomicLong(1L);
    final AtomicLong budgetIdGen = new AtomicLong(1L);
    final AtomicLong lineItemIdGen = new AtomicLong(1L);
    final AtomicLong allocationIdGen = new AtomicLong(1L);
    final AtomicLong projectIdGen = new AtomicLong(1L);
    final AtomicLong milestoneIdGen = new AtomicLong(1L);
    final AtomicLong enrollmentIdGen = new AtomicLong(1L);
    final AtomicLong assignmentIdGen = new AtomicLong(1L);
    final AtomicLong paymentIdGen = new AtomicLong(1L);
    final AtomicLong messageIdGen = new AtomicLong(1L);
    final AtomicLong receiptIdGen = new AtomicLong(1L);
    final AtomicLong surveyIdGen = new AtomicLong(1L);
    final AtomicLong questionIdGen = new AtomicLong(1L);
    final AtomicLong answerIdGen = new AtomicLong(1L);
    final AtomicLong calendarEventIdGen = new AtomicLong(1L);
    final AtomicLong kpiIdGen = new AtomicLong(1L);
    final AtomicLong complianceIdGen = new AtomicLong(1L);
    final AtomicLong incidentIdGen = new AtomicLong(1L);
    final AtomicLong retentionPolicyIdGen = new AtomicLong(1L);
    final AtomicLong riskAssessmentIdGen = new AtomicLong(1L);
    final AtomicLong reportIdGen = new AtomicLong(1L);
    final AtomicLong regulationIdGen = new AtomicLong(1L);
    final AtomicLong settingsIdGen = new AtomicLong(1L);
    final AtomicLong fileIdGen = new AtomicLong(1L);
    final AtomicLong timetableIdGen = new AtomicLong(1L);
    final AtomicLong timetableSlotIdGen = new AtomicLong(1L);
    final AtomicLong auditLogIdGen = new AtomicLong(1L);
    final AtomicLong performanceIdGen = new AtomicLong(1L);
    final AtomicLong departmentIdGen = new AtomicLong(1L);
    final AtomicLong serviceIdGen = new AtomicLong(1L);

    /* ════════════════════════════════════════════════════════════════
     * Entity collections
     * ════════════════════════════════════════════════════════════════ */
    final List<InstitutionDto> institutions = new ArrayList<>();
    final Map<Long, InstitutionProfileDto> institutionProfiles = new LinkedHashMap<>();
    final List<AcademicPeriodDto> academicPeriods = new ArrayList<>();
    final List<SchoolYearDto> schoolYears = new ArrayList<>();
    final List<SchoolLevelDto> schoolLevels = new ArrayList<>();
    final List<SchoolSectionDto> schoolSections = new ArrayList<>();
    final List<SchoolClassDto> schoolClasses = new ArrayList<>();
    final List<ParentDto> parents = new ArrayList<>();
    final List<StudentDto> students = new ArrayList<>();
    final List<StudentParentLinkDto> studentParentLinks = new ArrayList<>();
    final List<StaffDto> staff = new ArrayList<>();
    final List<SubjectDto> subjects = new ArrayList<>();
    final List<TeacherDto> teachers = new ArrayList<>();
    final List<RoomDto> rooms = new ArrayList<>();
    final List<ResourceDto> resources = new ArrayList<>();
    final List<BudgetDto> budgets = new ArrayList<>();
    final List<BudgetLineItemDto> budgetLineItems = new ArrayList<>();
    final List<BudgetAllocationDto> budgetAllocations = new ArrayList<>();
    final List<ProjectDto> projects = new ArrayList<>();
    final List<MilestoneDto> milestones = new ArrayList<>();
    final List<EnrollmentDto> enrollments = new ArrayList<>();
    final List<AssignmentDto> assignments = new ArrayList<>();
    final List<PaymentDto> payments = new ArrayList<>();
    final List<MessageDto> messages = new ArrayList<>();
    final List<ReceiptDto> receipts = new ArrayList<>();
    final List<SurveyDto> surveys = new ArrayList<>();
    final List<SurveyQuestionDto> questions = new ArrayList<>();
    final List<SurveyQuestionSurveyQuestionAnswerDto> answers = new ArrayList<>();
    final List<CalendarEventDto> calendarEvents = new ArrayList<>();
    final List<KpiDto> kpis = new ArrayList<>();
    final List<ComplianceDto> compliances = new ArrayList<>();
    final List<IncidentDto> incidents = new ArrayList<>();
    final List<RetentionPolicyDto> retentionPolicies = new ArrayList<>();
    final List<RiskAssessmentDto> riskAssessments = new ArrayList<>();
    final List<ReportDto> reports = new ArrayList<>();
    final List<RegulationDto> regulations = new ArrayList<>();
    final List<SettingsDto> settings = new ArrayList<>();
    final List<TimetableDto> timetables = new ArrayList<>();
    final List<TimetableSlotDto> timetableSlots = new ArrayList<>();
    final List<AuditLogDto> auditLogs = new ArrayList<>();
    final List<PerformanceDto> performances = new ArrayList<>();
    final List<DepartmentDto> departments = new ArrayList<>();
    final List<ServiceDto> services = new ArrayList<>();

    /* ── File byte storages ─────────────────────────────────────────── */
    final Map<Long, Map<Long, byte[]>> institutionFiles = new HashMap<>();
    final Map<Long, byte[]> institutionSingleFile = new HashMap<>();
    final Map<Long, byte[]> institutionImage = new HashMap<>();
    final Map<Long, Map<Long, byte[]>> parentFiles = new HashMap<>();
    final Map<Long, byte[]> parentSingleFile = new HashMap<>();
    final Map<Long, byte[]> parentImage = new HashMap<>();
    final Map<Long, Map<Long, byte[]>> staffFiles = new HashMap<>();
    final Map<Long, byte[]> staffSingleFile = new HashMap<>();
    final Map<Long, byte[]> staffImage = new HashMap<>();
    final Map<Long, Map<Long, byte[]>> studentFiles = new HashMap<>();
    final Map<Long, byte[]> studentSingleFile = new HashMap<>();
    final Map<Long, byte[]> studentImage = new HashMap<>();
    final Map<Long, Map<Long, byte[]>> academicPeriodFiles = new HashMap<>();
    final Map<Long, Map<Long, byte[]>> schoolLevelFiles = new HashMap<>();
    final Map<Long, Map<Long, byte[]>> schoolYearFiles = new HashMap<>();
    final Map<Long, Map<Long, byte[]>> budgetFiles = new HashMap<>();
    final Map<Long, Map<Long, byte[]>> budgetLineFiles = new HashMap<>();
    final Map<Long, Map<Long, byte[]>> budgetAllocationFiles = new HashMap<>();
    /* ── Department / Service file storages ──────────────────────── */
    final Map<Long, Map<Long, byte[]>> departmentFiles = new HashMap<>();
    final Map<Long, byte[]> departmentSingleFile = new HashMap<>();
    final Map<Long, byte[]> departmentImage = new HashMap<>();
    final Map<Long, Map<Long, byte[]>> serviceFiles = new HashMap<>();
    final Map<Long, byte[]> serviceSingleFile = new HashMap<>();
    final Map<Long, byte[]> serviceImage = new HashMap<>();

    /* ── Calendar event files ──────────────────────────────────────── */
    final Map<Long, Map<Long, byte[]>> calendarEventFiles = new HashMap<>();

    final Map<Long, byte[]> academicPeriodSingleFile = new HashMap<>();
    final Map<Long, byte[]> academicPeriodImage = new HashMap<>();
    final Map<Long, byte[]> schoolLevelSingleFile = new HashMap<>();
    final Map<Long, byte[]> schoolLevelImage = new HashMap<>();
    final Map<Long, byte[]> schoolYearSingleFile = new HashMap<>();
    final Map<Long, byte[]> schoolYearImage = new HashMap<>();
    final Map<Long, byte[]> budgetSingleFile = new HashMap<>();
    final Map<Long, byte[]> budgetImage = new HashMap<>();
    final Map<Long, byte[]> budgetLineSingleFile = new HashMap<>();
    final Map<Long, byte[]> budgetLineImage = new HashMap<>();
    final Map<Long, byte[]> budgetAllocationSingleFile = new HashMap<>();
    final Map<Long, byte[]> budgetAllocationImage = new HashMap<>();

    /* ════════════════════════════════════════════════════════════════
     * Bootstrap
     * ════════════════════════════════════════════════════════════════ */


    private final java.util.Map<Integer, java.util.concurrent.atomic.AtomicLong> registrationSequences =
            new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Same rule as the backend: REG-year-sequence, one sequence per year, the year being the one of the
     * registration date (the current year when none is given).
     */
    public String nextRegistrationNumber(LocalDate registrationDate) {
        int year = (registrationDate != null ? registrationDate : LocalDate.now()).getYear();
        long sequence = registrationSequences
                .computeIfAbsent(year, y -> new java.util.concurrent.atomic.AtomicLong(0)).incrementAndGet();
        return "REG-" + year + "-" + String.format("%06d", sequence);
    }

    /**
     * Same rule as the backend: a student's registration number and enrollment date are those of its most
     * recently created enrollment (highest id), {@code null} when it has none.
     */
    public void refreshStudentDerived() {
        for (StudentDto student : students) {
            EnrollmentDto latest = enrollments.stream()
                    .filter(e -> java.util.Objects.equals(e.getStudent(), student.getCode()))
                    .max(java.util.Comparator.comparing(EnrollmentDto::getId))
                    .orElse(null);
            student.setRegistrationNumber(latest == null ? null : latest.getCode());
            student.setEnrollmentDate(latest == null ? null : latest.getRegistrationDate());
        }
    }

    @PostConstruct
    void init() {
        initInstitutions();
        initSchoolYearsAndLevels();
        initSchoolSections();
        initAcademicPeriods();
        initSchoolClasses();
        initSubjectsAndTeachers();
        initRoomsAndResources();
        initStaff();
        initParentsAndStudents();
        initProjects();
        initBudgets();
        initEnrollmentsAndPayments();
        initHistoricalEnrollments();
        refreshStudentDerived();
        initTimetables();
        initMessages();
        initSurveys();
        initCalendarEvents();
        initKpis();
        initComplianceAndSecurity();
        initReports();
        initRegulations();
        initDepartmentsAndServices();
        initSettings();
        initAuditLogs();
        initPerformances();
        resolveReferences();
        seedAllFiles();
        wireLinkedFileMetadata();

        long teaching = staff.stream()
                .filter(s -> s.getRole() == IEnumStaffRole.Types.TEACHER).count();

        log.info("MockStore ready (data anchor={}, calendar anchor={}) — "
                        + "{} students / {} parents / {} families / "
                        + "{} staff ({} teaching + {} non-teaching) / {} teachers / "
                        + "{} sections / {} classes / "
                        + "{} enrollments / {} payments / {} budgets / {} projects / "
                        + "{} timetables ({} slots) / {} events / {} audits / {} performances / "
                        + "{} surveys ({} questions, {} answers) / {} messages ({} receipts) / "
                        + "{} incidents / {} risks / {} school years / {} academic periods",
                SEED_TODAY, TODAY,
                students.size(), parents.size(), TOTAL_FAMILIES,
                staff.size(), teaching, staff.size() - teaching,
                teachers.size(),
                schoolSections.size(), schoolClasses.size(),
                enrollments.size(), payments.size(), budgets.size(), projects.size(),
                timetables.size(), timetableSlots.size(),
                calendarEvents.size(), auditLogs.size(), performances.size(),
                surveys.size(), questions.size(), answers.size(),
                messages.size(), receipts.size(),
                incidents.size(), riskAssessments.size(),
                schoolYears.size(), academicPeriods.size());
    }

    /* ════════════════════════════════════════════════════════════════
     * INSTITUTION
     * ════════════════════════════════════════════════════════════════ */

    private void initInstitutions() {
        institution(1L, "EPJF", "École Primaire Jules Ferry", "Jules Ferry",
                "PRIMARY_SCHOOL", "33000", "Bordeaux", "France", true);
    }

    private void institution(long id, String code, String legalName, String displayName,
                             String type, String postalCode, String city, String country,
                             boolean active) {
        InstitutionProfileDto profile = InstitutionProfileDto.builder()
                .id(institutionProfileIdGen.getAndIncrement())
                .legalName(legalName).displayName(displayName).shortName(displayName)
                .institutionType(type).fundingType("PUBLIC")
                .city(city).postalCode(postalCode).country(country)
                .foundedYear(1972).establishedDate(LocalDate.of(1972, 9, 1))
                .defaultLanguage("fr").timezone("Europe/Paris").dateFormat("dd/MM/yyyy")
                .showPoweredBy(true).maintenanceMode(false)
                .studentCount(TOTAL_STUDENTS)
                .teacherCount(23).staffCount(12)
                .maxStudentCapacity(240).openingHours("07:30-18:00")
                .build();
        InstitutionDto dto = InstitutionDto.builder()
                .id(id).code(code).status(active ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED)
                .institutionProfile(profile)
                .additionalFiles(new ArrayList<>())
                .build();
        institutions.add(dto);
        institutionProfiles.put(id, profile);
        institutionFiles.put(id, new HashMap<>());
    }

    /* ════════════════════════════════════════════════════════════════
     * SCHOOL YEARS & LEVELS
     * ════════════════════════════════════════════════════════════════ */

    private void initSchoolYearsAndLevels() {
        schoolYear("SY2023", "2023-2024", SY2023_START, SY2023_END, false);
        schoolYear("SY2024", "2024-2025", SY2024_START, SY2024_END, false);
        schoolYear("SY2025", "2025-2026", SY2025_START, SY2025_END, true);
        schoolYear("SY2026", "2026-2027", SY2026_START, SY2026_END, false);
        schoolYear("SY2027", "2027-2028", SY2027_START, SY2027_END, false);

        schoolLevel("CP", "CP", IEnumSchoolCycle.Types.ELEMENTARY, 1, 6, 7);
        schoolLevel("CE1", "CE1", IEnumSchoolCycle.Types.ELEMENTARY, 2, 7, 8);
        schoolLevel("CE2", "CE2", IEnumSchoolCycle.Types.ELEMENTARY, 3, 8, 9);
        schoolLevel("CM1", "CM1", IEnumSchoolCycle.Types.ELEMENTARY, 4, 9, 10);
        schoolLevel("CM2", "CM2", IEnumSchoolCycle.Types.ELEMENTARY, 5, 10, 11);
    }

    private void schoolYear(String code, String name, LocalDate start, LocalDate end,
                            boolean active) {
        SchoolYearDto dto = SchoolYearDto.builder()
                .id(schoolYearIdGen.getAndIncrement())
                .code(code).name(name).startDate(start).endDate(end).status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .additionalFiles(new ArrayList<>()).build();
        schoolYears.add(dto);
        schoolYearFiles.put(dto.getId(), new HashMap<>());
    }

    private void schoolLevel(String code, String name, IEnumSchoolCycle.Types cycle,
                             int orderIndex, int minAge, int maxAge) {
        SchoolLevelDto dto = SchoolLevelDto.builder()
                .id(schoolLevelIdGen.getAndIncrement())
                .code(code).name(name)
                .description(name + " — école primaire")
                .cycle(cycle).orderIndex(orderIndex)
                .minAge(minAge).maxAge(maxAge).capacity(60)
                .colorCode(colorFor(cycle)).icon(iconFor(cycle))
                .status(IEnumEnabledBinaryStatus.Types.ENABLED).additionalFiles(new ArrayList<>()).build();
        schoolLevels.add(dto);
        schoolLevelFiles.put(dto.getId(), new HashMap<>());
    }

    private String colorFor(IEnumSchoolCycle.Types cycle) {
        return switch (cycle.group()) {
            case EARLY_CHILDHOOD -> "#F59E0B";
            case COMPULSORY -> "#3B82F6";
            case HIGHER -> "#A855F7";
            default -> "#64748B";
        };
    }

    private String iconFor(IEnumSchoolCycle.Types cycle) {
        return switch (cycle.group()) {
            case EARLY_CHILDHOOD -> "baby";
            case COMPULSORY -> "school";
            case HIGHER -> "graduation-cap";
            default -> "book";
        };
    }

    /* ════════════════════════════════════════════════════════════════
     * SCHOOL SECTIONS
     *
     * Divisions of a level-year (A, B, C, D). The {@code section} column on
     * {@link SchoolClassDto} stores the business {@code code} of the section;
     * the class seed resolves it into {@code sectionRef}.
     * ════════════════════════════════════════════════════════════════ */

    private void initSchoolSections() {
        schoolSection("A", "Section A", 1);
        schoolSection("B", "Section B", 2);
        schoolSection("C", "Section C", 3);
        schoolSection("D", "Section D", 4);
    }

    private void schoolSection(String code, String name, int sortOrder) {
        schoolSections.add(SchoolSectionDto.builder()
                .id(schoolSectionIdGen.getAndIncrement())
                .code(code).name(name)
                .description(name + " — division des classes")
                .status(IEnumSectionStatus.Types.ACTIVE)
                .build());
    }

    /* ════════════════════════════════════════════════════════════════
     * ACADEMIC PERIODS
     * ════════════════════════════════════════════════════════════════ */

    private void initAcademicPeriods() {
        // SY2024
        academicPeriod("2024-P1", "P1 — Septembre / Octobre",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2024",
                LocalDate.of(2024, 9, 2), LocalDate.of(2024, 10, 18), false);
        academicPeriod("2024-P2", "P2 — Novembre / Décembre",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2024",
                LocalDate.of(2024, 11, 4), LocalDate.of(2024, 12, 20), false);
        academicPeriod("2024-P3", "P3 — Janvier / Février",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2024",
                LocalDate.of(2025, 1, 6), LocalDate.of(2025, 2, 14), false);
        academicPeriod("2024-P4", "P4 — Mars / Avril",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2024",
                LocalDate.of(2025, 3, 3), LocalDate.of(2025, 4, 11), false);
        academicPeriod("2024-P5", "P5 — Mai / Juin",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2024",
                LocalDate.of(2025, 4, 28), LocalDate.of(2025, 7, 4), false);

        // SY2025
        academicPeriod("2025-P1", "P1 — Septembre / Octobre",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2025",
                LocalDate.of(2025, 9, 1), LocalDate.of(2025, 10, 17), false);
        academicPeriod("2025-P2", "P2 — Novembre / Décembre",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2025",
                LocalDate.of(2025, 11, 3), LocalDate.of(2025, 12, 19), true);
        academicPeriod("2026-P3", "P3 — Janvier / Février",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2025",
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 2, 13), false);
        academicPeriod("2026-P4", "P4 — Mars / Avril",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2025",
                LocalDate.of(2026, 3, 2), LocalDate.of(2026, 4, 10), false);
        academicPeriod("2026-P5", "P5 — Mai / Juin",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2025",
                LocalDate.of(2026, 4, 27), LocalDate.of(2026, 7, 3), false);

        // SY2026 — planning
        academicPeriod("2026-2027-P1", "P1 — Septembre / Octobre",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2026",
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 16), false);
        academicPeriod("2026-2027-P2", "P2 — Novembre / Décembre",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2026",
                LocalDate.of(2026, 11, 2), LocalDate.of(2026, 12, 18), false);

        // SY2027 — planning
        academicPeriod("2027-P1", "P1 — Septembre / Octobre",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2027",
                LocalDate.of(2027, 9, 1), LocalDate.of(2027, 10, 15), false);
        academicPeriod("2027-P2", "P2 — Novembre / Décembre",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2027",
                LocalDate.of(2027, 11, 2), LocalDate.of(2027, 12, 17), false);
        academicPeriod("2028-P3", "P3 — Janvier / Février",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2027",
                LocalDate.of(2028, 1, 3), LocalDate.of(2028, 2, 11), false);
        academicPeriod("2028-P4", "P4 — Mars / Avril",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2027",
                LocalDate.of(2028, 2, 28), LocalDate.of(2028, 4, 7), false);
        academicPeriod("2028-P5", "P5 — Mai / Juin",
                IEnumAcademicPeriodType.Types.BIMESTER, "SY2027",
                LocalDate.of(2028, 4, 24), LocalDate.of(2028, 7, 4), false);
    }

    private void academicPeriod(String code, String name, IEnumAcademicPeriodType.Types type,
                                String schoolYearCode, LocalDate start, LocalDate end,
                                boolean active) {
        AcademicPeriodDto dto = AcademicPeriodDto.builder()
                .id(academicPeriodIdGen.getAndIncrement())
                .code(code).name(name).type(type).schoolYear(schoolYearCode)
                .startDate(start).endDate(end).status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .additionalFiles(new ArrayList<>()).build();
        academicPeriods.add(dto);
        academicPeriodFiles.put(dto.getId(), new HashMap<>());
    }

    /* ════════════════════════════════════════════════════════════════
     * SCHOOL CLASSES
     * ════════════════════════════════════════════════════════════════ */

    private void initSchoolClasses() {
        // Historical — SY2024
        schoolClass("CP-A-2024", "CP A 2024", "CP", "SY2024", "A",
                STUDENTS_PER_CLASS, STUDENTS_PER_CLASS, IEnumClassStatus.Types.ARCHIVED);
        schoolClass("CE1-A-2024", "CE1 A 2024", "CE1", "SY2024", "A",
                STUDENTS_PER_CLASS, STUDENTS_PER_CLASS, IEnumClassStatus.Types.ARCHIVED);
        schoolClass("CM2-A-2024", "CM2 A 2024", "CM2", "SY2024", "A",
                STUDENTS_PER_CLASS, STUDENTS_PER_CLASS, IEnumClassStatus.Types.GRADUATED);

        // Current — SY2025
        String[][] defs2025 = {
                {"CP-A", "CP A", "CP", "A"}, {"CP-B", "CP B", "CP", "B"},
                {"CE1-A", "CE1 A", "CE1", "A"}, {"CE1-B", "CE1 B", "CE1", "B"},
                {"CE2-A", "CE2 A", "CE2", "A"}, {"CE2-B", "CE2 B", "CE2", "B"},
                {"CM1-A", "CM1 A", "CM1", "A"}, {"CM1-B", "CM1 B", "CM1", "B"},
                {"CM2-A", "CM2 A", "CM2", "A"}, {"CM2-B", "CM2 B", "CM2", "B"},
        };
        for (String[] d : defs2025) {
            schoolClass(d[0], d[1], d[2], "SY2025", d[3],
                    STUDENTS_PER_CLASS, STUDENTS_PER_CLASS, IEnumClassStatus.Types.ACTIVE);
        }

        // Upcoming — SY2027 (planning)
        String[][] defs2027 = {
                {"CP-A-2027", "CP A 2027", "CP", "A"}, {"CP-B-2027", "CP B 2027", "CP", "B"},
                {"CE1-A-2027", "CE1 A 2027", "CE1", "A"}, {"CE1-B-2027", "CE1 B 2027", "CE1", "B"},
                {"CE2-A-2027", "CE2 A 2027", "CE2", "A"}, {"CE2-B-2027", "CE2 B 2027", "CE2", "B"},
                {"CM1-A-2027", "CM1 A 2027", "CM1", "A"}, {"CM1-B-2027", "CM1 B 2027", "CM1", "B"},
                {"CM2-A-2027", "CM2 A 2027", "CM2", "A"}, {"CM2-B-2027", "CM2 B 2027", "CM2", "B"},
        };
        for (String[] d : defs2027) {
            schoolClass(d[0], d[1], d[2], "SY2027", d[3],
                    STUDENTS_PER_CLASS, STUDENTS_PER_CLASS, IEnumClassStatus.Types.ACTIVE);
        }
    }

    private void schoolClass(String code, String name, String levelCode, String yearCode,
                             String sectionCode, int max, int count,
                             IEnumClassStatus.Types status) {
        SchoolLevelDto level = schoolLevels.stream()
                .filter(l -> l.getCode().equals(levelCode)).findFirst().orElseThrow();
        SchoolYearDto year = schoolYears.stream()
                .filter(y -> y.getCode().equals(yearCode)).findFirst().orElseThrow();
        SchoolSectionDto section = schoolSections.stream()
                .filter(s -> s.getCode().equals(sectionCode)).findFirst().orElse(null);

        schoolClasses.add(SchoolClassDto.builder()
                .id(schoolClassIdGen.getAndIncrement())
                .code(code).name(name)
                .section(sectionCode).sectionRef(section)
                .maxStudents(max)
                .schoolLevel(levelCode).schoolLevelRef(level)
                .schoolYear(yearCode).schoolYearRef(year)
                .status(status).studentCount(count).build());
    }

    /* ════════════════════════════════════════════════════════════════
     * SUBJECTS & TEACHERS
     * ════════════════════════════════════════════════════════════════ */

    private void initSubjectsAndTeachers() {
        subject("FRAN", "Français", 5, IEnumSubjectCategory.Types.FUNDAMENTALS, 10);
        subject("MATHS", "Mathématiques", 5, IEnumSubjectCategory.Types.FUNDAMENTALS, 5);
        subject("SCIV", "Questionner le monde", 2, IEnumSubjectCategory.Types.SCIENTIFIC, 3);
        subject("HIST", "Histoire-Géographie", 2, IEnumSubjectCategory.Types.HUMANITIES, 3);
        subject("EMC", "Enseignement moral et civique", 1, IEnumSubjectCategory.Types.HUMANITIES, 1);
        subject("ANG", "Anglais", 2, IEnumSubjectCategory.Types.LANGUAGES, 2);
        subject("EPS", "Éducation physique et sportive", 1, IEnumSubjectCategory.Types.SPORT, 3);
        subject("ARTS", "Arts plastiques", 1, IEnumSubjectCategory.Types.ARTISTIC, 1);
        subject("MUS", "Éducation musicale", 1, IEnumSubjectCategory.Types.ARTISTIC, 1);
        subject("INFO", "Informatique", 1, IEnumSubjectCategory.Types.TECHNOLOGICAL, 1);

        for (int i = 0; i < ACTIVE_CLASS_CODES.length; i++) {
            boolean female = (i % 2 == 0);
            String firstName = female ? MOTHER_NAMES[i] : FATHER_NAMES[i];
            String lastName = LAST_NAMES[i];
            String level = ACTIVE_CLASS_CODES[i].substring(0, ACTIVE_CLASS_CODES[i].indexOf('-'));
            teacher("TCH-" + String.format("%05d", 100 + i + 1),
                    firstName, lastName,
                    female ? IEnumGender.Types.FEMALE : IEnumGender.Types.MALE,
                    "prof." + (i + 1) + "@jules-ferry.edu",
                    "Polyvalent " + level,
                    null, List.of(level),
                    List.of("Master MEEF", "CAP P.E."),
                    List.of("Pédagogie différenciée", "Évaluation par compétences"),
                    List.of("Gestion de classe (2019)", "Secourisme PSC1 (2022)"),
                    List.of("Formation numérique 2023"),
                    IEnumTeacherStatus.Types.ACTIVE,
                    LocalDate.of(2010 + (i % 12), 9, 1));
        }

        specialistTeacher("TCH-00201", "Alice", "Ricard",
                IEnumGender.Types.FEMALE, "anglais@jules-ferry.edu",
                "Anglais", "ANG", List.of("CP", "CE1", "CE2", "CM1", "CM2"), 2015,
                List.of("Master LLCER Anglais", "CAP P.E."),
                List.of("Pédagogie actionnelle"),
                List.of("Cambridge CELTA (2016)"),
                List.of("Immersion linguistique UK (2018)"));
        specialistTeacher("TCH-00202", "David", "Mercier",
                IEnumGender.Types.MALE, "anglais2@jules-ferry.edu",
                "Anglais", "ANG", List.of("CE1", "CE2", "CM1", "CM2"), 2018,
                List.of("Licence LLCER Anglais"),
                List.of("Théâtre en anglais"),
                List.of("TEFL (2019)"),
                List.of("Formation numérique 2024"));
        specialistTeacher("TCH-00203", "Nora", "Trabelsi",
                IEnumGender.Types.FEMALE, "eps@jules-ferry.edu",
                "EPS", "EPS", List.of("CP", "CE1", "CE2", "CM1", "CM2"), 2016,
                List.of("Licence STAPS", "CAP P.E."),
                List.of("Natation", "Athlétisme"),
                List.of("BNSSA (2015)"),
                List.of("Sécurité piscine (2021)"));
        specialistTeacher("TCH-00204", "Marc", "Lefevre",
                IEnumGender.Types.MALE, "arts@jules-ferry.edu",
                "Arts", "ARTS", List.of("CP", "CE1", "CE2"), 2019,
                List.of("DNSEP Arts plastiques"),
                List.of("Sérigraphie", "Illustration"),
                List.of("AFPS (2020)"),
                List.of("Formation numérique 2023"));
        specialistTeacher("TCH-00205", "Julie", "Roussel",
                IEnumGender.Types.FEMALE, "musique@jules-ferry.edu",
                "Musique", "MUS", List.of("CP", "CE1", "CE2"), 2020,
                List.of("DEM Musique"),
                List.of("Direction de chœur"),
                List.of("Certification musicale (2018)"),
                List.of("Formation numérique 2024"));
        specialistTeacher("TCH-00206", "Hakim", "Ben Ali",
                IEnumGender.Types.MALE, "sciences@jules-ferry.edu",
                "Sciences", "SCIV", List.of("CE2", "CM1", "CM2"), 2021,
                List.of("Master Sciences de la vie"),
                List.of("Expérimentation en classe"),
                List.of("SST (2022)"),
                List.of("Formation numérique 2024"));
    }

    private void subject(String code, String name, int coefficient,
                         IEnumSubjectCategory.Types category, int weeklyHours) {
        subjects.add(SubjectDto.builder()
                .id(subjectIdGen.getAndIncrement())
                .code(code).name(name)
                .description(name + " — " + category.meaning())
                .coefficient(coefficient).weeklyHours(weeklyHours)
                .category(category)
                .status(IEnumSubjectStatus.Types.ACTIVE).build());
    }

    private void teacher(String code, String firstName, String lastName,
                         IEnumGender.Types gender, String email,
                         String specialization, String mainSubjectCode,
                         List<String> teachingLevels,
                         List<String> qualifications,
                         List<String> skills, List<String> certifications,
                         List<String> trainings,
                         IEnumTeacherStatus.Types status, LocalDate hireDate) {

        StaffDto staffRow = buildTeacherStaff(code, firstName, lastName, gender, email,
                specialization, mainSubjectCode, teachingLevels,
                skills, certifications, trainings, hireDate);

        teachers.add(TeacherDto.builder()
                .id(teacherIdGen.getAndIncrement())
                .code(code)
                .specialization(specialization)
                .qualifications(qualifications)
                .status(status)
                .staff(staffRow.getCode()).staffRef(staffRow)
                .build());
    }

    private void specialistTeacher(String code, String firstName, String lastName,
                                   IEnumGender.Types gender, String email,
                                   String specialization, String mainSubjectCode,
                                   List<String> levels, int hireYear,
                                   List<String> qualifications,
                                   List<String> skills, List<String> certifications,
                                   List<String> trainings) {
        teacher(code, firstName, lastName, gender, email,
                specialization, mainSubjectCode, levels,
                qualifications, skills, certifications, trainings,
                IEnumTeacherStatus.Types.ACTIVE, LocalDate.of(hireYear, 9, 1));
    }

    private StaffDto buildTeacherStaff(String code, String firstName, String lastName,
                                       IEnumGender.Types gender, String email,
                                       String specialization, String mainSubjectCode,
                                       List<String> teachingLevels,
                                       List<String> skills, List<String> certifications,
                                       List<String> trainings, LocalDate hireDate) {
        long idx = staffIdGen.getAndIncrement();
        int seed = code.hashCode();

        List<SchoolLevelDto> levelRefs = schoolLevels.stream()
                .filter(l -> teachingLevels.contains(l.getCode()))
                .collect(Collectors.toList());

        StaffDto dto = StaffDto.builder()
                .id(idx).code(code).status(IEnumStaffStatus.Types.ACTIVE)
                .firstName(firstName).lastName(lastName).gender(gender)
                .birthDate(LocalDate.of(1975 + Math.abs(seed % 20),
                        1 + Math.abs(seed % 12), 1 + Math.abs(seed % 28)))
                .nationalId(String.format("%08d", 6712340 + idx))
                .email(email)
                .phone("+33 5 56 " + String.format("%02d", 10 + (int) (idx % 60)) + " 00")
                .address((10 + (int) (idx % 90)) + " rue des Écoles")
                .city("Bordeaux").postalCode("33000").country("France")
                .emergencyContactName("Famille " + lastName)
                .emergencyContactPhone("+33 6 12 34 56 78")
                .role(IEnumStaffRole.Types.TEACHER)
                .status(IEnumStaffStatus.Types.ACTIVE)
                .staffCategory("TEACHING")
                .jobTitle("Enseignant — " + specialization)
                .grade("A1").service(specialization)
                .site("Campus principal").department(specialization)
                .hireDate(hireDate)
                .contractStartDate(SY2025_START)
                .contractType(IEnumContractType.Types.CIVIL_SERVANT)
                .workload(IEnumWorkload.Types.FULL_TIME)
                .weeklyHours(35.0).fte(1.0)
                .workSchedule("Lun-Ven 08:00-16:30")
                .remainingLeaveDays(20)
                .mainSubject(mainSubjectCode)
                .teachingLevels(levelRefs)
                .languages(List.of(IEnumLanguage.Types.FR, IEnumLanguage.Types.AR))
                .certifications(new ArrayList<>(certifications))
                .skills(new ArrayList<>(skills))
                .trainings(new ArrayList<>(trainings))
                .secondarySubjects(new ArrayList<>())
                .additionalFiles(new ArrayList<>())
                .build();
        staff.add(dto);
        staffFiles.put(dto.getId(), new HashMap<>());
        return dto;
    }

    /* ════════════════════════════════════════════════════════════════
     * NON-TEACHING STAFF
     * ════════════════════════════════════════════════════════════════ */

    private void initStaff() {
        staff("STF-00001", "Amina", "Ben Salah", IEnumGender.Types.FEMALE,
                IEnumStaffRole.Types.MANAGEMENT, IEnumStaffStatus.Types.ACTIVE,
                "MANAGEMENT", "Directrice", "A1", "Direction", null,
                LocalDate.of(2008, 9, 1), null);
        staff("STF-00002", "Hatem", "Khelifi", IEnumGender.Types.MALE,
                IEnumStaffRole.Types.MANAGEMENT, IEnumStaffStatus.Types.ACTIVE,
                "MANAGEMENT", "Directeur adjoint", "A2", "Direction", "MATHS",
                LocalDate.of(2012, 9, 1), 1L);
        staff("STF-00003", "Slim", "Hamdi", IEnumGender.Types.MALE,
                IEnumStaffRole.Types.ADMINISTRATIVE, IEnumStaffStatus.Types.ACTIVE,
                "ADMINISTRATIVE", "Secrétaire", "B1", "Scolarité", null,
                LocalDate.of(2015, 9, 1), 2L);
        staff("STF-00004", "Nadia", "Saidi", IEnumGender.Types.FEMALE,
                IEnumStaffRole.Types.ADMINISTRATIVE, IEnumStaffStatus.Types.ACTIVE,
                "ADMINISTRATIVE", "Comptable", "B2", "Comptabilité", null,
                LocalDate.of(2016, 9, 1), 2L);
        staff("STF-00005", "Anis", "Ferchichi", IEnumGender.Types.MALE,
                IEnumStaffRole.Types.TECHNICAL, IEnumStaffStatus.Types.ACTIVE,
                "TECHNICAL", "Technicien informatique", "C1", "DSI", "INFO",
                LocalDate.of(2018, 9, 1), 2L);
        staff("STF-00006", "Fatma", "Bouhlel", IEnumGender.Types.FEMALE,
                IEnumStaffRole.Types.HEALTH, IEnumStaffStatus.Types.ACTIVE,
                "HEALTH", "Infirmière scolaire", "C2", "Infirmerie", null,
                LocalDate.of(2014, 9, 1), 1L);
        staff("STF-00007", "Wafa", "Dridi", IEnumGender.Types.FEMALE,
                IEnumStaffRole.Types.COUNSELLING, IEnumStaffStatus.Types.ACTIVE,
                "COUNSELLING", "Psychologue scolaire", "A2", "Vie scolaire", null,
                LocalDate.of(2019, 9, 1), 1L);
        staff("STF-00008", "Chiraz", "Ben Amor", IEnumGender.Types.FEMALE,
                IEnumStaffRole.Types.LIBRARY, IEnumStaffStatus.Types.ACTIVE,
                "LIBRARY", "Bibliothécaire", "C2", "Bibliothèque", null,
                LocalDate.of(2013, 9, 1), 1L);
        staff("STF-00009", "Rachid", "Gharbi", IEnumGender.Types.MALE,
                IEnumStaffRole.Types.SUPPORT, IEnumStaffStatus.Types.ACTIVE,
                "SUPPORT", "AESH (accompagnant)", "C1", "Vie scolaire", null,
                LocalDate.of(2020, 9, 1), 7L);
        staff("STF-00010", "Sonia", "Mansouri", IEnumGender.Types.FEMALE,
                IEnumStaffRole.Types.SUPPORT, IEnumStaffStatus.Types.ACTIVE,
                "SUPPORT", "ATSEM", "C1", "Maternelle", null,
                LocalDate.of(2017, 9, 1), 3L);
        staff("STF-00011", "Mounir", "Zouari", IEnumGender.Types.MALE,
                IEnumStaffRole.Types.SERVICE, IEnumStaffStatus.Types.ACTIVE,
                "SERVICE", "Gardien", "D1", "Sécurité", null,
                LocalDate.of(2011, 9, 1), 3L);
        staff("STF-00012", "Naima", "Chaabane", IEnumGender.Types.FEMALE,
                IEnumStaffRole.Types.SERVICE, IEnumStaffStatus.Types.ACTIVE,
                "SERVICE", "Agent d'entretien", "D1", "Entretien", null,
                LocalDate.of(2019, 9, 1), 3L);
    }

    private void staff(String code, String firstName, String lastName,
                       IEnumGender.Types gender, IEnumStaffRole.Types role,
                       IEnumStaffStatus.Types status, String category, String jobTitle,
                       String grade, String service, String mainSubjectCode,
                       LocalDate hireDate, Long managerId) {
        int seed = code.hashCode();
        long idx = staffIdGen.getAndIncrement();
        StaffDto dto = StaffDto.builder()
                .id(idx).code(code).status(IEnumStaffStatus.Types.ACTIVE)
                .firstName(firstName).lastName(lastName).gender(gender)
                .birthDate(LocalDate.of(1968 + Math.abs(seed % 25),
                        1 + Math.abs(seed % 12), 1 + Math.abs(seed % 28)))
                .nationalId(String.format("%08d", 8912340 + idx))
                .email(firstName.toLowerCase() + "."
                        + lastName.toLowerCase().replace(" ", "") + "@jules-ferry.edu")
                .phone("+33 5 56 " + String.format("%02d", 40 + (int) (idx % 60)) + " 00")
                .address((10 + (int) (idx % 90)) + " rue des Écoles")
                .city("Bordeaux").postalCode("33000").country("France")
                .emergencyContactName("Famille " + lastName)
                .emergencyContactPhone("+33 6 12 34 56 78")
                .role(role).status(status)
                .staffCategory(category).jobTitle(jobTitle).grade(grade)
                .service(service).site("Campus principal").department(service)
                .managerId(managerId)
                .hireDate(hireDate)
                .contractStartDate(SY2025_START)
                .contractType(role == IEnumStaffRole.Types.MANAGEMENT
                        ? IEnumContractType.Types.PERMANENT
                        : IEnumContractType.Types.CIVIL_SERVANT)
                .workload(IEnumWorkload.Types.FULL_TIME)
                .weeklyHours(35.0).fte(1.0)
                .workSchedule("Lun-Ven 08:00-16:30").remainingLeaveDays(20)
                .mainSubject(mainSubjectCode)
                .languages(List.of(IEnumLanguage.Types.FR, IEnumLanguage.Types.AR))
                .certifications(new ArrayList<>())
                .skills(new ArrayList<>())
                .trainings(new ArrayList<>())
                .secondarySubjects(new ArrayList<>())
                .teachingLevels(new ArrayList<>())
                .additionalFiles(new ArrayList<>())
                .build();
        staff.add(dto);
        staffFiles.put(dto.getId(), new HashMap<>());
    }

    /* ════════════════════════════════════════════════════════════════
     * ROOMS & RESOURCES
     * ════════════════════════════════════════════════════════════════ */

    private void initRoomsAndResources() {
        for (int i = 0; i < TOTAL_CLASSES; i++) {
            room("SALLE-" + (101 + i), "Salle " + (101 + i),
                    IEnumRoomType.Types.CLASSROOM, STUDENTS_PER_CLASS + 5,
                    (i < 5 ? "RDC" : "1er"), "Bâtiment A",
                    true, true, true,
                    List.of("Tableau interactif", "Vidéoprojecteur", "Tableau blanc",
                            "20 tables élèves", "Bureau enseignant"));
        }
        room("BIB-01", "Bibliothèque", IEnumRoomType.Types.OTHER, 40, "RDC", "Bâtiment B",
                false, true, true,
                List.of("5 000 ouvrages", "2 tables de lecture", "Coin lecture enfants",
                        "Ordinateur consultation"));
        room("INFO-01", "Salle informatique", IEnumRoomType.Types.COMPUTER_LAB, 24,
                "1er", "Bâtiment B", true, true, true,
                List.of("24 postes élèves", "Serveur pédagogique", "Imprimante réseau",
                        "Tableau interactif"));
        room("GYM-01", "Gymnase", IEnumRoomType.Types.GYM, 80, "RDC", "Bâtiment C",
                false, false, true,
                List.of("Tapis de sol", "Barres parallèles", "Panier de basket",
                        "Buts de handball", "Matériel d'athlétisme"));
        room("CANT-01", "Cantine", IEnumRoomType.Types.OTHER, 120, "RDC", "Bâtiment C",
                false, false, true,
                List.of("Ligne self", "Chambre froide", "Four professionnel"));
        room("REU-01", "Salle des maîtres", IEnumRoomType.Types.MEETING_ROOM, 20,
                "1er", "Bâtiment A", true, true, true,
                List.of("Vidéoprojecteur", "Casiers enseignants", "Bureau photocopie"));
        room("INF-01", "Infirmerie", IEnumRoomType.Types.OTHER, 5, "RDC", "Bâtiment A",
                false, false, true,
                List.of("Lit de repos", "Armoire pharmacie", "Trousse de secours"));
        room("COUR-01", "Cour de récréation", IEnumRoomType.Types.OTHER, 200,
                "RDC", "Extérieur", false, false, false,
                List.of("Préau couvert", "Bancs", "Marquages au sol"));

        resources.add(ResourceDto.builder()
                .id(resourceIdGen.getAndIncrement()).code("ORD-001")
                .name("Ordinateur Dell Latitude 7430").description("Core i7, 16 Go RAM")
                .category(IEnumResourceCategory.Types.INFORMATIQUE)
                .subCategory("Ordinateur portable")
                .status(IEnumResourceStatus.Types.ASSIGNED).quantity(1).unit("unité")
                .serviceId(4L).roomId(12L).responsibleId(4L).assignedToId(3L)
                .acquisitionDate(LocalDate.of(2024, 1, 15)).lifetimeYears(3)
                .purchaseCost(new BigDecimal("1350.00")).currency("EUR")
                .serialNumber("DL-2024-001").notes("Sous garantie jusqu'en 2027")
                .build());
        resources.add(ResourceDto.builder()
                .id(resourceIdGen.getAndIncrement()).code("TAB-001")
                .name("Tableau interactif Promethean 65\"").description("Écran tactile 4K")
                .category(IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE)
                .subCategory("Tableau interactif")
                .status(IEnumResourceStatus.Types.AVAILABLE).quantity(1).unit("unité")
                .serviceId(2L).roomId(1L).responsibleId(3L)
                .acquisitionDate(LocalDate.of(2024, 9, 1)).lifetimeYears(5)
                .purchaseCost(new BigDecimal("2400.00")).currency("EUR")
                .serialNumber("PR-2024-001").build());
        resources.add(ResourceDto.builder()
                .id(resourceIdGen.getAndIncrement()).code("VPR-001")
                .name("Vidéoprojecteur Epson EB-2250U")
                .description("Full HD 5000 lumens")
                .category(IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE)
                .subCategory("Vidéoprojecteur")
                .status(IEnumResourceStatus.Types.AVAILABLE).quantity(2).unit("unité")
                .serviceId(2L).roomId(6L).responsibleId(3L)
                .acquisitionDate(LocalDate.of(2023, 8, 20)).lifetimeYears(5)
                .purchaseCost(new BigDecimal("890.00")).currency("EUR")
                .serialNumber("EP-2023-045").build());
        resources.add(ResourceDto.builder()
                .id(resourceIdGen.getAndIncrement()).code("TABL-024")
                .name("Lot de 24 tablettes iPad")
                .description("iPad 9e génération — prêt pédagogique")
                .category(IEnumResourceCategory.Types.INFORMATIQUE)
                .subCategory("Tablette")
                .status(IEnumResourceStatus.Types.ASSIGNED).quantity(24).unit("unité")
                .serviceId(2L).roomId(12L).responsibleId(5L)
                .acquisitionDate(LocalDate.of(2024, 10, 1)).lifetimeYears(4)
                .purchaseCost(new BigDecimal("8900.00")).currency("EUR")
                .serialNumber("IP-2024-LOT").build());
    }

    private void room(String code, String name, IEnumRoomType.Types type, int capacity,
                      String floor, String building, boolean projector,
                      boolean whiteboard, boolean wifi, List<String> equipment) {
        rooms.add(RoomDto.builder()
                .id(roomIdGen.getAndIncrement())
                .code(code).name(name).type(type).capacity(capacity)
                .floor(floor).building(building).description(name)
                .hasProjector(projector).hasWhiteboard(whiteboard).hasWiFi(wifi)
                .status(IEnumRoomStatus.Types.AVAILABLE)
                .equipment(new ArrayList<>(equipment))
                .build());
    }

    /* ════════════════════════════════════════════════════════════════
     * PARENTS & STUDENTS
     * ════════════════════════════════════════════════════════════════ */

    private void initParentsAndStudents() {
        List<ParentDto> fathers = new ArrayList<>(TOTAL_FAMILIES);
        List<ParentDto> mothers = new ArrayList<>(TOTAL_FAMILIES);

        for (int i = 0; i < TOTAL_FAMILIES; i++) {
            String lastName = LAST_NAMES[i % LAST_NAMES.length];
            String fatherFirst = FATHER_NAMES[i % FATHER_NAMES.length];
            String motherFirst = MOTHER_NAMES[i % MOTHER_NAMES.length];
            String city = pickCity(i);
            String postal = pickPostal(city);

            fathers.add(parent("PRT-F" + String.format("%05d", i + 1),
                    fatherFirst, lastName, IEnumGender.Types.MALE, city, postal, i));
            mothers.add(parent("PRT-M" + String.format("%05d", i + 1),
                    motherFirst, lastName, IEnumGender.Types.FEMALE, city, postal, i));
        }

        int[] perClassCount = new int[ACTIVE_CLASS_CODES.length];
        int classCursor = 0;

        for (int fam = 0; fam < TOTAL_FAMILIES; fam++) {
            for (int child = 0; child < 2; child++) {
                while (perClassCount[classCursor % ACTIVE_CLASS_CODES.length] >= STUDENTS_PER_CLASS) {
                    classCursor++;
                }
                String classCode = ACTIVE_CLASS_CODES[classCursor % ACTIVE_CLASS_CODES.length];

                boolean isBoy = RNG.nextBoolean();
                int studentIdx = students.size();
                String firstName = isBoy
                        ? BOY_NAMES[(fam * 2 + child) % BOY_NAMES.length]
                        : GIRL_NAMES[(fam * 2 + child) % GIRL_NAMES.length];
                String lastName = fathers.get(fam).getLastName();

                LocalDate birthDate = LocalDate.of(birthYearForLevel(classCode),
                        1 + RNG.nextInt(12), 1 + RNG.nextInt(28));

                StudentDto s = student("STU-" + String.format("%05d", studentIdx + 1),
                        firstName, lastName,
                        isBoy ? IEnumGender.Types.MALE : IEnumGender.Types.FEMALE,
                        fathers.get(fam).getCity(), birthDate,
                        pickStudentStatus(fam, child), studentIdx);

                SchoolClassDto cls = schoolClasses.stream()
                        .filter(c -> c.getCode().equals(classCode)).findFirst().orElse(null);
                if (cls != null) {
                    s.setClasses(List.of(cls));
                    s.setLevels(List.of(cls.getSchoolLevelRef()));
                }
                attachParents(s, fathers.get(fam), mothers.get(fam), pickSituation(fam));

                perClassCount[classCursor % ACTIVE_CLASS_CODES.length]++;
                classCursor++;
            }
        }
    }

    private int birthYearForLevel(String classCode) {
        if (classCode.startsWith("CP")) return 2019;
        if (classCode.startsWith("CE1")) return 2018;
        if (classCode.startsWith("CE2")) return 2017;
        if (classCode.startsWith("CM1")) return 2016;
        if (classCode.startsWith("CM2")) return 2015;
        return 2019;
    }

    private String pickCity(int i) {
        return CITIES[i % CITIES.length];
    }

    private String pickPostal(String city) {
        return switch (city) {
            case "Bordeaux" -> "33000";
            case "Mérignac" -> "33700";
            case "Pessac" -> "33600";
            case "Talence" -> "33400";
            case "Bègles" -> "33130";
            case "Le Bouscat" -> "33110";
            default -> "33000";
        };
    }

    private IEnumParentSituation.Types pickSituation(int i) {
        IEnumParentSituation.Types[] pool = {
                IEnumParentSituation.Types.MARRIED,
                IEnumParentSituation.Types.MARRIED,
                IEnumParentSituation.Types.MARRIED,
                IEnumParentSituation.Types.DIVORCED,
                IEnumParentSituation.Types.SEPARATED,
                IEnumParentSituation.Types.SINGLE
        };
        return pool[i % pool.length];
    }

    private IEnumStudentStatus.Types pickStudentStatus(int fam, int child) {
        if ((fam + child) % 40 == 0) return IEnumStudentStatus.Types.PRE_ENROLLED;
        if ((fam + child) % 35 == 0) return IEnumStudentStatus.Types.ON_LEAVE;
        return IEnumStudentStatus.Types.ACTIVE;
    }

    private ParentDto parent(String code, String firstName, String lastName,
                             IEnumGender.Types gender, String city, String postal,
                             int seedIdx) {
        long idx = parentIdGen.getAndIncrement();
        int birthYear = 1975 + (int) (idx % 20);
        ParentDto dto = ParentDto.builder()
                .id(idx).code(code).status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .firstName(firstName).lastName(lastName).gender(gender)
                .birthDate(LocalDate.of(birthYear, 1 + (int) (idx % 12),
                        1 + (int) (idx % 28)))
                .nationalId(String.format("%08d", 4512380 + idx))
                .nationality("France")
                .phone("+33 6 " + String.format("%02d", 10 + (int) (idx % 90)) + " "
                        + String.format("%02d", 10 + (int) (idx % 90)) + " "
                        + String.format("%02d", 10 + (int) (idx % 90)))
                .email(firstName.toLowerCase() + "."
                        + lastName.toLowerCase().replace(" ", "") + "@example.fr")
                .address((10 + (int) (idx % 90)) + " rue de la République")
                .city(city).postalCode(postal).country("France")
                .occupation(OCCUPATIONS[seedIdx % OCCUPATIONS.length])
                .employer("Employeur " + (idx % 20))
                .accountCode("ACC-2025-" + String.format("%05d", idx))
                .preferredLanguage(IEnumLanguage.Types.FR)
                .receiveEmailNotifications(true)
                .receiveSmsNotifications(true)
                .receivePushNotifications(true)
                .additionalFiles(new ArrayList<>())
                .build();
        parents.add(dto);
        parentFiles.put(dto.getId(), new HashMap<>());
        return dto;
    }

    private StudentDto student(String code, String firstName, String lastName,
                               IEnumGender.Types gender, String city,
                               LocalDate birthDate, IEnumStudentStatus.Types status,
                               int sequence) {
        long idx = studentIdGen.getAndIncrement();
        StudentDto dto = StudentDto.builder()
                .id(idx).code(code).status(IEnumStudentStatus.Types.ACTIVE)
                .firstName(firstName).lastName(lastName).gender(gender)
                .birthDate(birthDate).birthPlace(city + ", France")
                .nationalId(String.format("%08d", 1234500 + idx))
                .nationality("France")
                .email(firstName.toLowerCase() + "."
                        + lastName.toLowerCase().replace(" ", "") + "@eleve.jules-ferry.fr")
                .phone("+33 6 " + String.format("%02d", 10 + (int) (idx % 90)) + " "
                        + String.format("%02d", 10 + (int) (idx % 90)) + " "
                        + String.format("%02d", 10 + (int) (idx % 90)))
                .address((10 + (int) (idx % 90)) + " avenue de la République")
                .city(city).postalCode(pickPostal(city)).country("France")
                .studentCategory("REGULAR")
                // same rule as the backend: the admission number is "ADM-" + the student code; the registration
                // number and the enrollment date are derived from the enrollments (refreshStudentDerived)
                .admissionNumber("ADM-" + code)
                .previousSchool("École maternelle de " + city)
                .previousClass("GS")
                .status(status)
                .languages(List.of(IEnumLanguage.Types.FR))
                .hasSpecialNeeds(idx % 25 == 0)
                .hasScholarship(idx % 7 == 0)
                .bloodType(pickBloodType(idx))
                .parents(new ArrayList<>())
                .classes(new ArrayList<>())
                .levels(new ArrayList<>())
                .additionalFiles(new ArrayList<>())
                .build();
        students.add(dto);
        studentFiles.put(dto.getId(), new HashMap<>());
        return dto;
    }

    private String pickBloodType(long idx) {
        String[] types = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        return types[(int) (idx % types.length)];
    }

    private void attachParents(StudentDto student, ParentDto father, ParentDto mother,
                               IEnumParentSituation.Types situation) {
        StudentParentLinkDto link = StudentParentLinkDto.builder()
                .id(studentParentLinkIdGen.getAndIncrement())
                .father(father.getCode()).fatherRef(toParentMin(father))
                .mother(mother.getCode()).motherRef(toParentMin(mother))
                .situation(situation)
                .primaryContact(IEnumParentSelection.Types.MOTHER)
                .financialResponsible(IEnumParentSelection.Types.BOTH)
                .legalGuardian(IEnumParentSelection.Types.BOTH)
                .emergencyContact(IEnumParentSelection.Types.MOTHER)
                .notes(null)
                .build();
        student.getParents().add(link);
        studentParentLinks.add(link);
    }

    private ParentMinDto toParentMin(ParentDto p) {
        return ParentMinDto.builder()
                .id(p.getId()).code(p.getCode()).status(p.getStatus())
                .firstName(p.getFirstName()).lastName(p.getLastName())
                .email(p.getEmail()).phone(p.getPhone())
                .build();
    }

    /* ════════════════════════════════════════════════════════════════
     * PROJECTS & MILESTONES
     * ════════════════════════════════════════════════════════════════ */

    private void initProjects() {
        ProjectDto p1 = project("PRJ-2025-001", "Rénovation de la bibliothèque",
                "Modernisation complète de la bibliothèque scolaire",
                LocalDate.of(2025, 9, 1), LocalDate.of(2026, 6, 30),
                28000, IEnumProjectStatus.Types.IN_PROGRESS, 55, "Mme Ben Salah");
        milestone(p1, "Étude technique", LocalDate.of(2025, 10, 15), true, "Plans validés");
        milestone(p1, "Achat mobilier", LocalDate.of(2025, 12, 10), false, "Commande à passer");
        milestone(p1, "Travaux", LocalDate.of(2026, 3, 15), false, "Démarrage en janvier");
        milestone(p1, "Réception", LocalDate.of(2026, 6, 20), false, "Inspection finale");

        ProjectDto p2 = project("PRJ-2026-001", "Équipement numérique",
                "Déploiement de tablettes et formation des enseignants",
                LocalDate.of(2026, 1, 10), LocalDate.of(2026, 12, 20),
                22000, IEnumProjectStatus.Types.PLANNED, 10, "M. Khelifi");
        milestone(p2, "Achat matériel", LocalDate.of(2026, 2, 15), false, "Budget validé");
        milestone(p2, "Formation", LocalDate.of(2026, 4, 1), false, "2 sessions");
        milestone(p2, "Déploiement", LocalDate.of(2026, 9, 1), false, "Toutes les classes");

        ProjectDto p3 = project("PRJ-2025-002", "Jardin pédagogique",
                "Création d'un potager pédagogique avec les élèves",
                LocalDate.of(2025, 4, 1), LocalDate.of(2025, 11, 30),
                4500, IEnumProjectStatus.Types.COMPLETED, 100, "Mme Dridi");
        milestone(p3, "Préparation terrain", LocalDate.of(2025, 5, 1), true, "Terrain retourné");
        milestone(p3, "Plantations", LocalDate.of(2025, 6, 15), true, "Légumes plantés");
        milestone(p3, "Récolte", LocalDate.of(2025, 10, 1), true, "Exposition aux parents");

        ProjectDto p4 = project("PRJ-2026-002", "Cantine — circuit court",
                "Adhésion à un réseau d'approvisionnement local",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                8000, IEnumProjectStatus.Types.PLANNED, 0, "Mme Ben Salah");
        milestone(p4, "Sélection fournisseurs", LocalDate.of(2026, 3, 1), false, "3 fournisseurs minimum");
        milestone(p4, "Communication parents", LocalDate.of(2026, 5, 1), false, "Réunion d'information");

        ProjectDto p5 = project("PRJ-2027-001", "Plan numérique 2027-2028",
                "Renouvellement du parc informatique et déploiement d'outils IA pédagogiques",
                LocalDate.of(2027, 1, 10), LocalDate.of(2028, 12, 20),
                45000, IEnumProjectStatus.Types.PLANNED, 0, "M. Ferchichi");
        milestone(p5, "Audit du parc existant", LocalDate.of(2027, 3, 1), false, "Inventaire complet");
        milestone(p5, "Appel d'offres", LocalDate.of(2027, 5, 15), false, "3 fournisseurs minimum");
        milestone(p5, "Déploiement pilote", LocalDate.of(2027, 11, 1), false, "2 classes pilotes");
        milestone(p5, "Généralisation + formation", LocalDate.of(2028, 9, 1), false, "Toutes les classes");
    }

    private ProjectDto project(String code, String name, String description,
                               LocalDate start, LocalDate end, double budget,
                               IEnumProjectStatus.Types status, int progress,
                               String responsible) {
        ProjectDto dto = ProjectDto.builder()
                .id(projectIdGen.getAndIncrement())
                .code(code).name(name).description(description)
                .startDate(start).endDate(end).budget(budget)
                .status(status).progress(progress).responsible(responsible)
                .milestones(new ArrayList<>()).build();
        projects.add(dto);
        return dto;
    }

    private void milestone(ProjectDto parent, String name, LocalDate dueDate,
                           boolean completed, String description) {
        MilestoneDto dto = MilestoneDto.builder()
                .name(name).dueDate(dueDate).completed(completed).description(description)
                .build();
        dto.setId(milestoneIdGen.getAndIncrement());
        parent.getMilestones().add(dto);
        milestones.add(dto);
    }

    /* ════════════════════════════════════════════════════════════════
     * BUDGETS
     * ════════════════════════════════════════════════════════════════ */

    private void initBudgets() {
        BudgetDto b1 = budget("BUD-2025-001", "Budget fonctionnement 2025",
                "Budget global de fonctionnement de l'école",
                IEnumBudgetCategory.Types.OPERATING, IEnumBudgetStatus.Types.ACTIVE,
                2025, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
                null, "Budget principal de l'exercice");
        line(b1, IEnumBudgetLineCategory.Types.SALARY, "Salaires enseignants", IEnumLineType.Types.EXPENSE, "900000", "450000");
        line(b1, IEnumBudgetLineCategory.Types.SALARY, "Salaires administratifs", IEnumLineType.Types.EXPENSE, "180000", "95000");
        line(b1, IEnumBudgetLineCategory.Types.EQUIPMENT, "Matériel pédagogique", IEnumLineType.Types.EXPENSE, "35000", "18000");
        line(b1, IEnumBudgetLineCategory.Types.UTILITIES, "Électricité / chauffage", IEnumLineType.Types.EXPENSE, "28000", "14000");
        line(b1, IEnumBudgetLineCategory.Types.SUPPLIES, "Fournitures scolaires", IEnumLineType.Types.EXPENSE, "15000", "8000");
        line(b1, IEnumBudgetLineCategory.Types.SUBSIDY_INCOME, "Subventions État", IEnumLineType.Types.REVENUE, "180000", "120000");
        allocation(b1, IEnumAllocationType.Types.CLASS, "CP-A", "Classe CP A", "20000.00", "8.00");
        allocation(b1, IEnumAllocationType.Types.CLASS, "CM2-A", "Classe CM2 A", "25000.00", "10.00");
        allocation(b1, IEnumAllocationType.Types.STUDENT, "BIB-01", "Bibliothèque", "8000.00", "3.20");
        computeBudgetTotals(b1);

        BudgetDto b2 = budget("BUD-2025-002", "Budget pédagogique 2025",
                "Budget pour les sorties et projets pédagogiques",
                IEnumBudgetCategory.Types.PROJECT, IEnumBudgetStatus.Types.ACTIVE,
                2025, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
                "PRJ-2025-002", "Sorties et activités");
        line(b2, IEnumBudgetLineCategory.Types.SUPPLIES, "Fournitures de classe", IEnumLineType.Types.EXPENSE, "12000", "7000");
        line(b2, IEnumBudgetLineCategory.Types.EQUIPMENT, "Matériel de sport", IEnumLineType.Types.EXPENSE, "8000", "4000");
        line(b2, IEnumBudgetLineCategory.Types.SUBSIDY_INCOME, "Subventions collectivité", IEnumLineType.Types.REVENUE, "10000", "7000");
        computeBudgetTotals(b2);

        BudgetDto b3 = budget("BUD-2026-001", "Budget prévisionnel 2026",
                "Budget en préparation",
                IEnumBudgetCategory.Types.OPERATING, IEnumBudgetStatus.Types.DRAFT,
                2026, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                null, "En préparation");
        line(b3, IEnumBudgetLineCategory.Types.SALARY, "Salaires enseignants", IEnumLineType.Types.EXPENSE, "920000", "0");
        line(b3, IEnumBudgetLineCategory.Types.SALARY, "Salaires administratifs", IEnumLineType.Types.EXPENSE, "185000", "0");
        line(b3, IEnumBudgetLineCategory.Types.EQUIPMENT, "Matériel pédagogique", IEnumLineType.Types.EXPENSE, "38000", "0");
        computeBudgetTotals(b3);

        BudgetDto b4 = budget("BUD-2024-001", "Budget fonctionnement 2024",
                "Budget de l'exercice précédent (clôturé)",
                IEnumBudgetCategory.Types.OPERATING, IEnumBudgetStatus.Types.CLOSED,
                2024, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31),
                null, "Clôturé");
        line(b4, IEnumBudgetLineCategory.Types.SALARY, "Salaires enseignants", IEnumLineType.Types.EXPENSE, "870000", "865000");
        line(b4, IEnumBudgetLineCategory.Types.SALARY, "Salaires administratifs", IEnumLineType.Types.EXPENSE, "175000", "172000");
        line(b4, IEnumBudgetLineCategory.Types.EQUIPMENT, "Matériel pédagogique", IEnumLineType.Types.EXPENSE, "32000", "31500");
        computeBudgetTotals(b4);

        BudgetDto b5 = budget("BUD-2027-001", "Budget prévisionnel 2027",
                "Budget en préparation pour l'exercice 2027-2028",
                IEnumBudgetCategory.Types.OPERATING, IEnumBudgetStatus.Types.DRAFT,
                2027, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 12, 31),
                "PRJ-2027-001", "En préparation");
        line(b5, IEnumBudgetLineCategory.Types.SALARY, "Salaires enseignants", IEnumLineType.Types.EXPENSE, "940000", "0");
        line(b5, IEnumBudgetLineCategory.Types.SALARY, "Salaires administratifs", IEnumLineType.Types.EXPENSE, "190000", "0");
        line(b5, IEnumBudgetLineCategory.Types.EQUIPMENT, "Matériel pédagogique", IEnumLineType.Types.EXPENSE, "45000", "0");
        computeBudgetTotals(b5);
    }

    private BudgetDto budget(String code, String name, String description,
                             IEnumBudgetCategory.Types category,
                             IEnumBudgetStatus.Types status, int year,
                             LocalDate start, LocalDate end,
                             String projectCode, String notes) {
        BudgetDto dto = BudgetDto.builder()
                .id(budgetIdGen.getAndIncrement())
                .code(code).name(name).description(description)
                .category(category).status(status).budgetYear(year)
                .currency("EUR").startDate(start).endDate(end)
                .project(projectCode).notes(notes)
                .lineItems(new ArrayList<>()).allocations(new ArrayList<>())
                .additionalFiles(new ArrayList<>()).build();
        budgets.add(dto);
        budgetFiles.put(dto.getId(), new HashMap<>());
        return dto;
    }

    private void line(BudgetDto parent, IEnumBudgetLineCategory.Types category, String name,
                      IEnumLineType.Types type, String planned, String actual) {
        BudgetLineItemDto dto = BudgetLineItemDto.builder()
                .id(lineItemIdGen.getAndIncrement())
                .budget(parent.getCode())
                .name(name).category(category).type(type)
                .plannedAmount(new BigDecimal(planned))
                .actualAmount(new BigDecimal(actual))
                .currency("EUR")
                .dueDate(LocalDate.of(parent.getBudgetYear(), 12, 31))
                .position(parent.getLineItems().size() + 1)
                .additionalFiles(new ArrayList<>()).build();
        parent.getLineItems().add(dto);
        budgetLineItems.add(dto);
        budgetLineFiles.put(dto.getId(), new HashMap<>());
    }

    private void allocation(BudgetDto parent, IEnumAllocationType.Types type,
                            String target, String targetName, String amount, String pct) {
        BudgetAllocationDto dto = BudgetAllocationDto.builder()
                .id(allocationIdGen.getAndIncrement())
                .budget(parent.getCode())
                .allocationType(type)
                .targetId((long) target.hashCode())
                .targetName(targetName)
                .allocatedAmount(new BigDecimal(amount))
                .percentage(new BigDecimal(pct))
                .allocatedAt(LocalDate.of(parent.getBudgetYear(), 1, 15))
                .additionalFiles(new ArrayList<>()).build();
        parent.getAllocations().add(dto);
        budgetAllocations.add(dto);
        budgetAllocationFiles.put(dto.getId(), new HashMap<>());
    }

    void computeBudgetTotals(BudgetDto budget) {
        BigDecimal planned = budget.getLineItems().stream()
                .map(BudgetLineItemDto::getPlannedAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal actual = budget.getLineItems().stream()
                .map(BudgetLineItemDto::getActualAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        budget.setPlannedAmount(planned);
        budget.setActualAmount(actual);
        budget.setVariance(planned.subtract(actual));
        budget.setExecutionRate(planned.signum() == 0 ? BigDecimal.ZERO
                : actual.multiply(BigDecimal.valueOf(100))
                .divide(planned, 2, RoundingMode.HALF_UP));
    }

    /* ════════════════════════════════════════════════════════════════
     * ENROLLMENTS & PAYMENTS
     * ════════════════════════════════════════════════════════════════ */

    private void initEnrollmentsAndPayments() {
        for (int i = 0; i < students.size(); i++) {
            StudentDto s = students.get(i);
            SchoolClassDto cls = s.getClasses().isEmpty() ? null : s.getClasses().get(0);
            String classCode = cls != null ? cls.getCode() : "CP-A";
            enrollment(s, "SY2025", classCode, pickEnrollmentStatus(i), 2000.0, i);
        }
        log.info("Enrollment seed — {} enrollments, {} payments, total ≈ {} €",
                enrollments.size(), payments.size(),
                payments.stream().mapToDouble(PaymentDto::getAmount).sum());
    }

    private void initHistoricalEnrollments() {
        int created = 0;
        for (int i = 0; i < students.size(); i += 4) {
            StudentDto s = students.get(i);
            String prevClass = previousClassFor(s);
            enrollment(s, "SY2024", prevClass,
                    IEnumEnrollmentStatus.Types.PAID, 1900.0, -i);
            created++;
        }
        log.info("Historical enrollments — {} SY2024 rows added", created);
    }

    private String previousClassFor(StudentDto s) {
        if (s.getLevels() == null || s.getLevels().isEmpty()) return "CP-A-2024";
        String code = s.getLevels().get(0).getCode();
        return switch (code) {
            case "CE1" -> "CP-A-2024";
            case "CE2", "CM1", "CM2" -> "CE1-A-2024";
            default -> "CP-A-2024";
        };
    }

    private IEnumEnrollmentStatus.Types pickEnrollmentStatus(int i) {
        if (i % 50 == 0) return IEnumEnrollmentStatus.Types.PRE_ENROLLED;
        if (i % 25 == 0) return IEnumEnrollmentStatus.Types.PARTIALLY_PAID;
        if (i % 30 == 0) return IEnumEnrollmentStatus.Types.PROMISE;
        if (i % 40 == 0) return IEnumEnrollmentStatus.Types.WAITING_LIST;
        return IEnumEnrollmentStatus.Types.CONFIRMED;
    }

    private EnrollmentDto enrollment(StudentDto student, String schoolYear,
                                     String classCode,
                                     IEnumEnrollmentStatus.Types status,
                                     double tuition, int i) {
        SchoolClassDto cls = schoolClasses.stream()
                .filter(c -> c.getCode().equals(classCode)).findFirst().orElse(null);

        LocalDate regDate;
        if ("SY2024".equals(schoolYear)) {
            regDate = LocalDate.of(2024, 6, 1).plusDays(Math.abs(i % 60));
        } else {
            regDate = (Math.abs(i) % 3 == 0)
                    ? LocalDate.of(2025, 6, 1).plusDays(Math.abs(i) % 30)
                    : LocalDate.of(2025, 7, 1).plusDays(Math.abs(i) % 30);
        }

        EnrollmentDto dto = EnrollmentDto.builder()
                .id(enrollmentIdGen.getAndIncrement())
                .code(nextRegistrationNumber(regDate))
                .student(student.getCode())
                .studentName(student.getFirstName() + " " + student.getLastName())
                .schoolYear(schoolYear).registrationDate(regDate)
                .status(status).notes(null)
                .assignments(new ArrayList<>()).payments(new ArrayList<>())
                .contactPhone(student.getPhone())
                .contactEmail(student.getEmail())
                .address(student.getAddress())
                .emergencyContact("Parent " + student.getLastName())
                .isRepeating(false).build();
        enrollments.add(dto);

        if (cls != null) {
            AssignmentDto a = AssignmentDto.builder()
                    .id(assignmentIdGen.getAndIncrement())
                    .enrollment(dto.getId())
                    .schoolClass(cls.getCode()).schoolClassName(cls.getName())
                    .assignmentDate(LocalDate.of(
                            "SY2024".equals(schoolYear) ? 2024 : 2025, 9, 1))
                    .status(IEnumAssignmentStatus.Types.DEFINITIVE)
                    .build();
            dto.getAssignments().add(a);
            assignments.add(a);
        }

        switch (status) {
            case CONFIRMED, PAID -> {
                dto.getPayments().add(payment(dto, tuition * 0.5,
                        regDate.plusDays(30), "Acompte 1"));
                dto.getPayments().add(payment(dto, tuition * 0.5,
                        LocalDate.of(dto.getRegistrationDate().getYear(), 10, 15),
                        "Solde"));
            }
            case PARTIALLY_PAID -> dto.getPayments().add(payment(dto, tuition * 0.4,
                    regDate.plusDays(30), "Acompte partiel"));
            default -> { /* no payment */ }
        }
        return dto;
    }

    private PaymentDto payment(EnrollmentDto parent, double amount,
                               LocalDate date, String note) {
        long idx = paymentIdGen.getAndIncrement();
        PaymentDto p = PaymentDto.builder()
                .id(idx)
                .enrollment(parent.getId())
                .amount(amount).paymentDate(date)
                .paymentMethod(IEnumPaymentMethod.Types.TRANSFER)
                .reference("PAY-" + String.format("%06d", idx))
                .notes(note).build();
        payments.add(p);

        receipts.add(ReceiptDto.builder()
                .id(receiptIdGen.getAndIncrement())
                .recipientName(parent.getStudentName())
                .recipientProfile("FAMILY")
                .read(true)
                .readDate(date.atStartOfDay()).build());
        return p;
    }

    /* ════════════════════════════════════════════════════════════════
     * TIMETABLES
     * ════════════════════════════════════════════════════════════════ */

    private void initTimetables() {
        String[][] weekTemplate = {
                {"MONDAY", "08:30", "10:00", "FRAN", null, null, "SCHEDULED"},
                {"MONDAY", "10:15", "11:45", "MATHS", null, null, "SCHEDULED"},
                {"MONDAY", "13:30", "14:30", "ANG", "TCH-00201", "INFO-01", "SCHEDULED"},
                {"MONDAY", "14:45", "15:45", "EPS", "TCH-00203", "GYM-01", "SCHEDULED"},
                {"TUESDAY", "08:30", "10:00", "MATHS", null, null, "SCHEDULED"},
                {"TUESDAY", "10:15", "11:45", "FRAN", null, null, "SCHEDULED"},
                {"TUESDAY", "13:30", "14:30", "SCIV", "TCH-00206", null, "SCHEDULED"},
                {"TUESDAY", "14:45", "15:45", "ARTS", "TCH-00204", "SALLE-101", "SCHEDULED"},
                {"WEDNESDAY", "08:30", "10:00", "FRAN", null, null, "SCHEDULED"},
                {"WEDNESDAY", "10:15", "11:15", "MUS", "TCH-00205", "SALLE-101", "SCHEDULED"},
                {"THURSDAY", "08:30", "10:00", "MATHS", null, null, "SCHEDULED"},
                {"THURSDAY", "10:15", "11:45", "HIST", null, null, "SCHEDULED"},
                {"THURSDAY", "13:30", "14:30", "EMC", null, null, "SCHEDULED"},
                {"THURSDAY", "14:45", "15:45", "ANG", "TCH-00202", "INFO-01", "SCHEDULED"},
                {"FRIDAY", "08:30", "10:00", "FRAN", null, null, "SCHEDULED"},
                {"FRIDAY", "10:15", "11:45", "MATHS", null, null, "SCHEDULED"},
                {"FRIDAY", "13:30", "14:30", "SCIV", "TCH-00206", null, "SCHEDULED"},
                {"FRIDAY", "14:45", "15:45", "EPS", "TCH-00203", "GYM-01", "SCHEDULED"},
        };

        String[][] variantTemplate = {
                {"MONDAY", "08:30", "10:00", "FRAN", null, null, "SCHEDULED"},
                {"MONDAY", "10:15", "11:45", "MATHS", null, null, "SCHEDULED"},
                {"MONDAY", "13:30", "14:30", "ANG", "TCH-00201", "INFO-01", "SCHEDULED"},
                {"MONDAY", "14:45", "15:45", "EPS", "TCH-00203", "GYM-01", "SCHEDULED"},
                {"TUESDAY", "08:30", "10:00", "MATHS", null, null, "SCHEDULED"},
                {"TUESDAY", "10:15", "11:45", "FRAN", null, null, "SCHEDULED"},
                {"TUESDAY", "13:30", "14:30", "SCIV", "TCH-00206", null, "POSTPONED"},
                {"TUESDAY", "14:45", "15:45", "ARTS", "TCH-00204", "SALLE-101", "SCHEDULED"},
                {"WEDNESDAY", "08:30", "10:00", "FRAN", null, null, "SCHEDULED"},
                {"WEDNESDAY", "10:15", "11:15", "MUS", "TCH-00205", "SALLE-101", "SCHEDULED"},
                {"THURSDAY", "08:30", "10:00", "MATHS", null, null, "SCHEDULED"},
                {"THURSDAY", "10:15", "11:45", "HIST", null, null, "POSTPONED"},
                {"THURSDAY", "13:30", "14:30", "EMC", null, null, "SCHEDULED"},
                {"THURSDAY", "14:45", "15:45", "ANG", "TCH-00202", "INFO-01", "SCHEDULED"},
                {"FRIDAY", "08:30", "10:00", "FRAN", null, null, "SCHEDULED"},
                {"FRIDAY", "10:15", "11:45", "MATHS", null, null, "SCHEDULED"},
                {"FRIDAY", "13:30", "14:30", "SCIV", "TCH-00206", null, "SCHEDULED"},
                {"FRIDAY", "14:45", "15:45", "EPS", "TCH-00203", "GYM-01", "SCHEDULED"},
        };

        // 1. SY2025 — current timetables for all 10 active classes
        List<SchoolClassDto> active = schoolClasses.stream()
                .filter(c -> c.getStatus() == IEnumClassStatus.Types.ACTIVE
                        && !c.getCode().endsWith("-2027"))
                .collect(Collectors.toList());

        for (int idx = 0; idx < active.size(); idx++) {
            SchoolClassDto cls = active.get(idx);
            boolean useVariant = (idx == 0);
            String[][] template = useVariant ? variantTemplate : weekTemplate;
            buildTimetable(cls.getCode(), "SY2025", cls, template,
                    "TT-SY2025-" + cls.getCode(),
                    "Emploi du temps " + cls.getName(),
                    IEnumTimetableStatus.Types.ACTIVE,
                    "TCH-" + String.format("%05d", 100 + idx + 1),
                    idx);
        }

        // 2. SY2024 — historical timetables (archived)
        List<SchoolClassDto> historical = schoolClasses.stream()
                .filter(c -> c.getStatus() != IEnumClassStatus.Types.ACTIVE
                        && !c.getCode().endsWith("-2027"))
                .collect(Collectors.toList());

        for (int idx = 0; idx < historical.size(); idx++) {
            SchoolClassDto cls = historical.get(idx);
            buildTimetable(cls.getCode(), "SY2024", cls, weekTemplate,
                    "TT-SY2024-" + cls.getCode(),
                    "Emploi du temps " + cls.getName() + " (2024-2025)",
                    IEnumTimetableStatus.Types.ARCHIVED,
                    "TCH-" + String.format("%05d", 100 + idx + 1),
                    idx + 100);
        }

        // 3. SY2026 — draft timetables for the first two classes
        List<SchoolClassDto> sy2026 = active.subList(0, Math.min(2, active.size()));
        for (int idx = 0; idx < sy2026.size(); idx++) {
            SchoolClassDto cls = sy2026.get(idx);
            buildTimetable(cls.getCode(), "SY2026", cls, weekTemplate,
                    "TT-SY2026-" + cls.getCode(),
                    "Emploi du temps prévisionnel " + cls.getName(),
                    IEnumTimetableStatus.Types.DRAFT,
                    "TCH-" + String.format("%05d", 100 + idx + 1),
                    idx + 200);
        }

        // 4. SY2027 — draft timetables for the first three 2027 classes
        List<SchoolClassDto> sy2027 = schoolClasses.stream()
                .filter(c -> c.getCode().endsWith("-2027"))
                .collect(Collectors.toList());
        for (int idx = 0; idx < Math.min(3, sy2027.size()); idx++) {
            SchoolClassDto cls = sy2027.get(idx);
            buildTimetable(cls.getCode(), "SY2027", cls, weekTemplate,
                    "TT-SY2027-" + cls.getCode(),
                    "Emploi du temps prévisionnel " + cls.getName(),
                    IEnumTimetableStatus.Types.DRAFT,
                    "TCH-" + String.format("%05d", 100 + idx + 1),
                    idx + 300);
        }
    }

    private void buildTimetable(String classCode, String yearCode, SchoolClassDto cls,
                                String[][] template, String ttCode, String ttName,
                                IEnumTimetableStatus.Types status,
                                String classTeacherCode, int seed) {
        SchoolYearDto year = cls.getSchoolYearRef() != null ? cls.getSchoolYearRef()
                : schoolYears.stream().filter(y -> y.getCode().equals(yearCode))
                .findFirst().orElse(null);

        TimetableDto tt = TimetableDto.builder()
                .id(timetableIdGen.getAndIncrement())
                .code(ttCode).name(ttName)
                .schoolClass(classCode)
                .schoolClassName(cls != null ? cls.getName() : classCode)
                .startDate(year != null ? year.getStartDate() : SY2025_START)
                .endDate(year != null ? year.getEndDate() : SY2025_END)
                .status(status)
                .slots(new ArrayList<>()).build();
        timetables.add(tt);

        int defaultRoomIdx = (seed % TOTAL_CLASSES) + 1;

        for (String[] t : template) {
            DayOfWeek dow = DayOfWeek.valueOf(t[0]);
            LocalTime start = LocalTime.parse(t[1]);
            LocalTime end = LocalTime.parse(t[2]);
            String subjectCode = t[3];
            String teacherCode = t[4] != null ? t[4] : classTeacherCode;
            String roomCode = t[5] != null ? t[5] : ("SALLE-" + (100 + defaultRoomIdx));
            IEnumTimeSlotStatus.Types slotStatus = IEnumTimeSlotStatus.Types.valueOf(t[6]);

            TimetableSlotDto slot = TimetableSlotDto.builder()
                    .id(timetableSlotIdGen.getAndIncrement())
                    .title(subjectCode + " — " + (cls != null ? cls.getName() : classCode))
                    .description("Créneau hebdomadaire")
                    .owner(teacherCode).location(roomCode)
                    .dayOfWeek(dow).startTime(start).endTime(end)
                    .status(slotStatus)
                    .timetable(ttCode)
                    .subject(subjectCode).teacher(teacherCode).room(roomCode)
                    .build();
            tt.getSlots().add(slot);
            timetableSlots.add(slot);
        }
    }

    /* ════════════════════════════════════════════════════════════════
     * MESSAGES
     * ════════════════════════════════════════════════════════════════ */

    private void initMessages() {
        message("Réunion parents-professeurs",
                "La réunion annuelle aura lieu le 15 mars à 18h. Merci de confirmer.",
                "Direction", IEnumMessagePriority.Types.HIGH,
                IEnumMessageType.Types.ANNOUNCEMENT, IEnumMessageStatus.Types.SENT,
                List.of("FAMILY", "TEACHER"), List.of("CP", "CM2"),
                SEED_NOW.minusDays(5), 200, 130);
        message("Fermeture exceptionnelle",
                "L'école sera fermée le 2 mai en raison d'une journée pédagogique.",
                "Vie scolaire", IEnumMessagePriority.Types.MEDIUM,
                IEnumMessageType.Types.ALERT, IEnumMessageStatus.Types.SENT,
                List.of("TEACHER", "STAFF", "FAMILY"), List.of(),
                SEED_NOW.minusDays(3), 240, 180);
        message("Campagne de vaccination",
                "Une campagne de vaccination est organisée le 20 novembre.",
                "Infirmerie", IEnumMessagePriority.Types.MEDIUM,
                IEnumMessageType.Types.INFO, IEnumMessageStatus.Types.SENT,
                List.of("FAMILY"), List.of(),
                SEED_NOW.minusDays(2), 200, 120);
        message("Bulletins du 1er bimestre disponibles",
                "Les bulletins du premier bimestre sont disponibles dans votre espace parent.",
                "Direction", IEnumMessagePriority.Types.MEDIUM,
                IEnumMessageType.Types.INFO, IEnumMessageStatus.Types.SENT,
                List.of("FAMILY"), List.of(),
                SEED_NOW.minusDays(8), 200, 165);
        message("Rappel : sortie au musée",
                "N'oubliez pas l'autorisation signée pour la sortie du 30 novembre.",
                "Vie scolaire", IEnumMessagePriority.Types.HIGH,
                IEnumMessageType.Types.ALERT, IEnumMessageStatus.Types.SENT,
                List.of("FAMILY"), List.of("CM1-A", "CM1-B"),
                SEED_NOW.minusHours(30), 40, 22);
        message("Sortie au musée",
                "Sortie pédagogique pour les CM2 au musée d'Aquitaine.",
                "Vie scolaire", IEnumMessagePriority.Types.MEDIUM,
                IEnumMessageType.Types.INFO, IEnumMessageStatus.Types.DRAFT,
                List.of("FAMILY"), List.of("CM2-A", "CM2-B"),
                SEED_NOW.minusHours(6), 0, 0);
        message("Alerte météo",
                "Alerte orange vent — pas de sortie en extérieur demain.",
                "Direction", IEnumMessagePriority.Types.HIGH,
                IEnumMessageType.Types.ALERT, IEnumMessageStatus.Types.DRAFT,
                List.of("TEACHER", "STAFF"), List.of(),
                SEED_NOW.minusHours(2), 0, 0);
        message("Vœux de fin d'année",
                "Bonne fin d'année à toutes les familles et bonnes vacances !",
                "Direction", IEnumMessagePriority.Types.LOW,
                IEnumMessageType.Types.INFO, IEnumMessageStatus.Types.ARCHIVED,
                List.of("FAMILY", "TEACHER", "STAFF"), List.of(),
                SEED_NOW.minusDays(300), 240, 220);
        message("Conseils de classe du 2e trimestre",
                "Les conseils de classe se tiendront la semaine du 10 mars.",
                "Direction", IEnumMessagePriority.Types.MEDIUM,
                IEnumMessageType.Types.ANNOUNCEMENT, IEnumMessageStatus.Types.ARCHIVED,
                List.of("TEACHER"), List.of(),
                SEED_NOW.minusDays(280), 23, 23);
        message("Photo de classe",
                "La photo de classe aura lieu le 5 décembre au matin.",
                "Vie scolaire", IEnumMessagePriority.Types.LOW,
                IEnumMessageType.Types.INFO, IEnumMessageStatus.Types.SENT,
                List.of("FAMILY"), List.of(),
                SEED_NOW.minusDays(1), 200, 90);
        message("Menu cantine — semaine 47",
                "Le menu de la semaine est disponible sur le portail.",
                "Restauration", IEnumMessagePriority.Types.LOW,
                IEnumMessageType.Types.INFO, IEnumMessageStatus.Types.SENT,
                List.of("FAMILY", "STAFF"), List.of(),
                SEED_NOW.minusHours(48), 220, 145);
        message("Grève nationale — service minimum",
                "En raison du mouvement social, le service minimum sera assuré.",
                "Direction", IEnumMessagePriority.Types.HIGH,
                IEnumMessageType.Types.ALERT, IEnumMessageStatus.Types.SENT,
                List.of("FAMILY", "TEACHER", "STAFF"), List.of(),
                SEED_NOW.minusDays(4), 240, 210);
        message("Remise des livrets",
                "Les livrets du premier bimestre seront remis le 12 décembre.",
                "Direction", IEnumMessagePriority.Types.MEDIUM,
                IEnumMessageType.Types.ANNOUNCEMENT, IEnumMessageStatus.Types.SENT,
                List.of("FAMILY"), List.of(),
                SEED_NOW.minusDays(6), 200, 155);
        message("Formation numérique enseignants",
                "Formation obligatoire sur les nouveaux outils numériques le 8 décembre.",
                "DSI", IEnumMessagePriority.Types.MEDIUM,
                IEnumMessageType.Types.INFO, IEnumMessageStatus.Types.SENT,
                List.of("TEACHER"), List.of(),
                SEED_NOW.minusDays(7), 23, 18);

        // ── SY2027 planning messages ────────────────────────────────────
        message("Pré-inscriptions rentrée 2027",
                "Les pré-inscriptions pour la rentrée 2027-2028 sont ouvertes.",
                "Direction", IEnumMessagePriority.Types.MEDIUM,
                IEnumMessageType.Types.ANNOUNCEMENT, IEnumMessageStatus.Types.SENT,
                List.of("FAMILY"), List.of(),
                SEED_NOW.minusDays(2), 200, 45);
        message("Calendrier scolaire 2027-2028",
                "Le calendrier officiel 2027-2028 est disponible sur le portail.",
                "Direction", IEnumMessagePriority.Types.LOW,
                IEnumMessageType.Types.INFO, IEnumMessageStatus.Types.DRAFT,
                List.of("FAMILY", "TEACHER", "STAFF"), List.of(),
                SEED_NOW.minusHours(8), 0, 0);
        message("Projet cantine — circuit court 2028",
                "Présentation du projet cantine circuit court pour 2028.",
                "Direction", IEnumMessagePriority.Types.MEDIUM,
                IEnumMessageType.Types.INFO, IEnumMessageStatus.Types.DRAFT,
                List.of("FAMILY"), List.of(),
                SEED_NOW.minusHours(3), 0, 0);
        message("Réunion préparatoire 2027-2028",
                "Réunion de préparation de l'année scolaire 2027-2028.",
                "Direction", IEnumMessagePriority.Types.MEDIUM,
                IEnumMessageType.Types.ANNOUNCEMENT, IEnumMessageStatus.Types.SENT,
                List.of("TEACHER", "STAFF"), List.of(),
                SEED_NOW.minusDays(4), 35, 20);
    }

    private void message(String title, String content, String sender,
                         IEnumMessagePriority.Types priority,
                         IEnumMessageType.Types type, IEnumMessageStatus.Types status,
                         List<String> profiles, List<String> levels,
                         LocalDateTime sendDate, int total, int read) {
        MessageDto dto = MessageDto.builder()
                .id(messageIdGen.getAndIncrement())
                .title(title).content(content).sender(sender)
                .sendDate(sendDate).expiryDate(sendDate.plusDays(30))
                .priority(priority).type(type).status(status)
                .targetProfiles(new ArrayList<>(profiles))
                .targetLevels(new ArrayList<>(levels))
                .targetClasses(new ArrayList<>())
                .totalRecipients(total).readCount(read)
                .receipts(new ArrayList<>()).attachments(new ArrayList<>())
                .build();
        messages.add(dto);

        int sampleCount = Math.min(6, total);
        for (int i = 0; i < sampleCount; i++) {
            boolean wasRead = (i * 6) < (read * 6.0 / Math.max(1, sampleCount));
            ReceiptDto r = ReceiptDto.builder()
                    .id(receiptIdGen.getAndIncrement())
                    .recipientName("Destinataire " + (i + 1))
                    .recipientProfile(profiles.get(i % profiles.size()))
                    .read(wasRead)
                    .readDate(wasRead ? sendDate.plusDays(1) : null)
                    .build();
            dto.getReceipts().add(r);
            receipts.add(r);
        }
    }

    /* ════════════════════════════════════════════════════════════════
     * SURVEYS
     * ════════════════════════════════════════════════════════════════ */

    private void initSurveys() {
        SurveyDto s1 = survey("SRV-2026-001", "Climat scolaire 2025-2026",
                "Enquête annuelle sur le climat scolaire",
                IEnumSurveyStatus.Types.ACTIVE,
                List.of("FAMILY", "TEACHER", "STAFF"),
                SEED_NOW.minusDays(10), SEED_NOW.plusDays(20));
        SurveyQuestionDto s1q1 = question(s1,
                "Notez la qualité des relations entre élèves.",
                IEnumQuestionType.Types.RATING, true, null);
        SurveyQuestionDto s1q2 = question(s1,
                "Notez la qualité des relations élèves-enseignants.",
                IEnumQuestionType.Types.RATING, true, null);
        SurveyQuestionDto s1q3 = question(s1,
                "Notez la qualité des infrastructures.",
                IEnumQuestionType.Types.RATING, true, null);
        SurveyQuestionDto s1q4 = question(s1,
                "Que pensez-vous des installations sportives ?",
                IEnumQuestionType.Types.TEXT, false, null);
        SurveyQuestionDto s1q5 = question(s1,
                "Quel est le principal point à améliorer ?",
                IEnumQuestionType.Types.CHOICE, true,
                List.of("Relations", "Infrastructures", "Communication", "Restauration", "Autre"));
        for (int i = 1; i <= 24; i++) {
            String resp = (i % 3 == 0) ? "TEACHER" : ((i % 3 == 1) ? "FAMILY" : "STAFF");
            answer(s1q1.getId(), resp, 3 + (i % 3), null);
            answer(s1q2.getId(), resp, 4 + (i % 2), null);
            answer(s1q3.getId(), resp, 3 + (i % 3), null);
            if (i % 4 == 0) {
                answer(s1q4.getId(), resp, 0,
                        "Bonnes installations, gymnase parfois occupé.");
            }
            if (i % 5 == 0) {
                answer(s1q5.getId(), resp, 0, "Relations");
            }
        }

        SurveyDto s2 = survey("SRV-2026-002", "Satisfaction des familles",
                "Recueil de l'avis des familles (rentrée 2025)",
                IEnumSurveyStatus.Types.CLOSED,
                List.of("FAMILY"),
                SEED_NOW.minusDays(60), SEED_NOW.minusDays(10));
        SurveyQuestionDto s2q1 = question(s2, "Êtes-vous satisfait de la communication ?",
                IEnumQuestionType.Types.RATING, true, null);
        SurveyQuestionDto s2q2 = question(s2, "Quel service devrait être amélioré ?",
                IEnumQuestionType.Types.CHOICE, true,
                List.of("Restauration", "Accueil", "Infirmerie", "Autre"));
        SurveyQuestionDto s2q3 = question(s2, "Recommanderiez-vous l'école ?",
                IEnumQuestionType.Types.CHOICE, true, null);
        for (int i = 1; i <= 40; i++) {
            answer(s2q1.getId(), "FAMILY", 3 + (i % 3), null);
            answer(s2q2.getId(), "FAMILY", 0,
                    List.of("Restauration", "Accueil", "Infirmerie", "Autre").get(i % 4));
            answer(s2q3.getId(), "FAMILY", 0, i % 8 == 0 ? "false" : "true");
        }

        SurveyDto s3 = survey("SRV-2025-003", "Satisfaction cantine 2024-2025",
                "Retour des familles sur la restauration scolaire",
                IEnumSurveyStatus.Types.CLOSED,
                List.of("FAMILY"),
                LocalDate.of(2024, 12, 1).atStartOfDay(),
                LocalDate.of(2025, 1, 15).atStartOfDay());
        SurveyQuestionDto s3q1 = question(s3, "Notez la qualité des repas.",
                IEnumQuestionType.Types.RATING, true, null);
        SurveyQuestionDto s3q2 = question(s3, "Notez l'accueil au self.",
                IEnumQuestionType.Types.RATING, true, null);
        for (int i = 1; i <= 50; i++) {
            answer(s3q1.getId(), "FAMILY", 2 + (i % 4), null);
            answer(s3q2.getId(), "FAMILY", 3 + (i % 3), null);
        }

        SurveyDto s4 = survey("SRV-2026-003", "Bien-être au travail (enseignants)",
                "Enquête interne sur la qualité de vie au travail",
                IEnumSurveyStatus.Types.ACTIVE,
                List.of("TEACHER", "STAFF"),
                SEED_NOW.minusDays(5), SEED_NOW.plusDays(15));
        SurveyQuestionDto s4q1 = question(s4, "Notez votre charge de travail.",
                IEnumQuestionType.Types.RATING, true, null);
        SurveyQuestionDto s4q2 = question(s4, "Notez la qualité des relations professionnelles.",
                IEnumQuestionType.Types.RATING, true, null);
        SurveyQuestionDto s4q3 = question(s4, "Souhaitez-vous plus de formations ?",
                IEnumQuestionType.Types.CHOICE, false, null);
        for (int i = 1; i <= 18; i++) {
            String resp = (i % 4 == 0) ? "STAFF" : "TEACHER";
            answer(s4q1.getId(), resp, 2 + (i % 4), null);
            answer(s4q2.getId(), resp, 4 + (i % 2), null);
            if (i % 3 == 0) answer(s4q3.getId(), resp, 0, "true");
        }

        SurveyDto s5 = survey("SRV-2026-004", "Préparation rentrée 2026",
                "Consultation des familles pour la rentrée prochaine",
                IEnumSurveyStatus.Types.DRAFT,
                List.of("FAMILY"),
                SEED_NOW.plusDays(30), SEED_NOW.plusDays(60));
        question(s5, "Quel est votre souhait pour l'année prochaine ?",
                IEnumQuestionType.Types.CHOICE, true,
                List.of("Maintien de la classe", "Changement de niveau", "Autre"));
        question(s5, "Autres remarques ?",
                IEnumQuestionType.Types.TEXT, false, null);

        SurveyDto s6 = survey("SRV-2024-001", "Satisfaction rentrée 2023",
                "Enquête de satisfaction de la rentrée 2023",
                IEnumSurveyStatus.Types.CLOSED,
                List.of("FAMILY"),
                LocalDate.of(2023, 9, 15).atStartOfDay(),
                LocalDate.of(2023, 10, 15).atStartOfDay());
        SurveyQuestionDto s6q1 = question(s6, "Notez l'accueil de la rentrée.",
                IEnumQuestionType.Types.RATING, true, null);
        for (int i = 1; i <= 30; i++) {
            answer(s6q1.getId(), "FAMILY", 3 + (i % 3), null);
        }

        // ── SY2027 planning survey ──────────────────────────────────────
        SurveyDto s7 = survey("SRV-2027-001", "Préparation rentrée 2027-2028",
                "Consultation des familles pour la rentrée 2027-2028",
                IEnumSurveyStatus.Types.ACTIVE,
                List.of("FAMILY"),
                SEED_NOW.minusDays(3), SEED_NOW.plusDays(45));
        SurveyQuestionDto s7q1 = question(s7,
                "Souhaitez-vous inscrire votre enfant en CP pour 2027 ?",
                IEnumQuestionType.Types.CHOICE, true,
                List.of("Oui", "Non", "Peut-être"));
        SurveyQuestionDto s7q2 = question(s7,
                "Notez votre satisfaction globale (prévisionnelle).",
                IEnumQuestionType.Types.RATING, false, null);
        SurveyQuestionDto s7q3 = question(s7,
                "Points d'amélioration souhaités pour 2027-2028 ?",
                IEnumQuestionType.Types.TEXT, false, null);
        for (int i = 1; i <= 20; i++) {
            answer(s7q1.getId(), "FAMILY", 0,
                    List.of("Oui", "Non", "Peut-être").get(i % 3));
            if (i % 2 == 0) answer(s7q2.getId(), "FAMILY", 3 + (i % 3), null);
            if (i % 5 == 0) answer(s7q3.getId(), "FAMILY", 0,
                    "Plus d'activités périscolaires");
        }
    }

    private SurveyDto survey(String code, String title, String description,
                             IEnumSurveyStatus.Types status,
                             List<String> profiles, LocalDateTime start, LocalDateTime end) {
        SurveyDto dto = SurveyDto.builder()
                .id(surveyIdGen.getAndIncrement())
                .code(code).title(title).description(description).status(status)
                .targetProfiles(new ArrayList<>(profiles))
                .startDate(start).endDate(end)
                .questions(new ArrayList<>()).results(new ArrayList<>()).build();
        surveys.add(dto);
        return dto;
    }

    private SurveyQuestionDto question(SurveyDto parent, String text,
                                       IEnumQuestionType.Types type,
                                       boolean required, List<String> options) {
        SurveyQuestionDto q = SurveyQuestionDto.builder()
                .id(questionIdGen.getAndIncrement())
                .text(text).type(type).required(required).options(options).build();
        parent.getQuestions().add(q);
        questions.add(q);
        return q;
    }

    private void answer(Long questionId, String respondent, int rating, String text) {
        SurveyQuestionSurveyQuestionAnswerDto a = SurveyQuestionSurveyQuestionAnswerDto.builder()
                .questionId(questionId)
                .respondentProfile(respondent)
                .respondentId("Anonymous " + respondent)
                .value(text != null ? text : String.valueOf(rating))
                .submittedAt(SEED_NOW.minusDays(5)).build();
        a.setId(answerIdGen.getAndIncrement());
        answers.add(a);
    }

    /* ════════════════════════════════════════════════════════════════
     * CALENDAR EVENTS — anchored on the actual current month (TODAY)
     *
     * Layout: TODAY − 7  …  TODAY + 50
     *   • Past week  — past meetings / exams
     *   • Today      — one event
     *   • This week  — SCHEDULED
     *   • Next weeks — SCHEDULED
     *   • Look-ahead — SCHEDULED (some recurring)
     * ════════════════════════════════════════════════════════════════ */

    private void initCalendarEvents() {
        /* ── PAST WEEK (TODAY-7 .. TODAY-1) ───────────────────────────── */
        event("Conseil des maîtres",
                "Réunion hebdomadaire des enseignants",
                TODAY.minusDays(6).atTime(17, 0), 90,
                "Salle des maîtres", "#2E7D32",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("enseignants@jules-ferry.edu"),
                null,
                null,
                null,
                null);

        event("Évaluation P2 — Mathématiques (CM2)",
                "Épreuve du bimestre en cours",
                TODAY.minusDays(5).atTime(8, 30), 90,
                "Salle CM2-A", "#C2185B",
                IEnumEventCategory.Types.EXAM,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.HIGH,
                List.of("familles-cm2@jules-ferry.fr", "prof.9@jules-ferry.edu"),
                null,
                null,
                null,
                null);

        event("Évaluation P2 — Français (CM1)",
                "Épreuve du bimestre en cours",
                TODAY.minusDays(4).atTime(8, 30), 90,
                "Salle CM1-A", "#C2185B",
                IEnumEventCategory.Types.EXAM,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.HIGH,
                List.of("familles-cm1@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Réunion pédagogique",
                "Coordination des équipes pédagogiques",
                TODAY.minusDays(3).atTime(16, 0), 60,
                "Salle des maîtres", "#2E7D32",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("enseignants@jules-ferry.edu"),
                null,
                null,
                null,
                null);

        event("Cross de l'école",
                "Cross annuel — toutes les classes",
                TODAY.minusDays(2).atTime(9, 0), 180,
                "Parc bordelais", "#43A047",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("familles@jules-ferry.fr", "prof.3@jules-ferry.edu"),
                null,
                null,
                null,
                null);

        event("Conseil de classe CP-A",
                "Bilan du bimestre en cours",
                TODAY.minusDays(1).atTime(17, 30), 90,
                "Salle des maîtres", "#1976D2",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("prof.1@jules-ferry.edu", "direction@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        /* ── TODAY ────────────────────────────────────────────────────── */
        event("Conseil d'école",
                "Conseil d'école du trimestre en cours",
                TODAY.atTime(18, 0), 120,
                "Salle des maîtres", "#37474F",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.HIGH,
                List.of("direction@jules-ferry.fr", "parents@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        /* ── THIS WEEK (TODAY+1 .. TODAY+7) ───────────────────────────── */
        event("Réunion parents CP",
                "Réunion d'information pour les familles de CP",
                TODAY.plusDays(1).atTime(18, 0), 90,
                "Salle CP-A", "#6A1B9A",
                IEnumEventCategory.Types.PARENT_MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("familles-cp@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Conseil de classe CP-B",
                "Bilan du bimestre en cours",
                TODAY.plusDays(2).atTime(17, 30), 90,
                "Salle des maîtres", "#1976D2",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("prof.2@jules-ferry.edu", "direction@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Piscine — cycle natation CM1",
                "Séance hebdomadaire de natation",
                TODAY.plusDays(3).atTime(9, 30), 120,
                "Piscine municipale", "#0288D1",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("prof.3@jules-ferry.edu", "familles-cm1@jules-ferry.fr"),
                "FREQ=WEEKLY;BYDAY=WE;UNTIL=20260630T235959",
                TODAY.plusMonths(6).atTime(23, 59, 59),
                null, null);

        event("Réunion parents CE1",
                "Réunion d'information pour les familles de CE1",
                TODAY.plusDays(4).atTime(18, 0), 90,
                "Salle CE1-A", "#6A1B9A",
                IEnumEventCategory.Types.PARENT_MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("familles-ce1@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Atelier numérique",
                "Atelier d'initiation aux outils numériques pour les enseignants",
                TODAY.plusDays(5).atTime(16, 30), 120,
                "Salle informatique", "#00838F",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("enseignants@jules-ferry.edu"),
                null, null,
                "https://visio.jules-ferry.fr/atelier-num",
                null);

        event("Concert de Noël",
                "Concert des élèves — ouvert aux familles",
                TODAY.plusDays(6).atTime(18, 30), 120,
                "Gymnase", "#D32F2F",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.HIGH,
                List.of("familles@jules-ferry.fr", "enseignants@jules-ferry.edu"),
                null,
                null,
                null,
                null);

        event("Sortie au musée d'Aquitaine",
                "Sortie pédagogique CM1 — histoire",
                TODAY.plusDays(7).atTime(9, 0), 300,
                "Musée d'Aquitaine", "#F9A825",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("familles@jules-ferry.fr", "prof.7@jules-ferry.edu"),
                null,
                null,
                null,
                null);

        /* ── NEXT WEEK (TODAY+8 .. TODAY+14) ──────────────────────────── */
        event("Vacances scolaires — début",
                "Début des congés scolaires",
                TODAY.plusDays(8).atTime(0, 0), 14 * 24 * 60,
                "—", "#9E9E9E",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.LOW,
                List.of(),
                null,
                null,
                null,
                null);

        event("Conseil de classe CE1-A",
                "Bilan du bimestre",
                TODAY.plusDays(15).atTime(17, 30), 90,
                "Salle des maîtres", "#1976D2",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("prof.3@jules-ferry.edu", "direction@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Conseil de discipline",
                "Réunion du conseil de discipline",
                TODAY.plusDays(9).atTime(15, 0), 60,
                "Salle des maîtres", "#455A64",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.URGENT,
                List.of("direction@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Tournoi de handball inter-classes",
                "Tournoi de handball pour les CM1/CM2",
                TODAY.plusDays(11).atTime(13, 30), 180,
                "Gymnase", "#43A047",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("prof.3@jules-ferry.edu"),
                null,
                null,
                null,
                null);

        event("Cinéma — film documentaire",
                "Projection d'un documentaire pour les CE2",
                TODAY.plusDays(12).atTime(14, 0), 120,
                "Cinéma Utopia", "#7E57C2",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("prof.3@jules-ferry.edu"),
                null,
                null,
                null,
                null);

        event("Café des parents",
                "Rencontre informelle parents-enseignants",
                TODAY.plusDays(13).atTime(8, 30), 90,
                "Hall principal", "#6A1B9A",
                IEnumEventCategory.Types.PARENT_MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.LOW,
                List.of("familles@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Fin des vacances scolaires",
                "Reprise des cours",
                TODAY.plusDays(22).atTime(8, 0), 60,
                "—", "#9E9E9E",
                IEnumEventCategory.Types.PARENT_MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.LOW,
                List.of(), null,
                null,
                null,
                null);

        /* ── WEEK AFTER (TODAY+15 .. TODAY+21) ────────────────────────── */
        event("Réunion parents CM2",
                "Préparation de l'entrée au collège",
                TODAY.plusDays(16).atTime(18, 0), 90,
                "Amphithéâtre", "#6A1B9A",
                IEnumEventCategory.Types.PARENT_MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.HIGH,
                List.of("familles-cm2@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Atelier théâtre",
                "Atelier théâtre pour les CM2",
                TODAY.plusDays(17).atTime(14, 0), 90,
                "Salle des maîtres", "#7E57C2",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.LOW,
                List.of("prof.5@jules-ferry.edu"),
                "FREQ=WEEKLY;BYDAY=TH;UNTIL=20260630T235959",
                TODAY.plusMonths(4).atTime(23, 59, 59),
                null, null);

        event("Conseil de classe CE2-A",
                "Bilan du bimestre",
                TODAY.plusDays(18).atTime(17, 30), 90,
                "Salle des maîtres", "#1976D2",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("prof.5@jules-ferry.edu", "direction@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Formation secourisme PSC1",
                "Formation PSC1 pour les enseignants volontaires",
                TODAY.plusDays(19).atTime(9, 0), 420,
                "Salle des maîtres", "#00838F",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("enseignants@jules-ferry.edu"),
                null,
                null,
                null,
                null);

        event("Spectacle de fin d'année",
                "Spectacle de fin d'année présenté par les élèves",
                TODAY.plusDays(20).atTime(18, 30), 150,
                "Gymnase", "#D32F2F",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.HIGH,
                List.of("familles@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Fête de l'école",
                "Kermesse de fin d'année",
                TODAY.plusDays(21).atTime(10, 0), 300,
                "Cour de récréation", "#F9A825",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("familles@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        /* ── LOOK-AHEAD (TODAY+22 .. TODAY+50) ────────────────────────── */
        event("Journée portes ouvertes",
                "Accueil des familles pour la prochaine rentrée",
                TODAY.plusDays(24).atTime(9, 0), 240,
                "Hall principal", "#00838F",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("familles-futures@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Exposition Art à l'école",
                "Exposition des œuvres des élèves",
                TODAY.plusDays(27).atTime(17, 0), 180,
                "Hall principal", "#7E57C2",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.LOW,
                List.of("familles@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Réunion parents CM1",
                "Réunion d'information pour les familles de CM1",
                TODAY.plusDays(29).atTime(18, 0), 90,
                "Salle CM1-A", "#6A1B9A",
                IEnumEventCategory.Types.PARENT_MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("familles-cm1@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Conseil de classe CM1-A",
                "Bilan du trimestre",
                TODAY.plusDays(31).atTime(17, 30), 90,
                "Salle des maîtres", "#1976D2",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("prof.7@jules-ferry.edu", "direction@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Conseil de classe CM2-A",
                "Bilan du trimestre",
                TODAY.plusDays(34).atTime(17, 30), 90,
                "Salle des maîtres", "#1976D2",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("prof.9@jules-ferry.edu", "direction@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Remise des prix",
                "Remise des prix de fin d'année",
                TODAY.plusDays(38).atTime(17, 0), 90,
                "Gymnase", "#C2185B",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.HIGH,
                List.of("familles@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Conseil d'école — dernier trimestre",
                "Conseil d'école de fin d'année",
                TODAY.plusDays(41).atTime(18, 0), 120,
                "Salle des maîtres", "#37474F",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.HIGH,
                List.of("direction@jules-ferry.fr", "parents@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Pré-inscriptions rentrée prochaine",
                "Ouverture des pré-inscriptions pour la rentrée",
                TODAY.plusDays(44).atTime(9, 0), 480,
                "Secrétariat", "#00838F",
                IEnumEventCategory.Types.SCHOOL_EVENT,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.HIGH,
                List.of("familles-futures@jules-ferry.fr"),
                null,
                null,
                null,
                null);

        event("Réunion préparatoire rentrée",
                "Réunion de préparation de la rentrée prochaine",
                TODAY.plusDays(47).atTime(16, 30), 120,
                "Salle des maîtres", "#2E7D32",
                IEnumEventCategory.Types.MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.NORMAL,
                List.of("enseignants@jules-ferry.edu"),
                null,
                null,
                null,
                null);

        event("Remise des livrets de fin d'année",
                "Remise des livrets aux familles",
                TODAY.plusDays(50).atTime(17, 0), 120,
                "Salles de classe", "#C2185B",
                IEnumEventCategory.Types.PARENT_MEETING,
                IEnumTimeSlotStatus.Types.SCHEDULED,
                IEnumEventPriority.Types.HIGH,
                List.of("familles@jules-ferry.fr"),
                null,
                null,
                null,
                null);
    }

    /**
     * Builds a {@link CalendarEventDto} aligned with the current DTO shape.
     *
     * <p>Fields present: {@code title}, {@code description}, {@code owner},
     * {@code startTime}, {@code endTime}, {@code allDay}, {@code location},
     * {@code color}, {@code category}, {@code status}, {@code priority},
     * {@code participants}, {@code recurring} (derived), {@code recurrenceRule},
     * {@code recurrenceEnd}, {@code videoConferenceUrl}, {@code cancellationReason},
     * {@code additionalFiles}.
     *
     * <p>Fields removed compared to the previous version: {@code reminders} and
     * {@code documents} — they no longer exist on the DTO.
     */
    private void event(String title, String description,
                       LocalDateTime start, int durationMin,
                       String location, String color,
                       IEnumEventCategory.Types category,
                       IEnumTimeSlotStatus.Types status,
                       IEnumEventPriority.Types priority,
                       List<String> participants,
                       String recurrenceRule,
                       LocalDateTime recurrenceEnd,
                       String videoConferenceUrl,
                       String cancellationReason) {

        boolean recurring = recurrenceRule != null && !recurrenceRule.isBlank();

        CalendarEventDto dto = CalendarEventDto.builder()
                .id(calendarEventIdGen.getAndIncrement())
                .title(title)
                .description(description)
                .owner("Direction")
                .startTime(start)
                .endTime(start.plusMinutes(durationMin))
                .allDay(durationMin > 20 * 60)
                .location(location)
                .color(color)
                .category(category)
                .status(status)
                .priority(priority)
                .participants(new ArrayList<>(participants))
                .recurring(recurring)
                .recurrenceRule(recurrenceRule)
                .recurrenceEnd(recurrenceEnd)
                .videoConferenceUrl(videoConferenceUrl)
                .cancellationReason(cancellationReason)
                .additionalFiles(new ArrayList<>())
                .build();

        calendarEvents.add(dto);

        // Empty bucket — filled by seedMulti(...) during seedAllFiles()
        calendarEventFiles.put(dto.getId(), new HashMap<>());
    }

    /* ════════════════════════════════════════════════════════════════
     * KPIs
     * ════════════════════════════════════════════════════════════════ */

    private void initKpis() {
        kpi("Taux de réussite global", "Taux de réussite au niveau primaire",
                IEnumKpiCategory.Types.ACADEMIC, "%", 88.5, 92.0, 80.0,
                IEnumKpiType.Types.WARNING, IEnumEnabledBinaryStatus.Types.ENABLED,
                IEnumKpiFrequency.Types.MONTHLY, IEnumKpiWidgetType.Types.GAUGE);

        kpi("Taux d'absentéisme", "Absentéisme moyen par élève",
                IEnumKpiCategory.Types.ATTENDANCE, "jours", 4.8, 4.0, 8.0,
                IEnumKpiType.Types.WARNING, IEnumEnabledBinaryStatus.Types.ENABLED,
                IEnumKpiFrequency.Types.DAILY, IEnumKpiWidgetType.Types.NUMBER);

        kpi("Satisfaction des familles", "Satisfaction moyenne des familles",
                IEnumKpiCategory.Types.SATISFACTION, "%", 82.0, 85.0, 65.0,
                IEnumKpiType.Types.OK, IEnumEnabledBinaryStatus.Types.ENABLED,
                IEnumKpiFrequency.Types.MONTHLY, IEnumKpiWidgetType.Types.GAUGE);

        kpi("Budget par élève", "Coût moyen par élève",
                IEnumKpiCategory.Types.FINANCIAL, "€", 6800.0, 6500.0, 7500.0,
                IEnumKpiType.Types.WARNING, IEnumEnabledBinaryStatus.Types.ENABLED,
                IEnumKpiFrequency.Types.QUARTERLY, IEnumKpiWidgetType.Types.NUMBER);

        kpi("Taux de présence enseignants", "Présence des enseignants",
                IEnumKpiCategory.Types.SATISFACTION, "%", 96.5, 98.0, 90.0,
                IEnumKpiType.Types.OK, IEnumEnabledBinaryStatus.Types.ENABLED,
                IEnumKpiFrequency.Types.WEEKLY, IEnumKpiWidgetType.Types.GAUGE);

        kpi("Élèves par classe", "Moyenne élèves par classe",
                IEnumKpiCategory.Types.ACADEMIC, "élèves", 20.0, 22.0, 25.0,
                IEnumKpiType.Types.OK, IEnumEnabledBinaryStatus.Types.ENABLED,
                IEnumKpiFrequency.Types.MONTHLY, IEnumKpiWidgetType.Types.NUMBER);
    }

    private void kpi(String name, String description, IEnumKpiCategory.Types category, String unit,
                     Double current, Double target, Double threshold,
                     IEnumKpiType.Types kpiType, IEnumEnabledBinaryStatus.Types status,
                     IEnumKpiFrequency.Types freq, IEnumKpiWidgetType.Types widget) {
        kpis.add(KpiDto.builder()
                .id(kpiIdGen.getAndIncrement())
                .name(name)
                .description(description)
                .category(category)
                .unit(unit)
                .currentValue(current)
                .targetValue(target)
                .alertThreshold(threshold)
                .type(kpiType)
                .status(status)
                .calculationFrequency(freq)
                .lastCalculated(SEED_NOW.minusDays(2))
                .widgetType(widget)
                .build());
    }

    /* ════════════════════════════════════════════════════════════════
     * COMPLIANCE / SECURITY
     * ════════════════════════════════════════════════════════════════ */

    private void initComplianceAndSecurity() {
        compliances.add(ComplianceDto.builder()
                .id(complianceIdGen.getAndIncrement()).code("GDPR-2025")
                .name("RGPD 2025").description("Conformité RGPD école primaire")
                .status(IEnumComplianceStatus.Types.COMPLIANT)
                .assessmentDate(LocalDate.of(2025, 2, 15))
                .nextAssessmentDate(LocalDate.of(2026, 2, 15))
                .responsible("Mme Ben Salah").notes("Tous les processus conformes")
                .build());
        compliances.add(ComplianceDto.builder()
                .id(complianceIdGen.getAndIncrement()).code("EDU-NAT-2025")
                .name("Conformité Éducation Nationale")
                .description("Respect des programmes et obligations de service")
                .status(IEnumComplianceStatus.Types.IN_PROGRESS)
                .assessmentDate(LocalDate.of(2025, 3, 1))
                .nextAssessmentDate(LocalDate.of(2026, 3, 1))
                .responsible("M. Khelifi").notes("Audit prévu en mars 2026")
                .build());
        compliances.add(ComplianceDto.builder()
                .id(complianceIdGen.getAndIncrement()).code("HYG-2025")
                .name("Conformité hygiène et sécurité")
                .description("Contrôles HACCP cantine et sécurité incendie")
                .status(IEnumComplianceStatus.Types.COMPLIANT)
                .assessmentDate(LocalDate.of(2025, 9, 10))
                .nextAssessmentDate(LocalDate.of(2026, 9, 10))
                .responsible("M. Zouari").notes("Contrôle commission de sécurité OK")
                .build());

        riskAssessments.add(RiskAssessmentDto.builder()
                .id(riskAssessmentIdGen.getAndIncrement())
                .name("Sécurité informatique 2025")
                .riskLevel(IEnumRiskLevel.Types.MEDIUM).category("CYBERSECURITY")
                .description("Risque de fuite de données via phishing")
                .assessmentDate(LocalDate.of(2025, 1, 15))
                .reviewDate(LocalDate.of(2026, 1, 15))
                .mitigationPlan("MFA + formation phishing")
                .responsible("M. Ferchichi")
                .status(IEnumRiskAssessmentStatus.Types.IN_PROGRESS)
                .notes("Déploiement MFA prévu en Q1 2026").build());
        riskAssessments.add(RiskAssessmentDto.builder()
                .id(riskAssessmentIdGen.getAndIncrement())
                .name("Sécurité incendie")
                .riskLevel(IEnumRiskLevel.Types.LOW).category("SAFETY")
                .description("Contrôle annuel des extincteurs et issues de secours")
                .assessmentDate(LocalDate.of(2025, 9, 1))
                .reviewDate(LocalDate.of(2026, 9, 1))
                .mitigationPlan("Formation exercice évacuation annuelle")
                .responsible("M. Zouari")
                .status(IEnumRiskAssessmentStatus.Types.CLOSED)
                .notes("Exercice évacuation réalisé le 15/09/2025").build());
        riskAssessments.add(RiskAssessmentDto.builder()
                .id(riskAssessmentIdGen.getAndIncrement())
                .name("Allergies alimentaires")
                .riskLevel(IEnumRiskLevel.Types.HIGH).category("HEALTH")
                .description("Gestion des PAI et allergies en cantine")
                .assessmentDate(LocalDate.of(2025, 9, 5))
                .reviewDate(LocalDate.of(2026, 2, 5))
                .mitigationPlan("Affichage PAI + formation personnel cantine")
                .responsible("Mme Bouhlel")
                .status(IEnumRiskAssessmentStatus.Types.IN_PROGRESS)
                .notes("Formation en cours").build());

        incidents.add(IncidentDto.builder()
                .id(incidentIdGen.getAndIncrement()).code("INC-2025-001")
                .title("Phishing signalé")
                .description("Email de phishing reçu par 3 enseignants")
                .severity(IEnumIncidentSeverity.Types.HIGH)
                .status(IEnumIncidentStatus.Types.RESOLVED)
                .reportedDate(SEED_NOW.minusDays(20))
                .resolvedDate(SEED_NOW.minusDays(18))
                .reportedBy("Mme Martin").assignedTo("M. Ferchichi")
                .resolutionNotes("Personnel informé, règles firewall mises à jour").build());
        incidents.add(IncidentDto.builder()
                .id(incidentIdGen.getAndIncrement()).code("INC-2025-002")
                .title("Chute dans la cour")
                .description("Chute d'un élève de CE1, entorse légère")
                .severity(IEnumIncidentSeverity.Types.LOW)
                .status(IEnumIncidentStatus.Types.RESOLVED)
                .reportedDate(SEED_NOW.minusDays(11))
                .resolvedDate(SEED_NOW.minusDays(11))
                .reportedBy("Mme Martin").assignedTo("Mme Bouhlel")
                .resolutionNotes("Élève vu par infirmerie, parents prévenus").build());
        incidents.add(IncidentDto.builder()
                .id(incidentIdGen.getAndIncrement()).code("INC-2025-003")
                .title("Dégât des eaux")
                .description("Fuite plomberie sous-sol bâtiment B")
                .severity(IEnumIncidentSeverity.Types.MEDIUM)
                .status(IEnumIncidentStatus.Types.INVESTIGATING)
                .reportedDate(SEED_NOW.minusDays(4))
                .reportedBy("M. Zouari").assignedTo("M. Zouari")
                .resolutionNotes("Intervention plombier programmée").build());
        incidents.add(IncidentDto.builder()
                .id(incidentIdGen.getAndIncrement()).code("INC-2025-004")
                .title("Conflit entre élèves")
                .description("Altercation verbale entre deux élèves de CM1")
                .severity(IEnumIncidentSeverity.Types.LOW)
                .status(IEnumIncidentStatus.Types.RESOLVED)
                .reportedDate(SEED_NOW.minusDays(6))
                .resolvedDate(SEED_NOW.minusDays(5))
                .reportedBy("M. Lefevre").assignedTo("Mme Dridi")
                .resolutionNotes("Médiation réalisée avec les deux familles").build());

        retentionPolicies.add(RetentionPolicyDto.builder()
                .id(retentionPolicyIdGen.getAndIncrement()).code("RET-STUDENT")
                .name("Conservation dossiers élèves").dataCategory("STUDENT_RECORDS")
                .retentionYears(5).autoPurge(true)
                .effectiveDate(LocalDate.of(2020, 1, 1))
                .status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .notes("Conservation 5 ans après la sortie").build());
        retentionPolicies.add(RetentionPolicyDto.builder()
                .id(retentionPolicyIdGen.getAndIncrement()).code("RET-STAFF")
                .name("Conservation dossiers du personnel").dataCategory("STAFF_RECORDS")
                .retentionYears(10).autoPurge(false)
                .effectiveDate(LocalDate.of(2020, 1, 1))
                .status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .notes("Archivage légal 10 ans").build());
        retentionPolicies.add(RetentionPolicyDto.builder()
                .id(retentionPolicyIdGen.getAndIncrement()).code("RET-AUDIT")
                .name("Conservation journaux d'audit").dataCategory("AUDIT_LOGS")
                .retentionYears(3).autoPurge(true)
                .effectiveDate(LocalDate.of(2022, 1, 1))
                .status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .notes("Purge automatique après 3 ans").build());
    }

    /* ════════════════════════════════════════════════════════════════
     * REPORTS
     * ════════════════════════════════════════════════════════════════ */

    private void initReports() {
        reports.add(ReportDto.builder()
                .id(reportIdGen.getAndIncrement()).code("RPT-2025-001")
                .name("Bilan académique P1").type(IEnumReportType.Types.ACADEMIC)
                .description("Résultats du premier bimestre")
                .format("PDF").schedule("MONTHLY").status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .parameters(Map.of("dateFrom", "2025-09-01", "dateTo", "2025-10-17"))
                .recipients(List.of("direction@jules-ferry.fr", "adjoint@jules-ferry.fr"))
                .lastGeneratedAt(SEED_NOW.minusDays(28)).lastGeneratedBy("admin").build());
        reports.add(ReportDto.builder()
                .id(reportIdGen.getAndIncrement()).code("RPT-2025-002")
                .name("Rapport financier 2025").type(IEnumReportType.Types.FINANCE)
                .description("Exécution budgétaire annuelle")
                .format("XLSX").schedule("YEARLY").status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .recipients(List.of("comptable@jules-ferry.fr")).build());
        reports.add(ReportDto.builder()
                .id(reportIdGen.getAndIncrement()).code("RPT-2025-003")
                .name("Rapport de fréquentation").type(IEnumReportType.Types.ATTENDANCE)
                .description("Taux de présence hebdomadaire")
                .format("PDF").schedule("WEEKLY").status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .recipients(List.of("direction@jules-ferry.fr")).build());
        reports.add(ReportDto.builder()
                .id(reportIdGen.getAndIncrement()).code("RPT-2025-004")
                .name("Satisfaction familles").type(IEnumReportType.Types.ATTENDANCE)
                .description("Synthèse des enquêtes de satisfaction")
                .format("PDF").schedule("QUARTERLY").status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .recipients(List.of("direction@jules-ferry.fr")).build());
        reports.add(ReportDto.builder()
                .id(reportIdGen.getAndIncrement()).code("RPT-2025-005")
                .name("Incidents sécurité").type(IEnumReportType.Types.ACADEMIC)
                .description("Récapitulatif des incidents de sécurité")
                .format("PDF").schedule("MONTHLY").status(IEnumEnabledBinaryStatus.Types.DISABLED)
                .recipients(List.of("direction@jules-ferry.fr")).build());
    }

    /* ════════════════════════════════════════════════════════════════
     * REGULATIONS
     * ════════════════════════════════════════════════════════════════ */

    private void initRegulations() {
        regulations.add(RegulationDto.builder()
                .id(regulationIdGen.getAndIncrement())
                .category(IEnumRegulationCategory.Types.GRADING)
                .key("grading.passing-grade").mode(IEnumRegulationMode.Types.VALUE)
                .valueType(IEnumRegulationValueType.Types.INTEGER).value("10")
                .scopeType(IEnumRegulationScopeType.Types.TENANT).scopeRef(null)
                .description("Note minimale de validation")
                .effectiveFrom(LocalDate.of(2024, 9, 1))
                .status(IEnumEnabledBinaryStatus.Types.ENABLED).build());

        regulations.add(RegulationDto.builder()
                .id(regulationIdGen.getAndIncrement())
                .category(IEnumRegulationCategory.Types.ATTENDANCE)
                .key("attendance.max-absences").mode(IEnumRegulationMode.Types.VALUE)
                .valueType(IEnumRegulationValueType.Types.INTEGER).value("20")
                .scopeType(IEnumRegulationScopeType.Types.TENANT).scopeRef(null)
                .description("Nombre maximal d'absences non justifiées par an")
                .effectiveFrom(LocalDate.of(2024, 9, 1))
                .status(IEnumEnabledBinaryStatus.Types.ENABLED).build());

        regulations.add(RegulationDto.builder()
                .id(regulationIdGen.getAndIncrement())
                .category(IEnumRegulationCategory.Types.GRADING)
                .key("grading.normalize").mode(IEnumRegulationMode.Types.SCRIPT)
                .scriptLanguage(IEnumScriptLanguage.Types.GROOVY)
                .script("def max = input.maxGrade() ?: 20\n"
                        + "def pct = (input.grade() / max) * 100\n"
                        + "return Math.round(pct * 100) / 100.0")
                .inputType("com.edyra.rules.grading.GradeInput")
                .outputType("java.lang.Double")
                .scriptHash(Integer.toHexString("normalize".hashCode()))
                .scopeType(IEnumRegulationScopeType.Types.LEVEL).scopeRef("ELEMENTARY")
                .description("Normalisation d'une note en pourcentage")
                .effectiveFrom(LocalDate.of(2024, 9, 1))
                .status(IEnumEnabledBinaryStatus.Types.ENABLED).build());
    }

    /* ════════════════════════════════════════════════════════════════
     * DEPARTMENTS & SERVICES
     * ════════════════════════════════════════════════════════════════ */

    private void initDepartmentsAndServices() {
        // 1. Pédagogique
        DepartmentDto pedagogical = department("Pédagogique",
                "Département pédagogique — enseignement primaire",
                IEnumDepartmentType.Types.ACADEMIC, "STF-00002", "Campus principal");
        service(pedagogical, "Élémentaire", "Service de l'enseignement élémentaire",
                IEnumServiceType.Types.PEDAGOGICAL, "STF-00002");
        service(pedagogical, "Maternelle", "Service de l'enseignement maternel",
                IEnumServiceType.Types.PEDAGOGICAL, "STF-00010");
        service(pedagogical, "Langues", "Service des langues vivantes",
                IEnumServiceType.Types.PEDAGOGICAL, "TCH-00201");
        service(pedagogical, "Sciences", "Service des sciences et technologies",
                IEnumServiceType.Types.PEDAGOGICAL, "TCH-00206");
        departments.add(pedagogical);

        // 2. Administratif
        DepartmentDto admin = department("Administratif",
                "Département administratif — scolarité et finances",
                IEnumDepartmentType.Types.ADMINISTRATIVE, "STF-00003", "Campus principal");
        service(admin, "Scolarité", "Service scolarité et inscriptions",
                IEnumServiceType.Types.ADMINISTRATIVE, "STF-00003");
        service(admin, "Comptabilité", "Service comptable et financier",
                IEnumServiceType.Types.ADMINISTRATIVE, "STF-00004");
        service(admin, "Accueil", "Service d'accueil des familles",
                IEnumServiceType.Types.ADMINISTRATIVE, "STF-00003");
        departments.add(admin);

        // 3. Logistique
        DepartmentDto logistics = department("Logistique",
                "Département logistique — restauration, transport, entretien",
                IEnumDepartmentType.Types.LOGISTICS, "STF-00011", "Campus principal");
        service(logistics, "Restauration", "Service de restauration scolaire",
                IEnumServiceType.Types.LOGISTICAL, "STF-00011");
        service(logistics, "Transport", "Service de transport scolaire",
                IEnumServiceType.Types.LOGISTICAL, "STF-00011");
        service(logistics, "Entretien", "Service d'entretien et de propreté",
                IEnumServiceType.Types.LOGISTICAL, "STF-00012");
        service(logistics, "Sécurité", "Service de sécurité et de gardiennage",
                IEnumServiceType.Types.LOGISTICAL, "STF-00011");
        departments.add(logistics);

        // 4. Technique
        DepartmentDto technical = department("Technique",
                "Département technique — informatique et maintenance",
                IEnumDepartmentType.Types.TECHNICAL, "STF-00005", "Campus principal");
        service(technical, "Informatique", "Service informatique et numérique",
                IEnumServiceType.Types.TECHNICAL, "STF-00005");
        service(technical, "Maintenance", "Service de maintenance des locaux",
                IEnumServiceType.Types.TECHNICAL, "STF-00011");
        departments.add(technical);

        // 5. Santé
        DepartmentDto health = department("Santé",
                "Département santé — infirmerie et accompagnement psychologique",
                IEnumDepartmentType.Types.HEALTH, "STF-00006", "Campus principal");
        service(health, "Infirmerie", "Service de soins infirmiers",
                IEnumServiceType.Types.SUPPORT, "STF-00006");
        service(health, "Psychologie", "Service de psychologie scolaire",
                IEnumServiceType.Types.SUPPORT, "STF-00007");
        departments.add(health);

        // 6. Support
        DepartmentDto support = department("Support",
                "Département support — vie scolaire et accompagnement",
                IEnumDepartmentType.Types.SUPPORT, "STF-00007", "Campus principal");
        service(support, "Vie scolaire", "Service de la vie scolaire",
                IEnumServiceType.Types.SUPPORT, "STF-00007");
        service(support, "AESH", "Service d'accompagnement des élèves en situation de handicap",
                IEnumServiceType.Types.SUPPORT, "STF-00009");
        departments.add(support);

        // Flatten: services list is now the union of all department services.
        // (The create()/update() of DepartmentMockService re-adds them on the fly when needed.)
        for (DepartmentDto d : departments) {
            for (ServiceDto svc : d.getServices()) {
                if (services.stream().noneMatch(s -> s.getId().equals(svc.getId()))) {
                    services.add(svc);
                }
            }
        }

        log.info("Department/Service seed — {} departments / {} services",
                departments.size(), services.size());
    }

    private DepartmentDto department(String name, String description,
                                     IEnumDepartmentType.Types departmentType,
                                     String responsibleStaffCode, String site) {
        long id = departmentIdGen.getAndIncrement();
        DepartmentDto dto = DepartmentDto.builder()
                .id(id)
                .code(String.format("DEPT%06d", id))
                .name(name)
                .description(description)
                .departmentType(departmentType)
                .status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .responsibleStaffCode(responsibleStaffCode)
                .site(site)
                .services(new ArrayList<>())
                .additionalFiles(new ArrayList<>())
                .build();
        departmentFiles.put(id, new HashMap<>());
        return dto;
    }

    private void service(DepartmentDto parent, String name, String description,
                         IEnumServiceType.Types serviceType, String responsibleStaffCode) {
        long id = serviceIdGen.getAndIncrement();
        ServiceDto dto = ServiceDto.builder()
                .id(id)
                .code(String.format("SRVC%06d", id))
                .name(name)
                .description(description)
                .serviceType(serviceType)
                .status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .responsibleStaffCode(responsibleStaffCode)
                .site(parent.getSite())
                .departmentCode(parent.getCode())
                .additionalFiles(new ArrayList<>())
                .build();
        parent.getServices().add(dto);
        serviceFiles.put(id, new HashMap<>());
    }
    /* ════════════════════════════════════════════════════════════════
     * SETTINGS
     * ════════════════════════════════════════════════════════════════ */

    private void initSettings() {
        settings.add(SettingsDto.builder()
                .id(settingsIdGen.getAndIncrement())
                .timeFormat("HH:mm")
                .emailNotifications(true).pushNotifications(true).smsNotifications(false)
                .notificationLevel("ALL")
                .emailSender("noreply@jules-ferry.fr")
                .emailReplyTo("contact@jules-ferry.fr")
                .smsProvider("Twilio")
                .sessionTimeoutMinutes(30).maxLoginAttempts(5)
                .twoFactorAuthRequired(false)
                .passwordPolicy("MEDIUM").passwordMinLength(8)
                .requireSpecialChar(true).requireNumber(true).requireUppercase(true)
                .lockoutDurationMinutes(15)
                .syncEnabled(false).syncFrequency("DAILY").allowPublicApi(false)
                .defaultReportFormat("PDF").defaultTemplate("standard")
                .autoGenerateReports(true).reportFooter("Généré par EDYRA PILOT")
                .includeSchoolLogoInReport(true)
                .defaultTheme("LIGHT").compactLayout(false).showTips(true)
                .menuCollapseMode("AUTO")
                .debugMode(false).logLevel("INFO").enableAuditTrail(true)
                .dataRetentionDays(365).backupSchedule("DAILY")
                .systemEmail("admin@jules-ferry.fr").enableCaching(true)
                .extraSettings(new HashMap<>())
                .build());
    }

    /* ════════════════════════════════════════════════════════════════
     * AUDIT LOGS
     * ════════════════════════════════════════════════════════════════ */

    private void initAuditLogs() {
        auditLog("u.dir", "Mme Ben Salah", "VIEW_STUDENT_DATA", "Student: STU-00001",
                IEnumAuditResult.Types.SUCCESS, "Consultation fiche élève",
                "10.0.0.12", SEED_NOW.minusDays(1).minusHours(2));
        auditLog("u.dir", "Mme Ben Salah", "EXPORT_REPORT", "Report: RPT-2025-001",
                IEnumAuditResult.Types.SUCCESS, "Export PDF bilan P1",
                "10.0.0.12", SEED_NOW.minusDays(2).minusHours(5));
        auditLog("u.admin", "Slim Hamdi", "UPDATE_ENROLLMENT", "Enrollment: 42",
                IEnumAuditResult.Types.SUCCESS, "Mise à jour statut inscription",
                "10.0.0.15", SEED_NOW.minusDays(4));
        auditLog("u.tech", "Anis Ferchichi", "VIEW_AUDIT_LOG", "AuditLog",
                IEnumAuditResult.Types.SUCCESS, "Consultation journaux",
                "10.0.0.20", SEED_NOW.minusDays(7));
        auditLog("u.unknown", "Inconnu", "LOGIN", "Account: unknown",
                IEnumAuditResult.Types.FAILURE, "Mot de passe incorrect",
                "203.0.113.7", SEED_NOW.minusDays(9));
        auditLog("u.health", "Fatma Bouhlel", "VIEW_MEDICAL_DATA", "Student: STU-00005",
                IEnumAuditResult.Types.SUCCESS, "Consultation dossier médical",
                "10.0.0.31", SEED_NOW.minusDays(12));
        auditLog("u.finance", "Nadia Saidi", "EXPORT_REPORT", "Report: RPT-2025-002",
                IEnumAuditResult.Types.SUCCESS, "Export financier annuel",
                "10.0.0.18", SEED_NOW.minusDays(15));
        auditLog("u.dir", "Mme Ben Salah", "DELETE_MESSAGE", "Message: 3",
                IEnumAuditResult.Types.FAILURE, "Suppression refusée (déjà envoyé)",
                "10.0.0.12", SEED_NOW.minusDays(21));
        auditLog("u.health", "Fatma Bouhlel", "UPDATE_MEDICAL_PAI", "Student: STU-00042",
                IEnumAuditResult.Types.SUCCESS, "Mise à jour du PAI (allergie)",
                "10.0.0.31", SEED_NOW.minusDays(3).minusHours(8));
        auditLog("u.tech", "Anis Ferchichi", "BACKUP_RUN", "System",
                IEnumAuditResult.Types.SUCCESS, "Sauvegarde quotidienne effectuée",
                "10.0.0.20", SEED_NOW.minusDays(1).minusHours(6));
    }

    private void auditLog(String userId, String userName, String action, String target,
                          IEnumAuditResult.Types result, String details, String ip,
                          LocalDateTime timestamp) {
        auditLogs.add(AuditLogDto.builder()
                .id(auditLogIdGen.getAndIncrement())
                .userId(userId).userName(userName)
                .action(action).target(target)
                .timestamp(timestamp)
                .ipAddress(ip).userAgent("Mozilla/5.0")
                .result(result).details(details).build());
    }

    /* ════════════════════════════════════════════════════════════════
     * PERFORMANCE
     * ════════════════════════════════════════════════════════════════ */

    private void initPerformances() {
        String[] subjectCodes = {"FRAN", "MATHS", "SCIV", "HIST", "ANG"};

        for (SchoolClassDto cls : schoolClasses) {
            if (!cls.getCode().endsWith("-2027")
                    && cls.getStatus() == IEnumClassStatus.Types.ACTIVE) {
                for (String subj : subjectCodes) {
                    addPerformance(cls.getName(), subj, 2025);
                }
            }
        }
        for (SchoolClassDto cls : schoolClasses) {
            if (!cls.getCode().endsWith("-2027")) {
                for (String subj : subjectCodes) {
                    addPerformance(cls.getName(), subj, 2024);
                }
            }
        }
        // SY2027 planning snapshots
        for (SchoolClassDto cls : schoolClasses) {
            if (!cls.getCode().endsWith("-2027")) continue;
            for (String subj : subjectCodes) {
                addPerformance(cls.getName(), subj, 2027);
            }
        }
    }

    private void addPerformance(String className, String subjectName, int year) {
        boolean planning = (year >= 2027);

        double avg = planning ? 11.5 + RNG.nextDouble() * 4.0
                : 12.0 + RNG.nextDouble() * 6.0;
        double pass = planning ? 70.0 + RNG.nextDouble() * 15.0
                : 75.0 + RNG.nextDouble() * 20.0;
        double bench = 12.0 + RNG.nextDouble() * 4.0;
        double prev = avg - 0.3 + RNG.nextDouble() * 0.6;
        double estab = 13.5 + RNG.nextDouble() * 2.0;
        double prog = (avg - prev) / prev * 100.0;
        double satisf = 70.0 + RNG.nextDouble() * 25.0;

        performances.add(PerformanceDto.builder()
                .id(performanceIdGen.getAndIncrement())
                .className(className).subjectName(subjectName).year(year)
                .averageScore(round2(avg))
                .passRate(round2(pass))
                .studentCount(planning ? 0 : STUDENTS_PER_CLASS)
                .benchmark(round2(bench))
                .standardDeviation(round2(1.5 + RNG.nextDouble()))
                .previousYearAverage(round2(prev))
                .rank(1 + RNG.nextInt(10))
                .establishmentAverage(round2(estab))
                .progressRate(round2(prog))
                .satisfactionRate(round2(satisf))
                .absenteeismDays(planning ? 0 : 3 + RNG.nextInt(8))
                .topScore(planning ? 0 : 17 + RNG.nextInt(4))
                .lowScore(planning ? 0 : 5 + RNG.nextInt(5))
                .build());
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    /* ════════════════════════════════════════════════════════════════
     * RESOLVE REFERENCES
     * ════════════════════════════════════════════════════════════════ */

    private void resolveReferences() {
        int staffSubjectRefs = 0, teacherStaffRefs = 0;

        for (StaffDto s : staff) {
            if (s.getMainSubject() == null) continue;
            subjects.stream()
                    .filter(sub -> sub.getCode().equals(s.getMainSubject()))
                    .findFirst()
                    .ifPresent(s::setMainSubjectRef);
            if (s.getMainSubjectRef() != null) staffSubjectRefs++;
        }

        for (TeacherDto t : teachers) {
            if (t.getStaffRef() != null) {
                teacherStaffRefs++;
                continue;
            }
            staff.stream()
                    .filter(s -> s.getCode().equals(t.getStaff()))
                    .findFirst()
                    .ifPresent(t::setStaffRef);
            if (t.getStaffRef() != null) teacherStaffRefs++;
        }

        int fatherRefs = 0, motherRefs = 0;
        Map<String, ParentDto> parentsByCode = parents.stream()
                .collect(Collectors.toMap(ParentDto::getCode, p -> p, (a, b) -> a));
        for (StudentParentLinkDto link : studentParentLinks) {
            if (link.getFather() != null && link.getFatherRef() == null) {
                ParentDto p = parentsByCode.get(link.getFather());
                if (p != null) link.setFatherRef(toParentMin(p));
            }
            if (link.getMother() != null && link.getMotherRef() == null) {
                ParentDto p = parentsByCode.get(link.getMother());
                if (p != null) link.setMotherRef(toParentMin(p));
            }
            if (link.getFatherRef() != null) fatherRefs++;
            if (link.getMotherRef() != null) motherRefs++;
        }

        Map<String, StudentDto> studentsByCode = students.stream()
                .collect(Collectors.toMap(StudentDto::getCode, s -> s, (a, b) -> a));
        int enrollmentNameFixes = 0;
        for (EnrollmentDto e : enrollments) {
            StudentDto s = studentsByCode.get(e.getStudent());
            if (s != null) {
                String expected = s.getFirstName() + " " + s.getLastName();
                if (!expected.equals(e.getStudentName())) {
                    e.setStudentName(expected);
                    enrollmentNameFixes++;
                }
            }
        }

        Map<String, SchoolClassDto> classByCode = schoolClasses.stream()
                .collect(Collectors.toMap(SchoolClassDto::getCode, c -> c, (a, b) -> a));
        Map<Long, EnrollmentDto> enrollmentsById = enrollments.stream()
                .collect(Collectors.toMap(EnrollmentDto::getId, e -> e, (a, b) -> a));
        int assignmentClassFixes = 0, assignmentEnrollFixes = 0;
        for (AssignmentDto a : assignments) {
            SchoolClassDto c = classByCode.get(a.getSchoolClass());
            if (c != null && !c.getName().equals(a.getSchoolClassName())) {
                a.setSchoolClassName(c.getName());
                assignmentClassFixes++;
            }
            if (a.getEnrollment() != null && enrollmentsById.containsKey(a.getEnrollment())) {
                assignmentEnrollFixes++;
            }
        }

        int ttNameFixes = 0, slotSubjectFixes = 0, slotTeacherFixes = 0, slotRoomFixes = 0;
        Map<String, TeacherDto> teachersByCode = teachers.stream()
                .collect(Collectors.toMap(TeacherDto::getCode, t -> t, (a, b) -> a));
        Map<String, StaffDto> staffByCode = staff.stream()
                .collect(Collectors.toMap(StaffDto::getCode, s -> s, (a, b) -> a));
        Map<String, RoomDto> roomsByCode = rooms.stream()
                .collect(Collectors.toMap(RoomDto::getCode, r -> r, (a, b) -> a));
        Map<String, SubjectDto> subjectsByCode = subjects.stream()
                .collect(Collectors.toMap(SubjectDto::getCode, s -> s, (a, b) -> a));

        for (TimetableDto tt : timetables) {
            SchoolClassDto c = classByCode.get(tt.getSchoolClass());
            if (c != null && !c.getName().equals(tt.getSchoolClassName())) {
                tt.setSchoolClassName(c.getName());
                ttNameFixes++;
            }
        }
        for (TimetableSlotDto s : timetableSlots) {
            if (s.getSubject() != null && subjectsByCode.containsKey(s.getSubject()))
                slotSubjectFixes++;
            if (s.getTeacher() != null &&
                    (teachersByCode.containsKey(s.getTeacher())
                            || staffByCode.containsKey(s.getTeacher())))
                slotTeacherFixes++;
            if (s.getRoom() != null && roomsByCode.containsKey(s.getRoom()))
                slotRoomFixes++;
        }

        Map<String, ProjectDto> projectsByCode = projects.stream()
                .collect(Collectors.toMap(ProjectDto::getCode, p -> p, (a, b) -> a));
        int budgetProjectFixes = 0;
        for (BudgetDto b : budgets) {
            if (b.getProject() != null) {
                ProjectDto p = projectsByCode.get(b.getProject());
                if (p != null && !p.getName().equals(b.getProjectName())) {
                    b.setProjectName(p.getName());
                    budgetProjectFixes++;
                }
            }
        }

        Map<String, BudgetDto> budgetsByCode = budgets.stream()
                .collect(Collectors.toMap(BudgetDto::getCode, b -> b, (a, b) -> a));
        int lineBudgetRefs = 0, allocBudgetRefs = 0;
        for (BudgetLineItemDto l : budgetLineItems) {
            if (l.getBudget() != null && budgetsByCode.containsKey(l.getBudget()))
                lineBudgetRefs++;
        }
        for (BudgetAllocationDto a : budgetAllocations) {
            if (a.getBudget() != null && budgetsByCode.containsKey(a.getBudget()))
                allocBudgetRefs++;
        }

        int paymentEnrollmentRefs = 0;
        for (PaymentDto p : payments) {
            if (p.getEnrollment() != null && enrollmentsById.containsKey(p.getEnrollment()))
                paymentEnrollmentRefs++;
        }

        int studentClassRefs = (int) students.stream()
                .filter(s -> s.getClasses() != null && !s.getClasses().isEmpty()).count();
        int studentLevelRefs = (int) students.stream()
                .filter(s -> s.getLevels() != null && !s.getLevels().isEmpty()).count();

        int classSectionRefs = (int) schoolClasses.stream()
                .filter(c -> c.getSectionRef() != null).count();

        log.info("Reference resolution summary:");
        log.info("  staff.mainSubjectRef       : {} / {}", staffSubjectRefs, staff.size());
        log.info("  teacher.staffRef           : {} / {}", teacherStaffRefs, teachers.size());
        log.info("  studentParentLink.fatherRef: {} / {}", fatherRefs, studentParentLinks.size());
        log.info("  studentParentLink.motherRef: {} / {}", motherRefs, studentParentLinks.size());
        log.info("  enrollment.studentName     : ({} fixes applied)", enrollmentNameFixes);
        log.info("  assignment.schoolClassName : ({} fixes applied)", assignmentClassFixes);
        log.info("  assignment.enrollment ref  : {} / {}", assignmentEnrollFixes, assignments.size());
        log.info("  timetable.schoolClassName  : ({} fixes applied)", ttNameFixes);
        log.info("  timetableSlot.subject      : {} / {}", slotSubjectFixes, timetableSlots.size());
        log.info("  timetableSlot.teacher      : {} / {}", slotTeacherFixes, timetableSlots.size());
        log.info("  timetableSlot.room         : {} / {}", slotRoomFixes, timetableSlots.size());
        log.info("  budget.projectName         : ({} fixes applied)", budgetProjectFixes);
        log.info("  budgetLineItem.budget ref  : {} / {}", lineBudgetRefs, budgetLineItems.size());
        log.info("  budgetAllocation.budget ref: {} / {}", allocBudgetRefs, budgetAllocations.size());
        log.info("  payment.enrollment ref     : {} / {}", paymentEnrollmentRefs, payments.size());
        log.info("  schoolClass.sectionRef     : {} / {}", classSectionRefs, schoolClasses.size());
        log.info("  student.classes/levels     : {} / {} students", studentClassRefs, studentLevelRefs);
    }

    /* ════════════════════════════════════════════════════════════════
     * DASHBOARD STATS
     * ════════════════════════════════════════════════════════════════ */

    public DashboardStatsDto getDashboardStats() {
        long activeStudents = students.stream()
                .filter(s -> s.getStatus() == IEnumStudentStatus.Types.ACTIVE).count();
        long activeTeachers = teachers.stream()
                .filter(t -> t.getStatus() == IEnumTeacherStatus.Types.ACTIVE).count();
        long activeClasses = schoolClasses.stream()
                .filter(c -> c.getStatus() == IEnumClassStatus.Types.ACTIVE
                        && !c.getCode().endsWith("-2027")).count();

        double avgSuccess = performances.stream()
                .filter(p -> p.getYear() == 2025)
                .mapToDouble(PerformanceDto::getPassRate).average().orElse(0.0);
        double attendance = 100.0 - kpis.stream()
                .filter(k -> IEnumKpiCategory.Types.ATTENDANCE.equals(k.getCategory()))
                .mapToDouble(KpiDto::getCurrentValue).findFirst().orElse(0.0);

        long pending = enrollments.stream()
                .filter(e -> e.getStatus() == IEnumEnrollmentStatus.Types.PRE_ENROLLED
                        || e.getStatus() == IEnumEnrollmentStatus.Types.PROMISE
                        || e.getStatus() == IEnumEnrollmentStatus.Types.PARTIALLY_PAID)
                .count();

        BigDecimal planned = budgets.stream()
                .map(BudgetMinDto::getPlannedAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal actual = budgets.stream()
                .map(BudgetMinDto::getActualAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        double budgetUsed = planned.signum() == 0 ? 0.0
                : actual.multiply(BigDecimal.valueOf(100))
                .divide(planned, 2, RoundingMode.HALF_UP).doubleValue();

        long activeIncidents = incidents.stream()
                .filter(i -> i.getStatus() == IEnumIncidentStatus.Types.REPORTED
                        || i.getStatus() == IEnumIncidentStatus.Types.INVESTIGATING)
                .count();

        return DashboardStatsDto.builder()
                .totalStudents(activeStudents)
                .totalTeachers(activeTeachers)
                .totalClasses(activeClasses)
                .averageSuccessRate(round2(avgSuccess))
                .attendanceRate(round2(attendance))
                .pendingTasks(pending)
                .budgetUsedPercentage(round2(budgetUsed))
                .activeIncidents(activeIncidents)
                .build();
    }

    /* ════════════════════════════════════════════════════════════════
     * SEED FILES
     * ════════════════════════════════════════════════════════════════ */

    private void seedAllFiles() {
        seedMulti(institutionFiles, institutions, new String[][]{
                {"Résolution budgétaire.pdf", "application/pdf", "Résolution du conseil d'école"},
                {"Présentation CA.pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation", "Slide 1 — Contexte\nSlide 2 — Hypothèses"},
                {"Rapport financier.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "Poste;Prévu;Réalisé\nSalaires;900000;450000"},
        });
        seedMulti(parentFiles, parents, new String[][]{
                {"CIN.pdf", "application/pdf", "Copie de la carte d'identité"},
                {"Justificatif domicile.pdf", "application/pdf", "Facture EDF"},
        });
        seedMulti(staffFiles, staff, new String[][]{
                {"Contrat_travail.pdf", "application/pdf", "Contrat de travail signé"},
                {"Diplome_Master.pdf", "application/pdf", "Diplôme de Master MEEF"},
                {"Certification.pdf", "application/pdf", "Certification professionnelle"},
        });
        seedMulti(studentFiles, students, new String[][]{
                {"Fiche_inscription.pdf", "application/pdf", "Fiche d'inscription signée"},
                {"Certificat_medical.pdf", "application/pdf", "Certificat médical d'aptitude"},
                {"Photo_identite.jpg", "image/jpeg", "(binaire simulé)"},
        });
        seedMulti(academicPeriodFiles, academicPeriods, new String[][]{
                {"Calendrier_scolaire.pdf", "application/pdf", "Calendrier officiel"},
        });
        seedMulti(schoolLevelFiles, schoolLevels, new String[][]{
                {"Programme_pedagogique.pdf", "application/pdf", "Programme officiel"},
        });
        seedMulti(schoolYearFiles, schoolYears, new String[][]{
                {"Note_rentree.pdf", "application/pdf", "Note de service pour la rentrée"},
        });
        seedMulti(budgetFiles, budgets, new String[][]{
                {"Résolution_budget.pdf", "application/pdf", "Résolution approuvant le budget"},
                {"Annexe_budget.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "Poste;Prévu;Réalisé"},
        });
        seedMulti(budgetLineFiles, budgetLineItems, new String[][]{
                {"Facture_fournisseur.pdf", "application/pdf", "Facture n°2025-0123"},
                {"Bon_commande.pdf", "application/pdf", "BC n°2025-0456"},
        });
        seedMulti(budgetAllocationFiles, budgetAllocations, new String[][]{
                {"Decision_allocation.pdf", "application/pdf", "Décision formelle d'allocation"},
        });
        seedMulti(calendarEventFiles, calendarEvents, new String[][]{
                {"Ordre_du_jour.pdf", "application/pdf", "Ordre du jour de la réunion"},
                {"Compte_rendu.pdf", "application/pdf", "Compte rendu de la réunion précédente"},
                {"Support_presentation.pdf", "application/pdf",
                        "Support de présentation de la réunion"},
        });

        seedSingle(institutionSingleFile, institutions,
                "Rapport_annuel.pdf", "Rapport annuel de l'établissement");
        seedSingle(parentSingleFile, parents,
                "Attestation_scolarite.pdf", "Attestation de scolarité en cours de validité");
        seedSingle(staffSingleFile, staff,
                "Attestation_employeur.pdf", "Attestation employeur");
        seedSingle(studentSingleFile, students,
                "Certificat_scolarite.pdf", "Certificat de scolarité");

        seedSingle(academicPeriodSingleFile, academicPeriods,
                "Calendrier_bimestre.pdf", "Calendrier officiel du bimestre");
        seedSingle(schoolLevelSingleFile, schoolLevels,
                "Programme_niveau.pdf", "Programme officiel du niveau");
        seedSingle(schoolYearSingleFile, schoolYears,
                "Note_service_annee.pdf", "Note de service de l'année scolaire");
        seedSingle(budgetSingleFile, budgets,
                "Synthese_budget.pdf", "Synthèse budgétaire de l'exercice");
        seedSingle(budgetLineSingleFile, budgetLineItems,
                "Justificatif_ligne.pdf", "Justificatif de la ligne budgétaire");
        seedSingle(budgetAllocationSingleFile, budgetAllocations,
                "Justification_allocation.pdf", "Justification de l'allocation");

        seedMulti(departmentFiles, departments, new String[][]{
                {"Organigramme.pdf", "application/pdf", "Organigramme du département"},
                {"Charte.pdf", "application/pdf", "Charte de fonctionnement"},
        });
        seedMulti(serviceFiles, services, new String[][]{
                {"Reglement.pdf", "application/pdf", "Règlement intérieur du service"},
                {"Fiche_poste.pdf", "application/pdf", "Fiche de poste du responsable"},
        });

        seedSingle(departmentSingleFile, departments,
                "Presentation_departement.pdf", "Document de présentation du département");
        seedSingle(serviceSingleFile, services,
                "Presentation_service.pdf", "Document de présentation du service");

        seedImage(departmentImage, departments, "department-icon.png", "DEPT");
        seedImage(serviceImage, services, "service-icon.png", "SRVC");

        seedImage(institutionImage, institutions, "logo.png", "LOGO");
        seedImage(parentImage, parents, "avatar.png", "AVATAR");
        seedImage(staffImage, staff, "portrait.png", "PORTRAIT");
        seedImage(studentImage, students, "photo.png", "PHOTO");

        seedImage(academicPeriodImage, academicPeriods, "period-icon.png", "PERIOD");
        seedImage(schoolLevelImage, schoolLevels, "level-icon.png", "LEVEL");
        seedImage(schoolYearImage, schoolYears, "year-icon.png", "YEAR");
        seedImage(budgetImage, budgets, "budget-icon.png", "BUDGET");
        seedImage(budgetLineImage, budgetLineItems, "line-icon.png", "LINE");
        seedImage(budgetAllocationImage, budgetAllocations, "allocation-icon.png", "ALLOC");

        log.info("MockStore file seeding complete");
    }

    private <T> void seedMulti(Map<Long, Map<Long, byte[]>> storage,
                               List<? extends T> parents, String[][] templates) {
        for (T parent : parents) {
            Long parentId = extractId(parent);
            if (parentId == null) continue;
            Map<Long, byte[]> files =
                    storage.computeIfAbsent(parentId, k -> new HashMap<>());
            for (int i = 0; i < templates.length; i++) {
                Long fileId = fileIdGen.getAndIncrement();
                files.put(fileId, mockBytes(templates[i][2], 4096 + i * 1024));
            }
        }
    }

    private <T> void seedSingle(Map<Long, byte[]> storage, List<? extends T> parents,
                                String fileName, String placeholder) {
        for (T parent : parents) {
            Long id = extractId(parent);
            if (id == null) continue;
            storage.put(id, mockBytes(fileName + " — " + placeholder, 2048));
        }
    }

    private <T> void seedImage(Map<Long, byte[]> storage, List<? extends T> parents,
                               String fileName, String placeholder) {
        for (T parent : parents) {
            Long id = extractId(parent);
            if (id == null) continue;
            byte[] pngMagic = new byte[]{
                    (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A
            };
            byte[] body = mockBytes(fileName + " — " + placeholder, 1024);
            byte[] combined = new byte[pngMagic.length + body.length];
            System.arraycopy(pngMagic, 0, combined, 0, pngMagic.length);
            System.arraycopy(body, 0, combined, pngMagic.length, body.length);
            storage.put(id, combined);
        }
    }

    /* ════════════════════════════════════════════════════════════════
     * WIRE FILE METADATA INTO DTOS
     * ════════════════════════════════════════════════════════════════ */

    private void wireLinkedFileMetadata() {
        for (InstitutionDto d : institutions) {
            d.setAdditionalFiles(toInstitutionLinkedFiles(institutionFiles.get(d.getId())));
        }
        for (ParentDto p : parents) {
            p.setAdditionalFiles(toParentLinkedFiles(parentFiles.get(p.getId())));
        }
        for (StaffDto s : staff) {
            s.setAdditionalFiles(toStaffLinkedFiles(staffFiles.get(s.getId())));
        }
        for (StudentDto s : students) {
            s.setAdditionalFiles(toStudentLinkedFiles(studentFiles.get(s.getId())));
        }
        for (AcademicPeriodDto a : academicPeriods) {
            a.setAdditionalFiles(toAcademicPeriodLinkedFiles(academicPeriodFiles.get(a.getId())));
        }
        for (SchoolLevelDto l : schoolLevels) {
            l.setAdditionalFiles(toSchoolLevelLinkedFiles(schoolLevelFiles.get(l.getId())));
        }
        for (SchoolYearDto y : schoolYears) {
            y.setAdditionalFiles(toSchoolYearLinkedFiles(schoolYearFiles.get(y.getId())));
        }
        for (BudgetDto b : budgets) {
            b.setAdditionalFiles(toBudgetLinkedFiles(budgetFiles.get(b.getId())));
        }
        for (BudgetLineItemDto l : budgetLineItems) {
            l.setAdditionalFiles(toBudgetLineLinkedFiles(budgetLineFiles.get(l.getId())));
        }
        for (BudgetAllocationDto a : budgetAllocations) {
            a.setAdditionalFiles(toBudgetAllocationLinkedFiles(budgetAllocationFiles.get(a.getId())));
        }
        for (CalendarEventDto e : calendarEvents) {
            e.setAdditionalFiles(toCalendarEventLinkedFiles(calendarEventFiles.get(e.getId())));
        }

        for (InstitutionDto d : institutions) {
            if (institutionImage.containsKey(d.getId())
                    && d.getInstitutionProfile() != null) {
                d.setImagePath(imagePathFor(d.getId(), "logo.png"));
            }
        }
        for (ParentDto p : parents) {
            if (parentImage.containsKey(p.getId())) {
                p.setImagePath(imagePathFor(p.getId(), "avatar.png"));
            }
        }
        for (StaffDto s : staff) {
            if (staffImage.containsKey(s.getId())) {
                s.setImagePath(imagePathFor(s.getId(), "portrait.png"));
            }
        }
        for (StudentDto s : students) {
            if (studentImage.containsKey(s.getId())) {
                s.setImagePath(imagePathFor(s.getId(), "photo.png"));
            }
        }

        for (InstitutionDto d : institutions) {
            if (institutionSingleFile.containsKey(d.getId())) {
                d.setOriginalFileName("Rapport_annuel.pdf");
            }
        }
        for (ParentDto p : parents) {
            if (parentSingleFile.containsKey(p.getId())) {
                p.setOriginalFileName("Attestation_scolarite.pdf");
            }
        }
        for (StaffDto s : staff) {
            if (staffSingleFile.containsKey(s.getId())) {
                s.setOriginalFileName("Attestation_employeur.pdf");
            }
        }
        for (StudentDto s : students) {
            if (studentSingleFile.containsKey(s.getId())) {
                s.setOriginalFileName("Certificat_scolarite.pdf");
            }
        }

        for (DepartmentDto d : departments) {
            d.setAdditionalFiles(toDepartmentLinkedFiles(departmentFiles.get(d.getId())));
            if (departmentImage.containsKey(d.getId())) {
                d.setImagePath(imagePathFor(d.getId(), "department-icon.png"));
            }
            if (departmentSingleFile.containsKey(d.getId())) {
                d.setOriginalFileName("Presentation_departement.pdf");
            }
        }

        for (ServiceDto s : services) {
            s.setAdditionalFiles(toServiceLinkedFiles(serviceFiles.get(s.getId())));
            if (serviceImage.containsKey(s.getId())) {
                s.setImagePath(imagePathFor(s.getId(), "service-icon.png"));
            }
            if (serviceSingleFile.containsKey(s.getId())) {
                s.setOriginalFileName("Presentation_service.pdf");
            }
        }

        log.info("File metadata wired — additionalFiles populated on "
                        + "{} institutions, {} parents, {} staff, {} students, "
                        + "{} budgets (+ lines + allocations), "
                        + "{} academic periods, {} levels, {} years, "
                        + "{} calendar events, "
                        + "{} departments, {} services",
                institutions.size(), parents.size(), staff.size(), students.size(),
                budgets.size(), academicPeriods.size(), schoolLevels.size(), schoolYears.size(),
                calendarEvents.size(),
                departments.size(), services.size());
    }

    private String imagePathFor(Long id, String fileName) {
        return "/mock/images/" + id + "/" + fileName;
    }

    private List<DepartmentLinkedFileDto> toDepartmentLinkedFiles(Map<Long, byte[]> files) {
        List<DepartmentLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(DepartmentLinkedFileDto.builder()
                    .id(fileId)
                    .code("DPTLF-" + fileId)
                    .fileName("Document département " + fileId)
                    .originalFileName("document_department_" + fileId + ".pdf")
                    .path("/mock/department/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private List<ServiceLinkedFileDto> toServiceLinkedFiles(Map<Long, byte[]> files) {
        List<ServiceLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(ServiceLinkedFileDto.builder()
                    .id(fileId)
                    .code("SRVLF-" + fileId)
                    .fileName("Document service " + fileId)
                    .originalFileName("document_service_" + fileId + ".pdf")
                    .path("/mock/service/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private List<InstitutionLinkedFileDto> toInstitutionLinkedFiles(Map<Long, byte[]> files) {
        List<InstitutionLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(InstitutionLinkedFileDto.builder()
                    .id(fileId)
                    .code("ILF-" + fileId)
                    .fileName("Document " + fileId)
                    .originalFileName("document_" + fileId + ".pdf")
                    .path("/mock/institution/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private List<ParentLinkedFileDto> toParentLinkedFiles(Map<Long, byte[]> files) {
        List<ParentLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(ParentLinkedFileDto.builder()
                    .id(fileId)
                    .code("PLF-" + fileId)
                    .fileName("Justificatif " + fileId)
                    .originalFileName("justificatif_" + fileId + ".pdf")
                    .path("/mock/parent/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private List<StaffLinkedFileDto> toStaffLinkedFiles(Map<Long, byte[]> files) {
        List<StaffLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(StaffLinkedFileDto.builder()
                    .id(fileId)
                    .code("SLF-" + fileId)
                    .fileName("Document RH " + fileId)
                    .originalFileName("document_rh_" + fileId + ".pdf")
                    .path("/mock/staff/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private List<StudentLinkedFileDto> toStudentLinkedFiles(Map<Long, byte[]> files) {
        List<StudentLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(StudentLinkedFileDto.builder()
                    .id(fileId)
                    .code("STLF-" + fileId)
                    .fileName("Document élève " + fileId)
                    .originalFileName("document_eleve_" + fileId + ".pdf")
                    .path("/mock/student/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private List<AcademicPeriodLinkedFileDto> toAcademicPeriodLinkedFiles(Map<Long, byte[]> files) {
        List<AcademicPeriodLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(AcademicPeriodLinkedFileDto.builder()
                    .id(fileId)
                    .code("APLF-" + fileId)
                    .fileName("Document période " + fileId)
                    .originalFileName("periode_" + fileId + ".pdf")
                    .path("/mock/academic-period/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private List<SchoolLevelLinkedFileDto> toSchoolLevelLinkedFiles(Map<Long, byte[]> files) {
        List<SchoolLevelLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(SchoolLevelLinkedFileDto.builder()
                    .id(fileId)
                    .code("SLLF-" + fileId)
                    .fileName("Programme " + fileId)
                    .originalFileName("programme_" + fileId + ".pdf")
                    .path("/mock/school-level/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private List<SchoolYearLinkedFileDto> toSchoolYearLinkedFiles(Map<Long, byte[]> files) {
        List<SchoolYearLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(SchoolYearLinkedFileDto.builder()
                    .id(fileId)
                    .code("SYLF-" + fileId)
                    .fileName("Note de service " + fileId)
                    .originalFileName("note_service_" + fileId + ".pdf")
                    .path("/mock/school-year/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private List<BudgetLinkedFileDto> toBudgetLinkedFiles(Map<Long, byte[]> files) {
        List<BudgetLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(BudgetLinkedFileDto.builder()
                    .id(fileId)
                    .code("BLF-" + fileId)
                    .fileName("Pièce budgétaire " + fileId)
                    .originalFileName("budget_" + fileId + ".pdf")
                    .path("/mock/budget/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private List<BudgetLineLinkedFileDto> toBudgetLineLinkedFiles(Map<Long, byte[]> files) {
        List<BudgetLineLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(BudgetLineLinkedFileDto.builder()
                    .id(fileId)
                    .code("BLLF-" + fileId)
                    .fileName("Justificatif ligne " + fileId)
                    .originalFileName("justificatif_ligne_" + fileId + ".pdf")
                    .path("/mock/budget-line/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private List<BudgetAllocationLinkedFileDto> toBudgetAllocationLinkedFiles(Map<Long, byte[]> files) {
        List<BudgetAllocationLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(BudgetAllocationLinkedFileDto.builder()
                    .id(fileId)
                    .code("BALF-" + fileId)
                    .fileName("Justification allocation " + fileId)
                    .originalFileName("allocation_" + fileId + ".pdf")
                    .path("/mock/budget-allocation/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private List<CalendarEventLinkedFileDto> toCalendarEventLinkedFiles(Map<Long, byte[]> files) {
        List<CalendarEventLinkedFileDto> list = new ArrayList<>();
        if (files == null) return list;
        for (Long fileId : files.keySet()) {
            list.add(CalendarEventLinkedFileDto.builder()
                    .id(fileId)
                    .code("CELF-" + fileId)
                    .fileName("Pièce jointe événement " + fileId)
                    .originalFileName("evenement_" + fileId + ".pdf")
                    .path("/mock/calendar-event/files/" + fileId)
                    .extension("pdf")
                    .mimetype("application/pdf")
                    .build());
        }
        return list;
    }

    private Long extractId(Object obj) {
        try {
            return (Long) obj.getClass().getMethod("getId").invoke(obj);
        } catch (Exception e) {
            return null;
        }
    }

    private byte[] mockBytes(String placeholder, int targetBytes) {
        StringBuilder sb = new StringBuilder(targetBytes + 64);
        while (sb.length() < targetBytes) sb.append(placeholder).append('\n');
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /* ════════════════════════════════════════════════════════════════
     * LOOKUP HELPERS
     * ════════════════════════════════════════════════════════════════ */
    public Optional<InstitutionDto> findInstitution(Long id) {
        return institutions.stream().filter(i -> i.getId().equals(id)).findFirst();
    }

    public Optional<StudentDto> findStudent(Long id) {
        return students.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Optional<StudentDto> findStudentByCode(String code) {
        return students.stream().filter(s -> s.getCode().equals(code)).findFirst();
    }

    public Optional<StaffDto> findStaff(Long id) {
        return staff.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Optional<StaffDto> findStaffByCode(String code) {
        return staff.stream().filter(s -> s.getCode().equals(code)).findFirst();
    }

    public Optional<TeacherDto> findTeacherByStaffCode(String code) {
        return teachers.stream().filter(t -> code.equals(t.getStaff())).findFirst();
    }

    public Optional<ParentDto> findParent(Long id) {
        return parents.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    public Optional<BudgetDto> findBudget(Long id) {
        return budgets.stream().filter(b -> b.getId().equals(id)).findFirst();
    }

    public Optional<BudgetDto> findBudgetByCode(String code) {
        return budgets.stream().filter(b -> b.getCode().equals(code)).findFirst();
    }

    public Optional<BudgetLineItemDto> findLineItem(Long id) {
        return budgetLineItems.stream().filter(l -> l.getId().equals(id)).findFirst();
    }

    public Optional<BudgetAllocationDto> findAllocation(Long id) {
        return budgetAllocations.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    public Optional<ProjectDto> findProject(Long id) {
        return projects.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    public Optional<EnrollmentDto> findEnrollment(Long id) {
        return enrollments.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    public Optional<AcademicPeriodDto> findAcademicPeriod(Long id) {
        return academicPeriods.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    public Optional<SchoolLevelDto> findSchoolLevel(Long id) {
        return schoolLevels.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Optional<SchoolYearDto> findSchoolYear(Long id) {
        return schoolYears.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Optional<SchoolSectionDto> findSchoolSection(Long id) {
        return schoolSections.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Optional<SchoolSectionDto> findSchoolSectionByCode(String code) {
        return schoolSections.stream().filter(s -> s.getCode().equals(code)).findFirst();
    }

    /**
     * Sections currently usable as class divisions, sorted by {@code sortOrder}
     * (nulls last) then {@code code}.
     */
    public List<SchoolSectionDto> findActiveSectionsOrdered() {
        return schoolSections.stream()
                .filter(s -> s.getStatus() == null
                        || s.getStatus() == IEnumSectionStatus.Types.ACTIVE)
                .sorted(Comparator
                        .comparing(SchoolSectionDto::getCode,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    public Optional<SchoolClassDto> findSchoolClass(Long id) {
        return schoolClasses.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Optional<RoomDto> findRoom(Long id) {
        return rooms.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public Optional<SubjectDto> findSubject(Long id) {
        return subjects.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Optional<SubjectDto> findSubjectByCode(String code) {
        return subjects.stream().filter(s -> s.getCode().equals(code)).findFirst();
    }

    public Optional<TeacherDto> findTeacher(Long id) {
        return teachers.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    public Optional<MessageDto> findMessage(Long id) {
        return messages.stream().filter(m -> m.getId().equals(id)).findFirst();
    }

    public Optional<SurveyDto> findSurvey(Long id) {
        return surveys.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Optional<KpiDto> findKpi(Long id) {
        return kpis.stream().filter(k -> k.getId().equals(id)).findFirst();
    }

    public Optional<ComplianceDto> findCompliance(Long id) {
        return compliances.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    public Optional<IncidentDto> findIncident(Long id) {
        return incidents.stream().filter(i -> i.getId().equals(id)).findFirst();
    }

    public Optional<RetentionPolicyDto> findRetentionPolicy(Long id) {
        return retentionPolicies.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public Optional<RiskAssessmentDto> findRiskAssessment(Long id) {
        return riskAssessments.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public Optional<ReportDto> findReport(Long id) {
        return reports.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public Optional<RegulationDto> findRegulation(Long id) {
        return regulations.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public Optional<SettingsDto> findSettings(Long id) {
        return settings.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Optional<CalendarEventDto> findCalendarEvent(Long id) {
        return calendarEvents.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    public Optional<ResourceDto> findResource(Long id) {
        return resources.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public Optional<TimetableDto> findTimetable(Long id) {
        return timetables.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    public Optional<TimetableDto> findTimetableByClass(String cls) {
        return timetables.stream().filter(t -> cls.equals(t.getSchoolClass())).findFirst();
    }

    public Optional<TimetableSlotDto> findTimetableSlot(Long id) {
        return timetableSlots.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Optional<AuditLogDto> findAuditLog(Long id) {
        return auditLogs.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    public Optional<PerformanceDto> findPerformance(Long id) {
        return performances.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    public List<StaffDto> findStaffByManagerId(Long managerId) {
        return staff.stream()
                .filter(s -> Objects.equals(s.getManagerId(), managerId))
                .collect(Collectors.toList());
    }

    public List<EnrollmentDto> findEnrollmentsByYear(String schoolYear) {
        return enrollments.stream()
                .filter(e -> schoolYear.equals(e.getSchoolYear()))
                .collect(Collectors.toList());
    }

    public List<PerformanceDto> findPerformancesByYear(int year) {
        return performances.stream()
                .filter(p -> p.getYear() == year)
                .collect(Collectors.toList());
    }

    public List<TimetableDto> findTimetablesByYear(String yearCode) {
        return timetables.stream()
                .filter(t -> {
                    SchoolClassDto c = schoolClasses.stream()
                            .filter(s -> s.getCode().equals(t.getSchoolClass()))
                            .findFirst().orElse(null);
                    return c != null && yearCode.equals(c.getSchoolYear());
                })
                .collect(Collectors.toList());
    }

    public List<TimetableSlotDto> findSlotsByTimetable(String timetableCode) {
        return timetableSlots.stream()
                .filter(s -> timetableCode.equals(s.getTimetable()))
                .collect(Collectors.toList());
    }

    public List<CalendarEventDto> findCalendarEventsByCategory(IEnumEventCategory.Types cat) {
        return calendarEvents.stream()
                .filter(e -> e.getCategory() == cat)
                .collect(Collectors.toList());
    }

    public List<SurveyDto> findSurveysByStatus(IEnumSurveyStatus.Types status) {
        return surveys.stream()
                .filter(s -> s.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<SurveyQuestionSurveyQuestionAnswerDto> findAnswersByQuestion(Long questionId) {
        return answers.stream()
                .filter(a -> Objects.equals(a.getQuestionId(), questionId))
                .collect(Collectors.toList());
    }

    public Optional<DepartmentDto> findDepartment(Long id) {
        return departments.stream().filter(d -> d.getId().equals(id)).findFirst();
    }

    public Optional<DepartmentDto> findDepartmentByCode(String code) {
        return departments.stream().filter(d -> d.getCode().equals(code)).findFirst();
    }

    public Optional<ServiceDto> findService(Long id) {
        return services.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Optional<ServiceDto> findServiceByCode(String code) {
        return services.stream().filter(s -> s.getCode().equals(code)).findFirst();
    }

    public List<ServiceDto> findServicesByDepartmentCode(String departmentCode) {
        return services.stream()
                .filter(s -> Objects.equals(s.getDepartmentCode(), departmentCode))
                .collect(Collectors.toList());
    }
}