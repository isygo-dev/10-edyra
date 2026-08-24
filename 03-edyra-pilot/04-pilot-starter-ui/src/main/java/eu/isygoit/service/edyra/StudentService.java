package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.StudentDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
public class StudentService {

    private final List<StudentDto> students = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public StudentService() {
        initMockData();
    }

    private void initMockData() {
        students.add(StudentDto.builder()
                .id(idGenerator.getAndIncrement())
                .firstName("Lucas")
                .lastName("Martin")
                .birthDate(LocalDate.of(2009, 5, 12))
                .email("lucas.martin@email.com")
                .phone("0612345678")
                .status("ACTIVE")
                .enrollmentDate(LocalDate.of(2024, 9, 1))
                .build()
        );

        students.add(StudentDto.builder()
                .id(idGenerator.getAndIncrement())
                .firstName("Emma")
                .lastName("Dubois")
                .birthDate(LocalDate.of(2010, 8, 25))
                .email("emma.dubois@email.com")
                .phone("0623456789")
                .status("ACTIVE")
                .enrollmentDate(LocalDate.of(2024, 9, 1))
                .build()
        );

        students.add(StudentDto.builder()
                .id(idGenerator.getAndIncrement())
                .firstName("Chloé")
                .lastName("Bernard")
                .birthDate(LocalDate.of(2008, 11, 3))
                .email("chloe.bernard@email.com")
                .phone("0634567890")
                .status("ACTIVE")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .build()
        );

        students.add(StudentDto.builder()
                .id(idGenerator.getAndIncrement())
                .firstName("Thomas")
                .lastName("Petit")
                .birthDate(LocalDate.of(2007, 2, 18))
                .email("thomas.petit@email.com")
                .phone("0645678901")
                .status("GRADUATED")
                .enrollmentDate(LocalDate.of(2022, 9, 1))
                .build()
        );

        students.add(StudentDto.builder()
                .id(idGenerator.getAndIncrement())
                .firstName("Sarah")
                .lastName("Durand")
                .birthDate(LocalDate.of(2011, 7, 7))
                .email("sarah.durand@email.com")
                .phone("0656789012")
                .status("TRANSFERRED")
                .enrollmentDate(LocalDate.of(2024, 9, 1))
                .build()
        );
    }

    public List<StudentDto> findAll() {
        return new ArrayList<>(students);
    }

    public Optional<StudentDto> findById(Long id) {
        return students.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public StudentDto save(StudentDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            students.add(dto);
        } else {
            Optional<StudentDto> existing = findById(dto.getId());
            if (existing.isPresent()) {
                int index = students.indexOf(existing.get());
                students.set(index, dto);
            } else {
                throw new RuntimeException("Étudiant non trouvé avec l'id : " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteById(Long id) {
        students.removeIf(s -> s.getId().equals(id));
    }

    public List<StudentDto> findByStatus(String status) {
        return students.stream()
                .filter(s -> s.getStatus().equals(status))
                .collect(Collectors.toList());
    }

    public List<StudentDto> search(String query) {
        String lower = query.toLowerCase();
        return students.stream()
                .filter(s -> s.getFirstName().toLowerCase().contains(lower) ||
                        s.getLastName().toLowerCase().contains(lower) ||
                        s.getEmail().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }
}