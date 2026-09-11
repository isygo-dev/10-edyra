package eu.isygoit.service.edyra;

import eu.isygoit.api.AcademicPeriodUnifiedService;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodLinkedFileDto;
import eu.isygoit.enums.IEnumAcademicPeriodType;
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
public class AcademicPeriodMockService implements AcademicPeriodUnifiedService {

    private final List<AcademicPeriodDto> periods = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong fileIdGenerator = new AtomicLong(1L);

    // Map: parentId -> (fileId -> file content as byte[])
    private final Map<Long, Map<Long, byte[]>> fileStorage = new HashMap<>();
    // Map: parentId -> list of linked file DTOs (metadata)
    private final Map<Long, List<AcademicPeriodLinkedFileDto>> fileMetadata = new HashMap<>();

    public AcademicPeriodMockService() {
        initMockData();
    }

    // ------------------------------------------------------------------
    // Mock data — 5 school years × 3 trimesters, ordered chronologically
    // ------------------------------------------------------------------

    private void initMockData() {
        long id = 1L;

        // ─── 2023-2024 (SY2023) ───────────────────────────────────────────
        periods.add(period(id++, "2023-T1", "T1 - Trimestre 1",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2023",
                LocalDate.of(2023, 9, 1), LocalDate.of(2023, 12, 15), false));
        periods.add(period(id++, "2023-T2", "T2 - Trimestre 2",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2023",
                LocalDate.of(2024, 1, 5), LocalDate.of(2024, 4, 10), false));
        periods.add(period(id++, "2023-T3", "T3 - Trimestre 3",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2023",
                LocalDate.of(2024, 4, 20), LocalDate.of(2024, 6, 30), false));

        // ─── 2024-2025 (SY2024) ───────────────────────────────────────────
        periods.add(period(id++, "2024-T1", "T1 - Trimestre 1",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2024",
                LocalDate.of(2024, 9, 1), LocalDate.of(2024, 12, 15), false));
        periods.add(period(id++, "2024-T2", "T2 - Trimestre 2",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2024",
                LocalDate.of(2025, 1, 5), LocalDate.of(2025, 4, 10), false));
        periods.add(period(id++, "2024-T3", "T3 - Trimestre 3",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2024",
                LocalDate.of(2025, 4, 20), LocalDate.of(2025, 6, 30), false));

        // ─── 2025-2026 (SY2025) — active ──────────────────────────────────
        periods.add(period(id++, "2025-T1", "T1 - Trimestre 1",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2025",
                LocalDate.of(2025, 9, 1), LocalDate.of(2025, 12, 15), true));
        periods.add(period(id++, "2025-T2", "T2 - Trimestre 2",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2025",
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 4, 10), true));
        periods.add(period(id++, "2025-T3", "T3 - Trimestre 3",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2025",
                LocalDate.of(2026, 4, 20), LocalDate.of(2026, 6, 30), true));

