package eu.isygoit.service.mock;

import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.dto.data.DepartmentLinkedFileDto;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.dto.data.ServiceDto;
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

/**
 * Mock implementation for Department.
 * <p>Mirrors {@link StudentMockService} for consistency across the pilot domain.
 */
@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class DepartmentMockService implements DepartmentFacadeServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<DepartmentMinDto>> findAllList() {
        return ResponseEntity.ok(store.getDepartments().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<DepartmentDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getDepartments()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<DepartmentMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getDepartments().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<DepartmentDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getDepartments()), p, s);
    }

    @Override
    public ResponseEntity<DepartmentDto> findById(Long id) {
        return store.findDepartment(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getDepartments().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<DepartmentDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getDepartments()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("code", "String (exact)"),
                new CriteriaFieldDto("name", "String (contains)"),
                new CriteriaFieldDto("type", "Enum IEnumDepartmentType"),
                new CriteriaFieldDto("status", "Enum IEnumEnabledBinaryStatus")));
    }

    @Override
    public ResponseEntity<DepartmentDto> create(DepartmentDto o) {
        if (o.getId() != null && store.findDepartment(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();

        o.setId(store.getDepartmentIdGen().getAndIncrement());
        o.setCode(String.format("DEPT%06d", o.getId()));
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(new ArrayList<>());
        if (o.getServices() == null) o.setServices(new ArrayList<>());

        // Mirror the department.services @JoinColumn behaviour: each nested service
        // gets its code assigned here and its departmentCode set to this department's code.
        for (ServiceDto svc : o.getServices()) {
            if (svc.getId() == null) svc.setId(store.getServiceIdGen().getAndIncrement());
            if (svc.getCode() == null) svc.setCode(String.format("SRVC%06d", svc.getId()));
            svc.setDepartmentCode(o.getCode());
            if (svc.getAdditionalFiles() == null) svc.setAdditionalFiles(new ArrayList<>());
            store.getServices().add(svc);
            store.getServiceFiles().put(svc.getId(), new HashMap<>());
        }

        store.getDepartments().add(o);
        store.getDepartmentFiles().put(o.getId(), new HashMap<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<DepartmentDto>> createBatch(List<DepartmentDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<DepartmentDto> created = new ArrayList<>();
        for (DepartmentDto dto : objects) {
            ResponseEntity<DepartmentDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<DepartmentDto> update(Long id, DepartmentDto o) {
        Optional<DepartmentDto> opt = store.findDepartment(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        DepartmentDto existing = opt.get();
        o.setId(id);
        // permanent: code preserved
        o.setCode(existing.getCode());

        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(existing.getAdditionalFiles());
        if (o.getServices() == null) o.setServices(existing.getServices());

        // Sync the flat services list: drop the old ones from this department,
        // re-add the new ones (assign codes/departmentCode).
        Set<Long> oldServiceIds = new HashSet<>();
        if (existing.getServices() != null) {
            for (ServiceDto svc : existing.getServices()) oldServiceIds.add(svc.getId());
        }
        store.getServices().removeIf(s -> oldServiceIds.contains(s.getId()));

        for (ServiceDto svc : o.getServices()) {
            if (svc.getId() == null) svc.setId(store.getServiceIdGen().getAndIncrement());
            if (svc.getCode() == null) svc.setCode(String.format("SRVC%06d", svc.getId()));
            svc.setDepartmentCode(existing.getCode());
            if (svc.getAdditionalFiles() == null) svc.setAdditionalFiles(new ArrayList<>());
            store.getServices().add(svc);
            store.getServiceFiles().computeIfAbsent(svc.getId(), k -> new HashMap<>());
        }

        store.getDepartments().set(store.getDepartments().indexOf(existing), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        Optional<DepartmentDto> opt = store.findDepartment(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        // Cascade delete of services (orphanRemoval = true on Department.services)
        if (opt.get().getServices() != null) {
            for (ServiceDto svc : opt.get().getServices()) {
                store.getServices().removeIf(s -> s.getId().equals(svc.getId()));
                store.getServiceFiles().remove(svc.getId());
                store.getServiceSingleFile().remove(svc.getId());
                store.getServiceImage().remove(svc.getId());
            }
        }

        store.getDepartments().removeIf(d -> d.getId().equals(id));
        store.getDepartmentFiles().remove(id);
        store.getDepartmentSingleFile().remove(id);
        store.getDepartmentImage().remove(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findDepartment(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> updateAdditionalFileCategory(Long p, Long f, String category) {
        Optional<DepartmentDto> opt = store.findDepartment(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().stream().filter(x -> f.equals(x.getId())).forEach(x -> x.setFileCategory(category));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long p, Long f) {
        Optional<DepartmentDto> opt = store.findDepartment(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getDepartmentFiles().get(p);
        if (files == null || files.remove(f) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(x -> x.getId().equals(f));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long p, Long f, Long v) {
        Optional<DepartmentDto> opt = store.findDepartment(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getDepartmentFiles().get(p);
        if (files == null || !files.containsKey(f)) return ResponseEntity.notFound().build();
        DepartmentLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(x -> x.getId().equals(f)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
                .body(new ByteArrayResource(files.get(f)));
    }

    @Override
    public ResponseEntity<List<DepartmentLinkedFileDto>> uploadAdditionalFiles(Long p, MultipartFile[] files) {
        if (store.findDepartment(p).isEmpty()) return ResponseEntity.notFound().build();
        List<DepartmentLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(p, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<DepartmentLinkedFileDto>> uploadAdditionalFile(Long p, MultipartFile file) {
        if (store.findDepartment(p).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(p, file)));
    }

    @Override
    public ResponseEntity<Resource> downloadFile(Long id, Long version) {
        byte[] c = store.getDepartmentSingleFile().get(id);
        return c == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new ByteArrayResource(c));
    }

    @Override
    public ResponseEntity<DepartmentDto> uploadFile(Long id, MultipartFile file) {
        Optional<DepartmentDto> opt = store.findDepartment(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            store.getDepartmentSingleFile().put(id, file.getBytes());
            opt.get().setOriginalFileName(file.getOriginalFilename());
            return ResponseEntity.ok(opt.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ResponseEntity<DepartmentDto> createWithFile(MultipartFile file, DepartmentDto dto) {
        ResponseEntity<DepartmentDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadFile(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<DepartmentDto> updateWithFile(Long id, MultipartFile file, DepartmentDto dto) {
        ResponseEntity<DepartmentDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadFile(id, file);
        return u;
    }

    @Override
    public ResponseEntity<Resource> downloadImage(Long id) throws IOException {
        byte[] c = store.getDepartmentImage().get(id);
        return c == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new ByteArrayResource(c));
    }

    @Override
    public ResponseEntity<?> createWithImage(MultipartFile file, DepartmentDto dto) {
        ResponseEntity<DepartmentDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadImage(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<?> updateWithImage(Long id, MultipartFile file, DepartmentDto dto) {
        ResponseEntity<DepartmentDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadImage(id, file);
        return u;
    }

    @Override
    public ResponseEntity<DepartmentDto> uploadImage(Long id, MultipartFile file) {
        Optional<DepartmentDto> opt = store.findDepartment(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            store.getDepartmentImage().put(id, file.getBytes());
            opt.get().setImagePath("/departments/" + id + "/image");
            return ResponseEntity.ok(opt.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private DepartmentLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getDepartmentFiles().computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            DepartmentLinkedFileDto dto = DepartmentLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            store.findDepartment(parentId).ifPresent(d -> d.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private DepartmentMinDto toMin(DepartmentDto d) {
        return DepartmentMinDto.builder()
                .id(d.getId())
                .code(d.getCode())
                .name(d.getName())
                .mimetype(d.getMimetype())
                .status(d.getStatus())
                .responsibleStaffCode(d.getResponsibleStaffCode())
                .site(d.getSite())
                .imagePath(d.getImagePath())
                .originalFileName(d.getOriginalFileName())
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
        Optional<DepartmentDto> opt = store.findDepartment(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().setFileCategory(category);
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteFile(Long parentId) {
        Optional<DepartmentDto> opt = store.findDepartment(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().setOriginalFileName(null);
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteImage(Long id) {
        Optional<DepartmentDto> opt = store.findDepartment(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        store.getDepartmentImage().remove(id);
        opt.get().setImagePath(null);
        return ResponseEntity.ok(true);
    }
}