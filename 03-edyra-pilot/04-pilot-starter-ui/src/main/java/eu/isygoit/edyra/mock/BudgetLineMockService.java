package eu.isygoit.edyra.mock;

import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.dto.data.BudgetLineLinkedFileDto;
import eu.isygoit.edyra.mock.mock.BudgetMockStore;
import eu.isygoit.enums.IEnumBudgetLineCategory;
import eu.isygoit.enums.IEnumLineType;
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
public class BudgetLineMockService implements BudgetLineFacadeServiceApi {

    private final BudgetMockStore store;

    // ========== IMappedCrudFetchApi ==========

    @Override
    public ResponseEntity<List<BudgetLineItemDto>> findAllList() {
        return ResponseEntity.ok(store.getLineItems().stream().map(this::copy).collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<BudgetLineItemDto>> findAllListFull() {
        return ResponseEntity.ok(store.getLineItems().stream().map(this::copy).collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetLineItemDto>> findAll(Integer page, Integer size) {
        return paginate(store.getLineItems().stream().map(this::copy).collect(Collectors.toList()), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetLineItemDto>> findAllFull(Integer page, Integer size) {
        return paginate(store.getLineItems().stream().map(this::copy).collect(Collectors.toList()), page, size);
    }

    @Override
    public ResponseEntity<BudgetLineItemDto> findById(Long id) {
        return store.findLine(id).map(l -> ResponseEntity.ok(copy(l)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getLineItems().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetLineItemDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return paginate(store.getLineItems().stream().map(this::copy).collect(Collectors.toList()), page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        Map<String, String> c = new LinkedHashMap<>();
        c.put("budgetId", "Long (exact)");
        c.put("name", "String (contains)");
        c.put("category", "Enum — " + Arrays.toString(IEnumBudgetLineCategory.Types.values()));
        c.put("type", "Enum — " + Arrays.toString(IEnumLineType.Types.values()));
        return ResponseEntity.ok(c);
    }

    // ========== IMappedCrudPersistApi ==========

    @Override
    public ResponseEntity<BudgetLineItemDto> create(BudgetLineItemDto object) {
        if (object.getBudgetId() == null || !store.budgetExists(object.getBudgetId())) {
            return ResponseEntity.badRequest().build();
        }
        if (object.getName() == null || object.getName().isBlank()) return ResponseEntity.badRequest().build();
        if (object.getCategory() == null || object.getType() == null) return ResponseEntity.badRequest().build();

        object.setId(store.getLineIdGen().getAndIncrement());
        if (object.getCurrency() == null) {
            store.findBudget(object.getBudgetId())
                    .ifPresent(b -> object.setCurrency(b.getCurrency()));
        }
        if (object.getAdditionalFiles() == null) object.setAdditionalFiles(new ArrayList<>());

        store.getLineItems().add(object);
        store.getLineFileStorage().put(object.getId(), new HashMap<>());

        // Attach to parent budget and refresh totals
        store.findBudget(object.getBudgetId()).ifPresent(b -> {
            b.getLineItems().add(object);
            store.computeTotals(b);
        });
        return ResponseEntity.status(HttpStatus.CREATED).body(copy(object));
    }

    @Override
    public ResponseEntity<List<BudgetLineItemDto>> createBatch(List<BudgetLineItemDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<BudgetLineItemDto> created = new ArrayList<>();
        for (BudgetLineItemDto dto : objects) {
            ResponseEntity<BudgetLineItemDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty()
                ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<BudgetLineItemDto> update(Long id, BudgetLineItemDto object) {
        Optional<BudgetLineItemDto> existingOpt = store.findLine(id);
        if (existingOpt.isEmpty()) return ResponseEntity.notFound().build();
        BudgetLineItemDto existing = existingOpt.get();

        object.setId(id);
        object.setBudgetId(existing.getBudgetId());
        if (object.getCurrency() == null)      object.setCurrency(existing.getCurrency());
        if (object.getPosition() == null)      object.setPosition(existing.getPosition());
        if (object.getAdditionalFiles() == null) object.setAdditionalFiles(existing.getAdditionalFiles());

        int idx = store.getLineItems().indexOf(existing);
        store.getLineItems().set(idx, object);

        // Sync into the parent budget's inline list and refresh totals
        store.findBudget(existing.getBudgetId()).ifPresent(b -> {
            for (int i = 0; i < b.getLineItems().size(); i++) {
                if (b.getLineItems().get(i).getId().equals(id)) {
                    b.getLineItems().set(i, object);
                    break;
                }
            }
            store.computeTotals(b);
        });
        return ResponseEntity.ok(copy(object));
    }

    // ========== IMappedCrudDeleteApi ==========

    @Override
    public ResponseEntity<?> delete(Long id) {
        Optional<BudgetLineItemDto> opt = store.findLine(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        BudgetLineItemDto removed = opt.get();

        store.getLineItems().remove(removed);
        store.getLineFileStorage().remove(id);

        store.findBudget(removed.getBudgetId()).ifPresent(b -> {
            b.getLineItems().removeIf(l -> l.getId().equals(id));
            store.computeTotals(b);
        });
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids) {
            if (store.findLine(id).isPresent()) { delete(id); any = true; }
        }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ========== IMappedMultiFileApi ==========

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long parentId, Long fileId) {
        Optional<BudgetLineItemDto> opt = store.findLine(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getLineFileStorage().get(parentId);
        if (files == null || files.remove(fileId) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(f -> f.getId().equals(fileId));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long parentId, Long fileId, Long version) {
        Optional<BudgetLineItemDto> opt = store.findLine(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getLineFileStorage().get(parentId);
        if (files == null || !files.containsKey(fileId)) return ResponseEntity.notFound().build();
        BudgetLineLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(f -> f.getId().equals(fileId)).findFirst().orElse(null);
        if (meta == null) return ResponseEntity.notFound().build();
        return buildDownload(files.get(fileId), meta.getOriginalFileName(), meta.getMimetype());
    }

    @Override
    public ResponseEntity<List<BudgetLineLinkedFileDto>> uploadAdditionalFiles(Long parentId, MultipartFile[] files) {
        if (store.findLine(parentId).isEmpty()) return ResponseEntity.notFound().build();
        List<BudgetLineLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(parentId, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<BudgetLineLinkedFileDto>> uploadAdditionalFile(Long parentId, MultipartFile file) {
        if (store.findLine(parentId).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(parentId, file)));
    }

    // ========== helpers ==========

    private BudgetLineLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getLineFileStorage().computeIfAbsent(parentId, k -> new HashMap<>())
                    .put(fileId, file.getBytes());
            BudgetLineLinkedFileDto dto = BudgetLineLinkedFileDto.builder()
                    .id(fileId)
                    .originalFileName(file.getOriginalFilename())
                    .fileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .mimetype(file.getContentType())
                    .version(1L)
                    .build();
            store.findLine(parentId).ifPresent(l -> l.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private BudgetLineItemDto copy(BudgetLineItemDto s) {
        if (s == null) return null;
        return BudgetLineItemDto.builder()
                .id(s.getId()).budgetId(s.getBudgetId()).name(s.getName())
                .category(s.getCategory()).type(s.getType())
                .plannedAmount(s.getPlannedAmount()).actualAmount(s.getActualAmount())
                .currency(s.getCurrency())
                .dueDate(s.getDueDate()).incurredDate(s.getIncurredDate()).paymentDate(s.getPaymentDate())
                .assignedToId(s.getAssignedToId()).resourceId(s.getResourceId())
                .position(s.getPosition()).notes(s.getNotes())
                .additionalFiles(new ArrayList<>(s.getAdditionalFiles()))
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