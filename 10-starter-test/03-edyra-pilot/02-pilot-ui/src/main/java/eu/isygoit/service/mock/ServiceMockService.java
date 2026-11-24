package eu.isygoit.service.mock;

import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.dto.data.ServiceLinkedFileDto;
import eu.isygoit.dto.data.ServiceMinDto;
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
 * Mock implementation for Service.
 * <p>Mirrors {@link StudentMockService} for consistency across the pilot domain.
 */
@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class ServiceMockService implements ServiceFacadeServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<ServiceMinDto>> findAllList() {
        return ResponseEntity.ok(store.getServices().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<ServiceDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getServices()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ServiceMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getServices().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ServiceDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getServices()), p, s);
    }

    @Override
    public ResponseEntity<ServiceDto> findById(Long id) {
        return store.findService(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getServices().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ServiceDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getServices()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("code", "String (exact)"),
                new CriteriaFieldDto("name", "String (contains)"),
                new CriteriaFieldDto("type", "Enum IEnumServiceType"),
                new CriteriaFieldDto("status", "Enum IEnumEnabledBinaryStatus"),
                new CriteriaFieldDto("departmentCode", "String (exact)")));
    }

    @Override
    public ResponseEntity<ServiceDto> create(ServiceDto o) {
        if (o.getId() != null && store.findService(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();

        o.setId(store.getServiceIdGen().getAndIncrement());
        o.setCode(String.format("SRVC%06d", o.getId()));
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(new ArrayList<>());
        store.getServices().add(o);
        store.getServiceFiles().put(o.getId(), new HashMap<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<ServiceDto>> createBatch(List<ServiceDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<ServiceDto> created = new ArrayList<>();
        for (ServiceDto dto : objects) {
            ResponseEntity<ServiceDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<ServiceDto> update(Long id, ServiceDto o) {
        Optional<ServiceDto> opt = store.findService(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        ServiceDto existing = opt.get();
        o.setId(id);
        // Permanent: code preserved. departmentCode is managed by the parent department.
        o.setCode(existing.getCode());
        o.setDepartmentCode(existing.getDepartmentCode());
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(existing.getAdditionalFiles());
        store.getServices().set(store.getServices().indexOf(existing), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (store.findService(id).isEmpty()) return ResponseEntity.notFound().build();
        store.getServices().removeIf(s -> s.getId().equals(id));
        store.getServiceFiles().remove(id);
        store.getServiceSingleFile().remove(id);
        store.getServiceImage().remove(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findService(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> updateAdditionalFileCategory(Long p, Long f, String category) {
        Optional<ServiceDto> opt = store.findService(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().stream().filter(x -> f.equals(x.getId())).forEach(x -> x.setFileCategory(category));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long p, Long f) {
        Optional<ServiceDto> opt = store.findService(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getServiceFiles().get(p);
        if (files == null || files.remove(f) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(x -> x.getId().equals(f));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long p, Long f, Long v) {
        Optional<ServiceDto> opt = store.findService(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getServiceFiles().get(p);
        if (files == null || !files.containsKey(f)) return ResponseEntity.notFound().build();
        ServiceLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(x -> x.getId().equals(f)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
                .body(new ByteArrayResource(files.get(f)));
    }

    @Override
    public ResponseEntity<List<ServiceLinkedFileDto>> uploadAdditionalFiles(Long p, MultipartFile[] files) {
        if (store.findService(p).isEmpty()) return ResponseEntity.notFound().build();
        List<ServiceLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(p, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<ServiceLinkedFileDto>> uploadAdditionalFile(Long p, MultipartFile file) {
        if (store.findService(p).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(p, file)));
    }

    @Override
    public ResponseEntity<Resource> downloadFile(Long id, Long version) {
        byte[] c = store.getServiceSingleFile().get(id);
        return c == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new ByteArrayResource(c));
    }

    @Override
    public ResponseEntity<ServiceDto> uploadFile(Long id, MultipartFile file) {
        Optional<ServiceDto> opt = store.findService(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            store.getServiceSingleFile().put(id, file.getBytes());
            opt.get().setOriginalFileName(file.getOriginalFilename());
            return ResponseEntity.ok(opt.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ResponseEntity<ServiceDto> createWithFile(MultipartFile file, ServiceDto dto) {
        ResponseEntity<ServiceDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadFile(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<ServiceDto> updateWithFile(Long id, MultipartFile file, ServiceDto dto) {
        ResponseEntity<ServiceDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadFile(id, file);
        return u;
    }

    @Override
    public ResponseEntity<Resource> downloadImage(Long id) throws IOException {
        byte[] c = store.getServiceImage().get(id);
        return c == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new ByteArrayResource(c));
    }

    @Override
    public ResponseEntity<?> createWithImage(MultipartFile file, ServiceDto dto) {
        ResponseEntity<ServiceDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadImage(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<?> updateWithImage(Long id, MultipartFile file, ServiceDto dto) {
        ResponseEntity<ServiceDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadImage(id, file);
        return u;
    }

    @Override
    public ResponseEntity<ServiceDto> uploadImage(Long id, MultipartFile file) {
        Optional<ServiceDto> opt = store.findService(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            store.getServiceImage().put(id, file.getBytes());
            opt.get().setImagePath("/services/" + id + "/image");
            return ResponseEntity.ok(opt.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private ServiceLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getServiceFiles().computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            ServiceLinkedFileDto dto = ServiceLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            store.findService(parentId).ifPresent(s -> s.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private ServiceMinDto toMin(ServiceDto s) {
        return ServiceMinDto.builder()
                .id(s.getId())
                .code(s.getCode())
                .name(s.getName())
                .mimetype(s.getMimetype())
                .status(s.getStatus())
                .responsibleStaffCode(s.getResponsibleStaffCode())
                .site(s.getSite())
                .departmentCode(s.getDepartmentCode())
                .imagePath(s.getImagePath())
                .originalFileName(s.getOriginalFileName())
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
        Optional<ServiceDto> opt = store.findService(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().setFileCategory(category);
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteFile(Long parentId) {
        Optional<ServiceDto> opt = store.findService(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().setOriginalFileName(null);
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteImage(Long id) {
        Optional<ServiceDto> opt = store.findService(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        store.getServiceImage().remove(id);
        opt.get().setImagePath(null);
        return ResponseEntity.ok(true);
    }
}