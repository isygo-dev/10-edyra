package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.AcademicPeriodDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class AcademicPeriodService {
    private final List<AcademicPeriodDto> periods = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public AcademicPeriodService() {
        initMockData();
    }

    private void initMockData() {
        // 2025-2026 (id=1)
        periods.add(AcademicPeriodDto.builder().id(1L).name("T1").type("TRIMESTER")
                .startDate(LocalDate.of(2025, 9, 1)).endDate(LocalDate.of(2025, 12, 15)).schoolYearId(1L).active(true).build());
        periods.add(AcademicPeriodDto.builder().id(2L).name("T2").type("TRIMESTER")
                .startDate(LocalDate.of(2026, 1, 5)).endDate(LocalDate.of(2026, 4, 10)).schoolYearId(1L).active(true).build());
        periods.add(AcademicPeriodDto.builder().id(3L).name("T3").type("TRIMESTER")
                .startDate(LocalDate.of(2026, 4, 20)).endDate(LocalDate.of(2026, 6, 30)).schoolYearId(1L).active(true).build());
        // 2024-2025 (id=2)
        periods.add(AcademicPeriodDto.builder().id(4L).name("T1").type("TRIMESTER")
                .startDate(LocalDate.of(2024, 9, 1)).endDate(LocalDate.of(2024, 12, 15)).schoolYearId(2L).active(false).build());
        periods.add(AcademicPeriodDto.builder().id(5L).name("T2").type("TRIMESTER")
                .startDate(LocalDate.of(2025, 1, 5)).endDate(LocalDate.of(2025, 4, 10)).schoolYearId(2L).active(false).build());
        periods.add(AcademicPeriodDto.builder().id(6L).name("T3").type("TRIMESTER")
                .startDate(LocalDate.of(2025, 4, 20)).endDate(LocalDate.of(2025, 6, 30)).schoolYearId(2L).active(false).build());
        // 2026-2027 (id=3)
        periods.add(AcademicPeriodDto.builder().id(7L).name("T1").type("TRIMESTER")
                .startDate(LocalDate.of(2026, 9, 1)).endDate(LocalDate.of(2026, 12, 15)).schoolYearId(3L).active(false).build());
        periods.add(AcademicPeriodDto.builder().id(8L).name("T2").type("TRIMESTER")
                .startDate(LocalDate.of(2027, 1, 5)).endDate(LocalDate.of(2027, 4, 10)).schoolYearId(3L).active(false).build());
        periods.add(AcademicPeriodDto.builder().id(9L).name("T3").type("TRIMESTER")
                .startDate(LocalDate.of(2027, 4, 20)).endDate(LocalDate.of(2027, 6, 30)).schoolYearId(3L).active(false).build());
        // 2023-2024 (id=4)
        periods.add(AcademicPeriodDto.builder().id(10L).name("T1").type("TRIMESTER")
                .startDate(LocalDate.of(2023, 9, 1)).endDate(LocalDate.of(2023, 12, 15)).schoolYearId(4L).active(false).build());
        periods.add(AcademicPeriodDto.builder().id(11L).name("T2").type("TRIMESTER")
                .startDate(LocalDate.of(2024, 1, 5)).endDate(LocalDate.of(2024, 4, 10)).schoolYearId(4L).active(false).build());
        periods.add(AcademicPeriodDto.builder().id(12L).name("T3").type("TRIMESTER")
                .startDate(LocalDate.of(2024, 4, 20)).endDate(LocalDate.of(2024, 6, 30)).schoolYearId(4L).active(false).build());
        // 2027-2028 (id=5)
        periods.add(AcademicPeriodDto.builder().id(13L).name("T1").type("TRIMESTER")
                .startDate(LocalDate.of(2027, 9, 1)).endDate(LocalDate.of(2027, 12, 15)).schoolYearId(5L).active(false).build());
        periods.add(AcademicPeriodDto.builder().id(14L).name("T2").type("TRIMESTER")
                .startDate(LocalDate.of(2028, 1, 5)).endDate(LocalDate.of(2028, 4, 10)).schoolYearId(5L).active(false).build());
        periods.add(AcademicPeriodDto.builder().id(15L).name("T3").type("TRIMESTER")
                .startDate(LocalDate.of(2028, 4, 20)).endDate(LocalDate.of(2028, 6, 30)).schoolYearId(5L).active(false).build());
        idGenerator.set(16L);
    }

    public List<AcademicPeriodDto> findAll() {
        return new ArrayList<>(periods);
    }

    public Optional<AcademicPeriodDto> findById(Long id) {
        return periods.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    public AcademicPeriodDto save(AcademicPeriodDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            periods.add(dto);
        } else {
            int index = periods.indexOf(findById(dto.getId()).orElseThrow());
            periods.set(index, dto);
        }
        return dto;
    }

    public void deleteById(Long id) {
        periods.removeIf(p -> p.getId().equals(id));
    }
}