package eu.isygoit.edyra.mock;

import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodLinkedFileDto;
import eu.isygoit.enums.IEnumAcademicPeriodType;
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
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Profile("test")
@Service
public class AcademicPeriodMockService implements AcademicPeriodFacadeServiceApi {

    private final List<AcademicPeriodDto> periods = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong fileIdGenerator = new AtomicLong(1L);

    private static final String[][] FILE_TEMPLATES = {

            // ── PDF ─────────────────────────────────────────────────────
            {"Calendrier scolaire.pdf", "application/pdf",
                    "Calendrier officiel : dates de rentrée, vacances, examens, conseils de classe."},

            {"Règlement intérieur.pdf", "application/pdf",
                    "Règlement intérieur adopté par le conseil d'administration."},

            {"Procès-verbal conseil.pdf", "application/pdf",
                    "PV du conseil d'administration — approbation du calendrier, budget, projets."},

            {"Rapport d'activité.pdf", "application/pdf",
                    "Bilan pédagogique, taux de réussite, actions menées, perspectives."},

            // ── Word ────────────────────────────────────────────────────
            {"Note de service.docx",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "Note de service relative à l'organisation des évaluations."},

            {"Circulaire interne.docx",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "Circulaire interne de la direction — procédures d'absence, retards, discipline."},

            // ── Excel ───────────────────────────────────────────────────
            {"Planning examens.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "Salles;Date;Heure;Matière;Durée\nA101;2025-06-15;08:00;Maths;180"},

            {"Répartition classes.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "Classe;Effectif;Prof. principal\n6A;28;Mme Durand\n6B;25;M. Lefèvre"},

            // ── PowerPoint ──────────────────────────────────────────────
            {"Présentation trimestre.pptx",
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                    "Slide 1 — Bilan\nSlide 2 — Statistiques\nSlide 3 — Objectifs\nSlide 4 — Calendrier"},

            // ── Images ──────────────────────────────────────────────────
            {"Photo salle polyvalente.jpg", "image/jpeg",
                    "(binary placeholder — JPEG photo of the multipurpose room)"},

            {"Affiche portes ouvertes.png", "image/png",
                    "(binary placeholder — poster for the open day)"},

            // ── Text / CSV ──────────────────────────────────────────────
            {"Liste présences.csv", "text/csv",
                    "Nom;Prénom;Classe;Absence\nDupont;Alice;6A;0\nMartin;Bob;6B;2"},

            {"Notes de service.txt", "text/plain",
                    "Notes internes, points à relayer en conseil des professeurs."}
    };
    /**
     * parentId → (fileId → raw bytes)
     */
    private final Map<Long, Map<Long, byte[]>> fileStorage = new HashMap<>();

    // ==================================================================
    // Linked-file templates — name, mimetype, placeholder content
    // ==================================================================
    // The pool is larger than the max number of files per period, so
    // different periods get different file mixes.
    /** parentId → list of linked-file metadata DTOs */
    private final Map<Long, List<AcademicPeriodLinkedFileDto>> fileMetadata = new HashMap<>();

    // ==================================================================
    // Bootstrap
    // ==================================================================

    public AcademicPeriodMockService() {
        initMockData();
        seedLinkedFiles();
    }

    // ------------------------------------------------------------------
    // Mock data — 5 school years × 3 trimesters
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

    // ==================================================================
    // Linked files — seeding
    // ==================================================================

    /**
     * Attaches 3 to 5 linked files to every academic period, drawing from
     * {@link #FILE_TEMPLATES}. Each period gets a deterministic slice of the
     * template pool based on its id, so no two consecutive periods carry the
     * exact same list, and every MIME type in the pool is used at least once
     * across the whole dataset.
     */
    private void seedLinkedFiles() {

        int totalFiles = 0;

        for (AcademicPeriodDto p : periods) {
            int count = pickFileCount(p.getId());            // 3, 4 or 5
            int offset = (int) ((p.getId() - 1) % FILE_TEMPLATES.length);

            // Attach `count` distinct templates, rotating through the pool.
            Set<Integer> usedIndexes = new LinkedHashSet<>();
            for (int i = 0; i < count; i++) {
                int idx = (offset + i) % FILE_TEMPLATES.length;
                while (usedIndexes.contains(idx)) {
                    idx = (idx + 1) % FILE_TEMPLATES.length;
                }
                usedIndexes.add(idx);

                String[] tpl = FILE_TEMPLATES[idx];
                attachFile(p, tpl[0], tpl[1], tpl[2], i);
                totalFiles++;
            }
        }

        log.info("AcademicPeriodMockService seeded {} linked files across {} periods",
                totalFiles, periods.size());
    }

    /**
     * Deterministic 3, 4 or 5 based on the parent id — 3 by default, 4 for %3, 5 for %5.
     */
    private int pickFileCount(Long id) {
        if (id == null) return 3;
        if (id % 5L == 0L) return 5;
        if (id % 3L == 0L) return 4;
        return 3;
    }

    /**
     * Registers a file both in the byte storage and in the metadata list of
     * the parent period.
     *
     * @param variant index used to vary the generated size across files of the same period
     */
    private void attachFile(AcademicPeriodDto parent,
                            String originalFileName,
                            String mimetype,
                            String placeholder,
                            int variant) {
        byte[] content = mockContent(placeholder, variant);
        Long fileId = fileIdGenerator.getAndIncrement();

        // Byte storage
        fileStorage.computeIfAbsent(parent.getId(), k -> new HashMap<>()).put(fileId, content);

        // Metadata + DTO
        AcademicPeriodLinkedFileDto dto = AcademicPeriodLinkedFileDto.builder()
                .id(fileId)
                .originalFileName(originalFileName)
                .size((long) content.length)
                .mimetype(mimetype)
                .version(1L)
                .build();

        fileMetadata.computeIfAbsent(parent.getId(), k -> new ArrayList<>()).add(dto);

        if (parent.getAdditionalFiles() == null) {
            parent.setAdditionalFiles(new ArrayList<>());
        }
        parent.getAdditionalFiles().add(dto);
    }

    /**
     * Builds a deterministic pseudo-binary payload whose size varies across
     * several ranges so the UI shows realistic "12.3 KB", "1.2 MB", … labels.
     *
     * <p>Sizes cycle through 4 buckets, driven by the placeholder hash and the
     * variant index:</p>
     * <ul>
     *     <li>Small    — 4 to 32 KB</li>
     *     <li>Medium   — 128 to 640 KB</li>
     *     <li>Large    — 1.1 to 2.6 MB</li>
     *     <li>Very large — 5 to 9 MB</li>
     * </ul>
     */
    private byte[] mockContent(String placeholder, int variant) {
        String body = placeholder == null ? "placeholder" : placeholder;
        int bucket = Math.floorMod(body.hashCode() + variant, 4);

        int targetBytes = switch (bucket) {
            case 0 -> 4_096 + Math.floorMod(body.hashCode(), 28_672);              // 4–32 KB
            case 1 -> 131_072 + Math.floorMod(body.hashCode(), 524_288);           // 128–640 KB
            case 2 -> 1_150_000 + Math.floorMod(body.hashCode(), 1_500_000);       // 1.1–2.6 MB
            default -> 5_000_000 + Math.floorMod(body.hashCode(), 4_000_000);      // 5–9 MB
        };

        // Build content by repeating the placeholder body; much faster than
        // String.format for multi-megabyte buffers.
        StringBuilder sb = new StringBuilder(targetBytes + body.length());
        while (sb.length() < targetBytes) {
            sb.append(body).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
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
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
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