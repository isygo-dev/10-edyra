package eu.isygoit.service.edyra;

import eu.isygoit.api.InstitutionFacadeServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.InstitutionDto;
import eu.isygoit.dto.data.InstitutionLinkedFileDto;
import eu.isygoit.dto.data.InstitutionMinDto;
import eu.isygoit.dto.data.InstitutionProfileDto;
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
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Profile("test")
@Service
public class InstitutionMockService implements InstitutionFacadeServiceApi {

    private final List<InstitutionDto> institutions = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong fileIdGenerator = new AtomicLong(1L);

    // ─── Multi-file storage ────────────────────────────────────────────────
    // parentId -> (fileId -> content)
    private final Map<Long, Map<Long, byte[]>> multiFileStorage = new HashMap<>();
    // parentId -> list of linked-file metadata
    private final Map<Long, List<InstitutionLinkedFileDto>> multiFileMetadata = new HashMap<>();

    // ─── Single file storage (one file per institution) ───────────────────
    private final Map<Long, byte[]> singleFileContent = new HashMap<>();
    private final Map<Long, InstitutionLinkedFileDto> singleFileMetadata = new HashMap<>();

    // ─── Image storage (one image per institution) ────────────────────────
    private final Map<Long, byte[]> imageContent = new HashMap<>();
    private final Map<Long, InstitutionLinkedFileDto> imageMetadata = new HashMap<>();

    public InstitutionMockService() {
        initMockData();
    }

    // ==================================================================
    // Mock data
    // ==================================================================

    private void initMockData() {
        long id = 1L;

        institutions.add(institution(id++,
                "UDP",
                "Université de Paris",
                "Université Paris Cité",
                "Université pluridisciplinaire de renommée internationale",
                "UNIVERSITY", "PUBLIC", "EPSCP",
                "75000", "Paris", "France",
                true));

        institutions.add(institution(id++,
                "LHI",
                "Lycée Henri IV",
                "Lycée Henri IV",
                "Lycée d'excellence préparant aux grandes écoles",
                "HIGH_SCHOOL", "PUBLIC", "EPLE",
                "75005", "Paris", "France",
                true));

        institutions.add(institution(id++,
                "CJM",
                "Collège Jean Moulin",
                "Collège Jean Moulin",
                "Collège public d'enseignement général",
                "MIDDLE_SCHOOL", "PUBLIC", "EPLE",
                "69000", "Lyon", "France",
                true));

        institutions.add(institution(id++,
                "EPJF",
                "École primaire Jules Ferry",
                "École Jules Ferry",
                "École élémentaire publique",
                "PRIMARY_SCHOOL", "PUBLIC", "EPLE",
                "33000", "Bordeaux", "France",
                true));

        institutions.add(institution(id++,
                "CLP",
                "Crèche Les Petits",
                "Crèche Les Petits",
                "Crèche collective pour enfants de 0 à 3 ans",
                "NURSERY", "PRIVATE", "ASSOCIATION",
                "44000", "Nantes", "France",
                true));

        institutions.add(institution(id++,
                "CFP",
                "Centre de formation professionnelle",
                "CFP Formation",
                "Formation pour adultes et apprentis",
                "VOCATIONAL", "PRIVATE", "SARL",
                "31000", "Toulouse", "France",
                false));

        idGenerator.set(id);

        // Initialize per-institution multi-file maps
        institutions.forEach(i -> {
            multiFileStorage.put(i.getId(), new HashMap<>());
            multiFileMetadata.put(i.getId(), new ArrayList<>());
        });
    }

    /**
     * Compact builder helper so the mock data stays readable.
     */
    private InstitutionDto institution(long id,
                                       String code,
                                       String displayName,
                                       String legalName,
                                       String description,
                                       String type,
                                       String fundingType,
                                       String legalForm,
                                       String postalCode,
                                       String city,
                                       String country,
                                       boolean active) {
        return InstitutionDto.builder()
                .id(id)
                .code(code)
                .active(active)
                .additionalFiles(new ArrayList<>())
                .institutionProfile(InstitutionProfileDto.builder()
                        .displayName(displayName)
                        .legalName(legalName)
                        .shortName(displayName)
                        .institutionCode(code)
                        .institutionType(type)
                        .fundingType(fundingType)
                        .legalForm(legalForm)
                        .description(description)
                        .city(city)
                        .postalCode(postalCode)
                        .country(country)
                        .foundedYear(1800 + (int) id * 10)
                        .establishedDate(LocalDate.of(1800 + (int) id * 10, 1, 1))
                        .defaultLanguage("fr")
                        .timezone("Europe/Paris")
                        .dateFormat("dd/MM/yyyy")
                        .showPoweredBy(true)
                        .maintenanceMode(false)
                        .build())
                .build();
    }

