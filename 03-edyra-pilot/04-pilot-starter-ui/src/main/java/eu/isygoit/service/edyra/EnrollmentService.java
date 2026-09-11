package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
public class EnrollmentService {

    private final List<EnrollmentDto> enrollments = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong assignmentIdGenerator = new AtomicLong(1L);
    private final AtomicLong paymentIdGenerator = new AtomicLong(1L);

    private final StudentService studentService;
    private final SchoolClassService schoolClassService;

    @Autowired
    public EnrollmentService(StudentService studentService, SchoolClassService schoolClassService) {
        this.studentService = studentService;
        this.schoolClassService = schoolClassService;
        initMockData();
    }

    private String getStudentName(Long id) {
        switch (id.intValue()) {
            case 1:
                return "Lucas Martin";
            case 2:
                return "Emma Dubois";
            case 3:
                return "Chloé Bernard";
            case 4:
                return "Thomas Petit";
            case 5:
                return "Sarah Durand";
            case 6:
                return "Maxime Leroy";
            case 7:
                return "Léa Girard";
            case 8:
                return "Hugo Roux";
            case 9:
                return "Inès Vincent";
            case 10:
                return "Jules Garcia";
            case 11:
                return "Zoé Morel";
            case 12:
                return "Ethan Fournier";
            case 13:
                return "Camille Lemoine";
            case 14:
                return "Mathis Blanc";
            case 15:
                return "Manon Renaud";
            default:
                return "Unknown";
        }
    }

    private String getClassName(Long id) {
        switch (id.intValue()) {
            case 1:
                return "6A";
            case 2:
                return "6B";
            case 3:
                return "4C";
            case 4:
                return "Seconde 1";
            case 5:
                return "Terminale A";
            case 6:
                return "5D";
            case 7:
                return "3A";
            case 8:
                return "Première S1";
            case 9:
                return "Terminale B";
            case 10:
                return "3B";
            case 11:
                return "Seconde 2";
            case 12:
                return "CM2 A";
            default:
                return "Unknown";
        }
    }

