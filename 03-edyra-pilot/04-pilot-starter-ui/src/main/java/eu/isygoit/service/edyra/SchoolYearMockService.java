package eu.isygoit.service.edyra;

import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearLinkedFileDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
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
public class SchoolYearMockService implements SchoolYearFacadeServiceApi {

    private final List<SchoolYearDto> years = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong fileIdGenerator = new AtomicLong(1L);

    // Map: parentId -> (fileId -> file content as byte[])
    private final Map<Long, Map<Long, byte[]>> fileStorage = new HashMap<>();
    // Map: parentId -> list of linked file DTOs (metadata)
    private final Map<Long, List<SchoolYearLinkedFileDto>> fileMetadata = new HashMap<>();

    public SchoolYearMockService() {
        initMockData();
    }

    private void initMockData() {
        years.add(SchoolYearDto.builder()
                .id(1L)
                .name("2025-2026")
                .startDate(LocalDate.of(2025, 9, 1))
                .endDate(LocalDate.of(2026, 6, 30))
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());
        years.add(SchoolYearDto.builder()
                .id(2L)
                .name("2024-2025")
                .startDate(LocalDate.of(2024, 9, 1))
                .endDate(LocalDate.of(2025, 6, 30))
                .active(false)
                .additionalFiles(new ArrayList<>())
                .build());
        years.add(SchoolYearDto.builder()
                .id(3L)
                .name("2026-2027")
                .startDate(LocalDate.of(2026, 9, 1))
                .endDate(LocalDate.of(2027, 6, 30))
                .active(false)
                .additionalFiles(new ArrayList<>())
                .build());
        years.add(SchoolYearDto.builder()
                .id(4L)
                .name("2023-2024")
                .startDate(LocalDate.of(2023, 9, 1))
                .endDate(LocalDate.of(2024, 6, 30))
                .active(false)
                .additionalFiles(new ArrayList<>())
                .build());
        years.add(SchoolYearDto.builder()
                .id(5L)
                .name("2027-2028")
                .startDate(LocalDate.of(2027, 9, 1))
                .endDate(LocalDate.of(2028, 6, 30))
                .active(false)
                .additionalFiles(new ArrayList<>())
                .build());
        idGenerator.set(6L);
        // Initialize file maps for each year
        years.forEach(y -> {
            fileStorage.put(y.getId(), new HashMap<>());
            fileMetadata.put(y.getId(), new ArrayList<>());
        });
    }

    // ========== IMappedCrudFetchApi ==========

