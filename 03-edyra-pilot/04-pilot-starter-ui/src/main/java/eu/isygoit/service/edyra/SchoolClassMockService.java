package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumSchoolCycle;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * In-memory mock service for {@link SchoolClassDto}.
 * <p>
 * Populates a full range of school classes across the entire
 * {@link IEnumSchoolCycle} spectrum — from {@code ELEMENTARY} to
 * {@code DOCTORATE} — referencing shared {@link SchoolLevelDto} and
 * {@link SchoolYearDto} instances so the DTO graph mirrors the JPA graph.
 */
@Slf4j
@Service
public class SchoolClassMockService {

    /* ==================================================================
     * In-memory storage
     * ================================================================== */

    /** Shared pool of school levels (as the real DB would return them). */
    private final Map<String, SchoolLevelDto> levelsByCode = new LinkedHashMap<>();

    /** Shared pool of school years (as the real DB would return them). */
    private final Map<String, SchoolYearDto> yearsByCode = new LinkedHashMap<>();

    /** The school classes themselves. */
    private final List<SchoolClassDto> classes = new ArrayList<>();

    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong levelIdGenerator = new AtomicLong(1L);
    private final AtomicLong yearIdGenerator = new AtomicLong(1L);

    public SchoolClassMockService() {
        initLevels();
        initYears();
        initClasses();
    }

    /* ==================================================================
     * Reference data — school levels
     * ================================================================== */

    private void initLevels() {
        // ── ELEMENTARY (6–11) ─────────────────────────────────────────
        addLevel("CP",   "CP",       IEnumSchoolCycle.Types.ELEMENTARY, 6, 6, 7);
        addLevel("CE1",  "CE1",      IEnumSchoolCycle.Types.ELEMENTARY, 5, 7, 8);
        addLevel("CE2",  "CE2",      IEnumSchoolCycle.Types.ELEMENTARY, 4, 8, 9);
        addLevel("CM1",  "CM1",      IEnumSchoolCycle.Types.ELEMENTARY, 3, 9, 10);
        addLevel("CM2",  "CM2",      IEnumSchoolCycle.Types.ELEMENTARY, 2, 10, 11);

        // ── MIDDLE (11–15) ────────────────────────────────────────────
        addLevel("G6",   "6ème",     IEnumSchoolCycle.Types.MIDDLE, 4, 11, 12);
        addLevel("G5",   "5ème",     IEnumSchoolCycle.Types.MIDDLE, 3, 12, 13);
        addLevel("G4",   "4ème",     IEnumSchoolCycle.Types.MIDDLE, 2, 13, 14);
        addLevel("G3",   "3ème",     IEnumSchoolCycle.Types.MIDDLE, 1, 14, 15);

        // ── HIGH (15–18) ──────────────────────────────────────────────
        addLevel("SEC",  "Seconde",  IEnumSchoolCycle.Types.HIGH, 3, 15, 16);
        addLevel("PREM", "Première", IEnumSchoolCycle.Types.HIGH, 2, 16, 17);
        addLevel("TERM", "Terminale",IEnumSchoolCycle.Types.HIGH, 1, 17, 18);

        // ── HIGHER — UNDERGRADUATE (18–21) ────────────────────────────
        addLevel("L1",   "Licence 1", IEnumSchoolCycle.Types.UNDERGRADUATE, 3, 18, 19);
        addLevel("L2",   "Licence 2", IEnumSchoolCycle.Types.UNDERGRADUATE, 2, 19, 20);
        addLevel("L3",   "Licence 3", IEnumSchoolCycle.Types.UNDERGRADUATE, 1, 20, 21);

        // ── HIGHER — GRADUATE (21–24) ─────────────────────────────────
        addLevel("M1",   "Master 1",  IEnumSchoolCycle.Types.GRADUATE, 2, 21, 22);
        addLevel("M2",   "Master 2",  IEnumSchoolCycle.Types.GRADUATE, 1, 22, 23);

        // ── HIGHER — DOCTORATE (24–28) ────────────────────────────────
        addLevel("PHD",  "Doctorat",  IEnumSchoolCycle.Types.DOCTORATE, 1, 24, 28);
    }

