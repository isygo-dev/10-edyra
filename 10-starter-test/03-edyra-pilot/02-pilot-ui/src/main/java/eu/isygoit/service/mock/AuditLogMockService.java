package eu.isygoit.service.mock;

import eu.isygoit.api.AuditLogServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.AuditLogDto;
import eu.isygoit.dto.data.AuditLogMinDto;
import eu.isygoit.enums.IEnumAuditResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * In-memory {@link AuditLogServiceApi} backed by {@link MockStore#getAuditLogs()}.
 * <p>
 * Read-heavy by nature — audit logs are append-only in production, so the
 * update / delete endpoints are provided for interface compliance but are
 * not expected to be called from the UI.
 */
@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class AuditLogMockService implements AuditLogServiceApi {

    private final MockStore store;

    private AuditLogDto saveInternal(AuditLogDto a) {
        if (a.getId() == null) {
            a.setId(store.getAuditLogIdGen().getAndIncrement());
            if (a.getTimestamp() == null) {
                a.setTimestamp(LocalDateTime.now());
            }
            store.getAuditLogs().add(a);
        } else {
            store.findAuditLog(a.getId()).ifPresent(existing -> {
                existing.setUserId(a.getUserId());
                existing.setUserName(a.getUserName());
                existing.setAction(a.getAction());
                existing.setTarget(a.getTarget());
                existing.setTimestamp(a.getTimestamp());
                existing.setIpAddress(a.getIpAddress());
                existing.setUserAgent(a.getUserAgent());
                existing.setResult(a.getResult());
                existing.setDetails(a.getDetails());
            });
        }
        return a;
    }

    // ===== IMappedCrudFetchApi =====

    @Override
    public ResponseEntity<List<AuditLogMinDto>> findAllList() {
        return MockResponses.listCast(store.getAuditLogs());
    }

    @Override
    public ResponseEntity<List<AuditLogDto>> findAllListFull() {
        return MockResponses.list(store.getAuditLogs());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<AuditLogMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getAuditLogs(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<AuditLogDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getAuditLogs(), page, size);
    }

    @Override
    public ResponseEntity<AuditLogDto> findById(Long id) {
        return store.findAuditLog(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getAuditLogs().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<AuditLogDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getAuditLogs(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====

    @Override
    public ResponseEntity<AuditLogDto> create(AuditLogDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<AuditLogDto>> createBatch(List<AuditLogDto> objects) {
        List<AuditLogDto> created = new ArrayList<>();
        for (AuditLogDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<AuditLogDto> update(Long id, AuditLogDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====

    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getAuditLogs().removeIf(a -> Objects.equals(a.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getAuditLogs().removeIf(a -> ids.contains(a.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Audit-log–specific domain helpers (replacing the Message helpers that
    // had been carried over verbatim from the copy-paste).
    // =====================================================================

    /**
     * Filter audit entries by any combination of user, action, result and
     * timestamp window. Any argument left {@code null} is ignored.
     */
    public List<AuditLogDto> filter(String userId, String action,
                                    IEnumAuditResult.Types result,
                                    LocalDateTime from, LocalDateTime to) {
        return store.getAuditLogs().stream()
                .filter(a -> userId == null || userId.equals(a.getUserId()))
                .filter(a -> action == null || action.equals(a.getAction()))
                .filter(a -> result == null || result == a.getResult())
                .filter(a -> from == null || !a.getTimestamp().isBefore(from))
                .filter(a -> to == null || !a.getTimestamp().isAfter(to))
                .collect(Collectors.toList());
    }

    /**
     * Entries for one user, newest first.
     */
    public List<AuditLogDto> findByUser(String userId) {
        return store.getAuditLogs().stream()
                .filter(a -> Objects.equals(a.getUserId(), userId))
                .sorted((x, y) -> y.getTimestamp().compareTo(x.getTimestamp()))
                .collect(Collectors.toList());
    }

    /**
     * Only the entries produced by a failed operation.
     */
    public List<AuditLogDto> findFailures() {
        return store.getAuditLogs().stream()
                .filter(a -> a.getResult() == IEnumAuditResult.Types.FAILURE)
                .collect(Collectors.toList());
    }

    public long getTotalEntries() {
        return store.getAuditLogs().size();
    }

    public long getSuccessCount() {
        return countByResult(IEnumAuditResult.Types.SUCCESS);
    }

    public long getFailureCount() {
        return countByResult(IEnumAuditResult.Types.FAILURE);
    }

    private long countByResult(IEnumAuditResult.Types result) {
        return store.getAuditLogs().stream()
                .filter(a -> a.getResult() == result)
                .count();
    }

    /**
     * Distinct users who have at least one entry, sorted alphabetically.
     */
    public List<String> getDistinctUsers() {
        return store.getAuditLogs().stream()
                .map(AuditLogDto::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Distinct actions observed in the log, sorted alphabetically.
     */
    public List<String> getDistinctActions() {
        return store.getAuditLogs().stream()
                .map(AuditLogDto::getAction)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<String> getAvailableResults() {
        return List.of(
                IEnumAuditResult.Types.SUCCESS.name(),
                IEnumAuditResult.Types.FAILURE.name());
    }
}