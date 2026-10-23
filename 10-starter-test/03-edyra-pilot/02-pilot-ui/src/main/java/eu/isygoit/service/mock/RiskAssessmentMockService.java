package eu.isygoit.service.mock;

import eu.isygoit.api.RiskAssessmentServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.dto.data.RiskAssessmentMinDto;
import eu.isygoit.enums.IEnumRiskAssessmentStatus;
import eu.isygoit.enums.IEnumRiskLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * In-memory {@link RiskAssessmentServiceApi} backed by
 * {@link MockStore#getRiskAssessments()}.
 * <p>
 * Risk assessments are periodic governance records — one per risk category
 * per review cycle. The full CRUD surface is exposed for interface
 * compliance; the domain helpers focus on what a compliance dashboard
 * typically needs: overdue reviews, high-severity risks, mitigation status.
 * <p>
 * Status values are {@code OPEN}, {@code IN_PROGRESS}, {@code CLOSED}
 * (see {@link IEnumRiskAssessmentStatus.Types}). A "closed" assessment is
 * considered finished; {@code OPEN} and {@code IN_PROGRESS} are both active.
 */
@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class RiskAssessmentMockService implements RiskAssessmentServiceApi {

    private final MockStore store;

    private static Integer severityRank(IEnumRiskLevel.Types level) {
        if (level == null) return 0;
        return switch (level) {
            case CRITICAL -> 4;
            case HIGH -> 3;
            case MEDIUM -> 2;
            case LOW -> 1;
            default -> 0;
        };
    }

    // ===== IMappedCrudFetchApi =====

    private RiskAssessmentDto saveInternal(RiskAssessmentDto r) {
        if (r.getId() == null) {
            r.setId(store.getRiskAssessmentIdGen().getAndIncrement());
            if (r.getAssessmentDate() == null) {
                r.setAssessmentDate(LocalDate.now());
            }
            if (r.getStatus() == null) {
                r.setStatus(IEnumRiskAssessmentStatus.Types.OPEN);
            }
            store.getRiskAssessments().add(r);
        } else {
            store.findRiskAssessment(r.getId()).ifPresent(existing -> {
                existing.setName(r.getName());
                existing.setRiskLevel(r.getRiskLevel());
                existing.setCategory(r.getCategory());
                existing.setDescription(r.getDescription());
                existing.setAssessmentDate(r.getAssessmentDate());
                existing.setReviewDate(r.getReviewDate());
                existing.setMitigationPlan(r.getMitigationPlan());
                existing.setResponsible(r.getResponsible());
                existing.setStatus(r.getStatus());
                existing.setNotes(r.getNotes());
            });
        }
        return r;
    }

    @Override
    public ResponseEntity<List<RiskAssessmentMinDto>> findAllList() {
        return MockResponses.listCast(store.getRiskAssessments());
    }

    @Override
    public ResponseEntity<List<RiskAssessmentDto>> findAllListFull() {
        return MockResponses.list(store.getRiskAssessments());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RiskAssessmentMinDto>> findAll(
            Integer page, Integer size) {
        return MockResponses.paginateCast(store.getRiskAssessments(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RiskAssessmentDto>> findAllFull(
            Integer page, Integer size) {
        return MockResponses.paginate(store.getRiskAssessments(), page, size);
    }

    @Override
    public ResponseEntity<RiskAssessmentDto> findById(Long id) {
        return store.findRiskAssessment(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getRiskAssessments().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RiskAssessmentDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getRiskAssessments(), page, size);
    }

    // ===== IMappedCrudPersistApi =====

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    @Override
    public ResponseEntity<RiskAssessmentDto> create(RiskAssessmentDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<RiskAssessmentDto>> createBatch(
            List<RiskAssessmentDto> objects) {
        List<RiskAssessmentDto> created = new ArrayList<>();
        for (RiskAssessmentDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    // ===== IMappedCrudDeleteApi =====

    @Override
    public ResponseEntity<RiskAssessmentDto> update(Long id, RiskAssessmentDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getRiskAssessments().removeIf(r -> Objects.equals(r.getId(), id));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers — risk-specific
    // =====================================================================

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getRiskAssessments().removeIf(r -> ids.contains(r.getId()));
        return MockResponses.noContent();
    }

    /**
     * Filter by any combination of level, category, status and review
     * deadline. {@code null} arguments are ignored; {@code reviewBefore}
     * returns assessments whose {@code reviewDate} falls on or before the
     * given date.
     */
    public List<RiskAssessmentDto> filter(IEnumRiskLevel.Types level,
                                          String category,
                                          IEnumRiskAssessmentStatus.Types status,
                                          LocalDate reviewBefore) {
        return store.getRiskAssessments().stream()
                .filter(r -> level == null || level == r.getRiskLevel())
                .filter(r -> category == null || category.equals(r.getCategory()))
                .filter(r -> status == null || status == r.getStatus())
                .filter(r -> reviewBefore == null
                        || (r.getReviewDate() != null
                        && !r.getReviewDate().isAfter(reviewBefore)))
                .collect(Collectors.toList());
    }

    /**
     * Assessments not yet closed — i.e. {@code OPEN} or {@code IN_PROGRESS}.
     */
    public List<RiskAssessmentDto> findOpen() {
        return store.getRiskAssessments().stream()
                .filter(r -> r.getStatus() != IEnumRiskAssessmentStatus.Types.CLOSED)
                .collect(Collectors.toList());
    }

    /**
     * Every assessment flagged HIGH or CRITICAL.
     */
    public List<RiskAssessmentDto> findHighSeverity() {
        return store.getRiskAssessments().stream()
                .filter(r -> r.getRiskLevel() == IEnumRiskLevel.Types.HIGH
                        || r.getRiskLevel() == IEnumRiskLevel.Types.CRITICAL)
                .collect(Collectors.toList());
    }

    /**
     * Assessments whose review date has already passed relative to
     * {@code today} (or {@code LocalDate.now()} when {@code null}),
     * and which are not yet closed.
     */
    public List<RiskAssessmentDto> findOverdueReviews(LocalDate today) {
        LocalDate ref = today != null ? today : LocalDate.now();
        return store.getRiskAssessments().stream()
                .filter(r -> r.getReviewDate() != null
                        && r.getReviewDate().isBefore(ref))
                .filter(r -> r.getStatus() != IEnumRiskAssessmentStatus.Types.CLOSED)
                .collect(Collectors.toList());
    }

    /**
     * Assessments scheduled for review within the next {@code days} days.
     */
    public List<RiskAssessmentDto> findUpcomingReviews(int days, LocalDate today) {
        LocalDate ref = today != null ? today : LocalDate.now();
        LocalDate horizon = ref.plusDays(days);
        return store.getRiskAssessments().stream()
                .filter(r -> r.getReviewDate() != null
                        && !r.getReviewDate().isBefore(ref)
                        && !r.getReviewDate().isAfter(horizon))
                .collect(Collectors.toList());
    }

    /**
     * Assessments assigned to a specific responsible person.
     */
    public List<RiskAssessmentDto> findByResponsible(String responsible) {
        return store.getRiskAssessments().stream()
                .filter(r -> Objects.equals(r.getResponsible(), responsible))
                .collect(Collectors.toList());
    }

    /**
     * Distinct risk categories observed, sorted.
     */
    public List<String> getDistinctCategories() {
        return store.getRiskAssessments().stream()
                .map(RiskAssessmentDto::getCategory)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Distinct responsible persons, sorted.
     */
    public List<String> getDistinctResponsibles() {
        return store.getRiskAssessments().stream()
                .map(RiskAssessmentDto::getResponsible)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Highest-severity open assessment — used for dashboard alert banners.
     */
    public RiskAssessmentDto getMostCriticalOpen() {
        return store.getRiskAssessments().stream()
                .filter(r -> r.getStatus() != IEnumRiskAssessmentStatus.Types.CLOSED)
                .max((a, b) -> severityRank(a.getRiskLevel())
                        .compareTo(severityRank(b.getRiskLevel())))
                .orElse(null);
    }

    // ===== Aggregates =====

    public long getTotalAssessments() {
        return store.getRiskAssessments().size();
    }

    public long getOpenCount() {
        return store.getRiskAssessments().stream()
                .filter(r -> r.getStatus() != IEnumRiskAssessmentStatus.Types.CLOSED)
                .count();
    }

    public long getClosedCount() {
        return store.getRiskAssessments().stream()
                .filter(r -> r.getStatus() == IEnumRiskAssessmentStatus.Types.CLOSED)
                .count();
    }

    public long getHighSeverityCount() {
        return store.getRiskAssessments().stream()
                .filter(r -> r.getRiskLevel() == IEnumRiskLevel.Types.HIGH
                        || r.getRiskLevel() == IEnumRiskLevel.Types.CRITICAL)
                .count();
    }

    public long getOverdueCount(LocalDate today) {
        return findOverdueReviews(today).size();
    }

    /**
     * Average days between assessment date and review date across all rows.
     */
    public double getAverageReviewCycleDays() {
        return store.getRiskAssessments().stream()
                .filter(r -> r.getAssessmentDate() != null && r.getReviewDate() != null)
                .mapToLong(r -> ChronoUnit.DAYS.between(
                        r.getAssessmentDate(), r.getReviewDate()))
                .average()
                .orElse(0.0);
    }

    /**
     * Distribution of assessments per risk level, e.g. {@code {HIGH=3, MEDIUM=2}}.
     */
    public Map<String, Long> getDistributionByLevel() {
        return store.getRiskAssessments().stream()
                .filter(r -> r.getRiskLevel() != null)
                .collect(Collectors.groupingBy(
                        r -> r.getRiskLevel().name(),
                        Collectors.counting()));
    }

    /**
     * Distribution of assessments per category, e.g. {@code {CYBERSECURITY=1, HEALTH=1}}.
     */
    public Map<String, Long> getDistributionByCategory() {
        return store.getRiskAssessments().stream()
                .filter(r -> r.getCategory() != null)
                .collect(Collectors.groupingBy(
                        RiskAssessmentDto::getCategory,
                        Collectors.counting()));
    }
}