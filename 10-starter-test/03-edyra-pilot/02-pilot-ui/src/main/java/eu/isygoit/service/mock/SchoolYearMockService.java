package eu.isygoit.service.mock;

import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearLinkedFileDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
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
public class SchoolYearMockService implements SchoolYearFacadeServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<SchoolYearMinDto>> findAllList() {
        return ResponseEntity.ok(store.getSchoolYears().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<SchoolYearDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getSchoolYears()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolYearMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getSchoolYears().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolYearDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getSchoolYears()), p, s);
    }

    @Override
    public ResponseEntity<SchoolYearDto> findById(Long id) {
        return store.findSchoolYear(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getSchoolYears().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolYearDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getSchoolYears()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("code", "String"),
                new CriteriaFieldDto("name", "String"),
                new CriteriaFieldDto("active", "Boolean")));
    }

    @Override
    public ResponseEntity<SchoolYearDto> create(SchoolYearDto o) {
        if (o.getId() != null && store.findSchoolYear(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        o.setId(store.getSchoolYearIdGen().getAndIncrement());
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(new ArrayList<>());
        store.getSchoolYears().add(o);
        store.getSchoolYearFiles().put(o.getId(), new HashMap<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<SchoolYearDto>> createBatch(List<SchoolYearDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<SchoolYearDto> created = new ArrayList<>();
        for (SchoolYearDto dto : objects) {
            ResponseEntity<SchoolYearDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<SchoolYearDto> update(Long id, SchoolYearDto o) {
        Optional<SchoolYearDto> opt = store.findSchoolYear(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        o.setId(id);
        store.getSchoolYears().set(store.getSchoolYears().indexOf(opt.get()), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (store.findSchoolYear(id).isEmpty()) return ResponseEntity.notFound().build();
        store.getSchoolYears().removeIf(y -> y.getId().equals(id));
        store.getSchoolYearFiles().remove(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findSchoolYear(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> updateAdditionalFileCategory(Long p, Long f, String category) {
        Optional<SchoolYearDto> opt = store.findSchoolYear(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().stream().filter(x -> f.equals(x.getId())).forEach(x -> x.setFileCategory(category));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long p, Long f) {
        Optional<SchoolYearDto> opt = store.findSchoolYear(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getSchoolYearFiles().get(p);
        if (files == null || files.remove(f) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(x -> x.getId().equals(f));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long p, Long f, Long v) {
        Optional<SchoolYearDto> opt = store.findSchoolYear(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getSchoolYearFiles().get(p);
        if (files == null || !files.containsKey(f)) return ResponseEntity.notFound().build();
        SchoolYearLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(x -> x.getId().equals(f)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
                .body(new ByteArrayResource(files.get(f)));
    }

    @Override
    public ResponseEntity<List<SchoolYearLinkedFileDto>> uploadAdditionalFiles(Long p, MultipartFile[] files) {
        if (store.findSchoolYear(p).isEmpty()) return ResponseEntity.notFound().build();
        List<SchoolYearLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(p, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<SchoolYearLinkedFileDto>> uploadAdditionalFile(Long p, MultipartFile file) {
        if (store.findSchoolYear(p).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(p, file)));
    }

    private SchoolYearLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getSchoolYearFiles().computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            SchoolYearLinkedFileDto dto = SchoolYearLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            store.findSchoolYear(parentId).ifPresent(y -> y.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private SchoolYearMinDto toMin(SchoolYearDto y) {
        return SchoolYearMinDto.builder()
                .id(y.getId()).code(y.getCode()).name(y.getName())
                .startDate(y.getStartDate()).endDate(y.getEndDate())
                .status(y.getStatus())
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