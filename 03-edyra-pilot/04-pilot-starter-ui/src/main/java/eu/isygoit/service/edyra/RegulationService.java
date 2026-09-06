package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.RegulationDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class RegulationService {
    private final List<RegulationDto> regulations = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public RegulationService() {
        initMockData();
    }

    private void initMockData() {
        regulations.add(RegulationDto.builder().id(1L)
                .category("GRADING").key("GRADE_SCALE")
                .value("A=16-20, B=12-15, C=8-11, D=0-7")
                .description("Échelle de notation par lettres").active(true).build());
        regulations.add(RegulationDto.builder().id(2L)
                .category("ATTENDANCE").key("MAX_ABSENCES")
                .value("10")
                .description("Nombre maximal d'absences autorisées par trimestre").active(true).build());
        regulations.add(RegulationDto.builder().id(3L)
                .category("DISCIPLINE").key("LATE_TOLERANCE")
                .value("5")
                .description("Minutes de tolérance pour les retards").active(true).build());
        regulations.add(RegulationDto.builder().id(4L)
                .category("GRADING").key("PASS_MARK")
                .value("10")
                .description("Moyenne minimale pour valider une matière").active(true).build());
        regulations.add(RegulationDto.builder().id(5L)
                .category("ATTENDANCE").key("JUSTIFICATION_DELAY")
                .value("72")
                .description("Délai en heures pour justifier une absence").active(true).build());
        idGenerator.set(6L);
    }

    public List<RegulationDto> findAll() {
        return new ArrayList<>(regulations);
    }

    public Optional<RegulationDto> findById(Long id) {
        return regulations.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public RegulationDto save(RegulationDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            regulations.add(dto);
        } else {
            int index = regulations.indexOf(findById(dto.getId()).orElseThrow());
            regulations.set(index, dto);
        }
        return dto;
    }

    public void deleteById(Long id) {
        regulations.removeIf(r -> r.getId().equals(id));
    }
}