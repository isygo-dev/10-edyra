package eu.isygoit.edyra.mock;

import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * In-memory service for {@link EnrollmentDto}.
 * <p>
 * Enrollments reference real student ids from {@link StudentMockService} and
 * real class ids from {@link SchoolClassMockService}. Student names and class
 * names are resolved at runtime, not hardcoded.
 * <p>
 * The unique school-year label (e.g. {@code "2025-2026"}) is stored as a
 * {@code String} on the enrollment and matches the {@code name} of the
 * {@link eu.isygoit.dto.data.SchoolYearDto} held by the class.
 */
@Slf4j
@Service
public class EnrollmentMockService {

    /* ==================================================================
     * Mock class-id registry — mirrors the order in SchoolClassMockService
     * ================================================================== */
    private static final long CLS_CE2_A         = 1L;
    private static final long CLS_CM1_A         = 2L;
    private static final long CLS_CM2_A         = 3L;
    private static final long CLS_6A            = 4L;
    private static final long CLS_6B            = 5L;
    private static final long CLS_5D            = 6L;
    private static final long CLS_4C            = 7L;
    private static final long CLS_3A            = 8L;
    private static final long CLS_3B            = 9L;
    private static final long CLS_SECONDE_1     = 10L;
    private static final long CLS_SECONDE_2     = 11L;
    private static final long CLS_PREMIERE_S1   = 12L;
    private static final long CLS_TERMINALE_A   = 13L;
    private static final long CLS_TERMINALE_B   = 14L;
    private static final long CLS_L1_INFO_A     = 15L;
    private static final long CLS_L2_INFO_A     = 16L;
    private static final long CLS_L3_INFO_A     = 17L;
    private static final long CLS_M1_DS         = 18L;
    private static final long CLS_M2_DS         = 19L;
    private static final long CLS_PHD_CS        = 20L;
    private static final long CLS_6A_2024       = 21L;
    private static final long CLS_TERMINALE_24  = 22L;

    /* ==================================================================
     * Storage
     * ================================================================== */

    private final List<EnrollmentDto> enrollments = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong assignmentIdGenerator = new AtomicLong(1L);
    private final AtomicLong paymentIdGenerator = new AtomicLong(1L);

    private final StudentMockService studentService;
    private final SchoolClassMockService schoolClassService;

    @Autowired
    public EnrollmentMockService(StudentMockService studentService,
                                 SchoolClassMockService schoolClassService) {
        this.studentService = studentService;
        this.schoolClassService = schoolClassService;
        initMockData();
    }

    /* ==================================================================
     * Lookup helpers — unwrap ResponseEntity and resolve display names
     * ================================================================== */

    private Optional<StudentDto> lookupStudent(Long id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(studentService.findById(id).getBody());
    }

    private Optional<SchoolClassDto> lookupClass(Long id) {
        if (id == null) return Optional.empty();
        return schoolClassService.findById(id);
    }

    /** Compose the display name of a student. Example: {@code "Yasmine Trabelsi"}. */
    private String fullNameOf(StudentDto s) {
        if (s == null) return "Unknown";
        String fn = s.getFirstName() == null ? "" : s.getFirstName();
        String ln = s.getLastName() == null ? "" : s.getLastName();
        return (fn + " " + ln).trim();
    }

    /** Resolve the class display name; falls back to the id if unknown. */
    private String classNameOf(Long classId) {
        return lookupClass(classId).map(SchoolClassDto::getName).orElse("Unknown");
    }

    /**
     * Extract the school-year display name held by a class
     * (the {@code name} of the nested {@code SchoolYearDto}).
     */
    private String schoolYearNameOf(SchoolClassDto c) {
        if (c == null || c.getSchoolYear() == null) return null;
        return c.getSchoolYear().getName();
    }

    /* ==================================================================
     * Mock data
     * ================================================================== */