    // ==================================================================
    // IMappedCrudFetchApi
    // ==================================================================

    @Override
    public ResponseEntity<List<InstitutionMinDto>> findAllList() {
        return ResponseEntity.ok(institutions.stream()
                .map(this::toMinDto)
                .collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<InstitutionDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(institutions));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<InstitutionMinDto>> findAll(Integer page, Integer size) {
        List<InstitutionMinDto> list = institutions.stream()
                .map(this::toMinDto)
                .collect(Collectors.toList());
        return buildPaginatedResponse(list, page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<InstitutionDto>> findAllFull(Integer page, Integer size) {
        return buildPaginatedResponse(new ArrayList<>(institutions), page, size);
    }

    @Override
    public ResponseEntity<InstitutionDto> findById(Long id) {
        return institutions.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) institutions.size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<InstitutionDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        // Mock: ignore criteria, return all
        List<InstitutionDto> filtered = new ArrayList<>(institutions);
        return buildPaginatedResponse(filtered, page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        Map<String, String> criteria = new HashMap<>();
        criteria.put("code", "String (exact match)");
        criteria.put("active", "Boolean (true/false)");
        criteria.put("institutionProfile.displayName", "String (contains)");
        criteria.put("institutionProfile.legalName", "String (contains)");
        criteria.put("institutionProfile.institutionType", "String (exact match)");
        criteria.put("institutionProfile.fundingType", "String (exact match)");
        criteria.put("institutionProfile.city", "String (contains)");
        criteria.put("institutionProfile.country", "String (exact match)");
        return ResponseEntity.ok(criteria);
    }

    // ==================================================================
    // IMappedCrudPersistApi
    // ==================================================================

    @Override
    public ResponseEntity<InstitutionDto> create(InstitutionDto object) {
        if (object.getId() != null && existsById(object.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        object.setId(idGenerator.getAndIncrement());
        if (object.getAdditionalFiles() == null) {
            object.setAdditionalFiles(new ArrayList<>());
        }
        institutions.add(object);
        multiFileStorage.put(object.getId(), new HashMap<>());
        multiFileMetadata.put(object.getId(), new ArrayList<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(object);
    }

    @Override
    public ResponseEntity<List<InstitutionDto>> createBatch(List<InstitutionDto> objects) {
        List<InstitutionDto> created = new ArrayList<>();
        for (InstitutionDto dto : objects) {
            if (dto.getId() == null || !existsById(dto.getId())) {
                dto.setId(idGenerator.getAndIncrement());
                if (dto.getAdditionalFiles() == null) {
                    dto.setAdditionalFiles(new ArrayList<>());
                }
                institutions.add(dto);
                multiFileStorage.put(dto.getId(), new HashMap<>());
                multiFileMetadata.put(dto.getId(), new ArrayList<>());
                created.add(dto);
            }
        }
        if (created.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<InstitutionDto> update(Long id, InstitutionDto object) {
        int index = indexOf(id);
        if (index == -1) {
            return ResponseEntity.notFound().build();
        }
        object.setId(id);
        // Preserve existing additional files if not provided in update
        if (object.getAdditionalFiles() == null) {
            object.setAdditionalFiles(multiFileMetadata.getOrDefault(id, new ArrayList<>()));
        } else {
            multiFileMetadata.put(id, object.getAdditionalFiles());
        }
        // Preserve original file name if not provided
        if (object.getOriginalFileName() == null) {
            object.setOriginalFileName(institutions.get(index).getOriginalFileName());
        }
        // Preserve image path if not provided
        if (object.getImagePath() == null) {
            object.setImagePath(institutions.get(index).getImagePath());
        }
        institutions.set(index, object);
        return ResponseEntity.ok(object);
    }

    // ==================================================================
    // IMappedCrudDeleteApi
    // ==================================================================

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (!existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        institutions.removeIf(i -> i.getId().equals(id));
        multiFileStorage.remove(id);
        multiFileMetadata.remove(id);
        singleFileContent.remove(id);
        singleFileMetadata.remove(id);
        imageContent.remove(id);
        imageMetadata.remove(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        boolean anyRemoved = false;
        for (Long id : ids) {
            if (existsById(id)) {
                institutions.removeIf(i -> i.getId().equals(id));
                multiFileStorage.remove(id);
                multiFileMetadata.remove(id);
                singleFileContent.remove(id);
                singleFileMetadata.remove(id);
                imageContent.remove(id);
                imageMetadata.remove(id);
                anyRemoved = true;
            }
        }
        return anyRemoved ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ==================================================================
    // IMappedMultiFileApi — additional files
    // ==================================================================

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long parentId, Long fileId) {
        if (!existsById(parentId)) {
            return ResponseEntity.notFound().build();
        }
        Map<Long, byte[]> files = multiFileStorage.get(parentId);
        if (files == null || !files.containsKey(fileId)) {
            return ResponseEntity.notFound().build();
        }
        files.remove(fileId);
        List<InstitutionLinkedFileDto> meta = multiFileMetadata.get(parentId);
        if (meta != null) {
            meta.removeIf(f -> f.getId().equals(fileId));
        }
        InstitutionDto parent = findById(parentId).getBody();
        if (parent != null && parent.getAdditionalFiles() != null) {
            parent.getAdditionalFiles().removeIf(f -> f.getId().equals(fileId));
        }
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long parentId, Long fileId, Long version) {
        if (!existsById(parentId)) {
            return ResponseEntity.notFound().build();
        }
        Map<Long, byte[]> files = multiFileStorage.get(parentId);
        if (files == null || !files.containsKey(fileId)) {
            return ResponseEntity.notFound().build();
        }
        InstitutionLinkedFileDto meta = multiFileMetadata.getOrDefault(parentId, List.of()).stream()
                .filter(f -> f.getId().equals(fileId))
                .findFirst()
                .orElse(null);
        if (meta == null) {
            return ResponseEntity.notFound().build();
        }
        return buildDownloadResponse(files.get(fileId), meta);
    }

    @Override
    public ResponseEntity<List<InstitutionLinkedFileDto>> uploadAdditionalFiles(
            Long parentId, MultipartFile[] files) {
        if (!existsById(parentId)) {
            return ResponseEntity.notFound().build();
        }
        List<InstitutionLinkedFileDto> uploaded = new ArrayList<>();
        for (MultipartFile file : files) {
            uploaded.add(uploadSingleAdditionalFile(parentId, file));
        }
        return ResponseEntity.ok(uploaded);
    }

    @Override
    public ResponseEntity<List<InstitutionLinkedFileDto>> uploadAdditionalFile(
            Long parentId, MultipartFile file) {
        if (!existsById(parentId)) {
            return ResponseEntity.notFound().build();
        }
        InstitutionLinkedFileDto dto = uploadSingleAdditionalFile(parentId, file);
        return ResponseEntity.ok(Collections.singletonList(dto));
    }

    private InstitutionLinkedFileDto uploadSingleAdditionalFile(Long parentId, MultipartFile file) {
        try {
            Long fileId = fileIdGenerator.getAndIncrement();
            byte[] content = file.getBytes();
            multiFileStorage.computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, content);

            InstitutionLinkedFileDto dto = InstitutionLinkedFileDto.builder()
                    .id(fileId)
                    .originalFileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .mimetype(file.getContentType())
                    .version(1L)
                    .build();
            multiFileMetadata.computeIfAbsent(parentId, k -> new ArrayList<>()).add(dto);

            // Keep parent DTO in sync
            InstitutionDto parent = findById(parentId).getBody();
            if (parent != null) {
                if (parent.getAdditionalFiles() == null) {
                    parent.setAdditionalFiles(new ArrayList<>());
                }
                parent.getAdditionalFiles().add(dto);
            }
            return dto;
        } catch (IOException e) {
            log.error("Failed to upload additional file", e);
            throw new RuntimeException("Failed to upload additional file", e);
        }
    }

    // ==================================================================
    // IMappedFileApi — one file per institution
    // ==================================================================

    @Override
    public ResponseEntity<Resource> downloadFile(Long id, Long version) {
        if (!existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        byte[] content = singleFileContent.get(id);
        InstitutionLinkedFileDto meta = singleFileMetadata.get(id);
        if (content == null || meta == null) {
            return ResponseEntity.notFound().build();
        }
        return buildDownloadResponse(content, meta);
    }

    @Override
    public ResponseEntity<InstitutionDto> uploadFile(Long id, MultipartFile file) {
        int index = indexOf(id);
        if (index == -1) {
            return ResponseEntity.notFound().build();
        }
        try {
            byte[] content = file.getBytes();
            singleFileContent.put(id, content);

            InstitutionLinkedFileDto meta = InstitutionLinkedFileDto.builder()
                    .id(id) // single file → use parent id as file id
                    .originalFileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .mimetype(file.getContentType())
                    .version(1L)
                    .build();
            singleFileMetadata.put(id, meta);

            InstitutionDto dto = institutions.get(index);
            dto.setOriginalFileName(file.getOriginalFilename());
            return ResponseEntity.ok(dto);
        } catch (IOException e) {
            log.error("Failed to upload file", e);
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    @Override
    public ResponseEntity<InstitutionDto> createWithFile(MultipartFile file, InstitutionDto dto) {
        ResponseEntity<InstitutionDto> created = create(dto);
        if (created.getStatusCode() == HttpStatus.CREATED && created.getBody() != null) {
            uploadFile(created.getBody().getId(), file);
        }
        return created;
    }

    @Override
    public ResponseEntity<InstitutionDto> updateWithFile(Long id, MultipartFile file, InstitutionDto dto) {
        ResponseEntity<InstitutionDto> updated = update(id, dto);
        if (updated.getStatusCode() == HttpStatus.OK) {
            uploadFile(id, file);
        }
        return updated;
    }

    // ==================================================================
    // IMappedImageApi — one image per institution
    // ==================================================================

    @Override
    public ResponseEntity<Resource> downloadImage(Long id) throws IOException {
        if (!existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        byte[] content = imageContent.get(id);
        InstitutionLinkedFileDto meta = imageMetadata.get(id);
        if (content == null || meta == null) {
            return ResponseEntity.notFound().build();
        }
        return buildDownloadResponse(content, meta);
    }

    @Override
    public ResponseEntity<?> createWithImage(MultipartFile file, InstitutionDto dto) {
        ResponseEntity<InstitutionDto> created = create(dto);
        if (created.getStatusCode() == HttpStatus.CREATED && created.getBody() != null) {
            uploadImage(created.getBody().getId(), file);
        }
        return created;
    }

    @Override
    public ResponseEntity<?> updateWithImage(Long id, MultipartFile file, InstitutionDto dto) {
        ResponseEntity<InstitutionDto> updated = update(id, dto);
        if (updated.getStatusCode() == HttpStatus.OK) {
            uploadImage(id, file);
        }
        return updated;
    }

    @Override
    public ResponseEntity<InstitutionDto> uploadImage(Long id, MultipartFile file) {
        int index = indexOf(id);
        if (index == -1) {
            return ResponseEntity.notFound().build();
        }
        try {
            byte[] content = file.getBytes();
            imageContent.put(id, content);

            InstitutionLinkedFileDto meta = InstitutionLinkedFileDto.builder()
                    .id(id)
                    .originalFileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .mimetype(file.getContentType())
                    .version(1L)
                    .build();
            imageMetadata.put(id, meta);

            InstitutionDto dto = institutions.get(index);
            dto.setImagePath("/institutions/" + id + "/image");
            return ResponseEntity.ok(dto);
        } catch (IOException e) {
            log.error("Failed to upload image", e);
            throw new RuntimeException("Failed to upload image", e);
        }
    }

    // ==================================================================
    // Helper methods
    // ==================================================================

    private boolean existsById(Long id) {
        return institutions.stream().anyMatch(i -> i.getId().equals(id));
    }

    private int indexOf(Long id) {
        for (int i = 0; i < institutions.size(); i++) {
            if (institutions.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Build the minimal DTO — only fields present on {@link InstitutionMinDto}.
     * Heavy profile / additional-files payload is intentionally omitted.
     */
    private InstitutionMinDto toMinDto(InstitutionDto full) {
        return InstitutionMinDto.builder()
                .id(full.getId())
                .code(full.getCode())
                .active(full.getActive())
                .imagePath(full.getImagePath())
                .originalFileName(full.getOriginalFileName())
                .build();
    }

    /**
     * Build a download response with proper filename + content type.
     */
    private ResponseEntity<Resource> buildDownloadResponse(byte[] content, InstitutionLinkedFileDto meta) {
        ByteArrayResource resource = new ByteArrayResource(content);
        String filename = meta.getOriginalFileName() != null ? meta.getOriginalFileName() : "file";
        String mime = meta.getMimetype() != null ? meta.getMimetype() : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(mime))
                .body(resource);
    }

    private <T> ResponseEntity<PaginatedResponseDto<T>> buildPaginatedResponse(
            List<T> fullList, Integer page, Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;
        int total = fullList.size();
        int fromIndex = Math.min(pageNum * pageSize, total);
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<T> content = (fromIndex < toIndex) ? fullList.subList(fromIndex, toIndex) : Collections.emptyList();
        PaginatedResponseDto<T> response = PaginatedResponseDto.<T>builder()
                .content(content)
                .pageNumber(pageNum)
                .pageSize(pageSize)
                .totalElements((long) total)
                .totalPages((int) Math.ceil((double) total / pageSize))
                .build();
        return ResponseEntity.ok(response);
    }
}