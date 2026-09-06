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
        students.add(StudentDto.builder().id(1L).firstName("Lucas").lastName("Martin")
                .birthDate(LocalDate.of(2009, 5, 12)).email("lucas.martin@email.com").phone("0612345678")
                .status("ACTIVE").enrollmentDate(LocalDate.of(2024, 9, 1)).build());
        students.add(StudentDto.builder().id(2L).firstName("Emma").lastName("Dubois")
                .birthDate(LocalDate.of(2010, 8, 25)).email("emma.dubois@email.com").phone("0623456789")
                .status("ACTIVE").enrollmentDate(LocalDate.of(2024, 9, 1)).build());
        students.add(StudentDto.builder().id(3L).firstName("Chloé").lastName("Bernard")
                .birthDate(LocalDate.of(2008, 11, 3)).email("chloe.bernard@email.com").phone("0634567890")
                .status("ACTIVE").enrollmentDate(LocalDate.of(2023, 9, 1)).build());
        students.add(StudentDto.builder().id(4L).firstName("Thomas").lastName("Petit")
                .birthDate(LocalDate.of(2007, 2, 18)).email("thomas.petit@email.com").phone("0645678901")
                .status("GRADUATED").enrollmentDate(LocalDate.of(2022, 9, 1)).build());
        students.add(StudentDto.builder().id(5L).firstName("Sarah").lastName("Durand")
                .birthDate(LocalDate.of(2011, 7, 7)).email("sarah.durand@email.com").phone("0656789012")
                .status("TRANSFERRED").enrollmentDate(LocalDate.of(2024, 9, 1)).build());
        students.add(StudentDto.builder().id(6L).firstName("Maxime").lastName("Leroy")
                .birthDate(LocalDate.of(2010, 3, 15)).email("maxime.leroy@email.com").phone("0667890123")
                .status("ACTIVE").enrollmentDate(LocalDate.of(2024, 9, 1)).build());
        students.add(StudentDto.builder().id(7L).firstName("Léa").lastName("Girard")
                .birthDate(LocalDate.of(2009, 10, 22)).email("lea.girard@email.com").phone("0678901234")
                .status("ACTIVE").enrollmentDate(LocalDate.of(2023, 9, 1)).build());
        students.add(StudentDto.builder().id(8L).firstName("Hugo").lastName("Roux")
                .birthDate(LocalDate.of(2011, 1, 8)).email("hugo.roux@email.com").phone("0689012345")
                .status("ACTIVE").enrollmentDate(LocalDate.of(2024, 9, 1)).build());
        students.add(StudentDto.builder().id(9L).firstName("Inès").lastName("Vincent")
                .birthDate(LocalDate.of(2007, 6, 30)).email("ines.vincent@email.com").phone("0690123456")
                .status("GRADUATED").enrollmentDate(LocalDate.of(2021, 9, 1)).build());
        students.add(StudentDto.builder().id(10L).firstName("Jules").lastName("Garcia")
                .birthDate(LocalDate.of(2010, 12, 12)).email("jules.garcia@email.com").phone("0612345679")
                .status("ACTIVE").enrollmentDate(LocalDate.of(2024, 9, 1)).build());
        students.add(StudentDto.builder().id(11L).firstName("Zoé").lastName("Morel")
                .birthDate(LocalDate.of(2008, 9, 5)).email("zoe.morel@email.com").phone("0623456780")
                .status("ACTIVE").enrollmentDate(LocalDate.of(2023, 9, 1)).build());
        students.add(StudentDto.builder().id(12L).firstName("Ethan").lastName("Fournier")
                .birthDate(LocalDate.of(2011, 4, 20)).email("ethan.fournier@email.com").phone("0634567891")
                .status("ACTIVE").enrollmentDate(LocalDate.of(2024, 9, 1)).build());
        students.add(StudentDto.builder().id(13L).firstName("Camille").lastName("Lemoine")
                .birthDate(LocalDate.of(2010, 2, 14)).email("camille.lemoine@email.com").phone("0645678902")
                .status("ACTIVE").enrollmentDate(LocalDate.of(2024, 9, 1)).build());
        students.add(StudentDto.builder().id(14L).firstName("Mathis").lastName("Blanc")
                .birthDate(LocalDate.of(2009, 6, 1)).email("mathis.blanc@email.com").phone("0656789013")
                .status("ACTIVE").enrollmentDate(LocalDate.of(2023, 9, 1)).build());
        students.add(StudentDto.builder().id(15L).firstName("Manon").lastName("Renaud")
                .birthDate(LocalDate.of(2008, 3, 25)).email("manon.renaud@email.com").phone("0667890124")
                .status("ACTIVE").enrollmentDate(LocalDate.of(2022, 9, 1)).build());
        idGenerator.set(16L);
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