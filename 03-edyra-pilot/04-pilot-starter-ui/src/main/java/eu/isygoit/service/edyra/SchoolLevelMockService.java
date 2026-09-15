package eu.isygoit.service.edyra;

import eu.isygoit.api.SchoolLevelFacadeServiceApi;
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
public class SchoolLevelMockService implements SchoolLevelFacadeServiceApi {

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

    // ------------------------------------------------------------------
    // Mock data — one entry per school cycle, ordered by pedagogical stage
    // ------------------------------------------------------------------

    private void initMockData() {
        long id = 1L;

        // ─── Early childhood (0–6) ─────────────────────────────────────────
        levels.add(level(id++,
                "Crèche", "CRE",
                "Accueil collectif des jeunes enfants de moins de 3 ans",
                IEnumSchoolCycle.Types.INFANT,
                1, 0, 1, "–", "–",
                30, "#FBBF24", "CHILD_CARE"));

        levels.add(level(id++,
                "Halte-garderie", "HGR",
                "Mode d'accueil ponctuel pour la petite enfance",
                IEnumSchoolCycle.Types.TODDLER,
                2, 1, 3, "–", "–",
                25, "#F59E0B", "CHILD"));

        levels.add(level(id++,
                "Maternelle", "MAT",
                "École maternelle — petite, moyenne et grande section",
                IEnumSchoolCycle.Types.PRESCHOOL,
                3, 3, 6, "PS", "GS",
                90, "#F97316", "CHILD_CARE"));

        // ─── Compulsory education (6–18) ───────────────────────────────────
        levels.add(level(id++,
                "Primaire", "PRI",
                "École élémentaire — du CP au CM2",
                IEnumSchoolCycle.Types.ELEMENTARY,
                4, 6, 11, "CP", "CM2",
                150, "#10B981", "SCHOOL"));

        levels.add(level(id++,
                "Collège", "COL",
                "Cycle collège — de la 6ème à la 3ème",
                IEnumSchoolCycle.Types.MIDDLE,
                5, 11, 15, "6ème", "3ème",
                300, "#3B82F6", "SCHOOL"));

        levels.add(level(id++,
                "Lycée", "LYC",
                "Cycle lycée — de la 2nde à la Terminale",
                IEnumSchoolCycle.Types.HIGH,
                6, 15, 18, "2nde", "Terminale",
                280, "#6366F1", "WORKSPACE_PREMIUM"));

        // ─── Higher education (18–28) ──────────────────────────────────────
        levels.add(level(id++,
                "Licence", "LIC",
                "Cycle licence — L1, L2, L3 (180 crédits ECTS)",
                IEnumSchoolCycle.Types.UNDERGRADUATE,
                7, 18, 21, "L1", "L3",
                200, "#8B5CF6", "ACADEMY_CAP"));

        levels.add(level(id++,
                "Master", "MST",
                "Cycle master — M1, M2 (120 crédits ECTS)",
                IEnumSchoolCycle.Types.GRADUATE,
                8, 21, 24, "M1", "M2",
                120, "#A855F7", "GRADUATION_CAP"));

        levels.add(level(id++,
                "Doctorat", "DOC",
                "Cycle doctoral — thèse et soutenance",
                IEnumSchoolCycle.Types.DOCTORATE,
                9, 24, 28, "D1", "D3",
                40, "#D946EF", "STAR"));

        // ─── Adult & continuing education (18+) ────────────────────────────
        levels.add(level(id++,
                "Formation professionnelle", "FPR",
                "Parcours de qualification et de reconversion professionnelle",
                IEnumSchoolCycle.Types.PROFESSIONAL,
                10, 18, 65, "–", "–",
                60, "#14B8A6", "TOOLS"));

        levels.add(level(id++,
                "Formation continue", "FCO",
                "Formation continue tout au long de la vie professionnelle",
                IEnumSchoolCycle.Types.CONTINUING_ED,
                11, 18, 65, "–", "–",
                80, "#0891B2", "REFRESH"));

        levels.add(level(id++,
                "Formation pour adultes", "FAD",
                "Reprise d'études et formation pour adultes en reprise",
                IEnumSchoolCycle.Types.ADULT_LEARNING,
                12, 18, 65, "–", "–",
                50, "#06B6D4", "LIGHTBULB"));

        // ─── Senior & lifelong learning (65+) ──────────────────────────────
        levels.add(level(id++,
                "Université du 3ᵉ âge", "U3A",
                "Programmes d'apprentissage et de culture pour seniors",
                IEnumSchoolCycle.Types.SENIOR_LEARNING,
                13, 65, 120, "–", "–",
                100, "#64748B", "GLOBE"));

        idGenerator.set(id);

        // Initialize file maps for each level
        levels.forEach(l -> {
            fileStorage.put(l.getId(), new HashMap<>());
            fileMetadata.put(l.getId(), new ArrayList<>());
        });
    }

    /**
     * Compact builder helper so the mock data stays readable.
     */
    private SchoolLevelDto level(long id, String name, String code, String description,
                                 IEnumSchoolCycle.Types cycle,
                                 int orderIndex, int minAge, int maxAge,
                                 String startGrade, String endGrade,
                                 int capacity, String colorCode, String icon) {
        return SchoolLevelDto.builder()
                .id(id)
                .name(name)
                .code(code)
                .description(description)
                .cycle(cycle)
                .orderIndex(orderIndex)
                .minAge(minAge)
                .maxAge(maxAge)
                .startGrade(startGrade)
                .endGrade(endGrade)
                .capacity(capacity)
                .colorCode(colorCode)
                .icon(icon)
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build();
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
        criteria.put("cycle", "Enum — see IEnumSchoolCycle.Types "
                + "(INFANT, TODDLER, PRESCHOOL, ELEMENTARY, MIDDLE, HIGH, "
                + "UNDERGRADUATE, GRADUATE, DOCTORATE, PROFESSIONAL, "
                + "ADULT_LEARNING, CONTINUING_ED, SENIOR_LEARNING)");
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