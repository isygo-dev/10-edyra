package eu.isygoit.edyra.mock;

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
public class TeacherMockService {

    private final List<TeacherDto> teachers = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public TeacherMockService() {
        initMockData();
    }

    private void initMockData() {
        teachers.add(TeacherDto.builder().id(1L).firstName("Jean").lastName("Dupont")
                .email("jean.dupont@ecole.fr").phone("0612345678")
                .specialization("Mathématiques").qualifications(List.of("CAPES Maths", "Master Maths"))
                .status("ACTIVE").hireDate(LocalDateTime.of(2010, 9, 1, 0, 0)).build());
        teachers.add(TeacherDto.builder().id(2L).firstName("Marie").lastName("Martin")
                .email("marie.martin@ecole.fr").phone("0623456789")
                .specialization("Français").qualifications(List.of("CAPES Lettres", "Master Lettres"))
                .status("ACTIVE").hireDate(LocalDateTime.of(2015, 9, 1, 0, 0)).build());
        teachers.add(TeacherDto.builder().id(3L).firstName("Pierre").lastName("Bernard")
                .email("pierre.bernard@ecole.fr").phone("0634567890")
                .specialization("SVT").qualifications(List.of("CAPES SVT", "Master Bio"))
                .status("ON_LEAVE").hireDate(LocalDateTime.of(2018, 9, 1, 0, 0)).build());
        teachers.add(TeacherDto.builder().id(4L).firstName("Sophie").lastName("Dubois")
                .email("sophie.dubois@ecole.fr").phone("0645678901")
                .specialization("Physique-Chimie").qualifications(List.of("CAPES PC", "Master Physique"))
                .status("RESIGNED").hireDate(LocalDateTime.of(2008, 9, 1, 0, 0)).build());
        teachers.add(TeacherDto.builder().id(5L).firstName("Nicolas").lastName("Lefèvre")
                .email("nicolas.lefevre@ecole.fr").phone("0656789012")
                .specialization("Histoire-Géographie").qualifications(List.of("CAPES HG", "Master Histoire"))
                .status("ACTIVE").hireDate(LocalDateTime.of(2012, 9, 1, 0, 0)).build());
        teachers.add(TeacherDto.builder().id(6L).firstName("Isabelle").lastName("Rousseau")
                .email("isabelle.rousseau@ecole.fr").phone("0667890123")
                .specialization("Anglais").qualifications(List.of("CAPES Anglais", "Master LLCER"))
                .status("ACTIVE").hireDate(LocalDateTime.of(2016, 9, 1, 0, 0)).build());
        teachers.add(TeacherDto.builder().id(7L).firstName("Thomas").lastName("Moreau")
                .email("thomas.moreau@ecole.fr").phone("0678901234")
                .specialization("EPS").qualifications(List.of("CAPEPS", "Master STAPS"))
                .status("ACTIVE").hireDate(LocalDateTime.of(2019, 9, 1, 0, 0)).build());
        teachers.add(TeacherDto.builder().id(8L).firstName("Julie").lastName("Petit")
                .email("julie.petit@ecole.fr").phone("0689012345")
                .specialization("Espagnol").qualifications(List.of("CAPES Espagnol", "Master Espagnol"))
                .status("ACTIVE").hireDate(LocalDateTime.of(2020, 9, 1, 0, 0)).build());
        teachers.add(TeacherDto.builder().id(9L).firstName("Claire").lastName("Roux")
                .email("claire.roux@ecole.fr").phone("0690123456")
                .specialization("Philosophie").qualifications(List.of("CAPES Philo", "Master Philo"))
                .status("ACTIVE").hireDate(LocalDateTime.of(2017, 9, 1, 0, 0)).build());
        teachers.add(TeacherDto.builder().id(10L).firstName("Antoine").lastName("Simon")
                .email("antoine.simon@ecole.fr").phone("0612345670")
                .specialization("Arts plastiques").qualifications(List.of("CAPES Arts", "Master Arts"))
                .status("ACTIVE").hireDate(LocalDateTime.of(2021, 9, 1, 0, 0)).build());
        teachers.add(TeacherDto.builder().id(11L).firstName("Élodie").lastName("Garnier")
                .email("elodie.garnier@ecole.fr").phone("0623456781")
                .specialization("Mathématiques").qualifications(List.of("Agrégation Maths", "Master Maths"))
                .status("ACTIVE").hireDate(LocalDateTime.of(2013, 9, 1, 0, 0)).build());
        teachers.add(TeacherDto.builder().id(12L).firstName("Maxime").lastName("Lefort")
                .email("maxime.lefort@ecole.fr").phone("0634567892")
                .specialization("SVT").qualifications(List.of("CAPES SVT", "Master Bio"))
                .status("ACTIVE").hireDate(LocalDateTime.of(2022, 9, 1, 0, 0)).build());
        idGenerator.set(13L);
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