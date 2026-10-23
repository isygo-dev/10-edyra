package eu.isygoit.service.mock;

import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.dto.data.SurveyMinDto;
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

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class SurveyMockService implements SurveyServiceApi {

    private final MockStore store;

    private SurveyDto saveInternal(SurveyDto s) {
        if (s.getId() == null) {
            s.setId(store.getSurveyIdGen().getAndIncrement());
            store.getSurveys().add(s);
        } else {
            store.findSurvey(s.getId()).ifPresent(e -> {
                e.setTitle(s.getTitle());
                e.setDescription(s.getDescription());
                e.setStatus(s.getStatus());
                e.setTargetProfiles(s.getTargetProfiles());
                e.setStartDate(s.getStartDate());
                e.setEndDate(s.getEndDate());
                e.setQuestions(s.getQuestions());
                e.setTotalResponses(s.getTotalResponses());
            });
        }
        return s;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<SurveyMinDto>> findAllList() {
        return MockResponses.listCast(store.getSurveys());
    }

    @Override
    public ResponseEntity<List<SurveyDto>> findAllListFull() {
        return MockResponses.list(store.getSurveys());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SurveyMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getSurveys(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SurveyDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getSurveys(), page, size);
    }

    @Override
    public ResponseEntity<SurveyDto> findById(Long id) {
        return store.findSurvey(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getSurveys().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SurveyDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getSurveys(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<SurveyDto> create(SurveyDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<SurveyDto>> createBatch(List<SurveyDto> objects) {
        List<SurveyDto> created = new ArrayList<>();
        for (SurveyDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<SurveyDto> update(Long id, SurveyDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getSurveys().removeIf(s -> Objects.equals(s.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getSurveys().removeIf(s -> ids.contains(s.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public List<SurveyDto> filter(String status, String profile,
                                  LocalDateTime from, LocalDateTime to) {
        return store.getSurveys().stream()
                .filter(s -> status == null || status.equals(s.getStatus()))
                .filter(s -> profile == null || s.getTargetProfiles().contains(profile))
                .filter(s -> from == null || !s.getStartDate().isBefore(from))
                .filter(s -> to == null || !s.getEndDate().isAfter(to))
                .collect(Collectors.toList());
    }

    public long getTotalSurveys() {
        return store.getSurveys().size();
    }

    public long getActiveSurveys() {
        return store.getSurveys().stream().filter(s -> "ACTIVE".equals(s.getStatus())).count();
    }

    public long getClosedSurveys() {
        return store.getSurveys().stream().filter(s -> "CLOSED".equals(s.getStatus())).count();
    }

    public double getAverageResponseRate() {
        return store.getSurveys().stream().mapToInt(SurveyDto::getTotalResponses).average().orElse(0);
    }

    public List<String> getAvailableStatuses() {
        return List.of("DRAFT", "ACTIVE", "CLOSED");
    }

    public List<String> getAvailableProfiles() {
        return List.of("FAMILY", "TEACHER", "STAFF");
    }
}