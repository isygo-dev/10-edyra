package eu.isygoit.service;

import eu.isygoit.dto.data.TeacherAbsenceLessonDto;
import eu.isygoit.dto.data.TeacherAbsencePreviewDto;
import eu.isygoit.dto.data.TeacherAbsenceRequestCreateDto;
import eu.isygoit.dto.data.TeacherAbsenceRequestDto;
import eu.isygoit.enums.IEnumTeacherAbsenceStatus;
import eu.isygoit.enums.IEnumTeacherLinkStatus;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableReplacementStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.model.TeacherAbsenceRequest;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.model.TimetableReplacementRequest;
import eu.isygoit.repository.TeacherAbsenceRequestRepository;
import eu.isygoit.repository.TimeTableSlotRepository;
import eu.isygoit.repository.TimetableReplacementRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class TeacherAbsenceRequestService {

    private static final int MAX_RANGE_DAYS = 366;
    private static final String COVER_REASON = "Cover requested for approved teacher unavailability.";

    private final TeacherContextService teacherContextService;
    private final TimeTableSlotRepository slotRepository;
    private final TeacherAbsenceRequestRepository absenceRepository;
    private final TimetableReplacementRequestRepository replacementRepository;

    @Transactional(readOnly = true)
    public TeacherAbsencePreviewDto preview(String tenant, String user, LocalDate from, LocalDate until) {
        validateRange(from, until);
        String teacherCode = linkedTeacher(tenant, user);
        return buildPreview(tenant, teacherCode, from, until);
    }

    public TeacherAbsenceRequestDto create(String tenant, String user, TeacherAbsenceRequestCreateDto request) {
        if (request == null || request.getCategory() == null) {
            throw badRequest("An absence category is required.");
        }
        validateRange(request.getDateFrom(), request.getDateUntil());
        String teacherCode = linkedTeacher(tenant, user);
        boolean overlapsExisting = absenceRepository.findByTenantAndTeacher(tenant, teacherCode).stream()
                .filter(item -> item.getStatus() == IEnumTeacherAbsenceStatus.Types.PENDING_APPROVAL
                        || item.getStatus() == IEnumTeacherAbsenceStatus.Types.APPROVED)
                .anyMatch(item -> overlaps(item.getDateFrom(), item.getDateUntil(),
                        request.getDateFrom(), request.getDateUntil()));
        if (overlapsExisting) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "An active absence request already overlaps these dates.");
        }

        TeacherAbsenceRequest saved = absenceRepository.save(TeacherAbsenceRequest.builder()
                .tenant(tenant)
                .teacherCode(teacherCode)
                .dateFrom(request.getDateFrom())
                .dateUntil(request.getDateUntil())
                .category(request.getCategory())
                .note(trimToNull(request.getNote()))
                .coverWork(trimToNull(request.getCoverWork()))
                .status(IEnumTeacherAbsenceStatus.Types.PENDING_APPROVAL)
                .requestedBy(user)
                .requestedAt(LocalDateTime.now())
                .build());
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<TeacherAbsenceRequestDto> mine(String tenant, String user) {
        String teacherCode = linkedTeacher(tenant, user);
        return absenceRepository.findByTenantAndTeacher(tenant, teacherCode).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TeacherAbsenceRequestDto> pending(String tenant) {
        return absenceRepository.findByTenantAndStatus(tenant,
                        IEnumTeacherAbsenceStatus.Types.PENDING_APPROVAL).stream()
                .map(this::toDto)
                .toList();
    }

    public TeacherAbsenceRequestDto approve(String tenant, Long requestId, String reviewer) {
        TeacherAbsenceRequest request = request(tenant, requestId);
        requirePending(request);
        createCoverRequests(tenant, request);
        request.setStatus(IEnumTeacherAbsenceStatus.Types.APPROVED);
        request.setReviewedBy(reviewer);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewComment(null);
        return toDto(absenceRepository.save(request));
    }

    public TeacherAbsenceRequestDto reject(String tenant, Long requestId, String reviewer, String comment) {
        TeacherAbsenceRequest request = request(tenant, requestId);
        requirePending(request);
        request.setStatus(IEnumTeacherAbsenceStatus.Types.REJECTED);
        request.setReviewedBy(reviewer);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewComment(trimToNull(comment));
        return toDto(absenceRepository.save(request));
    }

    public TeacherAbsenceRequestDto cancel(String tenant, String user, Long requestId) {
        String teacherCode = linkedTeacher(tenant, user);
        TeacherAbsenceRequest request = request(tenant, requestId);
        if (!sameCode(teacherCode, request.getTeacherCode())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Absence request was not found.");
        }
        requirePending(request);
        request.setStatus(IEnumTeacherAbsenceStatus.Types.CANCELLED);
        request.setReviewedBy(user);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewComment("Cancelled by requester.");
        return toDto(absenceRepository.save(request));
    }

    private TeacherAbsencePreviewDto buildPreview(String tenant, String teacherCode,
                                                  LocalDate from, LocalDate until) {
        return TeacherAbsencePreviewDto.builder()
                .dateFrom(from)
                .dateUntil(until)
                .affectedLessons(affectedLessons(tenant, teacherCode, from, until))
                .build();
    }

    private List<TeacherAbsenceLessonDto> affectedLessons(String tenant, String teacherCode,
                                                           LocalDate from, LocalDate until) {
        List<TimeTableSlot> slots = slotRepository.findForTeacher(tenant, teacherCode,
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED);
        List<TeacherAbsenceLessonDto> result = new ArrayList<>();
        for (LocalDate date = from; !date.isAfter(until); date = date.plusDays(1)) {
            LocalDate occurrenceDate = date;
            TeacherScheduleService.lessonsOn(slots, occurrenceDate).forEach(lesson -> result.add(
                    TeacherAbsenceLessonDto.builder().date(occurrenceDate).lesson(lesson).build()));
        }
        return result;
    }

    private TeacherAbsenceRequestDto toDto(TeacherAbsenceRequest request) {
        return TeacherAbsenceRequestDto.builder()
                .id(request.getId())
                .teacherCode(request.getTeacherCode())
                .dateFrom(request.getDateFrom())
                .dateUntil(request.getDateUntil())
                .category(request.getCategory())
                .note(request.getNote())
                .coverWork(request.getCoverWork())
                .status(request.getStatus())
                .requestedAt(request.getRequestedAt())
                .reviewedBy(request.getReviewedBy())
                .reviewedAt(request.getReviewedAt())
                .reviewComment(request.getReviewComment())
                .affectedLessons(affectedLessons(request.getTenant(), request.getTeacherCode(),
                        request.getDateFrom(), request.getDateUntil()))
                .build();
    }

    private void createCoverRequests(String tenant, TeacherAbsenceRequest absence) {
        List<TeacherAbsenceLessonDto> lessons = affectedLessons(tenant, absence.getTeacherCode(),
                absence.getDateFrom(), absence.getDateUntil());
        Map<String, List<TimetableReplacementRequest>> existingByTimetable = new HashMap<>();
        for (TeacherAbsenceLessonDto affected : lessons) {
            var lesson = affected.getLesson();
            if (lesson.getTimetableCode() == null || lesson.getSlotId() == null) {
                continue;
            }
            List<TimetableReplacementRequest> existing = existingByTimetable.computeIfAbsent(
                    lesson.getTimetableCode(),
                    code -> new ArrayList<>(replacementRepository.findByTenantAndTimetableCode(tenant, code)));
            boolean alreadyRequested = existing.stream()
                    .anyMatch(item -> lesson.getSlotId().equals(item.getSlotId())
                            && affected.getDate().equals(item.getReplacementDate())
                            && item.getStatus() != IEnumTimetableReplacementStatus.Types.REJECTED);
            if (alreadyRequested) {
                continue;
            }
            TimetableReplacementRequest replacement = TimetableReplacementRequest.builder()
                    .tenant(tenant)
                    .timetableCode(lesson.getTimetableCode())
                    .slotId(lesson.getSlotId())
                    .replacementDate(affected.getDate())
                    .previousTeacher(absence.getTeacherCode())
                    .previousRoom(lesson.getRoomCode())
                    .reason(COVER_REASON)
                    .coverWork(absence.getCoverWork())
                    .status(IEnumTimetableReplacementStatus.Types.PENDING_APPROVAL)
                    .requestedBy(absence.getRequestedBy())
                    .requestedAt(absence.getRequestedAt())
                    .build();
            existing.add(replacementRepository.save(replacement));
        }
    }

    private String linkedTeacher(String tenant, String user) {
        if (tenant == null || tenant.isBlank() || user == null || user.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        var context = teacherContextService.resolve(tenant, user);
        if (context.getStatus() != IEnumTeacherLinkStatus.Types.LINKED
                || context.getTeacherCode() == null || context.getTeacherCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "The signed-in user is not linked to one active teacher.");
        }
        return context.getTeacherCode();
    }

    private TeacherAbsenceRequest request(String tenant, Long requestId) {
        return absenceRepository.findByTenantAndId(tenant, requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Absence request was not found."));
    }

    private static void validateRange(LocalDate from, LocalDate until) {
        if (from == null || until == null || until.isBefore(from)) {
            throw badRequest("A valid absence date range is required.");
        }
        if (from.isBefore(LocalDate.now())) {
            throw badRequest("Absence requests cannot start in the past.");
        }
        if (ChronoUnit.DAYS.between(from, until) >= MAX_RANGE_DAYS) {
            throw badRequest("An absence request cannot span more than 366 calendar days.");
        }
    }

    private static boolean overlaps(LocalDate firstFrom, LocalDate firstUntil,
                                    LocalDate secondFrom, LocalDate secondUntil) {
        return !firstFrom.isAfter(secondUntil) && !secondFrom.isAfter(firstUntil);
    }

    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static boolean sameCode(String first, String second) {
        return first != null && second != null && first.equalsIgnoreCase(second);
    }

    private static void requirePending(TeacherAbsenceRequest request) {
        if (request.getStatus() != IEnumTeacherAbsenceStatus.Types.PENDING_APPROVAL) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only a pending absence request can be reviewed or cancelled.");
        }
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