    private void initMockData() {
        /* ── 2025-2026 ──────────────────────────────────────────────── */

        // 1 — Yasmine Trabelsi in 6A, CONFIRMED
        EnrollmentDto e1 = newEnrollment(1L, "2025-2026",
                LocalDate.of(2025, 8, 15), IEnumEnrollmentStatus.Types.CONFIRMED,
                "0612345678", "yasmine.trabelsi@email.com",
                "10 avenue Habib Bourguiba", "Mère : 0612345679",
                "Aucune allergie", "École primaire de Tunis", "CM2", false,
                "Dossier complet");
        e1.setAssignments(new ArrayList<>(List.of(
                newAssignment(1L, e1.getId(), CLS_6A, LocalDate.of(2025, 9, 1), null,
                        IEnumAssignmentStatus.Types.DEFINITIVE))));
        e1.setPayments(new ArrayList<>(List.of(
                newPayment(1L, e1.getId(), 1500.0,
                        LocalDate.of(2025, 8, 20), "CARD", "PAY-001", "Premier paiement"))));
        enrollments.add(e1);

        // 2 — Omar Khelifi in 6B, PRE_ENROLLED
        EnrollmentDto e2 = newEnrollment(2L, "2025-2026",
                LocalDate.of(2025, 9, 5), IEnumEnrollmentStatus.Types.PRE_ENROLLED,
                "0623456789", "omar.khelifi@email.com",
                null, null, null, null, null, false,
                "En attente de documents");
        enrollments.add(e2);

        // 3 — Sarra Mansouri in 4C, PROMISE
        EnrollmentDto e3 = newEnrollment(3L, "2025-2026",
                LocalDate.of(2025, 9, 10), IEnumEnrollmentStatus.Types.PROMISE,
                "0634567890", "sarra.mansouri@email.com",
                null, null, null, null, null, false, null);
        enrollments.add(e3);

        // 4 — Hedi Gharbi in Terminale A (2024-2025), PAID — completed
        EnrollmentDto e4 = newEnrollment(4L, "2024-2025",
                LocalDate.of(2024, 8, 20), IEnumEnrollmentStatus.Types.PAID,
                null, null, null, null, null, null, null, false,
                "Année terminée");
        e4.setAssignments(new ArrayList<>(List.of(
                newAssignment(2L, e4.getId(), CLS_TERMINALE_24, LocalDate.of(2024, 9, 1),
                        LocalDate.of(2025, 6, 30), IEnumAssignmentStatus.Types.ENDED))));
        enrollments.add(e4);

        // 5 — Ines Ferchichi in 5D (2024-2025), CANCELLED
        EnrollmentDto e5 = newEnrollment(5L, "2024-2025",
                LocalDate.of(2024, 8, 25), IEnumEnrollmentStatus.Types.CANCELLED,
                null, null, null, null, null, null, null, false,
                "Inscription annulée");
        enrollments.add(e5);

        // 6 — Mehdi Ayari in 3A, PARTIALLY_PAID
        EnrollmentDto e6 = newEnrollment(6L, "2025-2026",
                LocalDate.of(2025, 9, 2), IEnumEnrollmentStatus.Types.PARTIALLY_PAID,
                "0667890123", "mehdi.ayari@email.com",
                null, null, null, null, null, false, null);
        e6.setPayments(new ArrayList<>(List.of(
                newPayment(2L, e6.getId(), 800.0,
                        LocalDate.of(2025, 9, 5), "CARD", "PAY-002", "Acompte"))));
        enrollments.add(e6);

        // 7 — Nour Bouazizi in Première S1, WAITING_LIST
        EnrollmentDto e7 = newEnrollment(7L, "2025-2026",
                LocalDate.of(2025, 9, 15), IEnumEnrollmentStatus.Types.WAITING_LIST,
                "0678901234", "nour.bouazizi@email.com",
                null, null, null, null, null, false,
                "En liste d'attente");
        enrollments.add(e7);

        // 8 — Rayan Chaabane in 6A, CONFIRMED (2nd in 6A)
        EnrollmentDto e8 = newEnrollment(8L, "2025-2026",
                LocalDate.of(2025, 8, 30), IEnumEnrollmentStatus.Types.CONFIRMED,
                "0689012345", "rayan.chaabane@email.com",
                null, null, null, null, null, false, null);
        e8.setAssignments(new ArrayList<>(List.of(
                newAssignment(3L, e8.getId(), CLS_6A, LocalDate.of(2025, 9, 1),
                        null, IEnumAssignmentStatus.Types.DEFINITIVE))));
        enrollments.add(e8);

        // 9 — Lina Ben Amor in 3A, CONFIRMED (2nd in 3A)
        EnrollmentDto e9 = newEnrollment(9L, "2025-2026",
                LocalDate.of(2025, 8, 28), IEnumEnrollmentStatus.Types.CONFIRMED,
                "0690123456", "lina.benamor@email.com",
                null, null, null, null, null, false, null);
        e9.setAssignments(new ArrayList<>(List.of(
                newAssignment(4L, e9.getId(), CLS_3A, LocalDate.of(2025, 9, 1),
                        null, IEnumAssignmentStatus.Types.DEFINITIVE))));
        enrollments.add(e9);

        // 10 — Adam Jebali in Seconde 1, CONFIRMED
        EnrollmentDto e10 = newEnrollment(10L, "2025-2026",
                LocalDate.of(2025, 8, 20), IEnumEnrollmentStatus.Types.CONFIRMED,
                "0612345679", "adam.jebali@email.com",
                null, null, null, null, null, false, null);
        e10.setAssignments(new ArrayList<>(List.of(
                newAssignment(5L, e10.getId(), CLS_SECONDE_1, LocalDate.of(2025, 9, 1),
                        null, IEnumAssignmentStatus.Types.DEFINITIVE))));
        enrollments.add(e10);

        // 11 — Maryam Hamdi in 3B, PARTIALLY_PAID
        EnrollmentDto e11 = newEnrollment(11L, "2025-2026",
                LocalDate.of(2025, 9, 8), IEnumEnrollmentStatus.Types.PARTIALLY_PAID,
                "0623456780", "maryam.hamdi@email.com",
                null, null, null, null, null, false, null);
        e11.setPayments(new ArrayList<>(List.of(
                newPayment(3L, e11.getId(), 500.0,
                        LocalDate.of(2025, 9, 10), "CARD", "PAY-003", "Acompte"))));
        enrollments.add(e11);

        // 12 — Ali Zouari in CM2 A, CONFIRMED
        EnrollmentDto e12 = newEnrollment(12L, "2025-2026",
                LocalDate.of(2025, 8, 25), IEnumEnrollmentStatus.Types.CONFIRMED,
                "0634567891", "ali.zouari@email.com",
                null, null, null, null, null, false, null);
        e12.setAssignments(new ArrayList<>(List.of(
                newAssignment(6L, e12.getId(), CLS_CM2_A, LocalDate.of(2025, 9, 1),
                        null, IEnumAssignmentStatus.Types.DEFINITIVE))));
        enrollments.add(e12);

        // 13 — Cyrine Mejri in 4C, PROMISE
        EnrollmentDto e13 = newEnrollment(13L, "2025-2026",
                LocalDate.of(2025, 9, 12), IEnumEnrollmentStatus.Types.PROMISE,
                "0645678902", "cyrine.mejri@email.com",
                null, null, null, null, null, false, null);
        enrollments.add(e13);

        // 14 — Youssef Saidi in 3A, CONFIRMED (3rd in 3A)
        EnrollmentDto e14 = newEnrollment(14L, "2025-2026",
                LocalDate.of(2025, 8, 22), IEnumEnrollmentStatus.Types.CONFIRMED,
                "0656789013", "youssef.saidi@email.com",
                null, null, null, null, null, false, null);
        e14.setAssignments(new ArrayList<>(List.of(
                newAssignment(7L, e14.getId(), CLS_3A, LocalDate.of(2025, 9, 1),
                        null, IEnumAssignmentStatus.Types.DEFINITIVE))));
        enrollments.add(e14);

        // 15 — Kenza Kacem in Seconde 2, PRE_ENROLLED
        EnrollmentDto e15 = newEnrollment(15L, "2025-2026",
                LocalDate.of(2025, 9, 18), IEnumEnrollmentStatus.Types.PRE_ENROLLED,
                "0667890124", "kenza.kacem@email.com",
                null, null, null, null, null, false,
                "Dossier incomplet");
        enrollments.add(e15);

        /* ── Higher-ed examples ─────────────────────────────────────── */

        // 16 — Ilyes Bouhlel in L1 Info A, CONFIRMED
        EnrollmentDto e16 = newEnrollment(16L, "2025-2026",
                LocalDate.of(2025, 9, 1), IEnumEnrollmentStatus.Types.CONFIRMED,
                "0678901235", "ilyes.bouhlel@email.com",
                null, null, null, null, null, false, null);
        e16.setAssignments(new ArrayList<>(List.of(
                newAssignment(8L, e16.getId(), CLS_L1_INFO_A, LocalDate.of(2025, 9, 1),
                        null, IEnumAssignmentStatus.Types.DEFINITIVE))));
        enrollments.add(e16);

        // 17 — Rim Tounsi in M1 Data Science, PARTIALLY_PAID
        EnrollmentDto e17 = newEnrollment(17L, "2025-2026",
                LocalDate.of(2025, 9, 3), IEnumEnrollmentStatus.Types.PARTIALLY_PAID,
                "0689012346", "rim.tounsi@email.com",
                null, null, null, null, null, false, null);
        e17.setAssignments(new ArrayList<>(List.of(
                newAssignment(9L, e17.getId(), CLS_M1_DS, LocalDate.of(2025, 9, 1),
                        null, IEnumAssignmentStatus.Types.DEFINITIVE))));
        e17.setPayments(new ArrayList<>(List.of(
                newPayment(4L, e17.getId(), 1200.0,
                        LocalDate.of(2025, 9, 6), "TRANSFER", "PAY-004", "1er versement"))));
        enrollments.add(e17);

        // 18 — Aziz Gharsallah in Doctorat CS, CONFIRMED
        EnrollmentDto e18 = newEnrollment(18L, "2025-2026",
                LocalDate.of(2025, 9, 1), IEnumEnrollmentStatus.Types.CONFIRMED,
                "0690123457", "aziz.gharsallah@email.com",
                null, null, null, null, null, false, null);
        e18.setAssignments(new ArrayList<>(List.of(
                newAssignment(10L, e18.getId(), CLS_PHD_CS, LocalDate.of(2025, 9, 1),
                        null, IEnumAssignmentStatus.Types.DEFINITIVE))));
        enrollments.add(e18);

        // 19 — Chahd Dridi in 5D, CONFIRMED
        EnrollmentDto e19 = newEnrollment(19L, "2025-2026",
                LocalDate.of(2025, 8, 27), IEnumEnrollmentStatus.Types.CONFIRMED,
                "0612345680", "chahd.dridi@email.com",
                null, null, null, null, null, false, null);
        e19.setAssignments(new ArrayList<>(List.of(
                newAssignment(11L, e19.getId(), CLS_5D, LocalDate.of(2025, 9, 1),
                        null, IEnumAssignmentStatus.Types.DEFINITIVE))));
        enrollments.add(e19);

        // 20 — Bilel Sassi in 4C, PROMISE
        EnrollmentDto e20 = newEnrollment(20L, "2025-2026",
                LocalDate.of(2025, 9, 14), IEnumEnrollmentStatus.Types.PROMISE,
                "0623456781", "bilel.sassi@email.com",
                null, null, null, null, null, false, null);
        enrollments.add(e20);

        idGenerator.set(21L);
        assignmentIdGenerator.set(12L);
        paymentIdGenerator.set(5L);
    }

