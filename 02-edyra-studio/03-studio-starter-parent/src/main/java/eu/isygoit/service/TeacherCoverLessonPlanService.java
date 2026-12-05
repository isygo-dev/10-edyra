package eu.isygoit.service;

import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.dto.data.TeacherCoverLessonPlanDto;
import eu.isygoit.dto.data.TeacherCoverLessonPlanUpdateDto;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.enums.IEnumTeacherLinkStatus;
import eu.isygoit.model.CoverLessonPlan;
import eu.isygoit.repository.CoverLessonPlanRepository;
import eu.isygoit.remote.pilot.TeacherContextFeignService;
import eu.isygoit.remote.pilot.TeacherScheduleFeignService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TeacherCoverLessonPlanService {

    private final CoverLessonPlanRepository repository;
    private final TeacherContextFeignService teacherContextService;
    private final TeacherScheduleFeignService scheduleService;

    @Transactional(readOnly = true)
    public Optional<TeacherCoverLessonPlanDto> getMyPlan(String tenant, Long slotId, LocalDate date) {
        if (slotId == null || date == null) {
            return Optional.empty();
        }
        return linkedTeacher().flatMap(teacher -> myLesson(slotId, date)
                .filter(lesson -> lesson.isCoverLesson()
                        ? hasCoverAccess(slotId, date)
                        : true)
                .flatMap(lesson -> repository.findByTenantAndSlotAndDate(tenant, slotId, date)
                        .filter(plan -> lesson.isCoverLesson()
                                ? plan.isSharedWithCover()
                                : sameCode(plan.getTeacherCode(), teacher.getTeacherCode()))
                        .map(plan -> toDto(plan, true))
                        .or(() -> lesson.isCoverLesson()
                                ? Optional.of(emptyPlan(slotId, date))
                                : Optional.of(emptyPlan(slotId, date)))));
    }

    @Transactional
    public Optional<TeacherCoverLessonPlanDto> saveMyPlan(String tenant, Long slotId, LocalDate date,
                                                          TeacherCoverLessonPlanUpdateDto request) {
        if (slotId == null || date == null || request == null
                || !StringUtils.hasText(request.getTitle())
                || (request.getContent() != null && request.getContent().length() > 1000)) {
            throw new IllegalArgumentException("A title is required and plan content must not exceed 1000 characters.");
        }
        return linkedTeacher().flatMap(teacher -> myLesson(slotId, date)
                .filter(lesson -> !lesson.isCoverLesson())
                .flatMap(lesson -> {
                    CoverLessonPlan plan = repository.findByTenantAndSlotAndDate(tenant, slotId, date)
                            .orElseGet(CoverLessonPlan::new);
                    if (plan.getTeacherCode() != null
                            && !sameCode(plan.getTeacherCode(), teacher.getTeacherCode())) {
                        return Optional.empty();
                    }
                    plan.setTenant(tenant);
                    plan.setSlotId(slotId);
                    plan.setLessonDate(date);
                    plan.setTeacherCode(teacher.getTeacherCode());
                    plan.setTitle(request.getTitle().trim());
                    plan.setContent(request.getContent() == null ? "" : request.getContent().trim());
                    plan.setSharedWithCover(request.isSharedWithCover());
                    return Optional.of(toDto(repository.save(plan), true));
                }));
    }

    private Optional<TeacherContextDto> linkedTeacher() {
        ResponseEntity<TeacherContextDto> response = teacherContextService.getMyContext();
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getStatus() != IEnumTeacherLinkStatus.Types.LINKED
                || !StringUtils.hasText(response.getBody().getTeacherCode())) {
            return Optional.empty();
        }
        return Optional.of(response.getBody());
    }

    private Optional<TeacherLessonDto> myLesson(Long slotId, LocalDate date) {
        ResponseEntity<TeacherDayDto> response = scheduleService.getMyDay(date);
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null || response.getBody().getLessons() == null) {
            return Optional.empty();
        }
        Optional<TeacherLessonDto> scheduledLesson = response.getBody().getLessons().stream()
                .filter(lesson -> slotId.equals(lesson.getSlotId()))
                .findFirst();
        if (scheduledLesson.isPresent()) {
            return scheduledLesson;
        }
        ResponseEntity<TeacherLessonDto> ownerLesson = scheduleService.getMyCoverPlanLesson(slotId, date);
        if (ownerLesson == null || !ownerLesson.getStatusCode().is2xxSuccessful()) {
            return Optional.empty();
        }
        return Optional.ofNullable(ownerLesson.getBody());
    }

    private boolean hasCoverAccess(Long slotId, LocalDate date) {
        try {
            ResponseEntity<?> response = scheduleService.getMyCoverRoster(slotId, date);
            return response != null && response.getStatusCode().is2xxSuccessful();
        } catch (FeignException.NotFound exception) {
            return false;
        }
    }

    private static TeacherCoverLessonPlanDto emptyPlan(Long slotId, LocalDate date) {
        return TeacherCoverLessonPlanDto.builder()
                .slotId(slotId)
                .date(date)
                .available(false)
                .sharedWithCover(false)
                .build();
    }

    private static TeacherCoverLessonPlanDto toDto(CoverLessonPlan plan, boolean available) {
        return TeacherCoverLessonPlanDto.builder()
                .slotId(plan.getSlotId())
                .date(plan.getLessonDate())
                .title(plan.getTitle())
                .content(plan.getContent())
                .sharedWithCover(plan.isSharedWithCover())
                .available(available)
                .build();
    }

    private static boolean sameCode(String first, String second) {
        return first != null && second != null && first.trim().equalsIgnoreCase(second.trim());
    }
}
