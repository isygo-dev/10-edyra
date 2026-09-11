package eu.isygoit.service.edyra;

import eu.isygoit.api.SchoolLevelUnifiedService;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelLinkedFileDto;
import eu.isygoit.enums.IEnumSchoolCycle;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Profile("test")
@Service
public class SchoolLevelMockService implements SchoolLevelUnifiedService {

    private final List<SchoolLevelDto> levels = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong fileIdGenerator = new AtomicLong(1L);

    // Map: parentId -> (fileId -> file content as byte[])
    private final Map<Long, Map<Long, byte[]>> fileStorage = new HashMap<>();
    // Map: parentId -> list of linked file DTOs (metadata)
    private final Map<Long, List<SchoolLevelLinkedFileDto>> fileMetadata = new HashMap<>();

    public SchoolLevelMockService() {
        initMockData();
    }

    private void initMockData() {
        levels.add(SchoolLevelDto.builder()
                .id(1L).name("CP").code("CP")
                .description("Cours Préparatoire — première année du primaire")
                .cycle(IEnumSchoolCycle.Types.ELEMENTARY)
                .orderIndex(1).minAge(6).maxAge(7)
                .startGrade("CP").endGrade("CP")
                .capacity(120).colorCode("#F59E0B").icon("child-care")
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());

        levels.add(SchoolLevelDto.builder()
                .id(2L).name("CE1").code("CE1")
                .description("Cours Élémentaire 1ère année")
                .cycle(IEnumSchoolCycle.Types.ELEMENTARY)
                .orderIndex(2).minAge(7).maxAge(8)
                .startGrade("CE1").endGrade("CE1")
                .capacity(120).colorCode("#F59E0B").icon("child-care")
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());

        levels.add(SchoolLevelDto.builder()
                .id(3L).name("CE2").code("CE2")
                .description("Cours Élémentaire 2ème année")
                .cycle(IEnumSchoolCycle.Types.ELEMENTARY)
                .orderIndex(3).minAge(8).maxAge(9)
                .startGrade("CE2").endGrade("CE2")
                .capacity(120).colorCode("#F59E0B").icon("child-care")
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());

        levels.add(SchoolLevelDto.builder()
                .id(4L).name("CM1").code("CM1")
                .description("Cours Moyen 1ère année")
                .cycle(IEnumSchoolCycle.Types.ELEMENTARY)
                .orderIndex(4).minAge(9).maxAge(10)
                .startGrade("CM1").endGrade("CM1")
                .capacity(120).colorCode("#F59E0B").icon("child-care")
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());

        levels.add(SchoolLevelDto.builder()
                .id(5L).name("CM2").code("CM2")
                .description("Cours Moyen 2ème année — fin du primaire")
                .cycle(IEnumSchoolCycle.Types.ELEMENTARY)
                .orderIndex(5).minAge(10).maxAge(11)
                .startGrade("CM2").endGrade("CM2")
                .capacity(120).colorCode("#F59E0B").icon("child-care")
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());

        levels.add(SchoolLevelDto.builder()
                .id(6L).name("6ème").code("6")
                .description("Sixième — première année du collège")
                .cycle(IEnumSchoolCycle.Types.MIDDLE)
                .orderIndex(6).minAge(11).maxAge(12)
                .startGrade("6ème").endGrade("6ème")
                .capacity(150).colorCode("#3B82F6").icon("school")
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());

        levels.add(SchoolLevelDto.builder()
                .id(7L).name("5ème").code("5")
                .description("Cinquième")
                .cycle(IEnumSchoolCycle.Types.MIDDLE)
                .orderIndex(7).minAge(12).maxAge(13)
                .startGrade("5ème").endGrade("5ème")
                .capacity(150).colorCode("#3B82F6").icon("school")
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());

        levels.add(SchoolLevelDto.builder()
                .id(8L).name("4ème").code("4")
                .description("Quatrième")
                .cycle(IEnumSchoolCycle.Types.MIDDLE)
                .orderIndex(8).minAge(13).maxAge(14)
                .startGrade("4ème").endGrade("4ème")
                .capacity(150).colorCode("#3B82F6").icon("school")
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());

        levels.add(SchoolLevelDto.builder()
                .id(9L).name("3ème").code("3")
                .description("Troisième — fin du collège")
                .cycle(IEnumSchoolCycle.Types.MIDDLE)
                .orderIndex(9).minAge(14).maxAge(15)
                .startGrade("3ème").endGrade("3ème")
                .capacity(150).colorCode("#3B82F6").icon("school")
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());

        levels.add(SchoolLevelDto.builder()
                .id(10L).name("Seconde").code("2ND")
                .description("Seconde — première année du lycée")
                .cycle(IEnumSchoolCycle.Types.HIGH)
                .orderIndex(10).minAge(15).maxAge(16)
                .startGrade("2nde").endGrade("2nde")
                .capacity(200).colorCode("#8B5CF6").icon("workspace-premium")
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());

        levels.add(SchoolLevelDto.builder()
                .id(11L).name("Première").code("1ERE")
                .description("Première")
                .cycle(IEnumSchoolCycle.Types.HIGH)
                .orderIndex(11).minAge(16).maxAge(17)
                .startGrade("1ère").endGrade("1ère")
                .capacity(200).colorCode("#8B5CF6").icon("workspace-premium")
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());

        levels.add(SchoolLevelDto.builder()
                .id(12L).name("Terminale").code("TLE")
                .description("Terminale — dernière année du lycée")
                .cycle(IEnumSchoolCycle.Types.HIGH)
                .orderIndex(12).minAge(17).maxAge(18)
                .startGrade("Tle").endGrade("Tle")
                .capacity(200).colorCode("#8B5CF6").icon("workspace-premium")
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build());

        idGenerator.set(13L);

        // Initialize file maps for each level
        levels.forEach(l -> {
            fileStorage.put(l.getId(), new HashMap<>());
            fileMetadata.put(l.getId(), new ArrayList<>());
        });
    }

