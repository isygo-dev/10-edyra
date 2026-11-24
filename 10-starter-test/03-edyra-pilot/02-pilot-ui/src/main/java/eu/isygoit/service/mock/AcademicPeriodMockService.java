package eu.isygoit.service.mock;

import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodLinkedFileDto;
import eu.isygoit.dto.data.AcademicPeriodMinDto;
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
public class AcademicPeriodMockService implements AcademicPeriodFacadeServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<AcademicPeriodMinDto>> findAllList() {
        return ResponseEntity.ok(store.getAcademicPeriods().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<AcademicPeriodDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getAcademicPeriods()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<AcademicPeriodMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getAcademicPeriods().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<AcademicPeriodDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getAcademicPeriods()), p, s);
    }

    @Override
    public ResponseEntity<AcademicPeriodDto> findById(Long id) {
        return store.findAcademicPeriod(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getAcademicPeriods().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<AcademicPeriodDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getAcademicPeriods()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("code", "String (exact)"),
                new CriteriaFieldDto("schoolYear", "String (school year code)"),
                new CriteriaFieldDto("type", "Enum IEnumAcademicPeriodType"),
                new CriteriaFieldDto("active", "Boolean")));
    }

    @Override
    public ResponseEntity<AcademicPeriodDto> create(AcademicPeriodDto o) {
        if (o.getId() != null && store.findAcademicPeriod(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        o.setId(store.getAcademicPeriodIdGen().getAndIncrement());
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(new ArrayList<>());
        store.getAcademicPeriods().add(o);
        store.getAcademicPeriodFiles().put(o.getId(), new HashMap<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<AcademicPeriodDto>> createBatch(List<AcademicPeriodDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<AcademicPeriodDto> created = new ArrayList<>();
        for (AcademicPeriodDto dto : objects) {
            ResponseEntity<AcademicPeriodDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<AcademicPeriodDto> update(Long id, AcademicPeriodDto o) {
        Optional<AcademicPeriodDto> opt = store.findAcademicPeriod(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        o.setId(id);
        store.getAcademicPeriods().set(store.getAcademicPeriods().indexOf(opt.get()), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (store.findAcademicPeriod(id).isEmpty()) return ResponseEntity.notFound().build();
        store.getAcademicPeriods().removeIf(a -> a.getId().equals(id));
        store.getAcademicPeriodFiles().remove(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findAcademicPeriod(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> updateAdditionalFileCategory(Long p, Long f, String category) {
        Optional<AcademicPeriodDto> opt = store.findAcademicPeriod(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().stream().filter(x -> f.equals(x.getId())).forEach(x -> x.setFileCategory(category));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long p, Long f) {
        Optional<AcademicPeriodDto> opt = store.findAcademicPeriod(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getAcademicPeriodFiles().get(p);
        if (files == null || files.remove(f) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(x -> x.getId().equals(f));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long p, Long f, Long v) {
        Optional<AcademicPeriodDto> opt = store.findAcademicPeriod(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getAcademicPeriodFiles().get(p);
        if (files == null || !files.containsKey(f)) return ResponseEntity.notFound().build();
        AcademicPeriodLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(x -> x.getId().equals(f)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
                .body(new ByteArrayResource(files.get(f)));
    }

    @Override
    public ResponseEntity<List<AcademicPeriodLinkedFileDto>> uploadAdditionalFiles(Long p, MultipartFile[] files) {
        if (store.findAcademicPeriod(p).isEmpty()) return ResponseEntity.notFound().build();
        List<AcademicPeriodLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(p, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<AcademicPeriodLinkedFileDto>> uploadAdditionalFile(Long p, MultipartFile file) {
        if (store.findAcademicPeriod(p).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(p, file)));
    }

    private AcademicPeriodLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getAcademicPeriodFiles().computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            AcademicPeriodLinkedFileDto dto = AcademicPeriodLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            store.findAcademicPeriod(parentId).ifPresent(a -> a.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private AcademicPeriodMinDto toMin(AcademicPeriodDto a) {
        return AcademicPeriodMinDto.builder()
                .id(a.getId()).code(a.getCode()).name(a.getName())
                .type(a.getType())
                .startDate(a.getStartDate()).endDate(a.getEndDate())
                .status(a.getStatus())
                .schoolYear(a.getSchoolYear())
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