package eu.isygoit.service.mock;

import eu.isygoit.api.ResourceServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.dto.data.ResourceMinDto;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class ResourceMockService implements ResourceServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<ResourceMinDto>> findAllList() {
        return ResponseEntity.ok(store.getResources().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<ResourceDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getResources()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ResourceMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getResources().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ResourceDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getResources()), p, s);
    }

    @Override
    public ResponseEntity<ResourceDto> findById(Long id) {
        return store.findResource(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getResources().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ResourceDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getResources()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("category",
                        "Enum " + Arrays.toString(IEnumResourceCategory.Types.values())),
                new CriteriaFieldDto("status",
                        "Enum " + Arrays.toString(IEnumResourceStatus.Types.values()))));
    }

    @Override
    public ResponseEntity<ResourceDto> create(ResourceDto o) {
        if (o.getId() != null && store.findResource(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        o.setId(store.getResourceIdGen().getAndIncrement());
        if (o.getStatus() == null) o.setStatus(IEnumResourceStatus.Types.AVAILABLE);
        if (o.getCurrency() == null) o.setCurrency("EUR");
        store.getResources().add(o);
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<ResourceDto>> createBatch(List<ResourceDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<ResourceDto> created = new ArrayList<>();
        for (ResourceDto dto : objects) {
            ResponseEntity<ResourceDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<ResourceDto> update(Long id, ResourceDto o) {
        Optional<ResourceDto> opt = store.findResource(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        o.setId(id);
        store.getResources().set(store.getResources().indexOf(opt.get()), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (store.findResource(id).isEmpty()) return ResponseEntity.notFound().build();
        store.getResources().removeIf(r -> r.getId().equals(id));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findResource(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    private ResourceMinDto toMin(ResourceDto r) {
        return ResourceMinDto.builder()
                .id(r.getId()).code(r.getCode()).name(r.getName())
                .category(r.getCategory()).subCategory(r.getSubCategory())
                .status(r.getStatus())
                .quantity(r.getQuantity()).unit(r.getUnit())
                .serviceId(r.getServiceId()).classId(r.getClassId())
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