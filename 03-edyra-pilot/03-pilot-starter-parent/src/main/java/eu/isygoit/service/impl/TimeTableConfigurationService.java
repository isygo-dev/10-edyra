package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.exception.BadRequestException;
import eu.isygoit.exception.ObjectNotFoundException;
import eu.isygoit.mapper.TimeTableConfigurationMapper;
import eu.isygoit.model.*;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.*;
import eu.isygoit.service.ITimeTableConfigurationService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.ZoneId;
import java.util.*;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = TimeTableConfigurationRepository.class)
public class TimeTableConfigurationService
        extends CodeAssignableTenantService<Long, TimeTableConfiguration, TimeTableConfigurationRepository>
        implements ITimeTableConfigurationService {

    private final TimeTableConfigurationRepository configurationRepository;
    private final TimeTableDayScheduleRepository dayScheduleRepository;
    private final SchoolCalendarExceptionRepository exceptionRepository;
    private final SchoolYearRepository schoolYearRepository;
    private final SchoolSiteRepository schoolSiteRepository;
    private final TimeTableConfigurationMapper mapper;
    private final Validator validator;

    public TimeTableConfigurationService(TimeTableConfigurationRepository configurationRepository,
                                         TimeTableDayScheduleRepository dayScheduleRepository,
                                         SchoolCalendarExceptionRepository exceptionRepository,
                                         SchoolYearRepository schoolYearRepository,
                                         SchoolSiteRepository schoolSiteRepository,
                                         TimeTableConfigurationMapper mapper,
                                         Validator validator) {
        this.configurationRepository = configurationRepository;
        this.dayScheduleRepository = dayScheduleRepository;
        this.exceptionRepository = exceptionRepository;
        this.schoolYearRepository = schoolYearRepository;
        this.schoolSiteRepository = schoolSiteRepository;
        this.mapper = mapper;
        this.validator = validator;
    }

    private static String normalizeWeekPattern(String value) {
        String pattern = normalizeOptionalText(value);
        return pattern == null ? "DEFAULT" : pattern;
    }

    private static String requiredText(String value, String field) {
        String normalized = normalizeOptionalText(value);
        if (normalized == null) {
            throw new BadRequestException(field + " is required.");
        }
        return normalized;
    }

    private static String normalizeOptionalText(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static boolean same(String left, String right) {
        return left == null ? right == null : right != null && left.equalsIgnoreCase(right);
    }

    @Override
    @Transactional(readOnly = true)
    public TimeTableConfigurationDto findByScope(String tenant, String schoolYear, String site) {
        String normalizedYear = requiredText(schoolYear, "schoolYear");
        String normalizedSite = normalizeOptionalText(site);
        TimeTableConfiguration configuration = findConfigurationByScope(tenant, normalizedYear, normalizedSite)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Timetable configuration not found for school year " + normalizedYear));
        return toAggregate(tenant, configuration);
    }

    @Override
    public TimeTableConfigurationDto saveAggregate(String tenant, TimeTableConfigurationDto request) {
        if (request == null) {
            throw new BadRequestException("Timetable configuration is required.");
        }

        Scope scope = resolveScope(tenant,
                requiredText(request.getSchoolYear(), "schoolYear"),
                normalizeOptionalText(request.getSite()));
        String schoolYear = scope.schoolYear();
        String site = scope.site();
        validateConfiguration(request);

        TimeTableConfiguration existing = request.getId() == null
                ? findConfigurationByScope(tenant, schoolYear, site).orElse(null)
                : configurationRepository.findByTenantAndId(tenant, request.getId())
                .orElseThrow(() -> new ObjectNotFoundException("with id: " + request.getId()));

        if (existing != null && (!same(existing.getSchoolYear(), schoolYear)
                || !same(normalizeOptionalText(existing.getSite()), site))) {
            throw new BadRequestException("A timetable configuration cannot be moved to another school year or site.");
        }

        TimeTableConfiguration configuration = mapper.dtoToEntity(request);
        configuration.setSchoolYear(schoolYear);
        configuration.setSite(site);
        configuration.setTenant(tenant);

        if (existing == null) {
            configuration.setId(null);
            configuration.setCode(null);
            configuration = create(tenant, configuration);
        } else {
            configuration.setId(existing.getId());
            configuration.setCode(existing.getCode());
            configuration = update(tenant, configuration);
        }

        String configurationCode = configuration.getCode();
        dayScheduleRepository.deleteAllForConfiguration(tenant, configurationCode);
        dayScheduleRepository.saveAll(toDayEntities(tenant, configurationCode, request.getDaySchedules()));

        deleteExceptionsForScope(tenant, schoolYear, site);
        exceptionRepository.saveAll(toExceptionEntities(tenant, schoolYear, site, request.getExceptions()));

        return toAggregate(tenant, configuration);
    }

    private Scope resolveScope(String tenant, String schoolYear, String site) {
        String canonicalSchoolYear = schoolYearRepository.findByTenantAndCode(tenant, schoolYear)
                .map(year -> year.getCode())
                .orElseThrow(() -> new BadRequestException(
                        "The selected school year does not exist for this tenant."));
        String canonicalSite = site == null ? null : schoolSiteRepository.findByTenantAndCode(tenant, site)
                .map(schoolSite -> schoolSite.getCode())
                .orElseThrow(() -> new BadRequestException(
                        "The selected school site does not exist for this tenant."));
        return new Scope(canonicalSchoolYear, canonicalSite);
    }

    private Optional<TimeTableConfiguration> findConfigurationByScope(
            String tenant, String schoolYear, String site) {
        return site == null
                ? configurationRepository.findSchoolWideByScope(tenant, schoolYear)
                : configurationRepository.findSiteByScope(tenant, schoolYear, site);
    }

    private void deleteExceptionsForScope(String tenant, String schoolYear, String site) {
        if (site == null) {
            exceptionRepository.deleteAllForSchoolScope(tenant, schoolYear);
        } else {
            exceptionRepository.deleteAllForSiteScope(tenant, schoolYear, site);
        }
    }

    private void validateConfiguration(TimeTableConfigurationDto request) {
        if (request.getGenerationLevel() != null
                && (request.getGenerationLevel() < 1 || request.getGenerationLevel() > 4)) {
            throw new BadRequestException("generationLevel must be between 1 and 4.");
        }
        if (request.getTeacherLoadMetric() != null && !request.getTeacherLoadMetric().isBlank()
                && !java.util.Set.of("TICKS", "NET_TICKS", "NET_TICKS_SPLIT").contains(
                request.getTeacherLoadMetric().trim().toUpperCase(java.util.Locale.ROOT))) {
            throw new BadRequestException("teacherLoadMetric must be TICKS, NET_TICKS or NET_TICKS_SPLIT.");
        }
        requiredText(request.getName(), "name");
        if (request.getSlotDurationMinutes() == null
                || request.getSlotDurationMinutes() < 1
                || request.getSlotDurationMinutes() > 1440) {
            throw new BadRequestException("slotDurationMinutes must be between 1 and 1440.");
        }
        if (request.getMaxDailyAssessments() != null && request.getMaxDailyAssessments() < 1) {
            throw new BadRequestException("maxDailyAssessments must be at least 1.");
        }
        String timeZone = requiredText(request.getTimeZone(), "timeZone");
        if (!ZoneId.getAvailableZoneIds().contains(timeZone)) {
            throw new BadRequestException("timeZone must be a valid IANA zone id.");
        }

        List<TimeTableConfigurationDto.DaySchedule> schedules =
                request.getDaySchedules() == null ? List.of() : request.getDaySchedules();
        if (schedules.isEmpty()) {
            throw new BadRequestException("At least one complete weekly pattern is required.");
        }
        Set<String> patternDays = new HashSet<>();
        for (TimeTableConfigurationDto.DaySchedule schedule : schedules) {
            if (schedule == null || schedule.getDayOfWeek() == null) {
                throw new BadRequestException("Every weekly schedule must specify a day of week.");
            }
            String pattern = normalizeOptionalText(schedule.getWeekPattern());
            if (pattern == null) {
                pattern = "DEFAULT";
            }
            String key = pattern.toUpperCase() + ":" + schedule.getDayOfWeek();
            if (!patternDays.add(key)) {
                throw new BadRequestException("A week pattern cannot contain the same day more than once.");
            }
            TimeTableDaySchedule entity = toDayEntity(schedule, "validation", pattern);
            rejectViolations(entity);
        }

        for (String pattern : schedules.stream()
                .map(TimeTableConfigurationDto.DaySchedule::getWeekPattern)
                .map(TimeTableConfigurationService::normalizeOptionalText)
                .map(value -> value == null ? "DEFAULT" : value.toUpperCase())
                .distinct()
                .toList()) {
            long daysInPattern = schedules.stream()
                    .filter(day -> same(normalizeWeekPattern(day.getWeekPattern()), pattern))
                    .map(TimeTableConfigurationDto.DaySchedule::getDayOfWeek)
                    .distinct()
                    .count();
            if (daysInPattern != DayOfWeek.values().length) {
                throw new BadRequestException("Each weekly pattern must define all seven days, Sunday through Saturday.");
            }
            boolean hasActiveDay = schedules.stream()
                    .filter(day -> same(normalizeWeekPattern(day.getWeekPattern()), pattern))
                    .anyMatch(day -> Boolean.TRUE.equals(day.getActive()));
            if (!hasActiveDay) {
                throw new BadRequestException("Each weekly pattern must contain at least one active day.");
            }
        }
        validateSlotFitsEveryActiveDay(request.getSlotDurationMinutes(), schedules);

        List<TimeTableConfigurationDto.CalendarException> exceptions =
                request.getExceptions() == null ? List.of() : request.getExceptions();
        Set<java.time.LocalDate> dates = new HashSet<>();
        for (TimeTableConfigurationDto.CalendarException exception : exceptions) {
            if (exception == null || !dates.add(exception.getExceptionDate())) {
                throw new BadRequestException("Calendar exceptions must have unique dates within the selected scope.");
            }
            rejectViolations(toExceptionEntity(exception, "validation", "validation", null));
        }
    }

    /**
     * Rejects an active day in which no teaching period (opening hours minus breaks) can hold one slot: the Plan
     * request factory would otherwise refuse the whole generation later with a much less specific message.
     * Hours and breaks are already known to be valid and non-overlapping here ({@code isScheduleValid}).
     */
    private void validateSlotFitsEveryActiveDay(int slotMinutes,
                                                List<TimeTableConfigurationDto.DaySchedule> schedules) {
        for (TimeTableConfigurationDto.DaySchedule schedule : schedules) {
            if (!Boolean.TRUE.equals(schedule.getActive())) {
                continue;
            }
            java.time.LocalTime cursor = schedule.getStartTime();
            long longest = 0;
            List<TimeTableConfigurationDto.BreakPeriod> breaks = schedule.getBreaks() == null
                    ? List.of()
                    : schedule.getBreaks().stream()
                    .sorted(Comparator.comparing(TimeTableConfigurationDto.BreakPeriod::getStartTime))
                    .toList();
            for (TimeTableConfigurationDto.BreakPeriod dayBreak : breaks) {
                longest = Math.max(longest, java.time.Duration.between(cursor, dayBreak.getStartTime()).toMinutes());
                cursor = dayBreak.getEndTime();
            }
            longest = Math.max(longest, java.time.Duration.between(cursor, schedule.getEndTime()).toMinutes());
            if (longest < slotMinutes) {
                throw new BadRequestException("No teaching period on " + schedule.getDayOfWeek()
                        + " is long enough for a " + slotMinutes + "-minute slot.");
            }
        }
    }

    private void rejectViolations(Object value) {
        Set<ConstraintViolation<Object>> violations = validator.validate(value);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .sorted()
                    .findFirst()
                    .orElse("Invalid timetable configuration.");
            throw new BadRequestException(message);
        }
    }

    private TimeTableConfigurationDto toAggregate(String tenant, TimeTableConfiguration configuration) {
        TimeTableConfigurationDto dto = mapper.entityToDto(configuration);
        dto.setDaySchedules(dayScheduleRepository
                .findAllForConfiguration(tenant, configuration.getCode())
                .stream()
                .sorted(Comparator.comparing(TimeTableDaySchedule::getWeekPattern)
                        .thenComparingInt(TimeTableDaySchedule::getDayOrder))
                .map(this::toDayDto)
                .toList());
        dto.setExceptions(findExceptionsForScope(
                tenant, configuration.getSchoolYear(), configuration.getSite())
                .stream()
                .map(this::toExceptionDto)
                .toList());
        return dto;
    }

    private List<SchoolCalendarException> findExceptionsForScope(
            String tenant, String schoolYear, String site) {
        return site == null
                ? exceptionRepository.findAllForSchoolScope(tenant, schoolYear)
                : exceptionRepository.findAllForSiteScope(tenant, schoolYear, site);
    }

    private List<TimeTableDaySchedule> toDayEntities(
            String tenant, String configuration, List<TimeTableConfigurationDto.DaySchedule> schedules) {
        if (schedules == null) {
            return List.of();
        }
        return schedules.stream()
                .map(schedule -> {
                    String pattern = normalizeWeekPattern(schedule.getWeekPattern());
                    TimeTableDaySchedule entity = toDayEntity(schedule, configuration, pattern);
                    entity.setTenant(tenant);
                    return entity;
                })
                .toList();
    }

    private TimeTableDaySchedule toDayEntity(
            TimeTableConfigurationDto.DaySchedule schedule, String configuration, String pattern) {
        List<TimeTableBreak> breaks = new ArrayList<>();
        if (schedule.getBreaks() != null) {
            for (TimeTableConfigurationDto.BreakPeriod dayBreak : schedule.getBreaks()) {
                if (dayBreak == null) {
                    throw new BadRequestException("Break periods must not be null.");
                }
                breaks.add(new TimeTableBreak(
                        dayBreak.getStartTime(),
                        dayBreak.getEndTime(),
                        dayBreak.getType() == null ? null : TimeTableBreak.Type.valueOf(dayBreak.getType().name())));
            }
        }
        return TimeTableDaySchedule.builder()
                .configuration(configuration)
                .weekPattern(pattern)
                .dayOfWeek(schedule.getDayOfWeek())
                .active(schedule.getActive())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .breaks(new ArrayList<>(breaks))
                .build();
    }

    private TimeTableConfigurationDto.DaySchedule toDayDto(TimeTableDaySchedule schedule) {
        List<TimeTableConfigurationDto.BreakPeriod> breaks = schedule.getBreaks() == null ? List.of()
                : schedule.getBreaks().stream()
                .map(dayBreak -> new TimeTableConfigurationDto.BreakPeriod(
                        dayBreak.getStartTime(),
                        dayBreak.getEndTime(),
                        dayBreak.getType() == null ? null
                                : TimeTableConfigurationDto.BreakType.valueOf(dayBreak.getType().name())))
                .toList();
        return new TimeTableConfigurationDto.DaySchedule(
                schedule.getId(), schedule.getWeekPattern(), schedule.getDayOfWeek(),
                schedule.getActive(), schedule.getStartTime(), schedule.getEndTime(), new ArrayList<>(breaks));
    }

    private List<SchoolCalendarException> toExceptionEntities(
            String tenant, String schoolYear, String site,
            List<TimeTableConfigurationDto.CalendarException> exceptions) {
        if (exceptions == null) {
            return List.of();
        }
        return exceptions.stream()
                .map(exception -> {
                    SchoolCalendarException entity = toExceptionEntity(exception, tenant, schoolYear, site);
                    entity.setTenant(tenant);
                    return entity;
                })
                .toList();
    }

    private SchoolCalendarException toExceptionEntity(
            TimeTableConfigurationDto.CalendarException exception, String tenant, String schoolYear, String site) {
        SchoolCalendarException.Type type = exception.getType() == null ? null
                : SchoolCalendarException.Type.valueOf(exception.getType().name());
        return SchoolCalendarException.builder()
                .tenant(tenant)
                .schoolYear(schoolYear)
                .site(site)
                .exceptionDate(exception.getExceptionDate())
                .type(type)
                .startTime(exception.getStartTime())
                .endTime(exception.getEndTime())
                .description(exception.getDescription())
                .build();
    }

    private TimeTableConfigurationDto.CalendarException toExceptionDto(SchoolCalendarException exception) {
        return new TimeTableConfigurationDto.CalendarException(
                exception.getId(), exception.getExceptionDate(),
                exception.getType() == null ? null
                        : TimeTableConfigurationDto.CalendarExceptionType.valueOf(exception.getType().name()),
                exception.getStartTime(), exception.getEndTime(), exception.getDescription());
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(TimeTableConfiguration.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("TTC")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }

    private record Scope(String schoolYear, String site) {
    }
}