    private void addLevel(String code, String name,
                          IEnumSchoolCycle.Types cycle,
                          int orderIndex, int minAge, int maxAge) {
        SchoolLevelDto dto = SchoolLevelDto.builder()
                .id(levelIdGenerator.getAndIncrement())
                .code(code)
                .name(name)
                .description(name + " — " + cycle.label())
                .cycle(cycle)
                .orderIndex(orderIndex)
                .minAge(minAge)
                .maxAge(maxAge)
                .startGrade(name)
                .endGrade(name)
                .capacity(500)
                .colorCode(colorFor(cycle))
                .icon(iconFor(cycle))
                .active(true)
                .additionalFiles(new ArrayList<>())
                .build();
        levelsByCode.put(code, dto);
    }

    private String colorFor(IEnumSchoolCycle.Types cycle) {
        return switch (cycle.group()) {
            case EARLY_CHILDHOOD -> "#F59E0B";
            case COMPULSORY      -> "#3B82F6";
            case HIGHER          -> "#A855F7";
            case ADULT           -> "#0891B2";
            case SENIOR          -> "#EF4444";
        };
    }

    private String iconFor(IEnumSchoolCycle.Types cycle) {
        return switch (cycle.group()) {
            case EARLY_CHILDHOOD -> "baby";
            case COMPULSORY      -> "school";
            case HIGHER          -> "graduation-cap";
            case ADULT           -> "briefcase";
            case SENIOR          -> "book";
        };
    }

    /* ==================================================================
     * Reference data — school years
     * ================================================================== */

    private void initYears() {
        addYear("SY2023", "2023-2024",
                LocalDate.of(2023, 9, 1), LocalDate.of(2024, 6, 30), false);
        addYear("SY2024", "2024-2025",
                LocalDate.of(2024, 9, 1), LocalDate.of(2025, 6, 30), false);
        addYear("SY2025", "2025-2026",
                LocalDate.of(2025, 9, 1), LocalDate.of(2026, 6, 30), true);
    }

    private void addYear(String code, String name,
                         LocalDate start, LocalDate end, boolean active) {
        SchoolYearDto dto = SchoolYearDto.builder()
                .id(yearIdGenerator.getAndIncrement())
                .code(code)
                .name(name)
                .startDate(start)
                .endDate(end)
                .active(active)
                .additionalFiles(new ArrayList<>())
                .build();
        yearsByCode.put(code, dto);
    }

    /* ==================================================================
     * Mock classes — full education journey
     * ================================================================== */

