package eu.isygoit.service;

import eu.isygoit.dto.data.TeacherAttendanceEntryDto;
import eu.isygoit.dto.data.TeacherAttendanceFollowUpCreateDto;
import eu.isygoit.dto.data.TeacherAttendanceCorrectionDecisionDto;
import eu.isygoit.dto.data.TeacherAttendanceChangeDto;
import eu.isygoit.dto.data.TeacherAttendanceCorrectionRequestDto;
import eu.isygoit.dto.data.TeacherAttendanceRosterDto;
import eu.isygoit.dto.data.TeacherAttendanceSaveRequestDto;
import eu.isygoit.dto.data.TeacherAttendanceStudentDto;
import eu.isygoit.dto.data.TeacherAttendanceTrendDto;
import eu.isygoit.dto.data.TeacherStudentAttendanceTrendDto;
import eu.isygoit.dto.data.TeacherSubjectAttendanceTrendDto;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.dto.data.RepeatedAttendanceAlertDto;
import eu.isygoit.dto.data.WellbeingFollowUpCreateDto;
import eu.isygoit.dto.data.WellbeingFollowUpDto;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.enums.IEnumWellbeingFollowUpType;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.model.Settings;
import eu.isygoit.model.Student;
import eu.isygoit.model.StudentAttendance;
import eu.isygoit.model.StudentAttendanceChangeHistory;
import eu.isygoit.model.StudentAttendanceCorrectionRequest;
import eu.isygoit.repository.SettingsRepository;
import eu.isygoit.repository.StudentAttendanceChangeHistoryRepository;
import eu.isygoit.repository.StudentAttendanceCorrectionRequestRepository;
import eu.isygoit.repository.StudentAttendanceRepository;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.repository.TimeTableSlotRepository;
import eu.isygoit.repository.TeacherAttendanceStudentView;
import eu.isygoit.service.impl.StudentAttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.function.Function;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class TeacherAttendanceService {

    private static final int DEFAULT_CORRECTION_WINDOW_DAYS = 7;
    private static final String CORRECTION_WINDOW_SETTING = "attendance.correction-window-days";
    private static final String PENDING_REQUEST = "PENDING";
    private static final String APPROVED_REQUEST = "APPROVED";
    private static final String REJECTED_REQUEST = "REJECTED";

    private final TeacherScheduleService teacherScheduleService;
    private final StudentRepository studentRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final StudentAttendanceChangeHistoryRepository historyRepository;
    private final StudentAttendanceCorrectionRequestRepository correctionRequestRepository;
    private final SettingsRepository settingsRepository;
    private final StudentAttendanceService attendanceWriteService;
    private final TimeTableSlotRepository slotRepository;
    private final StudentWellbeingFollowUpService followUpService;

    @Transactional(readOnly = true)
    public TeacherAttendanceRosterDto get(String tenant, String user, Long slotId, LocalDate date) {
        TeacherLessonDto lesson = lessonForTeacher(tenant, user, slotId, date);
        List<TeacherAttendanceStudentDto> students = students(tenant, lesson);
        List<StudentAttendance> saved = attendanceRepository.findForLesson(
                tenant, lesson.getClassCode(), slotId, date);
        return roster(tenant, lesson, date, students, saved, user, correctionWindowDays(tenant), List.of());
    }

    @Transactional(readOnly = true)
    public TeacherAttendanceTrendDto trends(String tenant, String user, String classCode,
                                             LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from) || from.isBefore(to.minusDays(365))) {
            throw badRequest("A valid attendance trend period of up to 366 days is required.");
        }
        if (!teacherScheduleService.teachesClass(tenant, user, classCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Class not found for the current teacher.");
        }

        List<TeacherAttendanceStudentView> roster =
                studentRepository.findAttendanceRoster(tenant, classCode, IEnumStudentStatus.Types.ENROLLED);
        Map<String, TrendStudent> students = new HashMap<>();
        for (TeacherAttendanceStudentView student : roster) {
            students.put(normalize(student.getStudentCode()), new TrendStudent(
                    student.getStudentCode(), student.getFirstName(), student.getLastName()));
        }
        List<StudentAttendance> records = attendanceRepository.findForFollowUpSearch(
                tenant, from, to, classCode, null);
        Set<String> missingStudentCodes = records.stream()
                .map(StudentAttendance::getStudentCode)
                .filter(StringUtils::hasText)
                .map(String::trim)
                .filter(code -> !students.containsKey(normalize(code)))
                .map(TeacherAttendanceService::normalize)
                .collect(java.util.stream.Collectors.toSet());
        if (!missingStudentCodes.isEmpty()) {
            for (Student student : studentRepository.findByTenantAndCodesWithClasses(tenant, missingStudentCodes)) {
                students.put(normalize(student.getCode()), new TrendStudent(
                        student.getCode(), student.getFirstName(), student.getLastName()));
            }
        }
        List<Long> slotIds = records.stream().map(StudentAttendance::getSlotId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, eu.isygoit.model.TimeTableSlot> slots = slotIds.isEmpty()
                ? Map.of()
                : slotRepository.findWithSubjectsByTenantAndIds(tenant, slotIds).stream()
                        .collect(java.util.stream.Collectors.toMap(
                                eu.isygoit.model.TimeTableSlot::getId, Function.identity()));

        for (StudentAttendance record : records) {
            TrendStudent student = students.computeIfAbsent(normalize(record.getStudentCode()),
                    key -> new TrendStudent(record.getStudentCode(), null, null));
            increment(student, record.getStatus());
            eu.isygoit.model.TimeTableSlot slot = record.getSlotId() == null
                    ? null : slots.get(record.getSlotId());
            String subjectCode = slot == null ? null : firstText(
                    slot.getSubjectRef() == null ? null : slot.getSubjectRef().getCode(), slot.getSubject());
            String subjectName = slot == null ? null : firstText(
                    slot.getSubjectRef() == null ? null : slot.getSubjectRef().getName(), slot.getSubject());
            String subjectKey = subjectCode == null ? "_UNASSIGNED" : normalize(subjectCode);
            TeacherSubjectAttendanceTrendDto subject = student.subjects.computeIfAbsent(subjectKey, key ->
                    TeacherSubjectAttendanceTrendDto.builder()
                            .subjectCode(subjectCode)
                            .subjectName(subjectName)
                            .build());
            increment(subject, record.getStatus());
        }

        List<TeacherStudentAttendanceTrendDto> summaries = students.values().stream()
                .map(TrendStudent::toDto)
                .sorted(Comparator.comparing(TeacherStudentAttendanceTrendDto::getLastName,
                                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                        .thenComparing(TeacherStudentAttendanceTrendDto::getFirstName,
                                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                        .thenComparing(TeacherStudentAttendanceTrendDto::getStudentCode,
                                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
        List<RepeatedAttendanceAlertDto> repeatedAlerts = followUpService
                .searchRepetitionsForTenant(tenant, from, to, classCode, null).stream()
                .filter(RepeatedAttendanceAlertDto::isRepeated)
                .toList();
        return TeacherAttendanceTrendDto.builder()
                .classCode(classCode)
                .periodStart(from)
                .periodEnd(to)
                .source("PILOT_STUDENT_ATTENDANCE")
                .generatedAt(LocalDateTime.now())
                .students(summaries)
                .repeatedAlerts(repeatedAlerts)
                .build();
    }

    @Transactional(readOnly = true)
    public TeacherAttendanceTrendDto studentTrends(String tenant, String user, String classCode,
                                                    String studentCode, LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from) || from.isBefore(to.minusDays(365))) {
            throw badRequest("A valid attendance trend period of up to 366 days is required.");
        }
        List<Long> slotIds = teacherScheduleService.getMyClassSlotIds(tenant, user, classCode);
        if (slotIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found for the current teacher.");
        }
        TeacherAttendanceStudentView student = studentRepository.findAttendanceRoster(
                        tenant, classCode, IEnumStudentStatus.Types.ENROLLED).stream()
                .filter(row -> sameCode(row.getStudentCode(), studentCode))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found for the current teacher."));

        List<StudentAttendance> records = attendanceRepository.findTeacherStudentHistory(
                tenant, classCode, studentCode, from, to, slotIds);
        List<Long> recordSlotIds = records.stream()
                .map(StudentAttendance::getSlotId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, eu.isygoit.model.TimeTableSlot> slots = recordSlotIds.isEmpty()
                ? Map.of()
                : slotRepository.findWithSubjectsByTenantAndIds(tenant, recordSlotIds).stream()
                .collect(java.util.stream.Collectors.toMap(
                        eu.isygoit.model.TimeTableSlot::getId, Function.identity(), (first, ignored) -> first));

        TrendStudent summary = new TrendStudent(
                student.getStudentCode(), student.getFirstName(), student.getLastName());
        for (StudentAttendance record : records) {
            increment(summary, record.getStatus());
            eu.isygoit.model.TimeTableSlot slot = record.getSlotId() == null
                    ? null : slots.get(record.getSlotId());
            String subjectCode = slot == null ? null : firstText(
                    slot.getSubjectRef() == null ? null : slot.getSubjectRef().getCode(), slot.getSubject());
            String subjectName = slot == null ? null : firstText(
                    slot.getSubjectRef() == null ? null : slot.getSubjectRef().getName(), slot.getSubject());
            String subjectKey = subjectCode == null ? "_UNASSIGNED" : normalize(subjectCode);
            TeacherSubjectAttendanceTrendDto subject = summary.subjects.computeIfAbsent(subjectKey, key ->
                    TeacherSubjectAttendanceTrendDto.builder()
                            .subjectCode(subjectCode)
                            .subjectName(subjectName)
                            .build());
            increment(subject, record.getStatus());
        }

        return TeacherAttendanceTrendDto.builder()
                .classCode(classCode)
                .periodStart(from)
                .periodEnd(to)
                .source("PILOT_TEACHER_ATTENDANCE")
                .generatedAt(LocalDateTime.now())
                .students(List.of(summary.toDto()))
                .repeatedAlerts(List.of())
                .build();
    }

    @Transactional
    public WellbeingFollowUpDto createAttendanceFollowUp(
            String tenant, String user, String classCode, TeacherAttendanceFollowUpCreateDto request) {
        if (request == null || !StringUtils.hasText(request.getStudentCode())
                || request.getAttendanceStatus() == null || request.getPeriodStart() == null
                || request.getPeriodEnd() == null || !StringUtils.hasText(request.getResponsible())
                || request.getDueDate() == null) {
            throw badRequest("Student, repeated attendance status, period, responsible person, and due date are required.");
        }
        IEnumAttendanceStatus.Types status = request.getAttendanceStatus();
        if (status != IEnumAttendanceStatus.Types.ABSENT && status != IEnumAttendanceStatus.Types.LATE) {
            throw badRequest("Only repeated absence or lateness can be referred.");
        }
        if (!teacherScheduleService.teachesClass(tenant, user, classCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Class not found for the current teacher.");
        }
        RepeatedAttendanceAlertDto alert = followUpService.searchRepetitionsForTenant(
                        tenant, request.getPeriodStart(), request.getPeriodEnd(), classCode, status).stream()
                .filter(RepeatedAttendanceAlertDto::isRepeated)
                .filter(item -> sameCode(item.getStudentCode(), request.getStudentCode()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "The approved attendance threshold is not reached for this student."));
        IEnumWellbeingFollowUpType.Types type = status == IEnumAttendanceStatus.Types.ABSENT
                ? IEnumWellbeingFollowUpType.Types.ABSENCE : IEnumWellbeingFollowUpType.Types.LATE;
        return followUpService.createCase(tenant, WellbeingFollowUpCreateDto.builder()
                .studentCode(alert.getStudentCode())
                .classCode(alert.getClassCode())
                .type(type)
                .periodStart(alert.getPeriodStart())
                .periodEnd(alert.getPeriodEnd())
                .occurrenceCount(alert.getOccurrenceCount())
                .responsible(request.getResponsible())
                .dueDate(request.getDueDate())
                .build());
    }

    public TeacherAttendanceRosterDto save(String tenant, String user, Long slotId,
                                           TeacherAttendanceSaveRequestDto request) {
        if (request == null || request.getDate() == null || request.getEntries() == null) {
            throw badRequest("Attendance date and roster entries are required.");
        }
        LocalDate date = request.getDate();
        TeacherLessonDto lesson = lessonForTeacher(tenant, user, slotId, date);
        List<TeacherAttendanceStudentDto> students = students(tenant, lesson);
        validateEntries(students, request.getEntries(), lesson);
        int correctionWindowDays = correctionWindowDays(tenant);
        LocalDate correctionCutoff = LocalDate.now().minusDays(correctionWindowDays);

        Map<String, StudentAttendance> existingByStudent = new HashMap<>();
        for (StudentAttendance attendance : attendanceRepository.findForLesson(
                tenant, lesson.getClassCode(), slotId, date)) {
            String key = normalize(attendance.getStudentCode());
            if (existingByStudent.put(key, attendance) != null) {
                throw new IllegalStateException("Duplicate attendance records exist for one lesson and student.");
            }
        }

        List<TeacherAttendanceCorrectionRequestDto> correctionRequests = new ArrayList<>();
        for (TeacherAttendanceEntryDto entry : request.getEntries()) {
            String studentCode = entry.getStudentCode().trim();
            StudentAttendance attendance = existingByStudent.get(normalize(studentCode));
            IEnumAttendanceStatus.Types previousStatus = attendance == null ? null : attendance.getStatus();
            LocalTime previousArrivalTime = attendance == null ? null : attendance.getArrivalTime();
            if (Objects.equals(previousStatus, entry.getStatus())
                    && Objects.equals(previousArrivalTime, entry.getArrivalTime())) {
                continue;
            }
            if (date.isBefore(correctionCutoff)) {
                StudentAttendanceCorrectionRequest correctionRequest = correctionRequest(
                        tenant, user, lesson, date, studentCode, previousStatus, previousArrivalTime, entry);
                correctionRequests.add(toCorrectionRequestDto(correctionRequestRepository.save(correctionRequest)));
                continue;
            }
            if (attendance != null) {
                historyRepository.save(changeHistory(tenant, user, lesson, date, studentCode,
                        previousStatus, entry.getStatus(), previousArrivalTime, entry.getArrivalTime(),
                        entry.getReason()));
            }
            if (entry.getStatus() == null) {
                if (attendance != null) {
                    attendanceRepository.delete(attendance);
                }
                continue;
            }
            if (attendance == null) {
                attendanceWriteService.create(tenant, StudentAttendance.builder()
                        .classCode(lesson.getClassCode())
                        .slotId(slotId)
                        .studentCode(studentCode)
                        .attendanceDate(date)
                        .status(entry.getStatus())
                        .arrivalTime(entry.getArrivalTime())
                        .recordedBy(user)
                        .build());
            } else {
                attendance.setStatus(entry.getStatus());
                attendance.setArrivalTime(entry.getArrivalTime());
                attendance.setRecordedBy(user);
                attendanceRepository.save(attendance);
            }
        }

        List<StudentAttendance> saved = attendanceRepository.findForLesson(
                tenant, lesson.getClassCode(), slotId, date);
        return roster(tenant, lesson, date, students, saved, user, correctionWindowDays, correctionRequests);
    }

    @Transactional(readOnly = true)
    public List<TeacherAttendanceCorrectionRequestDto> getPendingCorrections(String tenant) {
        return correctionRequestRepository.findByTenantIgnoreCaseAndRequestStateOrderByRequestedAtAsc(
                        tenant, PENDING_REQUEST).stream()
                .map(TeacherAttendanceService::toCorrectionRequestDto)
                .toList();
    }

    public TeacherAttendanceCorrectionRequestDto reviewCorrection(
            String tenant, String user, Long requestId, TeacherAttendanceCorrectionDecisionDto decision) {
        if (requestId == null || decision == null) {
            throw badRequest("A correction request and decision are required.");
        }
        String reviewReason = normalizeReason(decision.getReviewReason());
        if (reviewReason != null && reviewReason.length() > 500) {
            throw badRequest("The review reason must not exceed 500 characters.");
        }
        StudentAttendanceCorrectionRequest request = correctionRequestRepository
                .findByTenantIgnoreCaseAndId(tenant, requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "The attendance correction request was not found."));
        if (!PENDING_REQUEST.equals(request.getRequestState())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The attendance correction request has already been reviewed.");
        }
        if (decision.isApproved()) {
            applyCorrection(tenant, user, request);
        }
        request.setRequestState(decision.isApproved() ? APPROVED_REQUEST : REJECTED_REQUEST);
        request.setReviewedBy(user);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewReason(reviewReason);
        return toCorrectionRequestDto(correctionRequestRepository.save(request));
    }

    private void applyCorrection(String tenant, String reviewer,
                                 StudentAttendanceCorrectionRequest request) {
        List<StudentAttendance> records = attendanceRepository.findForLesson(
                tenant, request.getClassCode(), request.getSlotId(), request.getAttendanceDate());
        List<StudentAttendance> matching = records.stream()
                .filter(item -> normalize(item.getStudentCode()).equals(normalize(request.getStudentCode())))
                .toList();
        if (matching.size() > 1) {
            throw new IllegalStateException("Duplicate attendance records exist for one lesson and student.");
        }
        StudentAttendance current = matching.isEmpty() ? null : matching.get(0);
        IEnumAttendanceStatus.Types currentStatus = current == null ? null : current.getStatus();
        LocalTime currentArrivalTime = current == null ? null : current.getArrivalTime();
        if (!Objects.equals(currentStatus, request.getFromStatus())
                || !Objects.equals(currentArrivalTime, request.getFromArrivalTime())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Attendance changed after this correction was requested.");
        }

        historyRepository.save(changeHistory(tenant, reviewer, request.getClassCode(), request.getSlotId(),
                request.getAttendanceDate(), request.getStudentCode(), currentStatus, request.getToStatus(),
                currentArrivalTime, request.getToArrivalTime(), request.getReason()));
        if (request.getToStatus() == null) {
            if (current != null) {
                attendanceRepository.delete(current);
            }
        } else if (current == null) {
            attendanceWriteService.create(tenant, StudentAttendance.builder()
                    .classCode(request.getClassCode())
                    .slotId(request.getSlotId())
                    .studentCode(request.getStudentCode())
                    .attendanceDate(request.getAttendanceDate())
                    .status(request.getToStatus())
                    .arrivalTime(request.getToArrivalTime())
                    .recordedBy(reviewer)
                    .build());
        } else {
            current.setStatus(request.getToStatus());
            current.setArrivalTime(request.getToArrivalTime());
            current.setRecordedBy(reviewer);
            attendanceRepository.save(current);
        }
    }

    private TeacherLessonDto lessonForTeacher(String tenant, String user, Long slotId, LocalDate date) {
        if (slotId == null || date == null) {
            throw badRequest("A timetable slot and lesson date are required.");
        }
        TeacherDayDto day = teacherScheduleService.getDay(tenant, user, date)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "The signed-in user is not linked to an active teacher."));
        return day.getLessons().stream()
                .filter(lesson -> slotId.equals(lesson.getSlotId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "The selected lesson is not assigned to this teacher on that date."));
    }

    private List<TeacherAttendanceStudentDto> students(String tenant, TeacherLessonDto lesson) {
        if (!StringUtils.hasText(lesson.getClassCode())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The selected lesson has no class roster.");
        }
        return studentRepository.findAttendanceRoster(tenant, lesson.getClassCode(),
                        IEnumStudentStatus.Types.ENROLLED).stream()
                .map(TeacherAttendanceService::attendanceStudent)
                .toList();
    }

    private static TeacherAttendanceStudentDto attendanceStudent(TeacherAttendanceStudentView student) {
        return TeacherAttendanceStudentDto.builder()
                .studentId(student.getStudentId())
                .studentCode(student.getStudentCode())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .supportFlag(Boolean.TRUE.equals(student.getSupportFlag()))
                .build();
    }

    private static void validateEntries(List<TeacherAttendanceStudentDto> students,
                                        List<TeacherAttendanceEntryDto> entries,
                                        TeacherLessonDto lesson) {
        Set<String> rosterCodes = new HashSet<>();
        for (TeacherAttendanceStudentDto student : students) {
            if (StringUtils.hasText(student.getStudentCode())) {
                rosterCodes.add(normalize(student.getStudentCode()));
            }
        }
        if (entries.size() != rosterCodes.size()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The class roster changed. Reload attendance before saving.");
        }
        Set<String> submittedCodes = new HashSet<>();
        for (TeacherAttendanceEntryDto entry : entries) {
            if (entry == null || !StringUtils.hasText(entry.getStudentCode())) {
                throw badRequest("Every attendance entry must identify a student.");
            }
            if (entry.getReason() != null && entry.getReason().trim().length() > 500) {
                throw badRequest("Attendance correction reasons cannot exceed 500 characters.");
            }
            String studentCode = normalize(entry.getStudentCode());
            if (!rosterCodes.contains(studentCode) || !submittedCodes.add(studentCode)) {
                throw badRequest("Attendance entries must contain each current class student exactly once.");
            }
            validateArrivalTime(lesson, entry);
        }
    }

    private static void validateArrivalTime(TeacherLessonDto lesson, TeacherAttendanceEntryDto entry) {
        LocalTime arrivalTime = entry.getArrivalTime();
        if (entry.getStatus() != IEnumAttendanceStatus.Types.LATE) {
            if (arrivalTime != null) {
                throw badRequest("Arrival time can only be recorded for a late student.");
            }
            return;
        }
        if (arrivalTime == null) {
            throw badRequest("Arrival time is required for a late student.");
        }
        LocalTime lessonStart = lesson.getStartTime();
        LocalTime lessonEnd = lesson.getEndTime();
        if (lessonStart == null || lessonEnd == null || !lessonStart.isBefore(lessonEnd)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The selected lesson does not have valid start and end times.");
        }
        if (arrivalTime.isBefore(lessonStart) || arrivalTime.isAfter(lessonEnd)) {
            throw badRequest("Arrival time must fall within the selected lesson.");
        }
    }

    private TeacherAttendanceRosterDto roster(String tenant, TeacherLessonDto lesson, LocalDate date,
                                               List<TeacherAttendanceStudentDto> students,
                                               List<StudentAttendance> attendance,
                                               String user, int correctionWindowDays,
                                               List<TeacherAttendanceCorrectionRequestDto> requestsSubmitted) {
        Map<String, StudentAttendance> byStudent = new HashMap<>();
        for (StudentAttendance item : attendance) {
            byStudent.put(normalize(item.getStudentCode()), item);
        }
        StudentAttendance latestRecord = attendance.stream()
                .max(Comparator.comparing(TeacherAttendanceService::recordedAt,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .orElse(null);
        String recordedBy = latestRecord == null ? null : latestRecord.getRecordedBy();
        Map<String, List<TeacherAttendanceChangeDto>> historyByStudent = new HashMap<>();
        historyRepository.findByTenantIgnoreCaseAndClassCodeIgnoreCaseAndSlotIdAndAttendanceDateOrderByChangedAtDesc(
                        tenant, lesson.getClassCode(), lesson.getSlotId(), date)
                .forEach(change -> historyByStudent.computeIfAbsent(normalize(change.getStudentCode()),
                        ignored -> new ArrayList<>()).add(toChangeDto(change)));
        List<TeacherAttendanceStudentDto> rows = new ArrayList<>(students.size());
        int markedCount = 0;
        for (TeacherAttendanceStudentDto student : students) {
            StudentAttendance item = byStudent.get(normalize(student.getStudentCode()));
            IEnumAttendanceStatus.Types status = item == null ? null : item.getStatus();
            if (status != null) {
                markedCount++;
            }
            rows.add(TeacherAttendanceStudentDto.builder()
                    .studentId(student.getStudentId())
                    .studentCode(student.getStudentCode())
                    .firstName(student.getFirstName())
                    .lastName(student.getLastName())
                    .supportFlag(student.isSupportFlag())
                    .status(status)
                    .arrivalTime(item == null || status != IEnumAttendanceStatus.Types.LATE
                            ? null : item.getArrivalTime())
                    .history(historyByStudent.getOrDefault(normalize(student.getStudentCode()), List.of()))
                    .build());
        }
        return TeacherAttendanceRosterDto.builder()
                .lesson(lesson)
                .date(date)
                .students(rows)
                .markedCount(markedCount)
                .savedAt(latestRecord == null ? null : recordedAt(latestRecord))
                .recordedBy(recordedBy)
                .savedByCurrentUser(recordedBy != null && recordedBy.equalsIgnoreCase(user))
                .correctionWindowDays(correctionWindowDays)
                .correctionRequestsSubmitted(requestsSubmitted)
                .build();
    }

    private StudentAttendanceCorrectionRequest correctionRequest(
            String tenant, String user, TeacherLessonDto lesson, LocalDate date, String studentCode,
            IEnumAttendanceStatus.Types previousStatus, LocalTime previousArrivalTime,
            TeacherAttendanceEntryDto entry) {
        StudentAttendanceCorrectionRequest request = correctionRequestRepository
                .findByTenantIgnoreCaseAndClassCodeIgnoreCaseAndSlotIdAndAttendanceDateAndStudentCodeIgnoreCaseAndRequestState(
                        tenant, lesson.getClassCode(), lesson.getSlotId(), date, studentCode, PENDING_REQUEST)
                .orElseGet(StudentAttendanceCorrectionRequest::new);
        request.setTenant(tenant);
        request.setStudentCode(studentCode);
        request.setClassCode(lesson.getClassCode());
        request.setSlotId(lesson.getSlotId());
        request.setAttendanceDate(date);
        request.setFromStatus(previousStatus);
        request.setToStatus(entry.getStatus());
        request.setFromArrivalTime(previousArrivalTime);
        request.setToArrivalTime(entry.getArrivalTime());
        request.setRequestState(PENDING_REQUEST);
        request.setRequestedBy(user);
        request.setRequestedAt(LocalDateTime.now());
        request.setReason(normalizeReason(entry.getReason()));
        return request;
    }

    private static StudentAttendanceChangeHistory changeHistory(
            String tenant, String user, TeacherLessonDto lesson, LocalDate date, String studentCode,
            IEnumAttendanceStatus.Types fromStatus, IEnumAttendanceStatus.Types toStatus,
            LocalTime fromArrivalTime, LocalTime toArrivalTime, String reason) {
        return StudentAttendanceChangeHistory.builder()
                .tenant(tenant)
                .studentCode(studentCode)
                .classCode(lesson.getClassCode())
                .slotId(lesson.getSlotId())
                .attendanceDate(date)
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .fromArrivalTime(fromArrivalTime)
                .toArrivalTime(toArrivalTime)
                .changedBy(user)
                .changedAt(LocalDateTime.now())
                .reason(normalizeReason(reason))
                .build();
    }

    private static StudentAttendanceChangeHistory changeHistory(
            String tenant, String user, String classCode, Long slotId, LocalDate date, String studentCode,
            IEnumAttendanceStatus.Types fromStatus, IEnumAttendanceStatus.Types toStatus,
            LocalTime fromArrivalTime, LocalTime toArrivalTime, String reason) {
        return StudentAttendanceChangeHistory.builder()
                .tenant(tenant)
                .studentCode(studentCode)
                .classCode(classCode)
                .slotId(slotId)
                .attendanceDate(date)
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .fromArrivalTime(fromArrivalTime)
                .toArrivalTime(toArrivalTime)
                .changedBy(user)
                .changedAt(LocalDateTime.now())
                .reason(normalizeReason(reason))
                .build();
    }

    private int correctionWindowDays(String tenant) {
        String configured = settingsRepository.findByTenantIgnoreCase(tenant).stream().findFirst()
                .map(Settings::getExtraSettings)
                .map(settings -> settings.get(CORRECTION_WINDOW_SETTING))
                .orElse(null);
        if (!StringUtils.hasText(configured)) {
            return DEFAULT_CORRECTION_WINDOW_DAYS;
        }
        try {
            int days = Integer.parseInt(configured.trim());
            if (days < 0 || days > 3650) {
                throw new IllegalStateException("Attendance correction window must be between 0 and 3650 days.");
            }
            return days;
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("Attendance correction window setting must be an integer.", exception);
        }
    }

    private static String normalizeReason(String reason) {
        return StringUtils.hasText(reason) ? reason.trim() : null;
    }

    private static TeacherAttendanceChangeDto toChangeDto(StudentAttendanceChangeHistory change) {
        return TeacherAttendanceChangeDto.builder()
                .fromStatus(change.getFromStatus())
                .toStatus(change.getToStatus())
                .fromArrivalTime(change.getFromArrivalTime())
                .toArrivalTime(change.getToArrivalTime())
                .changedBy(change.getChangedBy())
                .changedAt(change.getChangedAt())
                .reason(change.getReason())
                .build();
    }

    private static TeacherAttendanceCorrectionRequestDto toCorrectionRequestDto(
            StudentAttendanceCorrectionRequest request) {
        return TeacherAttendanceCorrectionRequestDto.builder()
                .id(request.getId())
                .studentCode(request.getStudentCode())
                .classCode(request.getClassCode())
                .slotId(request.getSlotId())
                .attendanceDate(request.getAttendanceDate())
                .fromStatus(request.getFromStatus())
                .toStatus(request.getToStatus())
                .fromArrivalTime(request.getFromArrivalTime())
                .toArrivalTime(request.getToArrivalTime())
                .requestState(request.getRequestState())
                .requestedBy(request.getRequestedBy())
                .requestedAt(request.getRequestedAt())
                .reason(request.getReason())
                .reviewedBy(request.getReviewedBy())
                .reviewedAt(request.getReviewedAt())
                .reviewReason(request.getReviewReason())
                .build();
    }

    private static LocalDateTime recordedAt(StudentAttendance attendance) {
        return attendance.getUpdateDate() == null ? attendance.getCreateDate() : attendance.getUpdateDate();
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static String firstText(String first, String fallback) {
        return StringUtils.hasText(first) ? first : (StringUtils.hasText(fallback) ? fallback : null);
    }

    private static boolean sameCode(String first, String second) {
        return first != null && second != null && first.trim().equalsIgnoreCase(second.trim());
    }

    private static void increment(TrendStudent student, IEnumAttendanceStatus.Types status) {
        switch (status) {
            case PRESENT -> student.presentCount++;
            case ABSENT -> student.absenceCount++;
            case LATE -> student.lateCount++;
            case EXCUSED -> student.excusedCount++;
            default -> {
            }
        }
    }

    private static void increment(TeacherSubjectAttendanceTrendDto subject,
                                  IEnumAttendanceStatus.Types status) {
        switch (status) {
            case PRESENT -> subject.setPresentCount(subject.getPresentCount() + 1);
            case ABSENT -> subject.setAbsenceCount(subject.getAbsenceCount() + 1);
            case LATE -> subject.setLateCount(subject.getLateCount() + 1);
            case EXCUSED -> subject.setExcusedCount(subject.getExcusedCount() + 1);
            default -> {
            }
        }
    }

    private static final class TrendStudent {
        private final String studentCode;
        private final String firstName;
        private final String lastName;
        private int presentCount;
        private int absenceCount;
        private int lateCount;
        private int excusedCount;
        private final Map<String, TeacherSubjectAttendanceTrendDto> subjects = new HashMap<>();

        private TrendStudent(String studentCode, String firstName, String lastName) {
            this.studentCode = studentCode;
            this.firstName = firstName;
            this.lastName = lastName;
        }

        private TeacherStudentAttendanceTrendDto toDto() {
            List<TeacherSubjectAttendanceTrendDto> subjectSummaries = subjects.values().stream()
                    .sorted(Comparator.comparing(TeacherSubjectAttendanceTrendDto::getSubjectName,
                                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                            .thenComparing(TeacherSubjectAttendanceTrendDto::getSubjectCode,
                                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .toList();
            return TeacherStudentAttendanceTrendDto.builder()
                    .studentCode(studentCode)
                    .firstName(firstName)
                    .lastName(lastName)
                    .presentCount(presentCount)
                    .absenceCount(absenceCount)
                    .lateCount(lateCount)
                    .excusedCount(excusedCount)
                    .subjects(subjectSummaries)
                    .build();
        }
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
