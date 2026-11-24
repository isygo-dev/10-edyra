package eu.isygoit.service.mock;

import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.dto.data.StaffMinDto;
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
public class StaffMockService implements StaffFacadeServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<StaffMinDto>> findAllList() {
        return ResponseEntity.ok(store.getStaff().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<StaffDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getStaff()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StaffMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getStaff().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StaffDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getStaff()), p, s);
    }

    @Override
    public ResponseEntity<StaffDto> findById(Long id) {
        return store.findStaff(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getStaff().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StaffDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getStaff()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("code", "String (exact)"),
                new CriteriaFieldDto("role", "Enum IEnumStaffRole"),
                new CriteriaFieldDto("status", "Enum IEnumStaffStatus"),
                new CriteriaFieldDto("department", "String (business code)")));
    }

    @Override
    public ResponseEntity<StaffDto> create(StaffDto o) {
        if (o.getId() != null && store.findStaff(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        o.setId(store.getStaffIdGen().getAndIncrement());
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(new ArrayList<>());
        store.getStaff().add(o);
        store.getStaffFiles().put(o.getId(), new HashMap<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<StaffDto>> createBatch(List<StaffDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<StaffDto> created = new ArrayList<>();
        for (StaffDto dto : objects) {
            ResponseEntity<StaffDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<StaffDto> update(Long id, StaffDto o) {
        Optional<StaffDto> opt = store.findStaff(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        o.setId(id);
        store.getStaff().set(store.getStaff().indexOf(opt.get()), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (store.findStaff(id).isEmpty()) return ResponseEntity.notFound().build();
        store.getStaff().removeIf(s -> s.getId().equals(id));
        store.getStaffFiles().remove(id);
        store.getStaffSingleFile().remove(id);
        store.getStaffImage().remove(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findStaff(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> updateAdditionalFileCategory(Long p, Long f, String category) {
        Optional<StaffDto> opt = store.findStaff(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().stream().filter(x -> f.equals(x.getId())).forEach(x -> x.setFileCategory(category));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long p, Long f) {
        Optional<StaffDto> opt = store.findStaff(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getStaffFiles().get(p);
        if (files == null || files.remove(f) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(x -> x.getId().equals(f));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long p, Long f, Long v) {
        Optional<StaffDto> opt = store.findStaff(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getStaffFiles().get(p);
        if (files == null || !files.containsKey(f)) return ResponseEntity.notFound().build();
        StaffLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(x -> x.getId().equals(f)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
                .body(new ByteArrayResource(files.get(f)));
    }

    @Override
    public ResponseEntity<List<StaffLinkedFileDto>> uploadAdditionalFiles(Long p, MultipartFile[] files) {
        if (store.findStaff(p).isEmpty()) return ResponseEntity.notFound().build();
        List<StaffLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(p, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<StaffLinkedFileDto>> uploadAdditionalFile(Long p, MultipartFile file) {
        if (store.findStaff(p).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(p, file)));
    }

    @Override
    public ResponseEntity<Resource> downloadFile(Long id, Long version) {
        byte[] c = store.getStaffSingleFile().get(id);
        return c == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new ByteArrayResource(c));
    }

    @Override
    public ResponseEntity<StaffDto> uploadFile(Long id, MultipartFile file) {
        Optional<StaffDto> opt = store.findStaff(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            store.getStaffSingleFile().put(id, file.getBytes());
            opt.get().setOriginalFileName(file.getOriginalFilename());
            return ResponseEntity.ok(opt.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ResponseEntity<StaffDto> createWithFile(MultipartFile file, StaffDto dto) {
        ResponseEntity<StaffDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadFile(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<StaffDto> updateWithFile(Long id, MultipartFile file, StaffDto dto) {
        ResponseEntity<StaffDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadFile(id, file);
        return u;
    }

    @Override
    public ResponseEntity<Resource> downloadImage(Long id) throws IOException {
        byte[] c = store.getStaffImage().get(id);
        return c == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new ByteArrayResource(c));
    }

    @Override
    public ResponseEntity<?> createWithImage(MultipartFile file, StaffDto dto) {
        ResponseEntity<StaffDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadImage(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<?> updateWithImage(Long id, MultipartFile file, StaffDto dto) {
        ResponseEntity<StaffDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadImage(id, file);
        return u;
    }

    @Override
    public ResponseEntity<StaffDto> uploadImage(Long id, MultipartFile file) {
        Optional<StaffDto> opt = store.findStaff(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            store.getStaffImage().put(id, file.getBytes());
            opt.get().setImagePath("/staff/" + id + "/image");
            return ResponseEntity.ok(opt.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private StaffLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getStaffFiles().computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            StaffLinkedFileDto dto = StaffLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            store.findStaff(parentId).ifPresent(s -> s.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private StaffMinDto toMin(StaffDto s) {
        return StaffMinDto.builder()
                .id(s.getId())
                .code(s.getCode())
                .title(s.getTitle())
                .gender(s.getGender())
                .status(s.getStatus())
                .firstName(s.getFirstName())
                .lastName(s.getLastName())
                .email(s.getEmail())
                .phone(s.getPhone())
                .contractType(s.getContractType())
                .role(s.getRole())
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
        Optional<StaffDto> opt = store.findStaff(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().setFileCategory(category);
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteFile(Long parentId) {
        Optional<StaffDto> opt = store.findStaff(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().setOriginalFileName(null);
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteImage(Long id) {
        Optional<StaffDto> opt = store.findStaff(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        store.getStaffImage().remove(id);
        opt.get().setImagePath(null);
        return ResponseEntity.ok(true);
    }
}