    private void initMockData() {
        // Enrollment 1: Lucas Martin (1) in 6A (1) – 2025-2026, CONFIRMED
        EnrollmentDto e1 = EnrollmentDto.builder().id(1L)
                .studentId(1L).studentName(getStudentName(1L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 8, 15))
                .status(IEnumEnrollmentStatus.Types.CONFIRMED)
                .contactPhone("0612345678").contactEmail("lucas.martin@email.com")
                .address("1 rue de l'école").emergencyContact("Mère : 0612345679")
                .medicalInfo("Aucune allergie").previousSchool("Collège Victor Hugo")
                .previousClass("6ème").isRepeating(false).notes("Dossier complet")
                .build();
        e1.setAssignments(List.of(AssignmentDto.builder().id(1L).enrollmentId(1L).classId(1L).className("6A")
                .assignmentDate(LocalDate.of(2025, 9, 1)).endDate(null)
                .status(IEnumAssignmentStatus.Types.DEFINITIVE).build()));
        e1.setPayments(List.of(PaymentDto.builder().id(1L).enrollmentId(1L).amount(1500.0)
                .paymentDate(LocalDate.of(2025, 8, 20)).paymentMethod("CARD").reference("PAY-001")
                .notes("Premier paiement").build()));
        enrollments.add(e1);

        // Enrollment 2: Emma Dubois (2) in 6B (2) – PRE_ENROLLED
        EnrollmentDto e2 = EnrollmentDto.builder().id(2L)
                .studentId(2L).studentName(getStudentName(2L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 9, 5))
                .status(IEnumEnrollmentStatus.Types.PRE_ENROLLED)
                .contactPhone("0623456789").contactEmail("emma.dubois@email.com")
                .notes("En attente de documents")
                .build();
        enrollments.add(e2);

        // Enrollment 3: Chloé Bernard (3) in 4C (3) – PROMISE
        EnrollmentDto e3 = EnrollmentDto.builder().id(3L)
                .studentId(3L).studentName(getStudentName(3L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 9, 10))
                .status(IEnumEnrollmentStatus.Types.PROMISE)
                .contactPhone("0634567890").contactEmail("chloe.bernard@email.com")
                .build();
        enrollments.add(e3);

        // Enrollment 4: Thomas Petit (4) in Terminale A (5) for 2024-2025 – PAID
        EnrollmentDto e4 = EnrollmentDto.builder().id(4L)
                .studentId(4L).studentName(getStudentName(4L))
                .schoolYear("2024-2025").registrationDate(LocalDate.of(2024, 8, 20))
                .status(IEnumEnrollmentStatus.Types.PAID)
                .notes("Année terminée")
                .build();
        e4.setAssignments(List.of(AssignmentDto.builder().id(2L).enrollmentId(4L).classId(5L).className("Terminale A")
                .assignmentDate(LocalDate.of(2024, 9, 1)).endDate(LocalDate.of(2025, 6, 30))
                .status(IEnumAssignmentStatus.Types.ENDED).build()));
        enrollments.add(e4);

        // Enrollment 5: Sarah Durand (5) in 5D (6) for 2024-2025 – CANCELLED
        EnrollmentDto e5 = EnrollmentDto.builder().id(5L)
                .studentId(5L).studentName(getStudentName(5L))
                .schoolYear("2024-2025").registrationDate(LocalDate.of(2024, 8, 25))
                .status(IEnumEnrollmentStatus.Types.CANCELLED)
                .notes("Inscription annulée")
                .build();
        enrollments.add(e5);

        // Enrollment 6: Maxime Leroy (6) in 3A (7) – PARTIALLY_PAID
        EnrollmentDto e6 = EnrollmentDto.builder().id(6L)
                .studentId(6L).studentName(getStudentName(6L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 9, 2))
                .status(IEnumEnrollmentStatus.Types.PARTIALLY_PAID)
                .contactPhone("0667890123").contactEmail("maxime.leroy@email.com")
                .build();
        e6.setPayments(List.of(PaymentDto.builder().id(2L).enrollmentId(6L).amount(800.0)
                .paymentDate(LocalDate.of(2025, 9, 5)).paymentMethod("CARD").reference("PAY-002")
                .notes("Acompte").build()));
        enrollments.add(e6);

        // Enrollment 7: Léa Girard (7) in Première S1 (8) – WAITING_LIST
        EnrollmentDto e7 = EnrollmentDto.builder().id(7L)
                .studentId(7L).studentName(getStudentName(7L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 9, 15))
                .status(IEnumEnrollmentStatus.Types.WAITING_LIST)
                .contactPhone("0678901234").contactEmail("lea.girard@email.com")
                .notes("En liste d'attente")
                .build();
        enrollments.add(e7);

        // Enrollment 8: Hugo Roux (8) in 6A (1) – CONFIRMED (second student in 6A)
        EnrollmentDto e8 = EnrollmentDto.builder().id(8L)
                .studentId(8L).studentName(getStudentName(8L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 8, 30))
                .status(IEnumEnrollmentStatus.Types.CONFIRMED)
                .contactPhone("0689012345").contactEmail("hugo.roux@email.com")
                .build();
        e8.setAssignments(List.of(AssignmentDto.builder().id(3L).enrollmentId(8L).classId(1L).className("6A")
                .assignmentDate(LocalDate.of(2025, 9, 1)).endDate(null)
                .status(IEnumAssignmentStatus.Types.DEFINITIVE).build()));
        enrollments.add(e8);

        // Enrollment 9: Inès Vincent (9) in 3A (7) – CONFIRMED (second in 3A)
        EnrollmentDto e9 = EnrollmentDto.builder().id(9L)
                .studentId(9L).studentName(getStudentName(9L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 8, 28))
                .status(IEnumEnrollmentStatus.Types.CONFIRMED)
                .contactPhone("0690123456").contactEmail("ines.vincent@email.com")
                .build();
        e9.setAssignments(List.of(AssignmentDto.builder().id(4L).enrollmentId(9L).classId(7L).className("3A")
                .assignmentDate(LocalDate.of(2025, 9, 1)).endDate(null)
                .status(IEnumAssignmentStatus.Types.DEFINITIVE).build()));
        enrollments.add(e9);

        // Enrollment 10: Jules Garcia (10) in Seconde 1 (4) – CONFIRMED
        EnrollmentDto e10 = EnrollmentDto.builder().id(10L)
                .studentId(10L).studentName(getStudentName(10L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 8, 20))
                .status(IEnumEnrollmentStatus.Types.CONFIRMED)
                .contactPhone("0612345679").contactEmail("jules.garcia@email.com")
                .build();
        e10.setAssignments(List.of(AssignmentDto.builder().id(5L).enrollmentId(10L).classId(4L).className("Seconde 1")
                .assignmentDate(LocalDate.of(2025, 9, 1)).endDate(null)
                .status(IEnumAssignmentStatus.Types.DEFINITIVE).build()));
        enrollments.add(e10);

        // Enrollment 11: Zoé Morel (11) in 3B (10) – PARTIALLY_PAID
        EnrollmentDto e11 = EnrollmentDto.builder().id(11L)
                .studentId(11L).studentName(getStudentName(11L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 9, 8))
                .status(IEnumEnrollmentStatus.Types.PARTIALLY_PAID)
                .contactPhone("0623456780").contactEmail("zoe.morel@email.com")
                .build();
        e11.setPayments(List.of(PaymentDto.builder().id(3L).enrollmentId(11L).amount(500.0)
                .paymentDate(LocalDate.of(2025, 9, 10)).paymentMethod("CARD").reference("PAY-003")
                .notes("Acompte").build()));
        enrollments.add(e11);

        // Enrollment 12: Ethan Fournier (12) in CM2 A (12) – CONFIRMED
        EnrollmentDto e12 = EnrollmentDto.builder().id(12L)
                .studentId(12L).studentName(getStudentName(12L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 8, 25))
                .status(IEnumEnrollmentStatus.Types.CONFIRMED)
                .contactPhone("0634567891").contactEmail("ethan.fournier@email.com")
                .build();
        e12.setAssignments(List.of(AssignmentDto.builder().id(6L).enrollmentId(12L).classId(12L).className("CM2 A")
                .assignmentDate(LocalDate.of(2025, 9, 1)).endDate(null)
                .status(IEnumAssignmentStatus.Types.DEFINITIVE).build()));
        enrollments.add(e12);

        // Enrollment 13: Camille Lemoine (13) in 4C (3) – PROMISE
        EnrollmentDto e13 = EnrollmentDto.builder().id(13L)
                .studentId(13L).studentName(getStudentName(13L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 9, 12))
                .status(IEnumEnrollmentStatus.Types.PROMISE)
                .contactPhone("0645678902").contactEmail("camille.lemoine@email.com")
                .build();
        enrollments.add(e13);

        // Enrollment 14: Mathis Blanc (14) in 3A (7) – CONFIRMED (third in 3A)
        EnrollmentDto e14 = EnrollmentDto.builder().id(14L)
                .studentId(14L).studentName(getStudentName(14L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 8, 22))
                .status(IEnumEnrollmentStatus.Types.CONFIRMED)
                .contactPhone("0656789013").contactEmail("mathis.blanc@email.com")
                .build();
        e14.setAssignments(List.of(AssignmentDto.builder().id(7L).enrollmentId(14L).classId(7L).className("3A")
                .assignmentDate(LocalDate.of(2025, 9, 1)).endDate(null)
                .status(IEnumAssignmentStatus.Types.DEFINITIVE).build()));
        enrollments.add(e14);

        // Enrollment 15: Manon Renaud (15) in Seconde 2 (11) – PRE_ENROLLED
        EnrollmentDto e15 = EnrollmentDto.builder().id(15L)
                .studentId(15L).studentName(getStudentName(15L))
                .schoolYear("2025-2026").registrationDate(LocalDate.of(2025, 9, 18))
                .status(IEnumEnrollmentStatus.Types.PRE_ENROLLED)
                .contactPhone("0667890124").contactEmail("manon.renaud@email.com")
                .notes("Dossier incomplet")
                .build();
        enrollments.add(e15);

        idGenerator.set(16L);
        assignmentIdGenerator.set(8L);
        paymentIdGenerator.set(4L);
    }

