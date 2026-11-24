package eu.isygoit.service.mock;

import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetAllocationLinkedFileDto;
import eu.isygoit.dto.data.BudgetAllocationMinDto;
import eu.isygoit.enums.IEnumAllocationType;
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
import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class BudgetAllocationMockService implements BudgetAllocationFacadeServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<BudgetAllocationMinDto>> findAllList() {
        return ResponseEntity.ok(store.getBudgetAllocations().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<BudgetAllocationDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getBudgetAllocations()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetAllocationMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getBudgetAllocations().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetAllocationDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getBudgetAllocations()), p, s);
    }

    @Override
    public ResponseEntity<BudgetAllocationDto> findById(Long id) {
        return store.findAllocation(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getBudgetAllocations().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<BudgetAllocationDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getBudgetAllocations()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("budget", "String (business code)"),
                new CriteriaFieldDto("allocationType",
                        "Enum " + Arrays.toString(IEnumAllocationType.Types.values()))));
    }

    @Override
    public ResponseEntity<BudgetAllocationDto> create(BudgetAllocationDto o) {
        if (o.getBudget() == null || store.findBudgetByCode(o.getBudget()).isEmpty())
            return ResponseEntity.badRequest().build();
        o.setId(store.getAllocationIdGen().getAndIncrement());
        if (o.getAllocatedAt() == null) o.setAllocatedAt(LocalDate.now());
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(new ArrayList<>());
        store.getBudgetAllocations().add(o);
        store.getBudgetAllocationFiles().put(o.getId(), new HashMap<>());
        store.findBudgetByCode(o.getBudget()).ifPresent(b -> b.getAllocations().add(o));
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<BudgetAllocationDto>> createBatch(List<BudgetAllocationDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<BudgetAllocationDto> created = new ArrayList<>();
        for (BudgetAllocationDto dto : objects) {
            ResponseEntity<BudgetAllocationDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<BudgetAllocationDto> update(Long id, BudgetAllocationDto o) {
        Optional<BudgetAllocationDto> opt = store.findAllocation(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        o.setId(id);
        store.getBudgetAllocations().set(store.getBudgetAllocations().indexOf(opt.get()), o);
        store.findBudgetByCode(o.getBudget()).ifPresent(b -> {
            for (int i = 0; i < b.getAllocations().size(); i++)
                if (b.getAllocations().get(i).getId().equals(id)) {
                    b.getAllocations().set(i, o);
                    break;
                }
        });
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        Optional<BudgetAllocationDto> opt = store.findAllocation(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        store.getBudgetAllocations().remove(opt.get());
        store.getBudgetAllocationFiles().remove(id);
        store.findBudgetByCode(opt.get().getBudget()).ifPresent(b ->
                b.getAllocations().removeIf(a -> a.getId().equals(id)));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findAllocation(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> updateAdditionalFileCategory(Long p, Long f, String category) {
        Optional<BudgetAllocationDto> opt = store.findAllocation(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().stream().filter(x -> f.equals(x.getId())).forEach(x -> x.setFileCategory(category));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long p, Long f) {
        Optional<BudgetAllocationDto> opt = store.findAllocation(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getBudgetAllocationFiles().get(p);
        if (files == null || files.remove(f) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(x -> x.getId().equals(f));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long p, Long f, Long v) {
        Optional<BudgetAllocationDto> opt = store.findAllocation(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getBudgetAllocationFiles().get(p);
        if (files == null || !files.containsKey(f)) return ResponseEntity.notFound().build();
        BudgetAllocationLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(x -> x.getId().equals(f)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
                .body(new ByteArrayResource(files.get(f)));
    }

    @Override
    public ResponseEntity<List<BudgetAllocationLinkedFileDto>> uploadAdditionalFiles(Long p, MultipartFile[] files) {
        if (store.findAllocation(p).isEmpty()) return ResponseEntity.notFound().build();
        List<BudgetAllocationLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(p, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<BudgetAllocationLinkedFileDto>> uploadAdditionalFile(Long p, MultipartFile file) {
        if (store.findAllocation(p).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(p, file)));
    }

    private BudgetAllocationLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getBudgetAllocationFiles().computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            BudgetAllocationLinkedFileDto dto = BudgetAllocationLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            store.findAllocation(parentId).ifPresent(a -> a.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private BudgetAllocationMinDto toMin(BudgetAllocationDto a) {
        return BudgetAllocationMinDto.builder()
                .id(a.getId()).code(a.getCode())
                .budget(a.getBudget())
                .allocationType(a.getAllocationType())
                .targetId(a.getTargetId())
                .allocatedAmount(a.getAllocatedAmount())
                .percentage(a.getPercentage())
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