    /* ==================================================================
     * Mock builders
     * ================================================================== */

    private EnrollmentDto newEnrollment(Long id,
                                        String schoolYear,
                                        LocalDate registrationDate,
                                        IEnumEnrollmentStatus.Types status,
                                        String contactPhone,
                                        String contactEmail,
                                        String address,
                                        String emergencyContact,
                                        String medicalInfo,
                                        String previousSchool,
                                        String previousClass,
                                        boolean isRepeating,
                                        String notes) {
        EnrollmentDto e = EnrollmentDto.builder()
                .id(id)
                .schoolYear(schoolYear)
                .registrationDate(registrationDate)
                .status(status)
                .contactPhone(contactPhone)
                .contactEmail(contactEmail)
                .address(address)
                .emergencyContact(emergencyContact)
                .medicalInfo(medicalInfo)
                .previousSchool(previousSchool)
                .previousClass(previousClass)
                .isRepeating(isRepeating)
                .notes(notes)
                .build();

        // Student id = same as the enrollment id in the mock dataset
        e.setStudentId(id);
        lookupStudent(id).ifPresent(s -> e.setStudentName(fullNameOf(s)));

        e.setAssignments(new ArrayList<>());
        e.setPayments(new ArrayList<>());
        return e;
    }

    private AssignmentDto newAssignment(Long id, Long enrollmentId, Long classId,
                                        LocalDate assignmentDate, LocalDate endDate,
                                        IEnumAssignmentStatus.Types status) {
        return AssignmentDto.builder()
                .id(id)
                .enrollmentId(enrollmentId)
                .classId(classId)
                .className(classNameOf(classId))
                .assignmentDate(assignmentDate)
                .endDate(endDate)
                .status(status)
                .build();
    }

