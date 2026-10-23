package eu.isygoit.service.mock;

import eu.isygoit.api.RetentionPolicyServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.dto.data.RetentionPolicyMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * In-memory {@link RetentionPolicyServiceApi} backed by
 * {@link MockStore#getRetentionPolicies()}.
 * <p>
 * Retention policies are configuration rows — usually a handful, rarely
 * paginated in practice, but the full CRUD surface is exposed for
 * interface compliance and admin tooling.
 */
@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class RetentionPolicyMockService implements RetentionPolicyServiceApi {

    private final MockStore store;

    private RetentionPolicyDto saveInternal(RetentionPolicyDto r) {
        if (r.getId() == null) {
            r.setId(store.getRetentionPolicyIdGen().getAndIncrement());
            if (r.getEffectiveDate() == null) {
                r.setEffectiveDate(LocalDate.now());
            }
            if (r.getStatus() == null) {
                r.setStatus(IEnumEnabledBinaryStatus.Types.ENABLED);
            }
            store.getRetentionPolicies().add(r);
        } else {
            store.findRetentionPolicy(r.getId()).ifPresent(existing -> {
                existing.setCode(r.getCode());
                existing.setName(r.getName());
                existing.setDataCategory(r.getDataCategory());
                existing.setRetentionYears(r.getRetentionYears());
                existing.setAutoPurge(r.getAutoPurge());
                existing.setEffectiveDate(r.getEffectiveDate());
                existing.setStatus(r.getStatus());
                existing.setNotes(r.getNotes());
            });
        }
        return r;
    }

    // ===== IMappedCrudFetchApi =====

    @Override
    public ResponseEntity<List<RetentionPolicyMinDto>> findAllList() {
        return MockResponses.listCast(store.getRetentionPolicies());
    }

    @Override
    public ResponseEntity<List<RetentionPolicyDto>> findAllListFull() {
        return MockResponses.list(store.getRetentionPolicies());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RetentionPolicyMinDto>> findAll(
            Integer page, Integer size) {
        return MockResponses.paginateCast(store.getRetentionPolicies(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RetentionPolicyDto>> findAllFull(
            Integer page, Integer size) {
        return MockResponses.paginate(store.getRetentionPolicies(), page, size);
    }

    @Override
    public ResponseEntity<RetentionPolicyDto> findById(Long id) {
        return store.findRetentionPolicy(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getRetentionPolicies().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RetentionPolicyDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getRetentionPolicies(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====

    @Override
    public ResponseEntity<RetentionPolicyDto> create(RetentionPolicyDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<RetentionPolicyDto>> createBatch(
            List<RetentionPolicyDto> objects) {
        List<RetentionPolicyDto> created = new ArrayList<>();
        for (RetentionPolicyDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<RetentionPolicyDto> update(Long id, RetentionPolicyDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====

    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getRetentionPolicies().removeIf(r -> Objects.equals(r.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getRetentionPolicies().removeIf(r -> ids.contains(r.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers — retention-specific
    // =====================================================================

    /**
     * All policies currently flagged {@code active == true}.
     */
    public List<RetentionPolicyDto> findActive() {
        return store.getRetentionPolicies().stream()
                .filter(r -> Boolean.TRUE.equals(r.getStatus()))
                .collect(Collectors.toList());
    }

    /**
     * All policies with {@code autoPurge == true} (candidates for automated cleanup).
     */
    public List<RetentionPolicyDto> findAutoPurge() {
        return store.getRetentionPolicies().stream()
                .filter(r -> Boolean.TRUE.equals(r.getAutoPurge()))
                .collect(Collectors.toList());
    }

    /**
     * Lookup by business code (e.g. {@code "RET-STUDENT"}).
     */
    public RetentionPolicyDto findByCode(String code) {
        return store.getRetentionPolicies().stream()
                .filter(r -> Objects.equals(r.getCode(), code))
                .findFirst()
                .orElse(null);
    }

    /**
     * Filter by any combination of data category, active flag and auto-purge
     * flag. {@code null} arguments are ignored.
     */
    public List<RetentionPolicyDto> filter(String dataCategory,
                                           Boolean active,
                                           Boolean autoPurge) {
        return store.getRetentionPolicies().stream()
                .filter(r -> dataCategory == null
                        || dataCategory.equals(r.getDataCategory()))
                .filter(r -> active == null
                        || active.equals(r.getStatus()))
                .filter(r -> autoPurge == null
                        || autoPurge.equals(r.getAutoPurge()))
                .collect(Collectors.toList());
    }

    /**
     * Returns the retention policy that should apply to a record created on
     * {@code createdAt} — i.e. the active policy for the given data category
     * whose effective date is on or before {@code createdAt}.
     * <p>
     * Returns {@code null} when no policy matches (callers must decide on a
     * default — this mock deliberately does not invent one).
     */
    public RetentionPolicyDto findApplicablePolicy(String dataCategory,
                                                   LocalDate createdAt) {
        if (dataCategory == null || createdAt == null) return null;
        return store.getRetentionPolicies().stream()
                .filter(r -> Boolean.TRUE.equals(r.getStatus()))
                .filter(r -> dataCategory.equals(r.getDataCategory()))
                .filter(r -> r.getEffectiveDate() == null
                        || !r.getEffectiveDate().isAfter(createdAt))
                .max((a, b) -> {
                    LocalDate da = a.getEffectiveDate() != null
                            ? a.getEffectiveDate() : LocalDate.MIN;
                    LocalDate db = b.getEffectiveDate() != null
                            ? b.getEffectiveDate() : LocalDate.MIN;
                    return da.compareTo(db);
                })
                .orElse(null);
    }

    /**
     * Purge date for a record created on {@code createdAt} under the policy
     * matching {@code dataCategory}:
     * {@code createdAt + retentionYears}.
     * <p>
     * Returns {@code null} when no policy applies.
     */
    public LocalDate computePurgeDate(String dataCategory, LocalDate createdAt) {
        RetentionPolicyDto policy = findApplicablePolicy(dataCategory, createdAt);
        if (policy == null
                || policy.getRetentionYears() == null
                || createdAt == null) {
            return null;
        }
        return createdAt.plusYears(policy.getRetentionYears());
    }

    /**
     * Records under an auto-purge policy that are due for deletion today.
     */
    public long countPurgeCandidates(LocalDate today) {
        if (today == null) today = LocalDate.now();
        final LocalDate ref = today;
        return store.getRetentionPolicies().stream()
                .filter(r -> Boolean.TRUE.equals(r.getAutoPurge()))
                .filter(r -> Boolean.TRUE.equals(r.getStatus()))
                .filter(r -> r.getEffectiveDate() != null
                        && r.getRetentionYears() != null)
                .filter(r -> ChronoUnit.YEARS.between(
                        r.getEffectiveDate().plusYears(r.getRetentionYears()),
                        ref) >= 0)
                .count();
    }

    /**
     * Distinct data categories across all policies, sorted.
     */
    public List<String> getDistinctDataCategories() {
        return store.getRetentionPolicies().stream()
                .map(RetentionPolicyDto::getDataCategory)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // ===== Aggregates =====

    public long getTotalPolicies() {
        return store.getRetentionPolicies().size();
    }

    public long getActiveCount() {
        return store.getRetentionPolicies().stream()
                .filter(r -> Boolean.TRUE.equals(r.getStatus()))
                .count();
    }

    public long getAutoPurgeCount() {
        return store.getRetentionPolicies().stream()
                .filter(r -> Boolean.TRUE.equals(r.getAutoPurge()))
                .count();
    }

    public double getAverageRetentionYears() {
        return store.getRetentionPolicies().stream()
                .filter(r -> r.getRetentionYears() != null)
                .mapToInt(RetentionPolicyDto::getRetentionYears)
                .average()
                .orElse(0.0);
    }

    public int getLongestRetentionYears() {
        return store.getRetentionPolicies().stream()
                .filter(r -> r.getRetentionYears() != null)
                .mapToInt(RetentionPolicyDto::getRetentionYears)
                .max()
                .orElse(0);
    }
}