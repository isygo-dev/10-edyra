package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.SchoolYearDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class SchoolYearMockService {
    private final List<SchoolYearDto> years = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public SchoolYearMockService() {
        initMockData();
    }

    private void initMockData() {
        years.add(SchoolYearDto.builder().id(1L).name("2025-2026")
                .startDate(LocalDate.of(2025, 9, 1)).endDate(LocalDate.of(2026, 6, 30)).active(true).build());
        years.add(SchoolYearDto.builder().id(2L).name("2024-2025")
                .startDate(LocalDate.of(2024, 9, 1)).endDate(LocalDate.of(2025, 6, 30)).active(false).build());
        years.add(SchoolYearDto.builder().id(3L).name("2026-2027")
                .startDate(LocalDate.of(2026, 9, 1)).endDate(LocalDate.of(2027, 6, 30)).active(false).build());
        years.add(SchoolYearDto.builder().id(4L).name("2023-2024")
                .startDate(LocalDate.of(2023, 9, 1)).endDate(LocalDate.of(2024, 6, 30)).active(false).build());
        years.add(SchoolYearDto.builder().id(5L).name("2027-2028")
                .startDate(LocalDate.of(2027, 9, 1)).endDate(LocalDate.of(2028, 6, 30)).active(false).build());
        idGenerator.set(6L);
    }

    public List<SchoolYearDto> findAll() {
        return new ArrayList<>(years);
    }

    public Optional<SchoolYearDto> findById(Long id) {
        return years.stream().filter(y -> y.getId().equals(id)).findFirst();
    }

    public SchoolYearDto save(SchoolYearDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            years.add(dto);
        } else {
            int index = years.indexOf(findById(dto.getId()).orElseThrow());
            years.set(index, dto);
        }
        return dto;
    }

    public void deleteById(Long id) {
        years.removeIf(y -> y.getId().equals(id));
    }
}