package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.*;
import eu.isygoit.enums.EnrollmentStatus;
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

    private void initMockData() {
        // Récupérer des étudiants et des classes existants
        List<StudentDto> students = studentService.findAll();
        List<SchoolClassDto> classes = schoolClassService.findAll();

        if (students.size() >= 3 && classes.size() >= 2) {
            // Inscription 1 : élève 1 - Année 2025-2026 - Confirmée
            EnrollmentDto e1 = EnrollmentDto.builder()
                    .id(idGenerator.getAndIncrement())
                    .studentId(students.get(0).getId())
                    .studentName(students.get(0).getFullName())
                    .schoolYear("2025-2026")
                    .registrationDate(LocalDate.of(2025, 8, 15))
                    .status(EnrollmentStatus.CONFIRMED)
                    .contactPhone("0612345678")
                    .contactEmail("student1@email.com")
                    .address("1 rue de l'école")
                    .emergencyContact("Mère : 0612345679")
                    .medicalInfo("Aucune allergie")
                    .previousSchool("Collège Victor Hugo")
                    .previousClass("6ème")
                    .isRepeating(false)
                    .notes("Dossier complet")
                    .build();
            // Ajout d'une affectation
            AssignmentDto a1 = AssignmentDto.builder()
                    .id(assignmentIdGenerator.getAndIncrement())
                    .enrollmentId(e1.getId())
                    .classId(classes.get(0).getId())
                    .className(classes.get(0).getName())
                    .assignmentDate(LocalDate.of(2025, 9, 1))
                    .endDate(null)
                    .status(AssignmentDto.AssignmentStatus.DEFINITIVE)
                    .build();
            e1.setAssignments(List.of(a1));
            // Ajout d'un paiement
            PaymentDto p1 = PaymentDto.builder()
                    .id(paymentIdGenerator.getAndIncrement())
                    .enrollmentId(e1.getId())
                    .amount(1500.0)
                    .paymentDate(LocalDate.of(2025, 8, 20))
                    .paymentMethod("CARD")
                    .reference("PAY-001")
                    .notes("Premier paiement")
                    .build();
            e1.setPayments(List.of(p1));
            enrollments.add(e1);

            // Inscription 2 : élève 2 - Année 2025-2026 - Pré-inscription
            EnrollmentDto e2 = EnrollmentDto.builder()
                    .id(idGenerator.getAndIncrement())
                    .studentId(students.get(1).getId())
                    .studentName(students.get(1).getFullName())
                    .schoolYear("2025-2026")
                    .registrationDate(LocalDate.of(2025, 9, 5))
                    .status(EnrollmentStatus.PRE_ENROLLED)
                    .contactPhone("0623456789")
                    .contactEmail("student2@email.com")
                    .notes("En attente de documents")
                    .build();
            enrollments.add(e2);

            // Inscription 3 : élève 3 - Année 2025-2026 - Promesse
            EnrollmentDto e3 = EnrollmentDto.builder()
                    .id(idGenerator.getAndIncrement())
                    .studentId(students.get(2).getId())
                    .studentName(students.get(2).getFullName())
                    .schoolYear("2025-2026")
                    .registrationDate(LocalDate.of(2025, 9, 10))
                    .status(EnrollmentStatus.PROMISE)
                    .contactPhone("0634567890")
                    .contactEmail("student3@email.com")
                    .build();
            enrollments.add(e3);

            // Inscription 4 : élève 1 - Année 2024-2025 (ancienne, terminée)
            EnrollmentDto e4 = EnrollmentDto.builder()
                    .id(idGenerator.getAndIncrement())
                    .studentId(students.get(0).getId())
                    .studentName(students.get(0).getFullName())
                    .schoolYear("2024-2025")
                    .registrationDate(LocalDate.of(2024, 8, 20))
                    .status(EnrollmentStatus.PAID)
                    .notes("Année terminée")
                    .build();
            // Ajout d'une affectation ancienne
            AssignmentDto a4 = AssignmentDto.builder()
                    .id(assignmentIdGenerator.getAndIncrement())
                    .enrollmentId(e4.getId())
                    .classId(classes.get(1).getId())
                    .className(classes.get(1).getName())
                    .assignmentDate(LocalDate.of(2024, 9, 1))
                    .endDate(LocalDate.of(2025, 6, 30))
                    .status(AssignmentDto.AssignmentStatus.ENDED)
                    .build();
            e4.setAssignments(List.of(a4));
            enrollments.add(e4);
        }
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

    public List<EnrollmentDto> findByStatus(EnrollmentStatus status) {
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
            if (dto.getStatus() == null) dto.setStatus(EnrollmentStatus.PROMISE);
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

    public EnrollmentDto updateStatus(Long enrollmentId, EnrollmentStatus newStatus) {
        EnrollmentDto dto = findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée"));
        if (!isValidTransition(dto.getStatus(), newStatus)) {
            throw new RuntimeException("Transition de statut invalide de " + dto.getStatus() + " vers " + newStatus);
        }
        dto.setStatus(newStatus);
        return save(dto);
    }

    private boolean isValidTransition(EnrollmentStatus from, EnrollmentStatus to) {
        // Règles de transition (simplifiées)
        return switch (from) {
            case PROMISE -> Set.of(EnrollmentStatus.PRE_ENROLLED, EnrollmentStatus.CANCELLED).contains(to);
            case PRE_ENROLLED -> Set.of(EnrollmentStatus.CONFIRMED, EnrollmentStatus.CANCELLED).contains(to);
            case CONFIRMED -> Set.of(EnrollmentStatus.PARTIALLY_PAID, EnrollmentStatus.PAID, EnrollmentStatus.CANCELLED, EnrollmentStatus.WAITING_LIST).contains(to);
            case PARTIALLY_PAID -> Set.of(EnrollmentStatus.PAID, EnrollmentStatus.CANCELLED).contains(to);
            case PAID -> Set.of(EnrollmentStatus.WAITING_LIST).contains(to);
            case WAITING_LIST -> Set.of(EnrollmentStatus.CONFIRMED, EnrollmentStatus.REJECTED).contains(to);
            case CANCELLED, REJECTED -> false;
            default -> false;
        };
    }

    // ─── Gestion des affectations ──────────────────────────────────────────

    public AssignmentDto addAssignment(Long enrollmentId, Long classId, LocalDate assignmentDate) {
        EnrollmentDto enrollment = findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée"));

        if (enrollment.getStatus() == EnrollmentStatus.CANCELLED || enrollment.getStatus() == EnrollmentStatus.REJECTED) {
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
                    active.setStatus(AssignmentDto.AssignmentStatus.TRANSFERRED);
                });

        AssignmentDto newAssignment = AssignmentDto.builder()
                .id(assignmentIdGenerator.getAndIncrement())
                .enrollmentId(enrollmentId)
                .classId(classId)
                .className(classDto.getName())
                .assignmentDate(assignmentDate)
                .endDate(null)
                .status(AssignmentDto.AssignmentStatus.PROVISIONAL)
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
                    a.setStatus(AssignmentDto.AssignmentStatus.DEFINITIVE);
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
        if (totalPaid >= 1500.0 && enrollment.getStatus() != EnrollmentStatus.PAID) {
            enrollment.setStatus(EnrollmentStatus.PAID);
        } else if (totalPaid > 0 && enrollment.getStatus() == EnrollmentStatus.CONFIRMED) {
            enrollment.setStatus(EnrollmentStatus.PARTIALLY_PAID);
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