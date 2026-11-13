package eu.isygoit.service.mock;

import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class EnrollmentMockService implements EnrollmentServiceApi {

    private final MockStore store;

    // ===== status workflow (rules shared with the real service through IEnumEnrollmentStatus) =====
    @Override
    public List<StatusTransitionOptionDto> transitions(Long id) {
        EnrollmentDto enrollment = store.findEnrollment(id).orElseThrow(() -> new NoSuchElementException("enrollment " + id));
        return IEnumEnrollmentStatus.nextStatuses(enrollment.getStatus()).stream()
                .map(target -> StatusTransitionOptionDto.builder().status(target.name())
                        .reasonRequired(IEnumEnrollmentStatus.requiresReason(target)).build())
                .collect(Collectors.toList());
    }

    @Override
    public EnrollmentDto transition(Long id, StatusTransitionRequestDto request) {
        EnrollmentDto enrollment = store.findEnrollment(id).orElseThrow(() -> new NoSuchElementException("enrollment " + id));
        IEnumEnrollmentStatus.Types target = IEnumEnrollmentStatus.Types.valueOf(request.getToStatus());
        if (!IEnumEnrollmentStatus.canTransition(enrollment.getStatus(), target)) {
            throw new IllegalArgumentException("Status change not allowed: " + enrollment.getStatus() + " -> " + target);
        }
        enrollment.setStatus(target);
        store.refreshStudentDerived();
        return enrollment;
    }

    @Override
    public eu.isygoit.dto.data.BulkTransitionResultDto completeYear(String schoolYear) {
        return new eu.isygoit.dto.data.BulkTransitionResultDto();
    }

    @Override
    public List<StatusChangeDto> history(Long id) {
        return List.of();
    }

    private EnrollmentDto saveInternal(EnrollmentDto d) {
        if (d.getStudent() == null) throw new IllegalArgumentException("student is required");
        if (d.getId() == null) {
            d.setId(store.getEnrollmentIdGen().getAndIncrement());
            if (d.getStatus() == null) d.setStatus(IEnumEnrollmentStatus.Types.PROMISE);
            if (d.getRegistrationDate() == null) d.setRegistrationDate(LocalDate.now());
            d.setCode(store.nextRegistrationNumber(d.getRegistrationDate()));   // always server-assigned
            if (d.getAssignments() == null) d.setAssignments(new ArrayList<>());
            if (d.getPayments() == null) d.setPayments(new ArrayList<>());
            store.getEnrollments().add(d);
        } else {
            EnrollmentDto existing = store.findEnrollment(d.getId())
                    .orElseThrow(() -> new NoSuchElementException("Enrollment not found: " + d.getId()));
            d.setCode(existing.getCode());   // the registration number never changes
            store.getEnrollments().set(store.getEnrollments().indexOf(existing), d);
        }
        store.refreshStudentDerived();
        return d;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<EnrollmentMinDto>> findAllList() {
        return MockResponses.listCast(store.getEnrollments());
    }

    @Override
    public ResponseEntity<List<EnrollmentDto>> findAllListFull() {
        return MockResponses.list(store.getEnrollments());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<EnrollmentMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getEnrollments(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<EnrollmentDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getEnrollments(), page, size);
    }

    @Override
    public ResponseEntity<EnrollmentDto> findById(Long id) {
        return store.findEnrollment(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getEnrollments().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<EnrollmentDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getEnrollments(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<EnrollmentDto> create(EnrollmentDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<EnrollmentDto>> createBatch(List<EnrollmentDto> objects) {
        List<EnrollmentDto> created = new ArrayList<>();
        for (EnrollmentDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<EnrollmentDto> update(Long id, EnrollmentDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getEnrollments().removeIf(e -> Objects.equals(e.getId(), id));
        store.refreshStudentDerived();
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getEnrollments().removeIf(e -> ids.contains(e.getId()));
        store.refreshStudentDerived();
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public List<EnrollmentDto> findByStudentId(Long studentId) {
        return store.getEnrollments().stream()
                .filter(e -> Objects.equals(e.getStudent(), studentId.toString()))
                .collect(Collectors.toList());
    }

    public List<EnrollmentDto> findBySchoolYear(String year) {
        return store.getEnrollments().stream()
                .filter(e -> Objects.equals(e.getSchoolYear(), year))
                .collect(Collectors.toList());
    }

    public List<EnrollmentDto> findByStatus(IEnumEnrollmentStatus.Types s) {
        return store.getEnrollments().stream()
                .filter(e -> e.getStatus() == s)
                .collect(Collectors.toList());
    }

    public List<EnrollmentDto> findByClassId(Long classId) {
        return store.getEnrollments().stream()
                .filter(e -> e.getAssignments() != null && e.getAssignments().stream()
                        .anyMatch(a -> Objects.equals(a.getSchoolClass(), String.valueOf(classId))))
                .collect(Collectors.toList());
    }

    public EnrollmentDto updateStatus(Long id, IEnumEnrollmentStatus.Types newStatus) {
        EnrollmentDto e = store.findEnrollment(id)
                .orElseThrow(() -> new NoSuchElementException("Enrollment not found: " + id));
        e.setStatus(newStatus);
        return saveInternal(e);
    }

    public AssignmentDto addAssignment(Long enrollmentId, Long classId, LocalDate assignmentDate) {
        EnrollmentDto e = store.findEnrollment(enrollmentId)
                .orElseThrow(() -> new NoSuchElementException("Enrollment not found: " + enrollmentId));
        if (e.getAssignments() == null) e.setAssignments(new ArrayList<>());

        e.getAssignments().stream().filter(a -> a.getEndDate() == null).forEach(a -> {
            a.setEndDate(assignmentDate.minusDays(1));
            a.setStatus(IEnumAssignmentStatus.Types.TRANSFERRED);
        });

        SchoolClassDto cls = store.findSchoolClass(classId).orElse(null);
        AssignmentDto a = AssignmentDto.builder()
                .id(store.getAssignmentIdGen().getAndIncrement())
                .enrollment(enrollmentId)
                .schoolClass(cls != null ? cls.getCode() : null)
                .schoolClassName(cls != null ? cls.getName() : "Unknown")
                .assignmentDate(assignmentDate)
                .status(IEnumAssignmentStatus.Types.PROVISIONAL)
                .build();
        e.getAssignments().add(a);
        store.getAssignments().add(a);
        saveInternal(e);
        return a;
    }

    public AssignmentDto confirmAssignment(Long assignmentId) {
        for (EnrollmentDto e : store.getEnrollments()) {
            if (e.getAssignments() == null) continue;
            for (AssignmentDto a : e.getAssignments()) {
                if (Objects.equals(a.getId(), assignmentId)) {
                    a.setStatus(IEnumAssignmentStatus.Types.DEFINITIVE);
                    saveInternal(e);
                    return a;
                }
            }
        }
        throw new NoSuchElementException("Assignment not found: " + assignmentId);
    }

    public void removeAssignment(Long enrollmentId, Long assignmentId) {
        EnrollmentDto e = store.findEnrollment(enrollmentId).orElseThrow();
        if (e.getAssignments() != null) {
            e.getAssignments().removeIf(a -> Objects.equals(a.getId(), assignmentId));
        }
        saveInternal(e);
    }

    public PaymentDto addPayment(Long enrollmentId, PaymentDto payment) {
        EnrollmentDto e = store.findEnrollment(enrollmentId).orElseThrow();
        payment.setId(store.getPaymentIdGen().getAndIncrement());
        payment.setEnrollment(enrollmentId);
        if (e.getPayments() == null) e.setPayments(new ArrayList<>());
        e.getPayments().add(payment);
        store.getPayments().add(payment);

        saveInternal(e);
        return payment;
    }

    public void deletePayment(Long enrollmentId, Long paymentId) {
        EnrollmentDto e = store.findEnrollment(enrollmentId).orElseThrow();
        if (e.getPayments() != null) {
            e.getPayments().removeIf(p -> Objects.equals(p.getId(), paymentId));
        }
        store.getPayments().removeIf(p -> Objects.equals(p.getId(), paymentId));
        saveInternal(e);
    }
}