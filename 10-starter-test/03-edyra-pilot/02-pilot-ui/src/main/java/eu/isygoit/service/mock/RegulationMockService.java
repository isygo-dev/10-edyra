package eu.isygoit.service.mock;

import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.dto.data.RegulationMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumRegulationCategory;
import eu.isygoit.enums.IEnumRegulationMode;
import eu.isygoit.enums.IEnumRegulationScopeType;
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
public class RegulationMockService implements RegulationServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<RegulationMinDto>> findAllList() {
        return ResponseEntity.ok(store.getRegulations().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<RegulationDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getRegulations()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RegulationMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getRegulations().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RegulationDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getRegulations()), p, s);
    }

    @Override
    public ResponseEntity<RegulationDto> findById(Long id) {
        return store.findRegulation(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getRegulations().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RegulationDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getRegulations()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("category",
                        "Enum " + Arrays.toString(IEnumRegulationCategory.Types.values())),
                new CriteriaFieldDto("key", "String"),
                new CriteriaFieldDto("mode",
                        "Enum " + Arrays.toString(IEnumRegulationMode.Types.values())),
                new CriteriaFieldDto("scopeType",
                        "Enum " + Arrays.toString(IEnumRegulationScopeType.Types.values()))));
    }

    @Override
    public ResponseEntity<RegulationDto> create(RegulationDto o) {
        if (o.getId() != null && store.findRegulation(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        if (!isConsistent(o)) return ResponseEntity.badRequest().build();
        o.setId(store.getRegulationIdGen().getAndIncrement());
        if (o.getStatus() == null) o.setStatus(IEnumEnabledBinaryStatus.Types.ENABLED);
        if (IEnumRegulationMode.Types.SCRIPT.equals(o.getMode()))
            o.setScriptHash(Integer.toHexString(Objects.requireNonNullElse(o.getScript(), "").hashCode()));
        store.getRegulations().add(o);
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<RegulationDto>> createBatch(List<RegulationDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<RegulationDto> created = new ArrayList<>();
        for (RegulationDto dto : objects) {
            ResponseEntity<RegulationDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<RegulationDto> update(Long id, RegulationDto o) {
        Optional<RegulationDto> opt = store.findRegulation(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        RegulationDto cur = opt.get();
        o.setId(id);
        o.setCategory(cur.getCategory());
        o.setKey(cur.getKey());
        o.setScopeType(cur.getScopeType());
        if (IEnumRegulationMode.Types.SCRIPT.equals(o.getMode()))
            o.setScriptHash(Integer.toHexString(Objects.requireNonNullElse(o.getScript(), "").hashCode()));
        else o.setScriptHash(null);
        if (!isConsistent(o)) return ResponseEntity.badRequest().build();
        store.getRegulations().set(store.getRegulations().indexOf(cur), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (store.findRegulation(id).isEmpty()) return ResponseEntity.notFound().build();
        store.getRegulations().removeIf(r -> r.getId().equals(id));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findRegulation(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    private boolean isConsistent(RegulationDto d) {
        if (d.getMode() == null || d.getScopeType() == null) return false;
        if (IEnumRegulationMode.Types.VALUE.equals(d.getMode())) {
            if (d.getValue() == null || d.getValue().isBlank()) return false;
        } else {
            if (d.getScript() == null || d.getScriptLanguage() == null) return false;
        }
        return IEnumRegulationScopeType.Types.TENANT.equals(d.getScopeType())
                ? d.getScopeRef() == null
                : d.getScopeRef() != null && !d.getScopeRef().isBlank();
    }

    private RegulationMinDto toMin(RegulationDto r) {
        return RegulationMinDto.builder()
                .id(r.getId()).category(r.getCategory()).key(r.getKey())
                .mode(r.getMode()).valueType(r.getValueType())
                .scopeType(r.getScopeType()).scopeRef(r.getScopeRef())
                .effectiveFrom(r.getEffectiveFrom()).effectiveTo(r.getEffectiveTo())
                .description(r.getDescription()).status(r.getStatus()).build();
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