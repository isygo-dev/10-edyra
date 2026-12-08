package eu.isygoit.service;

import eu.isygoit.dto.data.TeacherClassDetailsDto;
import eu.isygoit.dto.data.TeacherClassDto;
import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.enums.IEnumTeacherLinkStatus;
import eu.isygoit.exception.StudioForbiddenException;
import eu.isygoit.remote.pilot.TeacherContextFeignService;
import eu.isygoit.remote.pilot.TeacherScheduleFeignService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Optional;

/**
 * What the signed-in teacher is allowed to reference: who they are, which classes and which lessons are theirs.
 * Everything comes from PILOT at call time; nothing is cached or copied here.
 */
@Component
@RequiredArgsConstructor
public class TeacherScope {

    private final TeacherContextFeignService contextService;
    private final TeacherScheduleFeignService scheduleService;

    /**
     * The teacher code of the signed-in user.
     *
     * @throws StudioForbiddenException when the account is not linked to an active teacher
     */
    public String requireTeacherCode() {
        ResponseEntity<TeacherContextDto> response = contextService.getMyContext();
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null
                || response.getBody().getStatus() != IEnumTeacherLinkStatus.Types.LINKED
                || !StringUtils.hasText(response.getBody().getTeacherCode())) {
            throw new StudioForbiddenException("The account is not linked to a teacher.");
        }
        return response.getBody().getTeacherCode();
    }

    /**
     * One of the teacher's classes, or empty when it is not theirs.
     */
    public Optional<TeacherClassDto> myClass(String classCode) {
        if (!StringUtils.hasText(classCode)) {
            return Optional.empty();
        }
        try {
            ResponseEntity<TeacherClassDetailsDto> response = scheduleService.getMyClass(classCode.trim());
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                return Optional.empty();
            }
            return Optional.ofNullable(response.getBody().getSchoolClass());
        } catch (FeignException.NotFound | FeignException.Forbidden exception) {
            return Optional.empty();
        }
    }

    /**
     * A lesson of the teacher's published timetable on a date (cover lessons included), or empty.
     */
    public Optional<TeacherLessonDto> myLesson(Long slotId, LocalDate date) {
        if (slotId == null || date == null) {
            return Optional.empty();
        }
        ResponseEntity<TeacherDayDto> response = scheduleService.getMyDay(date);
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null || response.getBody().getLessons() == null) {
            return Optional.empty();
        }
        return response.getBody().getLessons().stream()
                .filter(lesson -> slotId.equals(lesson.getSlotId()))
                .findFirst();
    }
}