    private PaymentDto newPayment(Long id, Long enrollmentId, Double amount,
                                  LocalDate paymentDate, String method,
                                  String reference, String notes) {
        return PaymentDto.builder()
                .id(id)
                .enrollmentId(enrollmentId)
                .amount(amount)
                .paymentDate(paymentDate)
                .paymentMethod(method)
                .reference(reference)
                .notes(notes)
                .build();
    }

    /* ==================================================================
     * Queries
     * ================================================================== */

    public List<EnrollmentDto> findAll() {
        return new ArrayList<>(enrollments);
    }

    public Optional<EnrollmentDto> findById(Long id) {
        return enrollments.stream()
                .filter(e -> Objects.equals(e.getId(), id))
                .findFirst();
    }

    public List<EnrollmentDto> findByStudentId(Long studentId) {
        return enrollments.stream()
                .filter(e -> Objects.equals(e.getStudentId(), studentId))
                .collect(Collectors.toList());
    }

    public List<EnrollmentDto> findBySchoolYear(String schoolYear) {
        return enrollments.stream()
                .filter(e -> Objects.equals(e.getSchoolYear(), schoolYear))
                .collect(Collectors.toList());
    }

    public List<EnrollmentDto> findByStatus(IEnumEnrollmentStatus.Types status) {
        return enrollments.stream()
                .filter(e -> e.getStatus() == status)
                .collect(Collectors.toList());
    }