    @Override
    public ResponseEntity<List<SchoolYearDto>> findAllList() {
        return ResponseEntity.ok(years.stream()
                .map(this::toMinDto)
                .collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<SchoolYearDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(years));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolYearDto>> findAll(Integer page, Integer size) {
        List<SchoolYearDto> list = years.stream()
                .map(this::toMinDto)
                .collect(Collectors.toList());
        return buildPaginatedResponse(list, page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolYearDto>> findAllFull(Integer page, Integer size) {
        return buildPaginatedResponse(new ArrayList<>(years), page, size);
    }

    @Override
    public ResponseEntity<SchoolYearDto> findById(Long id) {
        return years.stream()
                .filter(y -> y.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) years.size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolYearDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        // Simple filtering simulation: ignore criteria for mock, return all
        // In a real implementation you would parse criteria and filter.
        List<SchoolYearDto> filtered = new ArrayList<>(years);
        return buildPaginatedResponse(filtered, page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        // Return dummy criteria info
        Map<String, String> criteria = new HashMap<>();
        criteria.put("name", "String (exact match)");
        criteria.put("active", "Boolean (true/false)");
        return ResponseEntity.ok(criteria);
    }

    // ========== IMappedCrudPersistApi ==========

    @Override
    public ResponseEntity<SchoolYearDto> create(SchoolYearDto object) {
        if (object.getId() != null && existsById(object.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        object.setId(idGenerator.getAndIncrement());
        object.setAdditionalFiles(new ArrayList<>()); // ensure list exists
        years.add(object);
        // Initialize file maps for this new entity
        fileStorage.put(object.getId(), new HashMap<>());
        fileMetadata.put(object.getId(), new ArrayList<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(object);
    }

    @Override
    public ResponseEntity<List<SchoolYearDto>> createBatch(List<SchoolYearDto> objects) {
        List<SchoolYearDto> created = new ArrayList<>();
        for (SchoolYearDto dto : objects) {
            if (dto.getId() == null || !existsById(dto.getId())) {
                dto.setId(idGenerator.getAndIncrement());
                dto.setAdditionalFiles(new ArrayList<>());
                years.add(dto);
                fileStorage.put(dto.getId(), new HashMap<>());
                fileMetadata.put(dto.getId(), new ArrayList<>());
                created.add(dto);
            } else {
                // Conflict – skip or throw; we'll skip for mock simplicity
                // but we'll return conflict status? For mock we'll just skip.
            }
        }
        if (created.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<SchoolYearDto> update(Long id, SchoolYearDto object) {
        if (!existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        // Ensure ID matches
        object.setId(id);
        int index = -1;
        for (int i = 0; i < years.size(); i++) {
            if (years.get(i).getId().equals(id)) {
                index = i;
                break;
            }
        }
        if (index == -1) {
            return ResponseEntity.notFound().build();
        }
        // Preserve existing additional files if not provided in update
        if (object.getAdditionalFiles() == null) {
            object.setAdditionalFiles(fileMetadata.getOrDefault(id, new ArrayList<>()));
        } else {
            // Update file metadata if provided (though normally handled via separate endpoints)
            fileMetadata.put(id, object.getAdditionalFiles());
        }
        years.set(index, object);
        return ResponseEntity.ok(object);
    }

    // ========== IMappedCrudDeleteApi ==========

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (!existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        years.removeIf(y -> y.getId().equals(id));
        fileStorage.remove(id);
        fileMetadata.remove(id);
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
                years.removeIf(y -> y.getId().equals(id));
                fileStorage.remove(id);
                fileMetadata.remove(id);
                anyRemoved = true;
            }
        }
        return anyRemoved ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ========== IMappedMultiFileApi ==========

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long parentId, Long fileId) {
        if (!existsById(parentId)) {
            return ResponseEntity.notFound().build();
        }
        Map<Long, byte[]> files = fileStorage.get(parentId);
        if (files == null || !files.containsKey(fileId)) {
            return ResponseEntity.notFound().build();
        }
        files.remove(fileId);
        // Remove from metadata
        List<SchoolYearLinkedFileDto> meta = fileMetadata.get(parentId);
        if (meta != null) {
            meta.removeIf(f -> f.getId().equals(fileId));
        }
        // Also remove from the DTO's additionalFiles list for consistency
        findById(parentId).getBody().getAdditionalFiles().removeIf(f -> f.getId().equals(fileId));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long parentId, Long fileId, Long version) {
        if (!existsById(parentId)) {
            return ResponseEntity.notFound().build();
        }
        Map<Long, byte[]> files = fileStorage.get(parentId);
        if (files == null || !files.containsKey(fileId)) {
            return ResponseEntity.notFound().build();
        }
        byte[] content = files.get(fileId);
        // Find metadata to get original filename and mimetype
        SchoolYearLinkedFileDto meta = fileMetadata.get(parentId).stream()
                .filter(f -> f.getId().equals(fileId))
                .findFirst()
                .orElse(null);
        if (meta == null) {
            return ResponseEntity.notFound().build();
        }
        ByteArrayResource resource = new ByteArrayResource(content);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(org.springframework.http.MediaType.parseMediaType(meta.getMimetype()))
                .body(resource);
    }

    @Override
    public ResponseEntity<List<SchoolYearLinkedFileDto>> uploadAdditionalFiles(
            Long parentId, MultipartFile[] files) {
        if (!existsById(parentId)) {
            return ResponseEntity.notFound().build();
        }
        List<SchoolYearLinkedFileDto> uploaded = new ArrayList<>();
        for (MultipartFile file : files) {
            uploaded.add(uploadSingleFile(parentId, file));
        }
        return ResponseEntity.ok(uploaded);
    }

    @Override
    public ResponseEntity<List<SchoolYearLinkedFileDto>> uploadAdditionalFile(
            Long parentId, MultipartFile file) {
        if (!existsById(parentId)) {
            return ResponseEntity.notFound().build();
        }
        SchoolYearLinkedFileDto dto = uploadSingleFile(parentId, file);
        return ResponseEntity.ok(Collections.singletonList(dto));
    }

    // Helper for single file upload
    private SchoolYearLinkedFileDto uploadSingleFile(Long parentId, MultipartFile file) {
        try {
            Long fileId = fileIdGenerator.getAndIncrement();
            byte[] content = file.getBytes();
            // Store content
            fileStorage.computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, content);
            // Create metadata DTO
            SchoolYearLinkedFileDto dto = SchoolYearLinkedFileDto.builder()
                    .id(fileId)
                    .originalFileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .mimetype(file.getContentType())
                    .version(1L) // mock version
                    .build();
            // Store metadata
            fileMetadata.computeIfAbsent(parentId, k -> new ArrayList<>()).add(dto);
            // Also add to the parent DTO's additionalFiles
            SchoolYearDto parent = findById(parentId).getBody();
            if (parent != null) {
                if (parent.getAdditionalFiles() == null) {
                    parent.setAdditionalFiles(new ArrayList<>());
                }
                parent.getAdditionalFiles().add(dto);
            }
            return dto;
        } catch (IOException e) {
            log.error("Failed to upload file", e);
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    // ========== Helper methods ==========

    private boolean existsById(Long id) {
        return years.stream().anyMatch(y -> y.getId().equals(id));
    }

    private SchoolYearDto toMinDto(SchoolYearDto full) {
        // For minimal DTO we omit additionalFiles (or any other heavy fields)
        return SchoolYearDto.builder()
                .id(full.getId())
                .name(full.getName())
                .startDate(full.getStartDate())
                .endDate(full.getEndDate())
                .active(full.getActive())
                .build();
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