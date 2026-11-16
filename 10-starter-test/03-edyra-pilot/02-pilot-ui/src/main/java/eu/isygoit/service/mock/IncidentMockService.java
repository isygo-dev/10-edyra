package eu.isygoit.service.mock;

import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.dto.data.IncidentMinDto;
import eu.isygoit.enums.IEnumIncidentSeverity;
import eu.isygoit.enums.IEnumIncidentStatus;
import eu.isygoit.enums.IncidentOwnerType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * In-memory {@link IncidentServiceApi} backed by
 * {@link MockStore#getIncidents()}.
 * <p>
 * Incidents are operational events (safety, security, IT, behavioural) that
 * require triage and resolution. They differ from risk assessments: a risk
 * is a *possibility*, an incident is a *realised* event with a timeline
 * (reported → investigated → resolved).
 * <p>
 * The full CRUD surface is exposed for interface compliance; the domain
 * helpers target what an operations dashboard needs — open incidents,
 * MTTR, distribution by severity and reporter.
 */
@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class IncidentMockService implements IncidentServiceApi {

    private final MockStore store;

    private IncidentDto saveInternal(IncidentDto i) {
        if (i.getId() == null) {
            i.setId(store.getIncidentIdGen().getAndIncrement());
            if (i.getReportedDate() == null) {
                i.setReportedDate(LocalDateTime.now());
            }
            if (i.getStatus() == null) {
                i.setStatus(IEnumIncidentStatus.Types.REPORTED);
            }
            if (i.getCode() == null || i.getCode().isBlank()) {
                i.setCode("INC-" + i.getReportedDate().getYear()
                        + "-" + String.format("%03d", store.getIncidents().size() + 1));
            }
            store.getIncidents().add(i);
        } else {
            store.findIncident(i.getId()).ifPresent(existing -> {
                existing.setCode(i.getCode());
                existing.setTitle(i.getTitle());
                existing.setIssuer(i.getIssuer());
                existing.setDescription(i.getDescription());
                existing.setSeverity(i.getSeverity());
                existing.setStatus(i.getStatus());
                existing.setReportedDate(i.getReportedDate());
                existing.setResolvedDate(i.getResolvedDate());
                existing.setReportedBy(i.getReportedBy());
                existing.setAssignedTo(i.getAssignedTo());
                existing.setResolutionNotes(i.getResolutionNotes());
            });
        }
        return i;
    }

    // ===== IMappedCrudFetchApi =====

    @Override
    public ResponseEntity<List<IncidentMinDto>> findAllList() {
        return MockResponses.listCast(store.getIncidents());
    }

    @Override
    public ResponseEntity<List<IncidentDto>> findAllListFull() {
        return MockResponses.list(store.getIncidents());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<IncidentMinDto>> findAll(
            Integer page, Integer size) {
        return MockResponses.paginateCast(store.getIncidents(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<IncidentDto>> findAllFull(
            Integer page, Integer size) {
        return MockResponses.paginate(store.getIncidents(), page, size);
    }

    @Override
    public ResponseEntity<IncidentDto> findById(Long id) {
        return store.findIncident(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getIncidents().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<IncidentDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getIncidents(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====

    @Override
    public ResponseEntity<IncidentDto> create(IncidentDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<IncidentDto> createRelated(IncidentOwnerType.Types ownerType,
                                                     Long ownerId,
                                                     IncidentDto incident) {
        incident.setId(null);
        return MockResponses.created(saveInternal(incident));
    }

    @Override
    public ResponseEntity<List<IncidentDto>> createBatch(List<IncidentDto> objects) {
        List<IncidentDto> created = new ArrayList<>();
        for (IncidentDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<IncidentDto> update(Long id, IncidentDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====

    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getIncidents().removeIf(i -> Objects.equals(i.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getIncidents().removeIf(i -> ids.contains(i.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers — incident-specific
    // =====================================================================

    /**
     * Lookup by business code (e.g. {@code "INC-2025-001"}).
     */
    public IncidentDto findByCode(String code) {
        return store.getIncidents().stream()
                .filter(i -> Objects.equals(i.getCode(), code))
                .findFirst()
                .orElse(null);
    }

    /**
     * Filter by any combination of severity, status, reporter, assignee and
     * report-date window. {@code null} arguments are ignored.
     */
    public List<IncidentDto> filter(IEnumIncidentSeverity.Types severity,
                                    IEnumIncidentStatus.Types status,
                                    String reportedBy,
                                    String assignedTo,
                                    LocalDateTime from, LocalDateTime to) {
        return store.getIncidents().stream()
                .filter(i -> severity == null || severity == i.getSeverity())
                .filter(i -> status == null || status == i.getStatus())
                .filter(i -> reportedBy == null
                        || Objects.equals(i.getReportedBy(), reportedBy))
                .filter(i -> assignedTo == null
                        || Objects.equals(i.getAssignedTo(), assignedTo))
                .filter(i -> from == null
                        || (i.getReportedDate() != null
                        && !i.getReportedDate().isBefore(from)))
                .filter(i -> to == null
                        || (i.getReportedDate() != null
                        && !i.getReportedDate().isAfter(to)))
                .collect(Collectors.toList());
    }

    /**
     * Incidents still active — not yet resolved.
     */
    public List<IncidentDto> findOpen() {
        return store.getIncidents().stream()
                .filter(i -> i.getStatus() != IEnumIncidentStatus.Types.RESOLVED
                        && i.getStatus() != IEnumIncidentStatus.Types.CLOSED)
                .collect(Collectors.toList());
    }

    /**
     * Every incident flagged HIGH or CRITICAL.
     */
    public List<IncidentDto> findHighSeverity() {
        return store.getIncidents().stream()
                .filter(i -> i.getSeverity() == IEnumIncidentSeverity.Types.HIGH
                        || i.getSeverity() == IEnumIncidentSeverity.Types.CRITICAL)
                .collect(Collectors.toList());
    }

    /**
     * Incidents assigned to a specific person.
     */
    public List<IncidentDto> findByAssignee(String assignedTo) {
        return store.getIncidents().stream()
                .filter(i -> Objects.equals(i.getAssignedTo(), assignedTo))
                .collect(Collectors.toList());
    }

    /**
     * Incidents reported by a specific person.
     */
    public List<IncidentDto> findByReporter(String reportedBy) {
        return store.getIncidents().stream()
                .filter(i -> Objects.equals(i.getReportedBy(), reportedBy))
                .collect(Collectors.toList());
    }

    /**
     * Incidents reported within the last {@code days} days, newest first.
     */
    public List<IncidentDto> findRecent(int days, LocalDate today) {
        LocalDate ref = today != null ? today : LocalDate.now();
        LocalDateTime horizon = ref.minusDays(days).atStartOfDay();
        return store.getIncidents().stream()
                .filter(i -> i.getReportedDate() != null
                        && !i.getReportedDate().isBefore(horizon))
                .sorted((a, b) -> b.getReportedDate().compareTo(a.getReportedDate()))
                .collect(Collectors.toList());
    }

    /**
     * Resolve an incident: mark it resolved, stamp the resolution date, and
     * attach closing notes. Returns the updated incident, or {@code null}
     * if the id is unknown.
     */
    public IncidentDto resolve(Long id, String resolutionNotes, LocalDateTime resolvedAt) {
        return store.findIncident(id).map(i -> {
            i.setStatus(IEnumIncidentStatus.Types.RESOLVED);
            i.setResolvedDate(resolvedAt != null ? resolvedAt : LocalDateTime.now());
            if (resolutionNotes != null && !resolutionNotes.isBlank()) {
                i.setResolutionNotes(resolutionNotes);
            }
            return i;
        }).orElse(null);
    }

    /**
     * Reassign an open incident to a different handler.
     */
    public IncidentDto reassign(Long id, String newAssignee) {
        return store.findIncident(id).map(i -> {
            i.setAssignedTo(newAssignee);
            return i;
        }).orElse(null);
    }

    /**
     * Distinct reporters observed, sorted.
     */
    public List<String> getDistinctReporters() {
        return store.getIncidents().stream()
                .map(IncidentDto::getReportedBy)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Distinct assignees, sorted.
     */
    public List<String> getDistinctAssignees() {
        return store.getIncidents().stream()
                .map(IncidentDto::getAssignedTo)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // ===== Aggregates =====

    public long getTotalIncidents() {
        return store.getIncidents().size();
    }

    public long getOpenCount() {
        return store.getIncidents().stream()
                .filter(i -> i.getStatus() != IEnumIncidentStatus.Types.RESOLVED
                        && i.getStatus() != IEnumIncidentStatus.Types.CLOSED)
                .count();
    }

    public long getResolvedCount() {
        return store.getIncidents().stream()
                .filter(i -> i.getStatus() == IEnumIncidentStatus.Types.RESOLVED
                        || i.getStatus() == IEnumIncidentStatus.Types.CLOSED)
                .count();
    }

    public long getHighSeverityCount() {
        return store.getIncidents().stream()
                .filter(i -> i.getSeverity() == IEnumIncidentSeverity.Types.HIGH
                        || i.getSeverity() == IEnumIncidentSeverity.Types.CRITICAL)
                .count();
    }

    /**
     * Mean time to resolution in hours, averaged over resolved incidents.
     * Returns {@code 0} when nothing has been resolved yet.
     */
    public double getMeanTimeToResolutionHours() {
        return store.getIncidents().stream()
                .filter(i -> i.getReportedDate() != null && i.getResolvedDate() != null)
                .mapToLong(i -> ChronoUnit.HOURS.between(
                        i.getReportedDate(), i.getResolvedDate()))
                .average()
                .orElse(0.0);
    }

    /**
     * Distribution of incidents per severity, e.g. {@code {HIGH=1, MEDIUM=1}}.
     */
    public Map<String, Long> getDistributionBySeverity() {
        return store.getIncidents().stream()
                .filter(i -> i.getSeverity() != null)
                .collect(Collectors.groupingBy(
                        i -> i.getSeverity().name(),
                        Collectors.counting()));
    }

    /**
     * Distribution of incidents per status, e.g. {@code {RESOLVED=3, INVESTIGATING=1}}.
     */
    public Map<String, Long> getDistributionByStatus() {
        return store.getIncidents().stream()
                .filter(i -> i.getStatus() != null)
                .collect(Collectors.groupingBy(
                        i -> i.getStatus().name(),
                        Collectors.counting()));
    }

    /**
     * Distribution of incidents per assignee, e.g. {@code {M. Zouari=1}}.
     */
    public Map<String, Long> getDistributionByAssignee() {
        return store.getIncidents().stream()
                .filter(i -> i.getAssignedTo() != null)
                .collect(Collectors.groupingBy(
                        IncidentDto::getAssignedTo,
                        Collectors.counting()));
    }
}