    private void initClasses() {
        /* ── ELEMENTARY — SY2025 ──────────────────────────────────────── */
        addClass("CE2 A",  "CE2",  "SY2025", "Primaire",   "CE2 A",                                    28, 26, IEnumClassStatus.Types.ACTIVE);
        addClass("CM1 A",  "CM1",  "SY2025", "Primaire",   "CM1 A",                                    28, 25, IEnumClassStatus.Types.ACTIVE);
        addClass("CM2 A",  "CM2",  "SY2025", "Primaire",   "CM2 A — préparation 6ème",                 28, 26, IEnumClassStatus.Types.ACTIVE);

        /* ── MIDDLE — SY2025 ─────────────────────────────────────────── */
        addClass("6A",     "G6",   "SY2025", "Générale",   "6A option anglais renforcé",               30, 28, IEnumClassStatus.Types.ACTIVE);
        addClass("6B",     "G6",   "SY2025", "Bilingue",   "6B bilingue anglais-allemand",             30, 25, IEnumClassStatus.Types.ACTIVE);
        addClass("5D",     "G5",   "SY2025", "Sportive",   "5D sportive — section natation",           30, 24, IEnumClassStatus.Types.ACTIVE);
        addClass("4C",     "G4",   "SY2025", "Générale",   "4C option latin",                          28, 28, IEnumClassStatus.Types.ACTIVE);
        addClass("3A",     "G3",   "SY2025", "Générale",   "3A préparation brevet",                    30, 29, IEnumClassStatus.Types.ACTIVE);
        addClass("3B",     "G3",   "SY2025", "Générale",   "3B bilangue anglais-espagnol",             30, 27, IEnumClassStatus.Types.ACTIVE);

        /* ── HIGH — SY2025 ───────────────────────────────────────────── */
        addClass("Seconde 1",   "SEC",  "SY2025", "Générale",     "Seconde générale — parcours classique", 35, 33, IEnumClassStatus.Types.ACTIVE);
        addClass("Seconde 2",   "SEC",  "SY2025", "Européenne",   "Seconde euro anglais",                  35, 32, IEnumClassStatus.Types.ACTIVE);
        addClass("Première S1", "PREM", "SY2025", "Scientifique", "Première S — spécialité mathématiques", 32, 30, IEnumClassStatus.Types.ACTIVE);
        addClass("Terminale A", "TERM", "SY2025", "Générale",     "Terminale Bac général",                 32, 30, IEnumClassStatus.Types.ACTIVE);
        addClass("Terminale B", "TERM", "SY2025", "Littéraire",   "Terminale Bac littéraire",              28, 26, IEnumClassStatus.Types.ACTIVE);

        /* ── HIGHER — SY2025 ─────────────────────────────────────────── */
        addClass("L1 Info A",   "L1",   "SY2025", "Informatique", "Licence 1 Informatique — groupe A",     60, 55, IEnumClassStatus.Types.ACTIVE);
        addClass("L2 Info A",   "L2",   "SY2025", "Informatique", "Licence 2 Informatique — groupe A",     60, 48, IEnumClassStatus.Types.ACTIVE);
        addClass("L3 Info A",   "L3",   "SY2025", "Informatique", "Licence 3 Informatique — groupe A",     50, 42, IEnumClassStatus.Types.ACTIVE);
        addClass("M1 DataScience", "M1", "SY2025", "Data Science", "Master 1 Data Science",                40, 35, IEnumClassStatus.Types.ACTIVE);
        addClass("M2 DataScience", "M2", "SY2025", "Data Science", "Master 2 Data Science",                40, 28, IEnumClassStatus.Types.ACTIVE);
        addClass("Doctorat CS",    "PHD","SY2025", "Recherche",    "Doctorat en informatique",             15, 11, IEnumClassStatus.Types.ACTIVE);

        /* ── Historical years — SY2024 ────────────────────────────────── */
        addClass("6A-2024",        "G6",  "SY2024", "Générale",   "6A promotion 2024",                      30, 30, IEnumClassStatus.Types.ARCHIVED);
        addClass("Terminale-2024", "TERM","SY2024", "Générale",   "Terminale Bac général — promotion 2024", 32, 32, IEnumClassStatus.Types.GRADUATED);

        /* ── Historical years — SY2023 ────────────────────────────────── */
        addClass("Terminale-2023", "TERM","SY2023", "Générale",   "Terminale Bac général — promotion 2023", 32, 32, IEnumClassStatus.Types.GRADUATED);
    }

    private void addClass(String name,
                          String levelCode,
                          String yearCode,
                          String section,
                          String description,
                          int maxStudents,
                          int studentCount,
                          IEnumClassStatus.Types status) {

        SchoolLevelDto level = levelsByCode.get(levelCode);
        SchoolYearDto year = yearsByCode.get(yearCode);
        if (level == null) throw new IllegalArgumentException("Unknown level code: " + levelCode);
        if (year == null) throw new IllegalArgumentException("Unknown year code: " + yearCode);

        SchoolClassDto dto = SchoolClassDto.builder()
                .id(idGenerator.getAndIncrement())
                .name(name)
                .section(section)
                .description(description)
                .maxStudents(maxStudents)
                .level(level)
                .schoolYear(year)
                .status(status)
                .studentCount(studentCount)
                .build();
        classes.add(dto);
    }

