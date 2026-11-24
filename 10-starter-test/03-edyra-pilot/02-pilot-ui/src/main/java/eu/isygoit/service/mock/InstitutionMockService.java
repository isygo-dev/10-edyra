package eu.isygoit.service.mock;

import eu.isygoit.api.InstitutionFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.InstitutionDto;
import eu.isygoit.dto.data.InstitutionLinkedFileDto;
import eu.isygoit.dto.data.InstitutionMinDto;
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
public class InstitutionMockService implements InstitutionFacadeServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<InstitutionMinDto>> findAllList() {
        return ResponseEntity.ok(store.getInstitutions().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<InstitutionDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getInstitutions()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<InstitutionMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getInstitutions().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<InstitutionDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getInstitutions()), p, s);
    }

    @Override
    public ResponseEntity<InstitutionDto> findById(Long id) {
        return store.findInstitution(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getInstitutions().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<InstitutionDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getInstitutions()), p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("code", "String (exact)"),
                new CriteriaFieldDto("active", "Boolean (true/false)"),
                new CriteriaFieldDto("institutionProfile.city", "String (contains)"),
                new CriteriaFieldDto("institutionProfile.country", "String (exact)")));
    }

    @Override
    public ResponseEntity<InstitutionDto> create(InstitutionDto o) {
        if (o.getId() != null && store.findInstitution(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        o.setId(store.getInstitutionIdGen().getAndIncrement());
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(new ArrayList<>());
        store.getInstitutions().add(o);
        store.getInstitutionFiles().put(o.getId(), new HashMap<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<InstitutionDto>> createBatch(List<InstitutionDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<InstitutionDto> created = new ArrayList<>();
        for (InstitutionDto dto : objects) {
            ResponseEntity<InstitutionDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<InstitutionDto> update(Long id, InstitutionDto o) {
        Optional<InstitutionDto> opt = store.findInstitution(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        o.setId(id);
        store.getInstitutions().set(store.getInstitutions().indexOf(opt.get()), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (store.findInstitution(id).isEmpty()) return ResponseEntity.notFound().build();
        store.getInstitutions().removeIf(i -> i.getId().equals(id));
        store.getInstitutionFiles().remove(id);
        store.getInstitutionSingleFile().remove(id);
        store.getInstitutionImage().remove(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findInstitution(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> updateAdditionalFileCategory(Long p, Long f, String category) {
        Optional<InstitutionDto> opt = store.findInstitution(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().stream().filter(x -> f.equals(x.getId())).forEach(x -> x.setFileCategory(category));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long p, Long f) {
        Optional<InstitutionDto> opt = store.findInstitution(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getInstitutionFiles().get(p);
        if (files == null || files.remove(f) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(x -> x.getId().equals(f));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long p, Long f, Long v) {
        Optional<InstitutionDto> opt = store.findInstitution(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getInstitutionFiles().get(p);
        if (files == null || !files.containsKey(f)) return ResponseEntity.notFound().build();
        InstitutionLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(x -> x.getId().equals(f)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
                .body(new ByteArrayResource(files.get(f)));
    }

    @Override
    public ResponseEntity<List<InstitutionLinkedFileDto>> uploadAdditionalFiles(Long p, MultipartFile[] files) {
        if (store.findInstitution(p).isEmpty()) return ResponseEntity.notFound().build();
        List<InstitutionLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(p, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<InstitutionLinkedFileDto>> uploadAdditionalFile(Long p, MultipartFile file) {
        if (store.findInstitution(p).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(p, file)));
    }

    @Override
    public ResponseEntity<Resource> downloadFile(Long id, Long version) {
        Optional<InstitutionDto> opt = store.findInstitution(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        byte[] content = store.getInstitutionSingleFile().get(id);
        if (content == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + opt.get().getOriginalFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new ByteArrayResource(content));
    }

    @Override
    public ResponseEntity<InstitutionDto> uploadFile(Long id, MultipartFile file) {
        Optional<InstitutionDto> opt = store.findInstitution(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            store.getInstitutionSingleFile().put(id, file.getBytes());
            opt.get().setOriginalFileName(file.getOriginalFilename());
            return ResponseEntity.ok(opt.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ResponseEntity<InstitutionDto> createWithFile(MultipartFile file, InstitutionDto dto) {
        ResponseEntity<InstitutionDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadFile(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<InstitutionDto> updateWithFile(Long id, MultipartFile file, InstitutionDto dto) {
        ResponseEntity<InstitutionDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadFile(id, file);
        return u;
    }

    @Override
    public ResponseEntity<Resource> downloadImage(Long id) throws IOException {
        byte[] content = store.getInstitutionImage().get(id);
        return content == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new ByteArrayResource(content));
    }

    @Override
    public ResponseEntity<?> createWithImage(MultipartFile file, InstitutionDto dto) {
        ResponseEntity<InstitutionDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadImage(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<?> updateWithImage(Long id, MultipartFile file, InstitutionDto dto) {
        ResponseEntity<InstitutionDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadImage(id, file);
        return u;
    }

    @Override
    public ResponseEntity<InstitutionDto> uploadImage(Long id, MultipartFile file) {
        Optional<InstitutionDto> opt = store.findInstitution(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            store.getInstitutionImage().put(id, file.getBytes());
            opt.get().setImagePath("/institutions/" + id + "/image");
            return ResponseEntity.ok(opt.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private InstitutionLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getInstitutionFiles().computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            InstitutionLinkedFileDto dto = InstitutionLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            store.findInstitution(parentId).ifPresent(i -> i.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private InstitutionMinDto toMin(InstitutionDto i) {
        return InstitutionMinDto.builder()
                .id(i.getId()).code(i.getCode()).status(i.getStatus())
                .imagePath(i.getImagePath()).originalFileName(i.getOriginalFileName())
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
        Optional<InstitutionDto> opt = store.findInstitution(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().setFileCategory(category);
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteFile(Long parentId) {
        Optional<InstitutionDto> opt = store.findInstitution(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().setOriginalFileName(null);
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteImage(Long id) {
        Optional<InstitutionDto> opt = store.findInstitution(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        store.getInstitutionImage().remove(id);
        opt.get().setImagePath(null);
        return ResponseEntity.ok(true);
    }
}