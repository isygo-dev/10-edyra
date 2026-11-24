package eu.isygoit.service.mock;

import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLinkedFileDto;
import eu.isygoit.dto.data.BudgetMinDto;
import eu.isygoit.enums.IEnumBudgetCategory;
import eu.isygoit.enums.IEnumBudgetStatus;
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
public class BudgetMockService implements BudgetFacadeServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<BudgetMinDto>> findAllList() {
        return ResponseEntity.ok(store.getBudgets().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<BudgetDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getBudgets()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getBudgets().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getBudgets()), p, s);
    }

    @Override
    public ResponseEntity<BudgetDto> findById(Long id) {
        return store.findBudget(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getBudgets().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getBudgets()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("code", "String (exact)"),
                new CriteriaFieldDto("category",
                        "Enum " + Arrays.toString(IEnumBudgetCategory.Types.values())),
                new CriteriaFieldDto("status",
                        "Enum " + Arrays.toString(IEnumBudgetStatus.Types.values())),
                new CriteriaFieldDto("budgetYear", "Integer (exact)"),
                new CriteriaFieldDto("project", "String (business code)")));
    }

    @Override
    public ResponseEntity<BudgetDto> create(BudgetDto o) {
        if (o.getId() != null && store.findBudget(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        o.setId(store.getBudgetIdGen().getAndIncrement());
        if (o.getCurrency() == null) o.setCurrency("EUR");
        if (o.getLineItems() == null) o.setLineItems(new ArrayList<>());
        if (o.getAllocations() == null) o.setAllocations(new ArrayList<>());
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(new ArrayList<>());
        store.getBudgets().add(o);
        store.getBudgetFiles().put(o.getId(), new HashMap<>());
        store.computeBudgetTotals(o);
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<BudgetDto>> createBatch(List<BudgetDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<BudgetDto> created = new ArrayList<>();
        for (BudgetDto dto : objects) {
            ResponseEntity<BudgetDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<BudgetDto> update(Long id, BudgetDto o) {
        Optional<BudgetDto> opt = store.findBudget(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        o.setId(id);
        store.computeBudgetTotals(o);
        store.getBudgets().set(store.getBudgets().indexOf(opt.get()), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        Optional<BudgetDto> opt = store.findBudget(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        BudgetDto b = opt.get();
        b.getLineItems().forEach(l -> {
            store.getBudgetLineItems().removeIf(x -> x.getId().equals(l.getId()));
            store.getBudgetLineFiles().remove(l.getId());
        });
        b.getAllocations().forEach(a -> {
            store.getBudgetAllocations().removeIf(x -> x.getId().equals(a.getId()));
            store.getBudgetAllocationFiles().remove(a.getId());
        });
        store.getBudgetFiles().remove(id);
        store.getBudgets().remove(b);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findBudget(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> updateAdditionalFileCategory(Long p, Long f, String category) {
        Optional<BudgetDto> opt = store.findBudget(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().stream().filter(x -> f.equals(x.getId())).forEach(x -> x.setFileCategory(category));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long p, Long f) {
        Optional<BudgetDto> opt = store.findBudget(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getBudgetFiles().get(p);
        if (files == null || files.remove(f) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(x -> x.getId().equals(f));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long p, Long f, Long v) {
        Optional<BudgetDto> opt = store.findBudget(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getBudgetFiles().get(p);
        if (files == null || !files.containsKey(f)) return ResponseEntity.notFound().build();
        BudgetLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(x -> x.getId().equals(f)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
                .body(new ByteArrayResource(files.get(f)));
    }

    @Override
    public ResponseEntity<List<BudgetLinkedFileDto>> uploadAdditionalFiles(Long p, MultipartFile[] files) {
        if (store.findBudget(p).isEmpty()) return ResponseEntity.notFound().build();
        List<BudgetLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(p, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<BudgetLinkedFileDto>> uploadAdditionalFile(Long p, MultipartFile file) {
        if (store.findBudget(p).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(p, file)));
    }

    private BudgetLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getBudgetFiles().computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            BudgetLinkedFileDto dto = BudgetLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            store.findBudget(parentId).ifPresent(b -> b.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private BudgetMinDto toMin(BudgetDto b) {
        return BudgetMinDto.builder()
                .id(b.getId()).code(b.getCode()).name(b.getName())
                .category(b.getCategory()).status(b.getStatus())
                .budgetYear(b.getBudgetYear()).currency(b.getCurrency())
                .plannedAmount(b.getPlannedAmount()).actualAmount(b.getActualAmount())
                .variance(b.getVariance()).executionRate(b.getExecutionRate())
                .project(b.getProject()).build();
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