    /** Returns all enrollments currently assigned to the given class. */
    public List<EnrollmentDto> findByClassId(Long classId) {
        return enrollments.stream()
                .filter(e -> e.getAssignments() != null
                        && e.getAssignments().stream()
                        .anyMatch(a -> Objects.equals(a.getClassId(), classId)))
                .collect(Collectors.toList());
    }

    /* ==================================================================
     * Save / update / delete
     * ================================================================== */

    public EnrollmentDto save(EnrollmentDto dto) {
        if (dto.getStudentId() == null) {
            throw new IllegalArgumentException("studentId is required");
        }
        StudentDto student = lookupStudent(dto.getStudentId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Étudiant non trouvé avec l'id : " + dto.getStudentId()));

        // Always denormalise the student name from the source of truth
        dto.setStudentName(fullNameOf(student));

        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            if (dto.getStatus() == null) dto.setStatus(IEnumEnrollmentStatus.Types.PROMISE);
            if (dto.getRegistrationDate() == null) dto.setRegistrationDate(LocalDate.now());
            if (dto.getAssignments() == null) dto.setAssignments(new ArrayList<>());
            if (dto.getPayments() == null) dto.setPayments(new ArrayList<>());

            // Refresh denormalised class names on assignments
            dto.getAssignments().forEach(a -> a.setClassName(classNameOf(a.getClassId())));

            enrollments.add(dto);
            return dto;
        }

        int index = indexOf(dto.getId());
        if (index == -1) {
            throw new NoSuchElementException("Inscription non trouvée avec l'id : " + dto.getId());
        }
        EnrollmentDto current = enrollments.get(index);

        // Preserve assignments / payments if caller omitted them
        if (dto.getAssignments() == null) dto.setAssignments(current.getAssignments());
        else dto.getAssignments().forEach(a -> a.setClassName(classNameOf(a.getClassId())));
        if (dto.getPayments() == null) dto.setPayments(current.getPayments());

        enrollments.set(index, dto);
        return dto;
    }

