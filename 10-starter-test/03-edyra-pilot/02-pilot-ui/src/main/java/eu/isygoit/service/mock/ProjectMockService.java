package eu.isygoit.service.mock;

import eu.isygoit.api.ProjectServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.dto.data.ProjectMinDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class ProjectMockService implements ProjectServiceApi {

    private final MockStore store;

    private ProjectDto saveInternal(ProjectDto p) {
        if (p.getId() == null) {
            p.setId(store.getProjectIdGen().getAndIncrement());
            store.getProjects().add(p);
        } else {
            store.findProject(p.getId()).ifPresent(e -> {
                e.setName(p.getName());
                e.setDescription(p.getDescription());
                e.setStartDate(p.getStartDate());
                e.setEndDate(p.getEndDate());
                e.setBudget(p.getBudget());
                e.setStatus(p.getStatus());
                e.setProgress(p.getProgress());
                e.setResponsible(p.getResponsible());
                e.setMilestones(p.getMilestones());
            });
        }
        return p;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<ProjectMinDto>> findAllList() {
        return MockResponses.listCast(store.getProjects());
    }

    @Override
    public ResponseEntity<List<ProjectDto>> findAllListFull() {
        return MockResponses.list(store.getProjects());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ProjectMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getProjects(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ProjectDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getProjects(), page, size);
    }

    @Override
    public ResponseEntity<ProjectDto> findById(Long id) {
        return store.findProject(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getProjects().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ProjectDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getProjects(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<ProjectDto> create(ProjectDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<ProjectDto>> createBatch(List<ProjectDto> objects) {
        List<ProjectDto> created = new ArrayList<>();
        for (ProjectDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<ProjectDto> update(Long id, ProjectDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getProjects().removeIf(p -> Objects.equals(p.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getProjects().removeIf(p -> ids.contains(p.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public List<ProjectDto> filter(String status, String responsible, LocalDate from, LocalDate to) {
        return store.getProjects().stream()
                .filter(p -> status == null || status.equals(p.getStatus()))
                .filter(p -> responsible == null || responsible.equals(p.getResponsible()))
                .filter(p -> from == null || !p.getStartDate().isBefore(from))
                .filter(p -> to == null || !p.getEndDate().isAfter(to))
                .collect(Collectors.toList());
    }

    public long getTotalProjects() {
        return store.getProjects().size();
    }

    public double getTotalBudget() {
        return store.getProjects().stream().mapToDouble(ProjectDto::getBudget).sum();
    }

    public double getAverageProgress() {
        return store.getProjects().stream().mapToInt(ProjectDto::getProgress).average().orElse(0);
    }

    public long getCompletedProjects() {
        return store.getProjects().stream().filter(p -> "COMPLETED".equals(p.getStatus())).count();
    }

    public long getInProgressProjects() {
        return store.getProjects().stream().filter(p -> "IN_PROGRESS".equals(p.getStatus())).count();
    }

    public List<String> getAvailableStatuses() {
        return List.of("PLANNED", "IN_PROGRESS", "COMPLETED", "ON_HOLD");
    }

    public List<String> getAvailableResponsibles() {
        return store.getProjects().stream().map(ProjectDto::getResponsible)
                .distinct().sorted().collect(Collectors.toList());
    }
}