    /* ==================================================================
     * Public API — CRUD
     * ================================================================== */

    public List<SchoolClassDto> findAll() {
        return new ArrayList<>(classes);
    }

    public Optional<SchoolClassDto> findById(Long id) {
        return classes.stream().filter(c -> Objects.equals(c.getId(), id)).findFirst();
    }

    public SchoolClassDto save(SchoolClassDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            if (dto.getStatus() == null) dto.setStatus(IEnumClassStatus.Types.ACTIVE);
            if (dto.getStudentCount() == null) dto.setStudentCount(0);
            classes.add(dto);
            return dto;
        }

        int index = indexOf(dto.getId());
        if (index == -1) {
            throw new NoSuchElementException("Classe non trouvée avec l'id : " + dto.getId());
        }
        SchoolClassDto current = classes.get(index);
        if (dto.getLevel() == null)      dto.setLevel(current.getLevel());
        if (dto.getSchoolYear() == null) dto.setSchoolYear(current.getSchoolYear());
        classes.set(index, dto);
        return dto;
    }

    public void deleteById(Long id) {
        classes.removeIf(c -> Objects.equals(c.getId(), id));
    }

    /* ==================================================================
     * Public API — queries
     * ================================================================== */

    public List<SchoolClassDto> findBySchoolYearCode(String schoolYearCode) {
        return classes.stream()
                .filter(c -> c.getSchoolYear() != null
                        && Objects.equals(c.getSchoolYear().getCode(), schoolYearCode))
                .collect(Collectors.toList());
    }

    public List<SchoolClassDto> findBySchoolYear(SchoolYearDto schoolYear) {
        return schoolYear == null ? List.of() : findBySchoolYearCode(schoolYear.getCode());
    }

    public List<SchoolClassDto> findByLevelCode(String levelCode) {
        return classes.stream()
                .filter(c -> c.getLevel() != null
                        && Objects.equals(c.getLevel().getCode(), levelCode))
                .collect(Collectors.toList());
    }

    public List<SchoolClassDto> findByLevel(SchoolLevelDto level) {
        return level == null ? List.of() : findByLevelCode(level.getCode());
    }

    /** Filters classes by an entire school cycle. Example: {@code MIDDLE}. */
    public List<SchoolClassDto> findByCycle(IEnumSchoolCycle.Types cycle) {
        if (cycle == null) return List.of();
        return classes.stream()
                .filter(c -> c.getLevel() != null
                        && c.getLevel().getCycle() == cycle)
                .collect(Collectors.toList());
    }

    /**
     * Filters classes by an entire school-cycle group.
     * <p>
     * Example: {@code findByCycleGroup(Group.COMPULSORY)} returns every class
     * from primary through high school.
     */
    public List<SchoolClassDto> findByCycleGroup(IEnumSchoolCycle.Group group) {
        if (group == null) return List.of();
        return classes.stream()
                .filter(c -> c.getLevel() != null
                        && c.getLevel().getCycle() != null
                        && c.getLevel().getCycle().group() == group)
                .collect(Collectors.toList());
    }

    public List<SchoolClassDto> findByStatus(IEnumClassStatus.Types status) {
        return classes.stream().filter(c -> c.getStatus() == status).collect(Collectors.toList());
    }

    public List<SchoolClassDto> findBySection(String section) {
        return classes.stream().filter(c -> Objects.equals(c.getSection(), section)).collect(Collectors.toList());
    }

    public List<SchoolLevelDto> findAllLevels() {
        return new ArrayList<>(levelsByCode.values());
    }

    public List<SchoolYearDto> findAllYears() {
        return new ArrayList<>(yearsByCode.values());
    }

    /* ==================================================================
     * Public API — business actions
     * ================================================================== */

    public SchoolClassDto duplicate(Long id) {
        SchoolClassDto src = findById(id)
                .orElseThrow(() -> new NoSuchElementException("Impossible de dupliquer la classe avec l'id : " + id));
        SchoolClassDto copy = SchoolClassDto.builder()
                .name(src.getName() + " (copie)")
                .section(src.getSection())
                .description(src.getDescription() != null ? src.getDescription() + " (copie)" : "(copie)")
                .maxStudents(src.getMaxStudents())
                .level(src.getLevel())
                .schoolYear(src.getSchoolYear())
                .status(IEnumClassStatus.Types.ACTIVE)
                .studentCount(0)
                .build();
        return save(copy);
    }

    public SchoolClassDto moveToSchoolYear(Long id, String newSchoolYearCode) {
        SchoolYearDto target = yearsByCode.get(newSchoolYearCode);
        if (target == null) throw new IllegalArgumentException("Unknown school year code: " + newSchoolYearCode);
        SchoolClassDto dto = findById(id)
                .orElseThrow(() -> new NoSuchElementException("Classe non trouvée avec l'id : " + id));
        dto.setSchoolYear(target);
        return save(dto);
    }

    public SchoolClassDto changeLevel(Long id, String newLevelCode) {
        SchoolLevelDto target = levelsByCode.get(newLevelCode);
        if (target == null) throw new IllegalArgumentException("Unknown level code: " + newLevelCode);
        SchoolClassDto dto = findById(id)
                .orElseThrow(() -> new NoSuchElementException("Classe non trouvée avec l'id : " + id));
        dto.setLevel(target);
        return save(dto);
    }

    /** Promotes a class to the next level (uses {@code orderIndex}). */
    public SchoolClassDto promote(Long id) {
        SchoolClassDto dto = findById(id)
                .orElseThrow(() -> new NoSuchElementException("Classe non trouvée avec l'id : " + id));
        SchoolLevelDto current = dto.getLevel();
        if (current == null) throw new IllegalStateException("Classe sans niveau : " + id);
        // Next level = smallest orderIndex strictly greater than current, within the same group
        levelsByCode.values().stream()
                .filter(l -> l.getCycle() != null && current.getCycle() != null)
                .filter(l -> l.getCycle().group() == current.getCycle().group())
                .filter(l -> l.getOrderIndex() != null
                        && current.getOrderIndex() != null
                        && l.getOrderIndex() < current.getOrderIndex())        // lower index = higher grade
                .min(Comparator.comparingInt(SchoolLevelDto::getOrderIndex))
                .ifPresentOrElse(dto::setLevel,
                        () -> { throw new IllegalStateException("Aucun niveau supérieur trouvé pour : " + current.getCode()); });
        return save(dto);
    }

    public SchoolClassDto archive(Long id) {
        SchoolClassDto dto = findById(id)
                .orElseThrow(() -> new NoSuchElementException("Classe non trouvée avec l'id : " + id));
        dto.setStatus(IEnumClassStatus.Types.ARCHIVED);
        return save(dto);
    }

    public SchoolClassDto graduate(Long id) {
        SchoolClassDto dto = findById(id)
                .orElseThrow(() -> new NoSuchElementException("Classe non trouvée avec l'id : " + id));
        dto.setStatus(IEnumClassStatus.Types.GRADUATED);
        return save(dto);
    }

    public SchoolClassDto activate(Long id) {
        SchoolClassDto dto = findById(id)
                .orElseThrow(() -> new NoSuchElementException("Classe non trouvée avec l'id : " + id));
        dto.setStatus(IEnumClassStatus.Types.ACTIVE);
        return save(dto);
    }

    /* ==================================================================
     * Helpers
     * ================================================================== */

    private int indexOf(Long id) {
        for (int i = 0; i < classes.size(); i++) {
            if (Objects.equals(classes.get(i).getId(), id)) return i;
        }
        return -1;
    }
}