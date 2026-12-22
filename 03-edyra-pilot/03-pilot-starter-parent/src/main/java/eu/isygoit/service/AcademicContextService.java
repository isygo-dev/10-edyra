package eu.isygoit.service;

import eu.isygoit.dto.data.AcademicContextDto;
import eu.isygoit.dto.data.AcademicPeriodContextDto;
import eu.isygoit.dto.data.AcademicYearContextDto;
import eu.isygoit.enums.IEnumAcademicDefaultReason;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import eu.isygoit.model.AcademicPeriod;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.repository.AcademicPeriodRepository;
import eu.isygoit.repository.SchoolYearRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * School years and periods for a context selector, with the default to propose (US-003).
 *
 * <p>Default rule, evaluated on the school's own dates:
 * <ol>
 *   <li>the period that contains today ({@code CURRENT}); if periods overlap the one that started last wins;</li>
 *   <li>otherwise the next period to start ({@code UPCOMING}, e.g. holidays between two terms);</li>
 *   <li>otherwise the period that ended last ({@code LAST_PAST});</li>
 *   <li>with no usable period, the same three steps are applied to the school years, proposing the whole year;</li>
 *   <li>nothing at all: {@code NONE}.</li>
 * </ol>
 * Periods of type {@code YEAR} are not listed: "whole year" is the school year itself. Periods whose year is unknown
 * or whose dates are missing are ignored. Read-only.
 */
@Service
@RequiredArgsConstructor
public class AcademicContextService {

    private final SchoolYearRepository schoolYearRepository;
    private final AcademicPeriodRepository academicPeriodRepository;

    static AcademicContextDto build(List<SchoolYear> years, List<AcademicPeriod> periods, LocalDate today) {
        Map<String, List<AcademicPeriod>> periodsByYear = periods.stream()
                .filter(p -> p.getType() != IEnumAcademicPeriodType.Types.YEAR)
                .filter(p -> p.getSchoolYear() != null && p.getStartDate() != null && p.getEndDate() != null)
                .collect(Collectors.groupingBy(p -> p.getSchoolYear().toLowerCase()));

        List<AcademicYearContextDto> yearDtos = years.stream()
                .filter(y -> y.getCode() != null)
                .sorted(Comparator.comparing(SchoolYear::getStartDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(y -> toDto(y, periodsByYear.getOrDefault(y.getCode().toLowerCase(), List.of())))
                .toList();

        List<AcademicPeriod> listedPeriods = yearDtos.stream()
                .flatMap(y -> periodsByYear.getOrDefault(y.getCode().toLowerCase(), List.of()).stream())
                .toList();

        AcademicContextDto.AcademicContextDtoBuilder result = AcademicContextDto.builder()
                .today(today)
                .years(yearDtos);

        Pick<AcademicPeriod> period = pick(listedPeriods, today, AcademicPeriod::getStartDate, AcademicPeriod::getEndDate);
        if (period.item() != null) {
            return result.defaultYearCode(codeOfYear(yearDtos, period.item().getSchoolYear()))
                    .defaultPeriodCode(period.item().getCode())
                    .defaultReason(period.reason())
                    .build();
        }

        List<SchoolYear> datedYears = years.stream()
                .filter(y -> y.getCode() != null && y.getStartDate() != null && y.getEndDate() != null)
                .toList();
        Pick<SchoolYear> year = pick(datedYears, today, SchoolYear::getStartDate, SchoolYear::getEndDate);
        if (year.item() != null) {
            return result.defaultYearCode(year.item().getCode()).defaultReason(year.reason()).build();
        }
        return result.defaultReason(IEnumAcademicDefaultReason.Types.NONE).build();
    }

    private static AcademicYearContextDto toDto(SchoolYear year, List<AcademicPeriod> periods) {
        return AcademicYearContextDto.builder()
                .code(year.getCode())
                .name(year.getName())
                .startDate(year.getStartDate())
                .endDate(year.getEndDate())
                .status(year.getStatus())
                .periods(periods.stream()
                        .sorted(Comparator.comparing(AcademicPeriod::getStartDate)
                                .thenComparing(AcademicPeriod::getCode, Comparator.nullsLast(Comparator.naturalOrder())))
                        .map(AcademicContextService::toDto)
                        .toList())
                .build();
    }

    private static AcademicPeriodContextDto toDto(AcademicPeriod period) {
        return AcademicPeriodContextDto.builder()
                .code(period.getCode())
                .name(period.getName())
                .type(period.getType())
                .startDate(period.getStartDate())
                .endDate(period.getEndDate())
                .status(period.getStatus())
                .build();
    }

    /**
     * Keeps the casing of the year code as listed, so the selector can match it exactly.
     */
    private static String codeOfYear(List<AcademicYearContextDto> years, String yearCode) {
        return years.stream()
                .map(AcademicYearContextDto::getCode)
                .filter(code -> code.equalsIgnoreCase(yearCode))
                .findFirst()
                .orElse(yearCode);
    }

    private static <T> Pick<T> pick(List<T> items, LocalDate today,
                                    Function<T, LocalDate> start, Function<T, LocalDate> end) {
        T current = items.stream()
                .filter(i -> !today.isBefore(start.apply(i)) && !today.isAfter(end.apply(i)))
                .max(Comparator.comparing(start))
                .orElse(null);
        if (current != null) {
            return new Pick<>(current, IEnumAcademicDefaultReason.Types.CURRENT);
        }
        T upcoming = items.stream()
                .filter(i -> start.apply(i).isAfter(today))
                .min(Comparator.comparing(start))
                .orElse(null);
        if (upcoming != null) {
            return new Pick<>(upcoming, IEnumAcademicDefaultReason.Types.UPCOMING);
        }
        T past = items.stream()
                .filter(i -> end.apply(i).isBefore(today))
                .max(Comparator.comparing(end))
                .orElse(null);
        return past == null
                ? new Pick<>(null, IEnumAcademicDefaultReason.Types.NONE)
                : new Pick<>(past, IEnumAcademicDefaultReason.Types.LAST_PAST);
    }

    @Transactional(readOnly = true)
    public AcademicContextDto getAcademicContext(String tenant, LocalDate today) {
        List<SchoolYear> years = schoolYearRepository.findAllByTenant(tenant);
        List<AcademicPeriod> periods = academicPeriodRepository.findAllByTenant(tenant);
        return build(years, periods, today);
    }

    private record Pick<T>(T item, IEnumAcademicDefaultReason.Types reason) {
    }
}
