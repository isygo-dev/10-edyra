package eu.isygoit.service.mock;

import eu.isygoit.api.SettingsServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SettingsDto;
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
public class SettingsMockService implements SettingsServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<SettingsDto>> findAllList() {
        return ResponseEntity.ok(new ArrayList<>(store.getSettings()));
    }

    @Override
    public ResponseEntity<List<SettingsDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getSettings()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SettingsDto>> findAll(Integer p, Integer s) {
        return paginate(store.getSettings(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SettingsDto>> findAllFull(Integer p, Integer s) {
        return paginate(store.getSettings(), p, s);
    }

    @Override
    public ResponseEntity<SettingsDto> findById(Long id) {
        return store.findSettings(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getSettings().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SettingsDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(store.getSettings(), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("timeFormat", "String"),
                new CriteriaFieldDto("defaultTheme", "String")));
    }

    @Override
    public ResponseEntity<SettingsDto> create(SettingsDto o) {
        if (o.getId() != null && store.findSettings(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        o.setId(store.getSettingsIdGen().getAndIncrement());
        if (o.getExtraSettings() == null) o.setExtraSettings(new HashMap<>());
        store.getSettings().add(o);
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<SettingsDto>> createBatch(List<SettingsDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<SettingsDto> created = new ArrayList<>();
        for (SettingsDto dto : objects) {
            ResponseEntity<SettingsDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<SettingsDto> update(Long id, SettingsDto o) {
        Optional<SettingsDto> opt = store.findSettings(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        o.setId(id);
        store.getSettings().set(store.getSettings().indexOf(opt.get()), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (store.findSettings(id).isEmpty()) return ResponseEntity.notFound().build();
        store.getSettings().removeIf(s -> s.getId().equals(id));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findSettings(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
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