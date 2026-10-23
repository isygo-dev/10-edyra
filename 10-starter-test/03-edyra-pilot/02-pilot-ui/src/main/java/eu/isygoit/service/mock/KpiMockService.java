package eu.isygoit.service.mock;

import eu.isygoit.api.KpiServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.dto.data.KpiMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumKpiFrequency;
import eu.isygoit.enums.IEnumKpiWidgetType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class KpiMockService implements KpiServiceApi {

    private final MockStore store;

    private KpiDto saveInternal(KpiDto kpi) {
        if (kpi.getId() == null) {
            kpi.setId(store.getKpiIdGen().getAndIncrement());
            store.getKpis().add(kpi);
        } else {
            store.findKpi(kpi.getId()).ifPresent(e -> {
                e.setName(kpi.getName());
                e.setDescription(kpi.getDescription());
                e.setCategory(kpi.getCategory());
                e.setUnit(kpi.getUnit());
                e.setCurrentValue(kpi.getCurrentValue());
                e.setTargetValue(kpi.getTargetValue());
                e.setAlertThreshold(kpi.getAlertThreshold());
                e.setCalculationFrequency(kpi.getCalculationFrequency());
                e.setWidgetType(kpi.getWidgetType());
                e.setStatus(kpi.getStatus());
                e.setLastCalculated(LocalDateTime.now());
            });
        }
        return kpi;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<KpiMinDto>> findAllList() {
        return MockResponses.listCast(store.getKpis());
    }

    @Override
    public ResponseEntity<List<KpiDto>> findAllListFull() {
        return MockResponses.list(store.getKpis());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<KpiMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getKpis(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<KpiDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getKpis(), page, size);
    }

    @Override
    public ResponseEntity<KpiDto> findById(Long id) {
        return store.findKpi(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getKpis().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<KpiDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getKpis(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<KpiDto> create(KpiDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<KpiDto>> createBatch(List<KpiDto> objects) {
        List<KpiDto> created = new ArrayList<>();
        for (KpiDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<KpiDto> update(Long id, KpiDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getKpis().removeIf(k -> Objects.equals(k.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getKpis().removeIf(k -> ids.contains(k.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public List<KpiDto> filter(String category, String status, Boolean active, String search) {
        return store.getKpis().stream()
                .filter(k -> category == null || category.equals(k.getCategory()))
                .filter(k -> status == null || status.equals(k.getStatus()))
                .filter(k -> active == null || k.getStatus() == (active ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED))
                .filter(k -> search == null || search.isEmpty()
                        || k.getName().toLowerCase().contains(search.toLowerCase()))
                .collect(Collectors.toList());
    }

    public long getTotalKpis() {
        return store.getKpis().size();
    }

    public long getOkKpis() {
        return store.getKpis().stream().filter(k -> "OK".equals(k.getStatus())).count();
    }

    public long getWarningKpis() {
        return store.getKpis().stream().filter(k -> "WARNING".equals(k.getStatus())).count();
    }

    public long getCriticalKpis() {
        return store.getKpis().stream().filter(k -> "CRITICAL".equals(k.getStatus())).count();
    }

    public double getAverageValue() {
        return store.getKpis().stream().mapToDouble(KpiDto::getCurrentValue).average().orElse(0);
    }

    public List<String> getAvailableCategories() {
        return List.of("ACADEMIC", "ATTENDANCE", "SATISFACTION", "FINANCIAL", "OPERATIONAL");
    }

    public List<String> getAvailableStatuses() {
        return List.of("OK", "WARNING", "CRITICAL");
    }

    public List<IEnumKpiFrequency.Types> getAvailableFrequencies() {
        return Arrays.asList(IEnumKpiFrequency.Types.values());
    }

    public List<IEnumKpiWidgetType.Types> getAvailableWidgetTypes() {
        return Arrays.asList(IEnumKpiWidgetType.Types.values());
    }
}