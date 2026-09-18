package eu.isygoit.edyra.mock;

import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumBudgetCategory;
import eu.isygoit.enums.IEnumBudgetStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetMockService implements BudgetFacadeServiceApi {

    private final BudgetMockStore store;

    // ========== IMappedCrudFetchApi ==========

    @Override
    public ResponseEntity<List<BudgetMinDto>> findAllList() {
        return ResponseEntity.ok(store.getBudgets().stream().map(this::toMin).collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<BudgetDto>> findAllListFull() {
        return ResponseEntity.ok(store.getBudgets().stream().map(this::copy).collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetMinDto>> findAll(Integer page, Integer size) {
        return paginate(store.getBudgets().stream().map(this::toMin).collect(Collectors.toList()), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetDto>> findAllFull(Integer page, Integer size) {
        return paginate(store.getBudgets().stream().map(this::copy).collect(Collectors.toList()), page, size);
    }

    @Override
    public ResponseEntity<BudgetDto> findById(Long id) {
        return store.findBudget(id).map(b -> ResponseEntity.ok(copy(b)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getBudgets().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return paginate(store.getBudgets().stream().map(this::copy).collect(Collectors.toList()), page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        Map<String, String> c = new LinkedHashMap<>();
        c.put("code", "String (exact or prefix)");
        c.put("name", "String (contains, case-insensitive)");
        c.put("category", "Enum — " + Arrays.toString(IEnumBudgetCategory.Types.values()));
        c.put("status", "Enum — " + Arrays.toString(IEnumBudgetStatus.Types.values()));
        c.put("budgetYear", "Integer (exact)");
        c.put("projectId", "Long (exact)");
        return ResponseEntity.ok(c);
    }

    // ========== IMappedCrudPersistApi ==========

    @Override
    public ResponseEntity<BudgetDto> create(BudgetDto object) {
        if (object.getId() != null && store.budgetExists(object.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        if (!isConsistent(object)) return ResponseEntity.badRequest().build();

        object.setId(store.getBudgetIdGen().getAndIncrement());
        if (object.getStatus() == null)   object.setStatus(IEnumBudgetStatus.Types.DRAFT);
        if (object.getCurrency() == null) object.setCurrency("EUR");
        if (object.getLineItems() == null)       object.setLineItems(new ArrayList<>());
        if (object.getAllocations() == null)     object.setAllocations(new ArrayList<>());
        if (object.getAdditionalFiles() == null) object.setAdditionalFiles(new ArrayList<>());

        for (BudgetLineItemDto line : object.getLineItems()) {
            if (line.getId() == null) line.setId(store.getLineIdGen().getAndIncrement());
            line.setBudgetId(object.getId());
            store.getLineFileStorage().put(line.getId(), new HashMap<>());
            store.getLineItems().add(line);
        }
        for (BudgetAllocationDto alloc : object.getAllocations()) {
            if (alloc.getId() == null) alloc.setId(store.getAllocationIdGen().getAndIncrement());
            alloc.setBudgetId(object.getId());
            store.getAllocationFileStorage().put(alloc.getId(), new HashMap<>());
            store.getAllocations().add(alloc);
        }
        store.computeTotals(object);
        store.getBudgets().add(object);
        store.getBudgetFileStorage().put(object.getId(), new HashMap<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(copy(object));
    }

    @Override
    public ResponseEntity<List<BudgetDto>> createBatch(List<BudgetDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<BudgetDto> created = new ArrayList<>();
        for (BudgetDto dto : objects) {
            ResponseEntity<BudgetDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty()
                ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<BudgetDto> update(Long id, BudgetDto object) {
        Optional<BudgetDto> existingOpt = store.findBudget(id);
        if (existingOpt.isEmpty()) return ResponseEntity.notFound().build();
        BudgetDto existing = existingOpt.get();

        object.setId(id);
        object.setCode(existing.getCode());
        object.setCategory(existing.getCategory());
        object.setBudgetYear(existing.getBudgetYear());
        if (object.getCurrency() == null)      object.setCurrency(existing.getCurrency());
        if (object.getLineItems() == null)     object.setLineItems(existing.getLineItems());
        if (object.getAllocations() == null)   object.setAllocations(existing.getAllocations());
        if (object.getAdditionalFiles() == null) object.setAdditionalFiles(existing.getAdditionalFiles());

        if (!isConsistent(object)) return ResponseEntity.badRequest().build();

        store.computeTotals(object);
        int idx = store.getBudgets().indexOf(existing);
        store.getBudgets().set(idx, object);
        return ResponseEntity.ok(copy(object));
    }

    // ========== IMappedCrudDeleteApi ==========

    @Override
    public ResponseEntity<?> delete(Long id) {
        Optional<BudgetDto> opt = store.findBudget(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        BudgetDto removed = opt.get();

        removed.getLineItems().forEach(l -> {
            store.getLineItems().removeIf(x -> x.getId().equals(l.getId()));
            store.getLineFileStorage().remove(l.getId());
        });
        removed.getAllocations().forEach(a -> {
            store.getAllocations().removeIf(x -> x.getId().equals(a.getId()));
            store.getAllocationFileStorage().remove(a.getId());
        });
        store.getBudgetFileStorage().remove(id);
        store.getBudgets().remove(removed);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids) {
            if (store.budgetExists(id)) { delete(id); any = true; }
        }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ========== IMappedMultiFileApi ==========

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long parentId, Long fileId) {
        Optional<BudgetDto> opt = store.findBudget(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getBudgetFileStorage().get(parentId);
        if (files == null || files.remove(fileId) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(f -> f.getId().equals(fileId));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long parentId, Long fileId, Long version) {
        Optional<BudgetDto> opt = store.findBudget(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getBudgetFileStorage().get(parentId);
        if (files == null || !files.containsKey(fileId)) return ResponseEntity.notFound().build();
        BudgetLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(f -> f.getId().equals(fileId)).findFirst().orElse(null);
        if (meta == null) return ResponseEntity.notFound().build();
        return buildDownload(files.get(fileId), meta.getOriginalFileName(), meta.getMimetype());
    }

    @Override
    public ResponseEntity<List<BudgetLinkedFileDto>> uploadAdditionalFiles(Long parentId, MultipartFile[] files) {
        if (!store.budgetExists(parentId)) return ResponseEntity.notFound().build();
        List<BudgetLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(parentId, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<BudgetLinkedFileDto>> uploadAdditionalFile(Long parentId, MultipartFile file) {
        if (!store.budgetExists(parentId)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(parentId, file)));
    }

    // ========== helpers ==========

    private BudgetLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getBudgetFileStorage().computeIfAbsent(parentId, k -> new HashMap<>())
                    .put(fileId, file.getBytes());
            BudgetLinkedFileDto dto = BudgetLinkedFileDto.builder()
                    .id(fileId)
                    .originalFileName(file.getOriginalFilename())
                    .fileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .mimetype(file.getContentType())
                    .version(1L)
                    .build();
            store.findBudget(parentId).ifPresent(b -> b.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    private boolean isConsistent(BudgetDto dto) {
        if (dto == null) return false;
        if (dto.getName() == null || dto.getName().isBlank()) return false;
        if (dto.getCategory() == null || dto.getStatus() == null) return false;
        if (dto.getCurrency() == null || dto.getCurrency().isBlank()) return false;
        if (dto.getBudgetYear() == null || dto.getBudgetYear() < 2000) return false;
        if (dto.getStartDate() != null && dto.getEndDate() != null
                && dto.getEndDate().isBefore(dto.getStartDate())) return false;
        return true;
    }

    private BudgetMinDto toMin(BudgetDto b) {
        return BudgetMinDto.builder()
                .id(b.getId()).code(b.getCode()).name(b.getName())
                .category(b.getCategory()).status(b.getStatus())
                .budgetYear(b.getBudgetYear()).currency(b.getCurrency())
                .plannedAmount(b.getPlannedAmount()).actualAmount(b.getActualAmount())
                .variance(b.getVariance()).executionRate(b.getExecutionRate())
                .projectId(b.getProjectId())
                .build();
    }

    private BudgetDto copy(BudgetDto src) {
        if (src == null) return null;
        return BudgetDto.builder()
                .id(src.getId()).code(src.getCode()).name(src.getName())
                .category(src.getCategory()).status(src.getStatus())
                .budgetYear(src.getBudgetYear()).currency(src.getCurrency())
                .plannedAmount(src.getPlannedAmount()).actualAmount(src.getActualAmount())
                .variance(src.getVariance()).executionRate(src.getExecutionRate())
                .projectId(src.getProjectId())
                .description(src.getDescription())
                .startDate(src.getStartDate()).endDate(src.getEndDate())
                .departmentId(src.getDepartmentId()).responsibleId(src.getResponsibleId())
                .accountCode(src.getAccountCode()).notes(src.getNotes())
                .projectName(src.getProjectName())
                .submittedById(src.getSubmittedById()).submittedAt(src.getSubmittedAt())
                .approvedById(src.getApprovedById()).approvedAt(src.getApprovedAt())
                .rejectionReason(src.getRejectionReason())
                .lineItems(new ArrayList<>(src.getLineItems()))
                .allocations(new ArrayList<>(src.getAllocations()))
                .additionalFiles(new ArrayList<>(src.getAdditionalFiles()))
                .build();
    }

    private <T> ResponseEntity<PaginatedResponseDto<T>> paginate(List<T> full, Integer page, Integer size) {
        int p = page != null ? page : 0;
        int s = size != null ? size : 20;
        int total = full.size();
        int from = Math.min(p * s, total);
        int to = Math.min(from + s, total);
        List<T> content = from < to ? full.subList(from, to) : Collections.emptyList();
        return ResponseEntity.ok(PaginatedResponseDto.<T>builder()
                .content(content).pageNumber(p).pageSize(s)
                .totalElements((long) total).totalPages((int) Math.ceil((double) total / s))
                .build());
    }

    private ResponseEntity<Resource> buildDownload(byte[] content, String name, String mime) {
        ByteArrayResource res = new ByteArrayResource(content);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + name + "\"")
                .contentType(mime == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(mime))
                .body(res);
    }
}