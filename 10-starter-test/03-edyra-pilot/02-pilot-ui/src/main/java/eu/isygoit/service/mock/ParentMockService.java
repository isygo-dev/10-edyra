package eu.isygoit.service.mock;

import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.*;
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
public class ParentMockService implements ParentFacadeServiceApi {

    private final MockStore store;

    private static StudentMinDto toStudentMin(StudentDto student) {
        return StudentMinDto.builder()
                .id(student.getId())
                .code(student.getCode())
                .status(student.getStatus())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .email(student.getEmail())
                .phone(student.getPhone())
                .imagePath(student.getImagePath())
                .originalFileName(student.getOriginalFileName())
                .admissionNumber(student.getAdmissionNumber())
                .registrationNumber(student.getRegistrationNumber())
                .enrollmentDate(student.getEnrollmentDate())
                .gender(student.getGender())
                .title(student.getTitle())
                .build();
    }

    @Override
    public ResponseEntity<List<ParentMinDto>> findAllList() {
        return ResponseEntity.ok(store.getParents().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<ParentDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getParents()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ParentMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getParents().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ParentDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getParents()), p, s);
    }

    @Override
    public ResponseEntity<ParentDto> findById(Long id) {
        return store.findParent(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getParents().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ParentDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getParents()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("code", "String (exact)"),
                new CriteriaFieldDto("active", "Boolean"),
                new CriteriaFieldDto("firstName", "String (contains)"),
                new CriteriaFieldDto("lastName", "String (contains)"),
                new CriteriaFieldDto("city", "String (contains)")));
    }

    @Override
    public ResponseEntity<List<StudentMinDto>> getChildren(Long id) {
        String code = store.findParent(id).map(ParentDto::getCode).orElse(null);
        if (code == null) {
            return ResponseEntity.ok(List.of());
        }
        // Same rule and order as the real endpoint: a student counts once, whichever family unit (father or
        // mother slot) names the parent, ordered by last then first name.
        Comparator<StudentDto> byName = Comparator
                .comparing((StudentDto s) -> s.getLastName() == null ? "" : s.getLastName(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(s -> s.getFirstName() == null ? "" : s.getFirstName(), String.CASE_INSENSITIVE_ORDER);
        return ResponseEntity.ok(store.getStudents().stream()
                .filter(student -> student.getParents() != null && student.getParents().stream()
                        .anyMatch(link -> code.equals(link.getFather()) || code.equals(link.getMother())))
                .sorted(byName)
                .map(ParentMockService::toStudentMin)
                .toList());
    }

    @Override
    public ResponseEntity<ParentDto> create(ParentDto o) {
        if (o.getId() != null && store.findParent(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        o.setId(store.getParentIdGen().getAndIncrement());
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(new ArrayList<>());
        store.getParents().add(o);
        store.getParentFiles().put(o.getId(), new HashMap<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<ParentDto>> createBatch(List<ParentDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<ParentDto> created = new ArrayList<>();
        for (ParentDto dto : objects) {
            ResponseEntity<ParentDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<ParentDto> update(Long id, ParentDto o) {
        Optional<ParentDto> opt = store.findParent(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        o.setId(id);
        store.getParents().set(store.getParents().indexOf(opt.get()), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (store.findParent(id).isEmpty()) return ResponseEntity.notFound().build();
        store.getParents().removeIf(p -> p.getId().equals(id));
        store.getParentFiles().remove(id);
        store.getParentSingleFile().remove(id);
        store.getParentImage().remove(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findParent(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> updateAdditionalFileCategory(Long p, Long f, String category) {
        Optional<ParentDto> opt = store.findParent(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().stream().filter(x -> f.equals(x.getId())).forEach(x -> x.setFileCategory(category));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long p, Long f) {
        Optional<ParentDto> opt = store.findParent(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getParentFiles().get(p);
        if (files == null || files.remove(f) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(x -> x.getId().equals(f));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long p, Long f, Long v) {
        Optional<ParentDto> opt = store.findParent(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getParentFiles().get(p);
        if (files == null || !files.containsKey(f)) return ResponseEntity.notFound().build();
        ParentLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(x -> x.getId().equals(f)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
                .body(new ByteArrayResource(files.get(f)));
    }

    @Override
    public ResponseEntity<List<ParentLinkedFileDto>> uploadAdditionalFiles(Long p, MultipartFile[] files) {
        if (store.findParent(p).isEmpty()) return ResponseEntity.notFound().build();
        List<ParentLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(p, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<ParentLinkedFileDto>> uploadAdditionalFile(Long p, MultipartFile file) {
        if (store.findParent(p).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(p, file)));
    }

    @Override
    public ResponseEntity<Resource> downloadFile(Long id, Long version) {
        byte[] c = store.getParentSingleFile().get(id);
        return c == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new ByteArrayResource(c));
    }

    @Override
    public ResponseEntity<ParentDto> uploadFile(Long id, MultipartFile file) {
        Optional<ParentDto> opt = store.findParent(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            store.getParentSingleFile().put(id, file.getBytes());
            opt.get().setOriginalFileName(file.getOriginalFilename());
            return ResponseEntity.ok(opt.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ResponseEntity<ParentDto> createWithFile(MultipartFile file, ParentDto dto) {
        ResponseEntity<ParentDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadFile(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<ParentDto> updateWithFile(Long id, MultipartFile file, ParentDto dto) {
        ResponseEntity<ParentDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadFile(id, file);
        return u;
    }

    @Override
    public ResponseEntity<Resource> downloadImage(Long id) throws IOException {
        byte[] c = store.getParentImage().get(id);
        return c == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new ByteArrayResource(c));
    }

    @Override
    public ResponseEntity<?> createWithImage(MultipartFile file, ParentDto dto) {
        ResponseEntity<ParentDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadImage(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<?> updateWithImage(Long id, MultipartFile file, ParentDto dto) {
        ResponseEntity<ParentDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadImage(id, file);
        return u;
    }

    @Override
    public ResponseEntity<ParentDto> uploadImage(Long id, MultipartFile file) {
        Optional<ParentDto> opt = store.findParent(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            store.getParentImage().put(id, file.getBytes());
            opt.get().setImagePath("/parents/" + id + "/image");
            return ResponseEntity.ok(opt.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private ParentLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getParentFiles().computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            ParentLinkedFileDto dto = ParentLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            store.findParent(parentId).ifPresent(p -> p.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private ParentMinDto toMin(ParentDto p) {
        return ParentMinDto.builder()
                .id(p.getId()).code(p.getCode()).status(p.getStatus())
                .firstName(p.getFirstName()).lastName(p.getLastName())
                .email(p.getEmail()).phone(p.getPhone())
                .imagePath(p.getImagePath()).originalFileName(p.getOriginalFileName())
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

    @Override
    public ResponseEntity<Boolean> updateFileCategory(Long parentId, String category) {
        Optional<ParentDto> opt = store.findParent(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().setFileCategory(category);
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteFile(Long parentId) {
        Optional<ParentDto> opt = store.findParent(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().setOriginalFileName(null);
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteImage(Long id) {
        Optional<ParentDto> opt = store.findParent(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        store.getParentImage().remove(id);
        opt.get().setImagePath(null);
        return ResponseEntity.ok(true);
    }
}