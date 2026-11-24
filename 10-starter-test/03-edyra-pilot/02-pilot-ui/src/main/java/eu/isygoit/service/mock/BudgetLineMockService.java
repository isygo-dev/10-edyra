package eu.isygoit.service.mock;

import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.dto.data.BudgetLineItemMinDto;
import eu.isygoit.dto.data.BudgetLineLinkedFileDto;
import eu.isygoit.enums.IEnumBudgetLineCategory;
import eu.isygoit.enums.IEnumLineType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class BudgetLineMockService implements BudgetLineFacadeServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<BudgetLineItemMinDto>> findAllList() {
        return ResponseEntity.ok(store.getBudgetLineItems().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<BudgetLineItemDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getBudgetLineItems()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetLineItemMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getBudgetLineItems().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetLineItemDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getBudgetLineItems()), p, s);
    }

    @Override
    public ResponseEntity<BudgetLineItemDto> findById(Long id) {
        return store.findLineItem(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getBudgetLineItems().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetLineItemDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getBudgetLineItems()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("budget", "String (business code)"),
                new CriteriaFieldDto("category",
                        "Enum " + Arrays.toString(IEnumBudgetLineCategory.Types.values())),
                new CriteriaFieldDto("type",
                        "Enum " + Arrays.toString(IEnumLineType.Types.values()))));
    }

    @Override
    public ResponseEntity<BudgetLineItemDto> create(BudgetLineItemDto o) {
        if (o.getBudget() == null || store.findBudgetByCode(o.getBudget()).isEmpty())
            return ResponseEntity.badRequest().build();
        if (o.getName() == null || o.getName().isBlank()) return ResponseEntity.badRequest().build();
        o.setId(store.getLineItemIdGen().getAndIncrement());
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(new ArrayList<>());
        store.getBudgetLineItems().add(o);
        store.getBudgetLineFiles().put(o.getId(), new HashMap<>());
        store.findBudgetByCode(o.getBudget()).ifPresent(b -> {
            b.getLineItems().add(o);
            store.computeBudgetTotals(b);
        });
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<BudgetLineItemDto>> createBatch(List<BudgetLineItemDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<BudgetLineItemDto> created = new ArrayList<>();
        for (BudgetLineItemDto dto : objects) {
            ResponseEntity<BudgetLineItemDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<BudgetLineItemDto> update(Long id, BudgetLineItemDto o) {
        Optional<BudgetLineItemDto> opt = store.findLineItem(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        o.setId(id);
        store.getBudgetLineItems().set(store.getBudgetLineItems().indexOf(opt.get()), o);
        store.findBudgetByCode(o.getBudget()).ifPresent(b -> {
            for (int i = 0; i < b.getLineItems().size(); i++)
                if (b.getLineItems().get(i).getId().equals(id)) {
                    b.getLineItems().set(i, o);
                    break;
                }
            store.computeBudgetTotals(b);
        });
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        Optional<BudgetLineItemDto> opt = store.findLineItem(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        store.getBudgetLineItems().remove(opt.get());
        store.getBudgetLineFiles().remove(id);
        store.findBudgetByCode(opt.get().getBudget()).ifPresent(b -> {
            b.getLineItems().removeIf(l -> l.getId().equals(id));
            store.computeBudgetTotals(b);
        });
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findLineItem(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> updateAdditionalFileCategory(Long p, Long f, String category) {
        Optional<BudgetLineItemDto> opt = store.findLineItem(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().stream().filter(x -> f.equals(x.getId())).forEach(x -> x.setFileCategory(category));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long p, Long f) {
        Optional<BudgetLineItemDto> opt = store.findLineItem(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getBudgetLineFiles().get(p);
        if (files == null || files.remove(f) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(x -> x.getId().equals(f));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long p, Long f, Long v) {
        Optional<BudgetLineItemDto> opt = store.findLineItem(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getBudgetLineFiles().get(p);
        if (files == null || !files.containsKey(f)) return ResponseEntity.notFound().build();
        BudgetLineLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(x -> x.getId().equals(f)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
                .body(new ByteArrayResource(files.get(f)));
    }

    @Override
    public ResponseEntity<List<BudgetLineLinkedFileDto>> uploadAdditionalFiles(Long p, MultipartFile[] files) {
        if (store.findLineItem(p).isEmpty()) return ResponseEntity.notFound().build();
        List<BudgetLineLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(p, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<BudgetLineLinkedFileDto>> uploadAdditionalFile(Long p, MultipartFile file) {
        if (store.findLineItem(p).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(p, file)));
    }

    private BudgetLineLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getBudgetLineFiles().computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            BudgetLineLinkedFileDto dto = BudgetLineLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            store.findLineItem(parentId).ifPresent(l -> l.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private BudgetLineItemMinDto toMin(BudgetLineItemDto l) {
        return BudgetLineItemMinDto.builder()
                .id(l.getId()).code(l.getCode())
                .budget(l.getBudget())
                .name(l.getName())
                .type(l.getType())
                .plannedAmount(l.getPlannedAmount())
                .actualAmount(l.getActualAmount())
                .position(l.getPosition())
                .build();
    }

    private <T> ResponseEntity<PaginatedResponseDto<T>> paginate(List<T> full, Integer page, Integer size) {
        int p = page != null ? page : 0, s = size != null ? size : 20;
        int total = full.size();
        int from = Math.min(p * s, total), to = Math.min(from + s, total);
        List<T> content = from < to ? full.subList(from, to) : Collections.emptyList();
        return ResponseEntity.ok(PaginatedResponseDto.<T>builder()
                .content(content).pageNumber(p).pageSize(s)
                .totalElements((long) total).totalPages((int) Math.ceil((double) total / s)).build());
    }
}