    public void deleteById(Long id) {
        enrollments.removeIf(e -> Objects.equals(e.getId(), id));
    }

    /* ==================================================================
     * Status transitions
     * ================================================================== */

    public EnrollmentDto updateStatus(Long enrollmentId, IEnumEnrollmentStatus.Types newStatus) {
        EnrollmentDto dto = findById(enrollmentId)
                .orElseThrow(() -> new NoSuchElementException("Inscription non trouvée : " + enrollmentId));
        if (!isValidTransition(dto.getStatus(), newStatus)) {
            throw new IllegalStateException(
                    "Transition de statut invalide de " + dto.getStatus() + " vers " + newStatus);
        }
        dto.setStatus(newStatus);
        return save(dto);
    }

    private boolean isValidTransition(IEnumEnrollmentStatus.Types from, IEnumEnrollmentStatus.Types to) {
        if (from == null) return true;
        return switch (from) {
            case PROMISE -> Set.of(
                    IEnumEnrollmentStatus.Types.PRE_ENROLLED,
                    IEnumEnrollmentStatus.Types.CANCELLED).contains(to);
            case PRE_ENROLLED -> Set.of(
                    IEnumEnrollmentStatus.Types.CONFIRMED,
                    IEnumEnrollmentStatus.Types.CANCELLED).contains(to);
            case CONFIRMED -> Set.of(
                    IEnumEnrollmentStatus.Types.PARTIALLY_PAID,
                    IEnumEnrollmentStatus.Types.PAID,
                    IEnumEnrollmentStatus.Types.WAITING_LIST,
                    IEnumEnrollmentStatus.Types.CANCELLED).contains(to);
            case PARTIALLY_PAID -> Set.of(
                    IEnumEnrollmentStatus.Types.PAID,
                    IEnumEnrollmentStatus.Types.CANCELLED).contains(to);
            case PAID -> Set.of(
                    IEnumEnrollmentStatus.Types.WAITING_LIST).contains(to);
            case WAITING_LIST -> Set.of(
                    IEnumEnrollmentStatus.Types.CONFIRMED,
                    IEnumEnrollmentStatus.Types.REJECTED).contains(to);
            case CANCELLED, REJECTED -> false;
            default -> false;
        };
    }

    /* ==================================================================
     * Assignments
     * ================================================================== */

