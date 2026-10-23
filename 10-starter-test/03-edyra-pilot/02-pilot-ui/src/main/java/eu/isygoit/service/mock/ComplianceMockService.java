package eu.isygoit.service.mock;

import eu.isygoit.api.ComplianceServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class ComplianceMockService implements ComplianceServiceApi {

    private final MockStore store;

    // ===== Compliance internal CRUD =====
    private ComplianceDto saveComplianceInternal(ComplianceDto d) {
        if (d.getId() == null) {
            d.setId(store.getComplianceIdGen().getAndIncrement());
            store.getCompliances().add(d);
        } else {
            store.findCompliance(d.getId()).ifPresent(e ->
                    store.getCompliances().set(store.getCompliances().indexOf(e), d));
        }
        return d;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<ComplianceMinDto>> findAllList() {
        return MockResponses.listCast(store.getCompliances());
    }

    @Override
    public ResponseEntity<List<ComplianceDto>> findAllListFull() {
        return MockResponses.list(store.getCompliances());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ComplianceMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getCompliances(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ComplianceDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getCompliances(), page, size);
    }

    @Override
    public ResponseEntity<ComplianceDto> findById(Long id) {
        return store.findCompliance(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getCompliances().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ComplianceDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getCompliances(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<ComplianceDto> create(ComplianceDto object) {
        object.setId(null);
        return MockResponses.created(saveComplianceInternal(object));
    }

    @Override
    public ResponseEntity<List<ComplianceDto>> createBatch(List<ComplianceDto> objects) {
        List<ComplianceDto> created = new ArrayList<>();
        for (ComplianceDto o : objects) {
            o.setId(null);
            created.add(saveComplianceInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<ComplianceDto> update(Long id, ComplianceDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveComplianceInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getCompliances().removeIf(c -> Objects.equals(c.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getCompliances().removeIf(c -> ids.contains(c.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Additional domain helpers kept from the original mock
    // =====================================================================

    // ----- RetentionPolicy -----
    public List<RetentionPolicyDto> findAllRetentionPolicies() {
        return new ArrayList<>(store.getRetentionPolicies());
    }

    public Optional<RetentionPolicyDto> findRetentionPolicyById(Long id) {
        return store.findRetentionPolicy(id);
    }

    public RetentionPolicyDto saveRetentionPolicy(RetentionPolicyDto d) {
        if (d.getId() == null) {
            d.setId(store.getRetentionPolicyIdGen().getAndIncrement());
            store.getRetentionPolicies().add(d);
        } else {
            store.findRetentionPolicy(d.getId()).ifPresent(e ->
                    store.getRetentionPolicies().set(store.getRetentionPolicies().indexOf(e), d));
        }
        return d;
    }

    public void deleteRetentionPolicyById(Long id) {
        store.getRetentionPolicies().removeIf(r -> Objects.equals(r.getId(), id));
    }

    // ----- RiskAssessment -----
    public List<RiskAssessmentDto> findAllRiskAssessments() {
        return new ArrayList<>(store.getRiskAssessments());
    }

    public Optional<RiskAssessmentDto> findRiskAssessmentById(Long id) {
        return store.findRiskAssessment(id);
    }

    public RiskAssessmentDto saveRiskAssessment(RiskAssessmentDto d) {
        if (d.getId() == null) {
            d.setId(store.getRiskAssessmentIdGen().getAndIncrement());
            store.getRiskAssessments().add(d);
        } else {
            store.findRiskAssessment(d.getId()).ifPresent(e ->
                    store.getRiskAssessments().set(store.getRiskAssessments().indexOf(e), d));
        }
        return d;
    }

    public void deleteRiskAssessmentById(Long id) {
        store.getRiskAssessments().removeIf(r -> Objects.equals(r.getId(), id));
    }

    // ----- Incident -----
    public List<IncidentDto> findAllIncidents() {
        return new ArrayList<>(store.getIncidents());
    }

    public Optional<IncidentDto> findIncidentById(Long id) {
        return store.findIncident(id);
    }

    public IncidentDto saveIncident(IncidentDto d) {
        if (d.getId() == null) {
            d.setId(store.getIncidentIdGen().getAndIncrement());
            if (d.getCode() == null || d.getCode().isBlank()) {
                d.setCode("INC-" + LocalDate.now().getYear() + "-"
                        + String.format("%03d", store.getIncidents().size() + 1));
            }
            store.getIncidents().add(d);
        } else {
            store.findIncident(d.getId()).ifPresent(e ->
                    store.getIncidents().set(store.getIncidents().indexOf(e), d));
        }
        return d;
    }

    public void deleteIncidentById(Long id) {
        store.getIncidents().removeIf(i -> Objects.equals(i.getId(), id));
    }
}