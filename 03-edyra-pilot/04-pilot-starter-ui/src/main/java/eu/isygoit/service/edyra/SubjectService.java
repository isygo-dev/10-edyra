package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.SubjectDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class SubjectService {

    private final List<SubjectDto> subjects = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public SubjectService() {
        initMockData();
    }

    private void initMockData() {
        subjects.add(SubjectDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("MATHS")
                .name("Mathématiques")
                .description("Enseignement des mathématiques fondamentales et appliquées")
                .coefficient(4)
                .category("Scientifique")
                .status(SubjectDto.SubjectStatus.ACTIVE)
                .build()
        );

        subjects.add(SubjectDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("PHYS")
                .name("Physique-Chimie")
                .description("Sciences physiques et chimiques")
                .coefficient(3)
                .category("Scientifique")
                .status(SubjectDto.SubjectStatus.ACTIVE)
                .build()
        );

        subjects.add(SubjectDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("FRAN")
                .name("Français")
                .description("Littérature, grammaire, expression écrite et orale")
                .coefficient(5)
                .category("Littéraire")
                .status(SubjectDto.SubjectStatus.ACTIVE)
                .build()
        );

        subjects.add(SubjectDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("ANG")
                .name("Anglais")
                .description("Langue vivante 1")
                .coefficient(3)
                .category("Littéraire")
                .status(SubjectDto.SubjectStatus.ACTIVE)
                .build()
        );

        subjects.add(SubjectDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("EPS")
                .name("Éducation Physique et Sportive")
                .description("Activités physiques, sportives et artistiques")
                .coefficient(2)
                .category("Sportive")
                .status(SubjectDto.SubjectStatus.ACTIVE)
                .build()
        );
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
            dto.setStatus(SubjectDto.SubjectStatus.ACTIVE);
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
            dto.setStatus(SubjectDto.SubjectStatus.ARCHIVED);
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
                    .status(SubjectDto.SubjectStatus.ACTIVE)
                    .build();
            return save(copy);
        }
        throw new RuntimeException("Impossible de dupliquer la matière avec l'id : " + id);
    }
}