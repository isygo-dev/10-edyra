package eu.isygoit.edyra.mock;

import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.enums.IEnumSubjectStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class SubjectMockService {

    private final List<SubjectDto> subjects = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public SubjectMockService() {
        initMockData();
    }

    private void initMockData() {
        subjects.add(SubjectDto.builder().id(1L).code("MATHS").name("Mathématiques")
                .description("Maths fondamentales et appliquées").coefficient(4).category("Scientifique").status(IEnumSubjectStatus.Types.ACTIVE).build());
        subjects.add(SubjectDto.builder().id(2L).code("PHYS").name("Physique-Chimie")
                .description("Sciences physiques et chimiques").coefficient(3).category("Scientifique").status(IEnumSubjectStatus.Types.ACTIVE).build());
        subjects.add(SubjectDto.builder().id(3L).code("FRAN").name("Français")
                .description("Littérature, grammaire, expression").coefficient(5).category("Littéraire").status(IEnumSubjectStatus.Types.ACTIVE).build());
        subjects.add(SubjectDto.builder().id(4L).code("ANG").name("Anglais")
                .description("Langue vivante 1").coefficient(3).category("Littéraire").status(IEnumSubjectStatus.Types.ACTIVE).build());
        subjects.add(SubjectDto.builder().id(5L).code("EPS").name("EPS")
                .description("Éducation Physique et Sportive").coefficient(2).category("Sportive").status(IEnumSubjectStatus.Types.ACTIVE).build());
        subjects.add(SubjectDto.builder().id(6L).code("HIST-GEO").name("Histoire-Géographie")
                .description("Histoire et géographie").coefficient(4).category("Littéraire").status(IEnumSubjectStatus.Types.ACTIVE).build());
        subjects.add(SubjectDto.builder().id(7L).code("LV2-ESP").name("Espagnol")
                .description("Langue vivante 2").coefficient(2).category("Littéraire").status(IEnumSubjectStatus.Types.ACTIVE).build());
        subjects.add(SubjectDto.builder().id(8L).code("SVT").name("SVT")
                .description("Sciences de la vie et de la Terre").coefficient(3).category("Scientifique").status(IEnumSubjectStatus.Types.ACTIVE).build());
        subjects.add(SubjectDto.builder().id(9L).code("PHILO").name("Philosophie")
                .description("Philosophie").coefficient(2).category("Littéraire").status(IEnumSubjectStatus.Types.ACTIVE).build());
        subjects.add(SubjectDto.builder().id(10L).code("ARTS").name("Arts plastiques")
                .description("Arts plastiques").coefficient(1).category("Artistique").status(IEnumSubjectStatus.Types.ACTIVE).build());
        idGenerator.set(11L);
    }

    public List<SubjectDto> findAll() {
        return new ArrayList<>(subjects);
    }

    public Optional<SubjectDto> findById(Long id) {
        return subjects.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public SubjectDto save(SubjectDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            dto.setStatus(IEnumSubjectStatus.Types.ACTIVE);
            subjects.add(dto);
        } else {
            Optional<SubjectDto> existing = findById(dto.getId());
            if (existing.isPresent()) {
                int index = subjects.indexOf(existing.get());
                subjects.set(index, dto);
            } else {
                throw new RuntimeException("Matière non trouvée avec l'id : " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteById(Long id) {
        subjects.removeIf(s -> s.getId().equals(id));
    }

    public SubjectDto archive(Long id) {
        Optional<SubjectDto> existing = findById(id);
        if (existing.isPresent()) {
            SubjectDto dto = existing.get();
            dto.setStatus(IEnumSubjectStatus.Types.ARCHIVED);
            return save(dto);
        }
        throw new RuntimeException("Matière non trouvée avec l'id : " + id);
    }

    public SubjectDto duplicate(Long id) {
        Optional<SubjectDto> original = findById(id);
        if (original.isPresent()) {
            SubjectDto src = original.get();
            SubjectDto copy = SubjectDto.builder()
                    .code(src.getCode() + "_copy")
                    .name(src.getName() + " (copie)")
                    .description(src.getDescription() + " (copie)")
                    .coefficient(src.getCoefficient())
                    .category(src.getCategory())
                    .status(IEnumSubjectStatus.Types.ACTIVE)
                    .build();
            return save(copy);
        }
        throw new RuntimeException("Impossible de dupliquer la matière avec l'id : " + id);
    }
}