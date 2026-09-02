package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.SchoolClassDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SchoolClassService {

    private final List<SchoolClassDto> classes = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public SchoolClassService() {
        initMockData();
    }

    private void initMockData() {
        classes.add(SchoolClassDto.builder().id(1L).name("6A").level("6ème").schoolYear("2025-2026")
                .section("Générale").description("6A option anglais renforcé").maxStudents(30).studentCount(28)
                .status(SchoolClassDto.ClassStatus.ACTIVE).build());
        classes.add(SchoolClassDto.builder().id(2L).name("6B").level("6ème").schoolYear("2025-2026")
                .section("Bilingue").description("6B bilingue").maxStudents(30).studentCount(25)
                .status(SchoolClassDto.ClassStatus.ACTIVE).build());
        classes.add(SchoolClassDto.builder().id(3L).name("4C").level("4ème").schoolYear("2025-2026")
                .section("Générale").description("4C latin").maxStudents(28).studentCount(28)
                .status(SchoolClassDto.ClassStatus.ACTIVE).build());
        classes.add(SchoolClassDto.builder().id(4L).name("Seconde 1").level("Seconde").schoolYear("2025-2026")
                .section("Générale").description("Seconde générale").maxStudents(35).studentCount(33)
                .status(SchoolClassDto.ClassStatus.ACTIVE).build());
        classes.add(SchoolClassDto.builder().id(5L).name("Terminale A").level("Terminale").schoolYear("2024-2025")
                .section("Générale").description("Terminale Bac général").maxStudents(32).studentCount(30)
                .status(SchoolClassDto.ClassStatus.GRADUATED).build());
        classes.add(SchoolClassDto.builder().id(6L).name("5D").level("5ème").schoolYear("2024-2025")
                .section("Sportive").description("5D sportive").maxStudents(30).studentCount(25)
                .status(SchoolClassDto.ClassStatus.ARCHIVED).build());
        classes.add(SchoolClassDto.builder().id(7L).name("3A").level("3ème").schoolYear("2025-2026")
                .section("Générale").description("3A brevet").maxStudents(30).studentCount(29)
                .status(SchoolClassDto.ClassStatus.ACTIVE).build());
        classes.add(SchoolClassDto.builder().id(8L).name("Première S1").level("Première").schoolYear("2025-2026")
                .section("Scientifique").description("Première S").maxStudents(32).studentCount(30)
                .status(SchoolClassDto.ClassStatus.ACTIVE).build());
        classes.add(SchoolClassDto.builder().id(9L).name("Terminale B").level("Terminale").schoolYear("2025-2026")
                .section("Littéraire").description("Terminale L").maxStudents(28).studentCount(26)
                .status(SchoolClassDto.ClassStatus.ACTIVE).build());
        classes.add(SchoolClassDto.builder().id(10L).name("3B").level("3ème").schoolYear("2025-2026")
                .section("Générale").description("3B bilangue").maxStudents(30).studentCount(27)
                .status(SchoolClassDto.ClassStatus.ACTIVE).build());
        classes.add(SchoolClassDto.builder().id(11L).name("Seconde 2").level("Seconde").schoolYear("2025-2026")
                .section("Générale").description("Seconde euro").maxStudents(35).studentCount(32)
                .status(SchoolClassDto.ClassStatus.ACTIVE).build());
        classes.add(SchoolClassDto.builder().id(12L).name("CM2 A").level("CM2").schoolYear("2025-2026")
                .section("Primaire").description("CM2 A").maxStudents(28).studentCount(26)
                .status(SchoolClassDto.ClassStatus.ACTIVE).build());
        idGenerator.set(13L);
    }

    public List<SchoolClassDto> findAll() {
        return new ArrayList<>(classes);
    }

    public Optional<SchoolClassDto> findById(Long id) {
        return classes.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();
    }

    public SchoolClassDto save(SchoolClassDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            dto.setStatus(SchoolClassDto.ClassStatus.ACTIVE);
            classes.add(dto);
        } else {
            // Mise à jour
            Optional<SchoolClassDto> existing = findById(dto.getId());
            if (existing.isPresent()) {
                int index = classes.indexOf(existing.get());
                classes.set(index, dto);
            } else {
                throw new RuntimeException("Classe non trouvée avec l'id : " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteById(Long id) {
        classes.removeIf(c -> c.getId().equals(id));
    }

    public List<SchoolClassDto> findBySchoolYear(String schoolYear) {
        return classes.stream()
                .filter(c -> c.getSchoolYear().equals(schoolYear))
                .collect(Collectors.toList());
    }

    public List<SchoolClassDto> findByLevel(String level) {
        return classes.stream()
                .filter(c -> c.getLevel().equals(level))
                .collect(Collectors.toList());
    }

    public List<SchoolClassDto> findByStatus(SchoolClassDto.ClassStatus status) {
        return classes.stream()
                .filter(c -> c.getStatus() == status)
                .collect(Collectors.toList());
    }

    public SchoolClassDto duplicate(Long id) {
        Optional<SchoolClassDto> original = findById(id);
        if (original.isPresent()) {
            SchoolClassDto src = original.get();
            SchoolClassDto copy = SchoolClassDto.builder()
                    .name(src.getName() + " (copie)")
                    .level(src.getLevel())
                    .schoolYear(src.getSchoolYear())
                    .section(src.getSection())
                    .description(src.getDescription() + " (copie)")
                    .maxStudents(src.getMaxStudents())
                    .studentCount(0)
                    .status(SchoolClassDto.ClassStatus.ACTIVE)
                    .build();
            return save(copy);
        }
        throw new RuntimeException("Impossible de dupliquer la classe avec l'id : " + id);
    }

    public SchoolClassDto archive(Long id) {
        Optional<SchoolClassDto> existing = findById(id);
        if (existing.isPresent()) {
            SchoolClassDto dto = existing.get();
            dto.setStatus(SchoolClassDto.ClassStatus.ARCHIVED);
            return save(dto);
        }
        throw new RuntimeException("Classe non trouvée avec l'id : " + id);
    }
}