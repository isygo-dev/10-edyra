package eu.isygoit.edyra.mock;

import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetAllocationLinkedFileDto;
import eu.isygoit.edyra.mock.mock.BudgetMockStore;
import eu.isygoit.enums.IEnumAllocationType;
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
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetAllocationMockService implements BudgetAllocationFacadeServiceApi {

    private final BudgetMockStore store;

    // ========== IMappedCrudFetchApi ==========

    @Override
    public ResponseEntity<List<BudgetAllocationDto>> findAllList() {
        return ResponseEntity.ok(store.getAllocations().stream().map(this::copy).collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<BudgetAllocationDto>> findAllListFull() {
        return ResponseEntity.ok(store.getAllocations().stream().map(this::copy).collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetAllocationDto>> findAll(Integer page, Integer size) {
        return paginate(store.getAllocations().stream().map(this::copy).collect(Collectors.toList()), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetAllocationDto>> findAllFull(Integer page, Integer size) {
        return paginate(store.getAllocations().stream().map(this::copy).collect(Collectors.toList()), page, size);
    }

    @Override
    public ResponseEntity<BudgetAllocationDto> findById(Long id) {
        return store.findAllocation(id).map(a -> ResponseEntity.ok(copy(a)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getAllocations().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetAllocationDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return paginate(store.getAllocations().stream().map(this::copy).collect(Collectors.toList()), page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        Map<String, String> c = new LinkedHashMap<>();
        c.put("budgetId", "Long (exact)");
        c.put("allocationType", "Enum — " + Arrays.toString(IEnumAllocationType.Types.values()));
        c.put("targetId", "Long (exact)");
        return ResponseEntity.ok(c);
    }

    // ========== IMappedCrudPersistApi ==========

    @Override
    public ResponseEntity<BudgetAllocationDto> create(BudgetAllocationDto object) {
        if (object.getBudget() == null || !store.budgetExists(object.getBudget())) {
            return ResponseEntity.badRequest().build();
        }
        if (object.getAllocationType() == null || object.getTargetId() == null) {
            return ResponseEntity.badRequest().build();
        }
        object.setId(store.getAllocationIdGen().getAndIncrement());
        if (object.getAllocatedAt() == null) object.setAllocatedAt(LocalDate.now());
        if (object.getAdditionalFiles() == null) object.setAdditionalFiles(new ArrayList<>());

        store.getAllocations().add(object);
        store.getAllocationFileStorage().put(object.getId(), new HashMap<>());
        store.findBudget(object.getBudget()).ifPresent(b -> b.getAllocations().add(object));
        return ResponseEntity.status(HttpStatus.CREATED).body(copy(object));
    }

    @Override
    public ResponseEntity<List<BudgetAllocationDto>> createBatch(List<BudgetAllocationDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<BudgetAllocationDto> created = new ArrayList<>();
        for (BudgetAllocationDto dto : objects) {
            ResponseEntity<BudgetAllocationDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty()
                ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<BudgetAllocationDto> update(Long id, BudgetAllocationDto object) {
        Optional<BudgetAllocationDto> existingOpt = store.findAllocation(id);
        if (existingOpt.isEmpty()) return ResponseEntity.notFound().build();
        BudgetAllocationDto existing = existingOpt.get();

        object.setId(id);
        object.setBudgetId(existing.getBudget());
        if (object.getAllocatedAt() == null)     object.setAllocatedAt(existing.getAllocatedAt());
        if (object.getAdditionalFiles() == null) object.setAdditionalFiles(existing.getAdditionalFiles());

        int idx = store.getAllocations().indexOf(existing);
        store.getAllocations().set(idx, object);
        store.findBudget(existing.getBudget()).ifPresent(b -> {
            for (int i = 0; i < b.getAllocations().size(); i++) {
                if (b.getAllocations().get(i).getId().equals(id)) {
                    b.getAllocations().set(i, object);
                    break;
                }
            }
        });
        return ResponseEntity.ok(copy(object));
    }

    // ========== IMappedCrudDeleteApi ==========

    @Override
    public ResponseEntity<?> delete(Long id) {
        Optional<BudgetAllocationDto> opt = store.findAllocation(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        BudgetAllocationDto removed = opt.get();

        store.getAllocations().remove(removed);
        store.getAllocationFileStorage().remove(id);
        store.findBudget(removed.getBudget()).ifPresent(b ->
                b.getAllocations().removeIf(a -> a.getId().equals(id)));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids) {
            if (store.findAllocation(id).isPresent()) { delete(id); any = true; }
        }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ========== IMappedMultiFileApi ==========

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long parentId, Long fileId) {
        Optional<BudgetAllocationDto> opt = store.findAllocation(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getAllocationFileStorage().get(parentId);
        if (files == null || files.remove(fileId) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(f -> f.getId().equals(fileId));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long parentId, Long fileId, Long version) {
        Optional<BudgetAllocationDto> opt = store.findAllocation(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getAllocationFileStorage().get(parentId);
        if (files == null || !files.containsKey(fileId)) return ResponseEntity.notFound().build();
        BudgetAllocationLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(f -> f.getId().equals(fileId)).findFirst().orElse(null);
        if (meta == null) return ResponseEntity.notFound().build();
        return buildDownload(files.get(fileId), meta.getOriginalFileName(), meta.getMimetype());
    }

    @Override
    public ResponseEntity<List<BudgetAllocationLinkedFileDto>> uploadAdditionalFiles(Long parentId, MultipartFile[] files) {
        if (store.findAllocation(parentId).isEmpty()) return ResponseEntity.notFound().build();
        List<BudgetAllocationLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(parentId, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<BudgetAllocationLinkedFileDto>> uploadAdditionalFile(Long parentId, MultipartFile file) {
        if (store.findAllocation(parentId).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(parentId, file)));
    }

    // ========== helpers ==========

    private BudgetAllocationLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getAllocationFileStorage().computeIfAbsent(parentId, k -> new HashMap<>())
                    .put(fileId, file.getBytes());
            BudgetAllocationLinkedFileDto dto = BudgetAllocationLinkedFileDto.builder()
                    .id(fileId)
                    .originalFileName(file.getOriginalFilename())
                    .fileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .mimetype(file.getContentType())
                    .version(1L)
                    .build();
            store.findAllocation(parentId).ifPresent(a -> a.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private BudgetAllocationDto copy(BudgetAllocationDto s) {
        if (s == null) return null;
        return BudgetAllocationDto.builder()
                .id(s.getId()).budgetId(s.getBudget())
                .allocationType(s.getAllocationType())
                .targetId(s.getTargetId()).targetName(s.getTargetName())
                .allocatedAmount(s.getAllocatedAmount()).percentage(s.getPercentage())
                .allocatedAt(s.getAllocatedAt())
                .additionalFiles(s.getAdditionalFiles() == null
                        ? new ArrayList<>()
                        : new ArrayList<>(s.getAdditionalFiles()))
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