        // ─── 2026-2027 (SY2026) ───────────────────────────────────────────
        periods.add(period(id++, "2026-T1", "T1 - Trimestre 1",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2026",
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), false));
        periods.add(period(id++, "2026-T2", "T2 - Trimestre 2",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2026",
                LocalDate.of(2027, 1, 5), LocalDate.of(2027, 4, 10), false));
        periods.add(period(id++, "2026-T3", "T3 - Trimestre 3",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2026",
                LocalDate.of(2027, 4, 20), LocalDate.of(2027, 6, 30), false));

        // ─── 2027-2028 (SY2027) ───────────────────────────────────────────
        periods.add(period(id++, "2027-T1", "T1 - Trimestre 1",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2027",
                LocalDate.of(2027, 9, 1), LocalDate.of(2027, 12, 15), false));
        periods.add(period(id++, "2027-T2", "T2 - Trimestre 2",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2027",
                LocalDate.of(2028, 1, 5), LocalDate.of(2028, 4, 10), false));
        periods.add(period(id++, "2027-T3", "T3 - Trimestre 3",
                IEnumAcademicPeriodType.Types.TRIMESTER, "SY2027",
                LocalDate.of(2028, 4, 20), LocalDate.of(2028, 6, 30), false));

        idGenerator.set(id);

        periods.forEach(p -> {
            fileStorage.put(p.getId(), new HashMap<>());
            fileMetadata.put(p.getId(), new ArrayList<>());
        });
    }

    /**
     * Compact builder helper — sets the school year by code.
     */
    private AcademicPeriodDto period(long id, String code, String name,
                                     IEnumAcademicPeriodType.Types type,
                                     String schoolYearCode,
                                     LocalDate startDate, LocalDate endDate,
                                     boolean active) {
        return AcademicPeriodDto.builder()
                .id(id)
                .code(code)
                .name(name)
                .type(type)
                .schoolYear(schoolYearCode)
                .startDate(startDate)
                .endDate(endDate)
                .active(active)
                .additionalFiles(new ArrayList<>())
                .build();
    }

    // ========== IMappedCrudFetchApi ==========

    @Override
    public ResponseEntity<List<AcademicPeriodDto>> findAllList() {
        return ResponseEntity.ok(periods.stream()
                .map(this::toMinDto)
                .collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<AcademicPeriodDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(periods));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<AcademicPeriodDto>> findAll(Integer page, Integer size) {
        List<AcademicPeriodDto> list = periods.stream()
                .map(this::toMinDto)
                .collect(Collectors.toList());
        return buildPaginatedResponse(list, page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<AcademicPeriodDto>> findAllFull(Integer page, Integer size) {
        return buildPaginatedResponse(new ArrayList<>(periods), page, size);
    }

    @Override
    public ResponseEntity<AcademicPeriodDto> findById(Long id) {
        return periods.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) periods.size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<AcademicPeriodDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        List<AcademicPeriodDto> filtered = new ArrayList<>(periods);
        return buildPaginatedResponse(filtered, page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        Map<String, String> criteria = new HashMap<>();
        criteria.put("name", "String (exact match)");
        criteria.put("code", "String (exact match)");
        criteria.put("type", "Enum — see IEnumAcademicPeriodType.Types "
                + "(YEAR, SEMESTER, TRIMESTER, QUARTER, TERM, BIMESTER, MODULE)");
        criteria.put("schoolYear", "String (school year code, exact match)");
        criteria.put("active", "Boolean (true/false)");
        return ResponseEntity.ok(criteria);
    }

    // ========== IMappedCrudPersistApi ==========

    @Override
    public ResponseEntity<AcademicPeriodDto> create(AcademicPeriodDto object) {
        if (object.getId() != null && existsById(object.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        object.setId(idGenerator.getAndIncrement());
        object.setAdditionalFiles(new ArrayList<>());
        periods.add(object);
        fileStorage.put(object.getId(), new HashMap<>());
        fileMetadata.put(object.getId(), new ArrayList<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(object);
    }

    @Override
    public ResponseEntity<List<AcademicPeriodDto>> createBatch(List<AcademicPeriodDto> objects) {
        List<AcademicPeriodDto> created = new ArrayList<>();
        for (AcademicPeriodDto dto : objects) {
            if (dto.getId() == null || !existsById(dto.getId())) {
                dto.setId(idGenerator.getAndIncrement());
                dto.setAdditionalFiles(new ArrayList<>());
                periods.add(dto);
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
    public ResponseEntity<AcademicPeriodDto> update(Long id, AcademicPeriodDto object) {
        if (!existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        object.setId(id);
        int index = -1;
        for (int i = 0; i < periods.size(); i++) {
            if (periods.get(i).getId().equals(id)) {
                index = i;
                break;
            }
        }
        if (index == -1) {
            return ResponseEntity.notFound().build();
        }
        if (object.getAdditionalFiles() == null) {
            object.setAdditionalFiles(fileMetadata.getOrDefault(id, new ArrayList<>()));
        } else {
            fileMetadata.put(id, object.getAdditionalFiles());
        }
        periods.set(index, object);
        return ResponseEntity.ok(object);
    }

    // ========== IMappedCrudDeleteApi ==========

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (!existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        periods.removeIf(p -> p.getId().equals(id));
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
                periods.removeIf(p -> p.getId().equals(id));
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
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = fileStorage.get(parentId);
        if (files == null || !files.containsKey(fileId)) return ResponseEntity.notFound().build();
        files.remove(fileId);
        List<AcademicPeriodLinkedFileDto> meta = fileMetadata.get(parentId);
        if (meta != null) meta.removeIf(f -> f.getId().equals(fileId));
        AcademicPeriodDto parent = findById(parentId).getBody();
        if (parent != null && parent.getAdditionalFiles() != null) {
            parent.getAdditionalFiles().removeIf(f -> f.getId().equals(fileId));
        }
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long parentId, Long fileId, Long version) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = fileStorage.get(parentId);
        if (files == null || !files.containsKey(fileId)) return ResponseEntity.notFound().build();
        byte[] content = files.get(fileId);
        AcademicPeriodLinkedFileDto meta = fileMetadata.get(parentId).stream()
                .filter(f -> f.getId().equals(fileId))
                .findFirst()
                .orElse(null);
        if (meta == null) return ResponseEntity.notFound().build();
        ByteArrayResource resource = new ByteArrayResource(content);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(org.springframework.http.MediaType.parseMediaType(meta.getMimetype()))
                .body(resource);
    }

    @Override
    public ResponseEntity<List<AcademicPeriodLinkedFileDto>> uploadAdditionalFiles(
            Long parentId, MultipartFile[] files) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        List<AcademicPeriodLinkedFileDto> uploaded = new ArrayList<>();
        for (MultipartFile file : files) {
            uploaded.add(uploadSingleFile(parentId, file));
        }
        return ResponseEntity.ok(uploaded);
    }

    @Override
    public ResponseEntity<List<AcademicPeriodLinkedFileDto>> uploadAdditionalFile(
            Long parentId, MultipartFile file) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        AcademicPeriodLinkedFileDto dto = uploadSingleFile(parentId, file);
        return ResponseEntity.ok(Collections.singletonList(dto));
    }

    private AcademicPeriodLinkedFileDto uploadSingleFile(Long parentId, MultipartFile file) {
        try {
            Long fileId = fileIdGenerator.getAndIncrement();
            byte[] content = file.getBytes();
            fileStorage.computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, content);

            AcademicPeriodLinkedFileDto dto = AcademicPeriodLinkedFileDto.builder()
                    .id(fileId)
                    .originalFileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .mimetype(file.getContentType())
                    .version(1L)
                    .build();
            fileMetadata.computeIfAbsent(parentId, k -> new ArrayList<>()).add(dto);

            AcademicPeriodDto parent = findById(parentId).getBody();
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
        return periods.stream().anyMatch(p -> p.getId().equals(id));
    }

    private AcademicPeriodDto toMinDto(AcademicPeriodDto full) {
        return AcademicPeriodDto.builder()
                .id(full.getId())
                .code(full.getCode())
                .name(full.getName())
                .type(full.getType())
                .schoolYear(full.getSchoolYear())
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