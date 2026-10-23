package eu.isygoit.service.mock;

import eu.isygoit.api.ReportServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.dto.data.ReportMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class ReportMockService implements ReportServiceApi {

    private final MockStore store;

    private ReportDto saveInternal(ReportDto r) {
        if (r.getId() == null) {
            r.setId(store.getReportIdGen().getAndIncrement());
            store.getReports().add(r);
        } else {
            store.findReport(r.getId()).ifPresent(e -> {
                e.setName(r.getName());
                e.setType(r.getType());
                e.setDescription(r.getDescription());
                e.setParameters(r.getParameters());
                e.setSchedule(r.getSchedule());
                e.setRecipients(r.getRecipients());
                e.setFormat(r.getFormat());
                e.setStatus(r.getStatus());
            });
        }
        return r;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<ReportMinDto>> findAllList() {
        return MockResponses.listCast(store.getReports());
    }

    @Override
    public ResponseEntity<List<ReportDto>> findAllListFull() {
        return MockResponses.list(store.getReports());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ReportMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getReports(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ReportDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getReports(), page, size);
    }

    @Override
    public ResponseEntity<ReportDto> findById(Long id) {
        return store.findReport(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getReports().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ReportDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getReports(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<ReportDto> create(ReportDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<ReportDto>> createBatch(List<ReportDto> objects) {
        List<ReportDto> created = new ArrayList<>();
        for (ReportDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<ReportDto> update(Long id, ReportDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getReports().removeIf(r -> Objects.equals(r.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getReports().removeIf(r -> ids.contains(r.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public void generateReport(Long id) {
        store.findReport(id).ifPresent(r -> {
            r.setLastGeneratedAt(LocalDateTime.now());
            r.setLastGeneratedBy("current_user");
        });
    }

    public List<ReportDto> findActiveScheduledReports() {
        return store.getReports().stream()
                .filter(r -> r.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED && !"NONE".equals(r.getSchedule()))
                .toList();
    }
}