    /**
     * Assigns the enrollment to a class. If a previous active assignment exists,
     * it is closed ({@code endDate = assignmentDate - 1 day}, status
     * {@code TRANSFERRED}) and the new assignment starts on {@code assignmentDate}.
     */
    public AssignmentDto addAssignment(Long enrollmentId, Long classId, LocalDate assignmentDate) {
        EnrollmentDto enrollment = findById(enrollmentId)
                .orElseThrow(() -> new NoSuchElementException("Inscription non trouvée : " + enrollmentId));

        if (enrollment.getStatus() == IEnumEnrollmentStatus.Types.CANCELLED
                || enrollment.getStatus() == IEnumEnrollmentStatus.Types.REJECTED) {
            throw new IllegalStateException(
                    "Impossible d'affecter une inscription annulée ou rejetée.");
        }

        SchoolClassDto classDto = lookupClass(classId)
                .orElseThrow(() -> new NoSuchElementException("Classe non trouvée : " + classId));

        if (enrollment.getAssignments() == null) {
            enrollment.setAssignments(new ArrayList<>());
        }

        // Close any active assignment
        enrollment.getAssignments().stream()
                .filter(a -> a.getEndDate() == null)
                .forEach(active -> {
                    active.setEndDate(assignmentDate.minusDays(1));
                    active.setStatus(IEnumAssignmentStatus.Types.TRANSFERRED);
                });

        AssignmentDto newAssignment = AssignmentDto.builder()
                .id(assignmentIdGenerator.getAndIncrement())
                .enrollmentId(enrollmentId)
                .classId(classId)
                .className(classDto.getName())
                .assignmentDate(assignmentDate)
                .endDate(null)
                .status(IEnumAssignmentStatus.Types.PROVISIONAL)
                .build();

        enrollment.getAssignments().add(newAssignment);
        save(enrollment);
        return newAssignment;
    }

    public AssignmentDto confirmAssignment(Long assignmentId) {
        for (EnrollmentDto e : enrollments) {
            if (e.getAssignments() == null) continue;
            for (AssignmentDto a : e.getAssignments()) {
                if (Objects.equals(a.getId(), assignmentId)) {
                    a.setStatus(IEnumAssignmentStatus.Types.DEFINITIVE);
                    save(e);
                    return a;
                }
            }
        }
        throw new NoSuchElementException("Affectation non trouvée avec l'id : " + assignmentId);
    }

    public void removeAssignment(Long enrollmentId, Long assignmentId) {
        EnrollmentDto enrollment = findById(enrollmentId)
                .orElseThrow(() -> new NoSuchElementException("Inscription non trouvée : " + enrollmentId));
        if (enrollment.getAssignments() != null) {
            enrollment.getAssignments().removeIf(a -> Objects.equals(a.getId(), assignmentId));
        }
        save(enrollment);
    }

    /* ==================================================================
     * Payments
     * ================================================================== */

    public PaymentDto addPayment(Long enrollmentId, PaymentDto payment) {
        EnrollmentDto enrollment = findById(enrollmentId)
                .orElseThrow(() -> new NoSuchElementException("Inscription non trouvée : " + enrollmentId));

        payment.setId(paymentIdGenerator.getAndIncrement());
        payment.setEnrollmentId(enrollmentId);
        if (enrollment.getPayments() == null) enrollment.setPayments(new ArrayList<>());
        enrollment.getPayments().add(payment);

        // Auto-update status from totals
        double totalPaid = enrollment.getPayments().stream()
                .mapToDouble(p -> p.getAmount() == null ? 0.0 : p.getAmount())
                .sum();

        if (totalPaid >= 1500.0 && enrollment.getStatus() != IEnumEnrollmentStatus.Types.PAID) {
            enrollment.setStatus(IEnumEnrollmentStatus.Types.PAID);
        } else if (totalPaid > 0
                && enrollment.getStatus() != IEnumEnrollmentStatus.Types.PARTIALLY_PAID
                && enrollment.getStatus() != IEnumEnrollmentStatus.Types.PAID) {
            enrollment.setStatus(IEnumEnrollmentStatus.Types.PARTIALLY_PAID);
        }
        save(enrollment);
        return payment;
    }

    public void deletePayment(Long enrollmentId, Long paymentId) {
        EnrollmentDto enrollment = findById(enrollmentId)
                .orElseThrow(() -> new NoSuchElementException("Inscription non trouvée : " + enrollmentId));
        if (enrollment.getPayments() != null) {
            enrollment.getPayments().removeIf(p -> Objects.equals(p.getId(), paymentId));
        }
        save(enrollment);
    }

    /* ==================================================================
     * Helpers
     * ================================================================== */

    private int indexOf(Long id) {
        for (int i = 0; i < enrollments.size(); i++) {
            if (Objects.equals(enrollments.get(i).getId(), id)) return i;
        }
        return -1;
    }
}