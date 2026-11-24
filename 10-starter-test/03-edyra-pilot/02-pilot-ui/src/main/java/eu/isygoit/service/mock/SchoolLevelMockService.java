package eu.isygoit.service.mock;

import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelLinkedFileDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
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
public class SchoolLevelMockService implements SchoolLevelFacadeServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<SchoolLevelMinDto>> findAllList() {
        return ResponseEntity.ok(store.getSchoolLevels().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<SchoolLevelDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getSchoolLevels()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolLevelMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getSchoolLevels().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolLevelDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getSchoolLevels()), p, s);
    }

    @Override
    public ResponseEntity<SchoolLevelDto> findById(Long id) {
        return store.findSchoolLevel(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getSchoolLevels().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolLevelDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getSchoolLevels()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("code", "String (exact)"),
                new CriteriaFieldDto("cycle", "Enum IEnumSchoolCycle"),
                new CriteriaFieldDto("active", "Boolean")));
    }

    @Override
    public ResponseEntity<SchoolLevelDto> create(SchoolLevelDto o) {
        if (o.getId() != null && store.findSchoolLevel(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        o.setId(store.getSchoolLevelIdGen().getAndIncrement());
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(new ArrayList<>());
        store.getSchoolLevels().add(o);
        store.getSchoolLevelFiles().put(o.getId(), new HashMap<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<SchoolLevelDto>> createBatch(List<SchoolLevelDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<SchoolLevelDto> created = new ArrayList<>();
        for (SchoolLevelDto dto : objects) {
            ResponseEntity<SchoolLevelDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<SchoolLevelDto> update(Long id, SchoolLevelDto o) {
        Optional<SchoolLevelDto> opt = store.findSchoolLevel(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        o.setId(id);
        store.getSchoolLevels().set(store.getSchoolLevels().indexOf(opt.get()), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (store.findSchoolLevel(id).isEmpty()) return ResponseEntity.notFound().build();
        store.getSchoolLevels().removeIf(l -> l.getId().equals(id));
        store.getSchoolLevelFiles().remove(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findSchoolLevel(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> updateAdditionalFileCategory(Long p, Long f, String category) {
        Optional<SchoolLevelDto> opt = store.findSchoolLevel(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().stream().filter(x -> f.equals(x.getId())).forEach(x -> x.setFileCategory(category));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long p, Long f) {
        Optional<SchoolLevelDto> opt = store.findSchoolLevel(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getSchoolLevelFiles().get(p);
        if (files == null || files.remove(f) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(x -> x.getId().equals(f));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long p, Long f, Long v) {
        Optional<SchoolLevelDto> opt = store.findSchoolLevel(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getSchoolLevelFiles().get(p);
        if (files == null || !files.containsKey(f)) return ResponseEntity.notFound().build();
        SchoolLevelLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(x -> x.getId().equals(f)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
                .body(new ByteArrayResource(files.get(f)));
    }

    @Override
    public ResponseEntity<List<SchoolLevelLinkedFileDto>> uploadAdditionalFiles(Long p, MultipartFile[] files) {
        if (store.findSchoolLevel(p).isEmpty()) return ResponseEntity.notFound().build();
        List<SchoolLevelLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(p, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<SchoolLevelLinkedFileDto>> uploadAdditionalFile(Long p, MultipartFile file) {
        if (store.findSchoolLevel(p).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(p, file)));
    }

    private SchoolLevelLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getSchoolLevelFiles().computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            SchoolLevelLinkedFileDto dto = SchoolLevelLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            store.findSchoolLevel(parentId).ifPresent(l -> l.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private SchoolLevelMinDto toMin(SchoolLevelDto l) {
        return SchoolLevelMinDto.builder()
                .id(l.getId()).code(l.getCode()).name(l.getName())
                .cycle(l.getCycle()).orderIndex(l.getOrderIndex())
                .status(l.getStatus())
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