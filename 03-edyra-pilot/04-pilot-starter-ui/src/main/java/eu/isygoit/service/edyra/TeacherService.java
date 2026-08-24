package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.TeacherDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TeacherService {

    private final List<TeacherDto> teachers = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public TeacherService() {
        initMockData();
    }

    private void initMockData() {
        teachers.add(TeacherDto.builder()
                .id(idGenerator.getAndIncrement())
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean.dupont@ecole.fr")
                .phone("0612345678")
                .specialization("Mathématiques")
                .qualifications(List.of("CAPES Mathématiques", "Master Mathématiques"))
                .status("ACTIVE")
                .hireDate(LocalDateTime.of(2010, 9, 1, 0, 0))
                .build()
        );

        teachers.add(TeacherDto.builder()
                .id(idGenerator.getAndIncrement())
                .firstName("Marie")
                .lastName("Martin")
                .email("marie.martin@ecole.fr")
                .phone("0623456789")
                .specialization("Français")
                .qualifications(List.of("CAPES Lettres", "Master Littérature"))
                .status("ACTIVE")
                .hireDate(LocalDateTime.of(2015, 9, 1, 0, 0))
                .build()
        );

        teachers.add(TeacherDto.builder()
                .id(idGenerator.getAndIncrement())
                .firstName("Pierre")
                .lastName("Bernard")
                .email("pierre.bernard@ecole.fr")
                .phone("0634567890")
                .specialization("SVT")
                .qualifications(List.of("CAPES SVT", "Master Biologie"))
                .status("ON_LEAVE")
                .hireDate(LocalDateTime.of(2018, 9, 1, 0, 0))
                .build()
        );

        teachers.add(TeacherDto.builder()
                .id(idGenerator.getAndIncrement())
                .firstName("Sophie")
                .lastName("Dubois")
                .email("sophie.dubois@ecole.fr")
                .phone("0645678901")
                .specialization("Physique-Chimie")
                .qualifications(List.of("CAPES PC", "Master Physique"))
                .status("RESIGNED")
                .hireDate(LocalDateTime.of(2008, 9, 1, 0, 0))
                .build()
        );
    }

    public List<TeacherDto> findAll() {
        return new ArrayList<>(teachers);
    }

    public Optional<TeacherDto> findById(Long id) {
        return teachers.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    public TeacherDto save(TeacherDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            teachers.add(dto);
        } else {
            Optional<TeacherDto> existing = findById(dto.getId());
            if (existing.isPresent()) {
                int index = teachers.indexOf(existing.get());
                teachers.set(index, dto);
            } else {
                throw new RuntimeException("Enseignant non trouvé avec l'id : " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteById(Long id) {
        teachers.removeIf(t -> t.getId().equals(id));
    }

    public List<TeacherDto> findByStatus(String status) {
        return teachers.stream()
                .filter(t -> t.getStatus().equals(status))
                .collect(Collectors.toList());
    }

    public List<TeacherDto> search(String query) {
        String lower = query.toLowerCase();
        return teachers.stream()
                .filter(t -> t.getFirstName().toLowerCase().contains(lower) ||
                        t.getLastName().toLowerCase().contains(lower) ||
                        t.getEmail().toLowerCase().contains(lower) ||
                        t.getSpecialization().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }
}