    public List<EnrollmentDto> findAll() {
        return new ArrayList<>(enrollments);
    }

    public Optional<EnrollmentDto> findById(Long id) {
        return enrollments.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    public List<EnrollmentDto> findByStudentId(Long studentId) {
        return enrollments.stream()
                .filter(e -> e.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }

    public List<EnrollmentDto> findBySchoolYear(String schoolYear) {
        return enrollments.stream()
                .filter(e -> e.getSchoolYear().equals(schoolYear))
                .collect(Collectors.toList());
    }

    public List<EnrollmentDto> findByStatus(IEnumEnrollmentStatus.Types status) {
        return enrollments.stream()
                .filter(e -> e.getStatus() == status)
                .collect(Collectors.toList());
    }

    public EnrollmentDto save(EnrollmentDto dto) {
        // Vérifier que l'étudiant existe
        if (studentService.findById(dto.getStudentId()).isEmpty()) {
            throw new RuntimeException("Étudiant non trouvé avec l'id : " + dto.getStudentId());
        }

        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            if (dto.getStatus() == null) dto.setStatus(IEnumEnrollmentStatus.Types.PROMISE);
            if (dto.getRegistrationDate() == null) dto.setRegistrationDate(LocalDate.now());
            // Renseigner le nom dénormalisé
            studentService.findById(dto.getStudentId())
                    .ifPresent(s -> dto.setStudentName(s.getFullName()));
            // Initialiser les listes si null
            if (dto.getAssignments() == null) {
                dto.setAssignments(new ArrayList<>());
            }
            if (dto.getPayments() == null) {
                dto.setPayments(new ArrayList<>());
            }
            enrollments.add(dto);
        } else {
            Optional<EnrollmentDto> existing = findById(dto.getId());
            if (existing.isPresent()) {
                int index = enrollments.indexOf(existing.get());
                // Mettre à jour le nom dénormalisé
                studentService.findById(dto.getStudentId())
                        .ifPresent(s -> dto.setStudentName(s.getFullName()));
                // Conserver les affectations et paiements existants si non fournis
                if (dto.getAssignments() == null) dto.setAssignments(existing.get().getAssignments());
                if (dto.getPayments() == null) dto.setPayments(existing.get().getPayments());
                enrollments.set(index, dto);
            } else {
                throw new RuntimeException("Inscription non trouvée avec l'id : " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteById(Long id) {
        enrollments.removeIf(e -> e.getId().equals(id));
    }

    // ─── Gestion des statuts ──────────────────────────────────────────────

    public EnrollmentDto updateStatus(Long enrollmentId, IEnumEnrollmentStatus.Types newStatus) {
        EnrollmentDto dto = findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée"));
        if (!isValidTransition(dto.getStatus(), newStatus)) {
            throw new RuntimeException("Transition de statut invalide de " + dto.getStatus() + " vers " + newStatus);
        }
        dto.setStatus(newStatus);
        return save(dto);
    }

    private boolean isValidTransition(IEnumEnrollmentStatus.Types from, IEnumEnrollmentStatus.Types to) {
        // Règles de transition (simplifiées)
        return switch (from) {
            case PROMISE ->
                    Set.of(IEnumEnrollmentStatus.Types.PRE_ENROLLED, IEnumEnrollmentStatus.Types.CANCELLED).contains(to);
            case PRE_ENROLLED ->
                    Set.of(IEnumEnrollmentStatus.Types.CONFIRMED, IEnumEnrollmentStatus.Types.CANCELLED).contains(to);
            case CONFIRMED ->
                    Set.of(IEnumEnrollmentStatus.Types.PARTIALLY_PAID, IEnumEnrollmentStatus.Types.PAID, IEnumEnrollmentStatus.Types.CANCELLED, IEnumEnrollmentStatus.Types.WAITING_LIST).contains(to);
            case PARTIALLY_PAID ->
                    Set.of(IEnumEnrollmentStatus.Types.PAID, IEnumEnrollmentStatus.Types.CANCELLED).contains(to);
            case PAID -> Set.of(IEnumEnrollmentStatus.Types.WAITING_LIST).contains(to);
            case WAITING_LIST ->
                    Set.of(IEnumEnrollmentStatus.Types.CONFIRMED, IEnumEnrollmentStatus.Types.REJECTED).contains(to);
            case CANCELLED, REJECTED -> false;
            default -> false;
        };
    }

    // ─── Gestion des affectations ──────────────────────────────────────────

    public AssignmentDto addAssignment(Long enrollmentId, Long classId, LocalDate assignmentDate) {
        EnrollmentDto enrollment = findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée"));

        if (enrollment.getStatus() == IEnumEnrollmentStatus.Types.CANCELLED || enrollment.getStatus() == IEnumEnrollmentStatus.Types.REJECTED) {
            throw new RuntimeException("Impossible d'affecter une inscription annulée ou rejetée.");
        }

        SchoolClassDto classDto = schoolClassService.findById(classId)
                .orElseThrow(() -> new RuntimeException("Classe non trouvée"));

        // Clôturer l'affectation active en cours
        enrollment.getAssignments().stream()
                .filter(a -> a.getEndDate() == null)
                .findFirst()
                .ifPresent(active -> {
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
        // Parcourir toutes les inscriptions pour trouver l'affectation
        for (EnrollmentDto e : enrollments) {
            for (AssignmentDto a : e.getAssignments()) {
                if (a.getId().equals(assignmentId)) {
                    a.setStatus(IEnumAssignmentStatus.Types.DEFINITIVE);
                    save(e);
                    return a;
                }
            }
        }
        throw new RuntimeException("Affectation non trouvée avec l'id : " + assignmentId);
    }

    public void removeAssignment(Long enrollmentId, Long assignmentId) {
        EnrollmentDto enrollment = findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée"));
        enrollment.getAssignments().removeIf(a -> a.getId().equals(assignmentId));
        save(enrollment);
    }

    // ─── Gestion des paiements ─────────────────────────────────────────────

    public PaymentDto addPayment(Long enrollmentId, PaymentDto payment) {
        EnrollmentDto enrollment = findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée"));

        payment.setId(paymentIdGenerator.getAndIncrement());
        payment.setEnrollmentId(enrollmentId);
        if (enrollment.getPayments() == null) enrollment.setPayments(new ArrayList<>());
        enrollment.getPayments().add(payment);

        // Mettre à jour le statut si nécessaire (exemple : si le total payé dépasse un seuil)
        double totalPaid = enrollment.getPayments().stream().mapToDouble(PaymentDto::getAmount).sum();
        if (totalPaid >= 1500.0 && enrollment.getStatus() != IEnumEnrollmentStatus.Types.PAID) {
            enrollment.setStatus(IEnumEnrollmentStatus.Types.PAID);
        } else if (totalPaid > 0 && enrollment.getStatus() == IEnumEnrollmentStatus.Types.CONFIRMED) {
            enrollment.setStatus(IEnumEnrollmentStatus.Types.PARTIALLY_PAID);
        }
        save(enrollment);
        return payment;
    }

    public void deletePayment(Long enrollmentId, Long paymentId) {
        EnrollmentDto enrollment = findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée"));
        enrollment.getPayments().removeIf(p -> p.getId().equals(paymentId));
        save(enrollment);
    }
}