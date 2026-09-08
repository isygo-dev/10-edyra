package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.enums.IEnumSchoolCycle;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class SchoolLevelService {
    private final List<SchoolLevelDto> levels = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public SchoolLevelService() {
        initMockData();
    }

    private void initMockData() {
        levels.add(SchoolLevelDto.builder().id(1L).name("CP").code("CP").cycle(IEnumSchoolCycle.Types.ELEMENTARY).orderIndex(1).active(true).build());
        levels.add(SchoolLevelDto.builder().id(2L).name("CE1").code("CE1").cycle(IEnumSchoolCycle.Types.ELEMENTARY).orderIndex(2).active(true).build());
        levels.add(SchoolLevelDto.builder().id(3L).name("CE2").code("CE2").cycle(IEnumSchoolCycle.Types.ELEMENTARY).orderIndex(3).active(true).build());
        levels.add(SchoolLevelDto.builder().id(4L).name("CM1").code("CM1").cycle(IEnumSchoolCycle.Types.ELEMENTARY).orderIndex(4).active(true).build());
        levels.add(SchoolLevelDto.builder().id(5L).name("CM2").code("CM2").cycle(IEnumSchoolCycle.Types.ELEMENTARY).orderIndex(5).active(true).build());
        levels.add(SchoolLevelDto.builder().id(6L).name("6ème").code("6").cycle(IEnumSchoolCycle.Types.MIDDLE).orderIndex(6).active(true).build());
        levels.add(SchoolLevelDto.builder().id(7L).name("5ème").code("5").cycle(IEnumSchoolCycle.Types.MIDDLE).orderIndex(7).active(true).build());
        levels.add(SchoolLevelDto.builder().id(8L).name("4ème").code("4").cycle(IEnumSchoolCycle.Types.MIDDLE).orderIndex(8).active(true).build());
        levels.add(SchoolLevelDto.builder().id(9L).name("3ème").code("3").cycle(IEnumSchoolCycle.Types.MIDDLE).orderIndex(9).active(true).build());
        levels.add(SchoolLevelDto.builder().id(10L).name("Seconde").code("2ND").cycle(IEnumSchoolCycle.Types.HIGH).orderIndex(10).active(true).build());
        levels.add(SchoolLevelDto.builder().id(11L).name("Première").code("1ERE").cycle(IEnumSchoolCycle.Types.HIGH).orderIndex(11).active(true).build());
        levels.add(SchoolLevelDto.builder().id(12L).name("Terminale").code("TLE").cycle(IEnumSchoolCycle.Types.HIGH).orderIndex(12).active(true).build());
        idGenerator.set(13L);
    }

    // findAll, findById, save, deleteById similar to SchoolYearService
    public List<SchoolLevelDto> findAll() {
        return new ArrayList<>(levels);
    }

    public Optional<SchoolLevelDto> findById(Long id) {
        return levels.stream().filter(l -> l.getId().equals(id)).findFirst();
    }

    public SchoolLevelDto save(SchoolLevelDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            levels.add(dto);
        } else {
            int index = levels.indexOf(findById(dto.getId()).orElseThrow());
            levels.set(index, dto);
        }
        return dto;
    }

    public void deleteById(Long id) {
        levels.removeIf(l -> l.getId().equals(id));
    }
}