    // ========== IMappedCrudFetchApi ==========

    @Override
    public ResponseEntity<List<SchoolLevelDto>> findAllList() {
        return ResponseEntity.ok(levels.stream()
                .map(this::toMinDto)
                .collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<SchoolLevelDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(levels));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolLevelDto>> findAll(Integer page, Integer size) {
        List<SchoolLevelDto> list = levels.stream()
                .map(this::toMinDto)
                .collect(Collectors.toList());
        return buildPaginatedResponse(list, page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolLevelDto>> findAllFull(Integer page, Integer size) {
        return buildPaginatedResponse(new ArrayList<>(levels), page, size);
    }

    @Override
    public ResponseEntity<SchoolLevelDto> findById(Long id) {
        return levels.stream()
                .filter(l -> l.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) levels.size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolLevelDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        // Simple filtering simulation: ignore criteria for mock, return all
        List<SchoolLevelDto> filtered = new ArrayList<>(levels);
        return buildPaginatedResponse(filtered, page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        Map<String, String> criteria = new HashMap<>();
        criteria.put("name", "String (exact match)");
        criteria.put("code", "String (exact match)");
        criteria.put("cycle", "Enum (ELEMENTARY / MIDDLE / HIGH)");
        criteria.put("active", "Boolean (true/false)");
        return ResponseEntity.ok(criteria);
    }

    // ========== IMappedCrudPersistApi ==========

    @Override
    public ResponseEntity<SchoolLevelDto> create(SchoolLevelDto object) {
        if (object.getId() != null && existsById(object.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        object.setId(idGenerator.getAndIncrement());
        object.setAdditionalFiles(new ArrayList<>());
        levels.add(object);
        fileStorage.put(object.getId(), new HashMap<>());
        fileMetadata.put(object.getId(), new ArrayList<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(object);
    }

    @Override
    public ResponseEntity<List<SchoolLevelDto>> createBatch(List<SchoolLevelDto> objects) {
        List<SchoolLevelDto> created = new ArrayList<>();
        for (SchoolLevelDto dto : objects) {
            if (dto.getId() == null || !existsById(dto.getId())) {
                dto.setId(idGenerator.getAndIncrement());
                dto.setAdditionalFiles(new ArrayList<>());
                levels.add(dto);
                fileStorage.put(dto.getId(), new HashMap<>());
                fileMetadata.put(dto.getId(), new ArrayList<>());
                created.add(dto);
            }
        }
        if (created.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<SchoolLevelDto> update(Long id, SchoolLevelDto object) {
        if (!existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        object.setId(id);
        int index = -1;
        for (int i = 0; i < levels.size(); i++) {
            if (levels.get(i).getId().equals(id)) {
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
            fileMetadata.put(id, object.getAdditionalFiles());
        }
        levels.set(index, object);
        return ResponseEntity.ok(object);
    }

    // ========== IMappedCrudDeleteApi ==========

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (!existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        levels.removeIf(l -> l.getId().equals(id));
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
                levels.removeIf(l -> l.getId().equals(id));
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
        List<SchoolLevelLinkedFileDto> meta = fileMetadata.get(parentId);
        if (meta != null) {
            meta.removeIf(f -> f.getId().equals(fileId));
        }
        SchoolLevelDto parent = findById(parentId).getBody();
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
        Map<Long, byte[]> files = fileStorage.get(parentId);
        if (files == null || !files.containsKey(fileId)) {
            return ResponseEntity.notFound().build();
        }
        byte[] content = files.get(fileId);
        SchoolLevelLinkedFileDto meta = fileMetadata.get(parentId).stream()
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
    public ResponseEntity<List<SchoolLevelLinkedFileDto>> uploadAdditionalFiles(
            Long parentId, MultipartFile[] files) {
        if (!existsById(parentId)) {
            return ResponseEntity.notFound().build();
        }
        List<SchoolLevelLinkedFileDto> uploaded = new ArrayList<>();
        for (MultipartFile file : files) {
            uploaded.add(uploadSingleFile(parentId, file));
        }
        return ResponseEntity.ok(uploaded);
    }

    @Override
    public ResponseEntity<List<SchoolLevelLinkedFileDto>> uploadAdditionalFile(
            Long parentId, MultipartFile file) {
        if (!existsById(parentId)) {
            return ResponseEntity.notFound().build();
        }
        SchoolLevelLinkedFileDto dto = uploadSingleFile(parentId, file);
        return ResponseEntity.ok(Collections.singletonList(dto));
    }

    // Helper for single file upload
    private SchoolLevelLinkedFileDto uploadSingleFile(Long parentId, MultipartFile file) {
        try {
            Long fileId = fileIdGenerator.getAndIncrement();
            byte[] content = file.getBytes();
            fileStorage.computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, content);

            SchoolLevelLinkedFileDto dto = SchoolLevelLinkedFileDto.builder()
                    .id(fileId)
                    .originalFileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .mimetype(file.getContentType())
                    .version(1L)
                    .build();
            fileMetadata.computeIfAbsent(parentId, k -> new ArrayList<>()).add(dto);

            SchoolLevelDto parent = findById(parentId).getBody();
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
        return levels.stream().anyMatch(l -> l.getId().equals(id));
    }

    private SchoolLevelDto toMinDto(SchoolLevelDto full) {
        // Minimal DTO omits additionalFiles (heavy payload)
        return SchoolLevelDto.builder()
                .id(full.getId())
                .name(full.getName())
                .code(full.getCode())
                .description(full.getDescription())
                .cycle(full.getCycle())
                .orderIndex(full.getOrderIndex())
                .minAge(full.getMinAge())
                .maxAge(full.getMaxAge())
                .startGrade(full.getStartGrade())
                .endGrade(full.getEndGrade())
                .capacity(full.getCapacity())
                .colorCode(full.getColorCode())
                .icon(full.getIcon())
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