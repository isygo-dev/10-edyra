package eu.isygoit.service;

import eu.isygoit.dto.data.*;
import eu.isygoit.enums.*;
import eu.isygoit.model.*;
import eu.isygoit.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class TimetablePlanningService {

    private static final List<String> CHECKED_CONSTRAINTS = List.of(
            "Valid timetable date window and slot time intervals aligned to the five-minute grid",
            "At least one scheduled session",
            "Class is active and has no overlapping scheduled slot",
            "Teacher is active and qualified for the subject; linked staff must be ACTIVE or PROBATION",
            "Teacher has no overlapping scheduled slot",
            "Room is AVAILABLE, has capacity for the class maximum (or enrolled headcount), and has no overlapping slot"
    );

    private final TimeTableRepository timetableRepository;
    private final TimeTableSlotRepository slotRepository;
    private final TeacherRepository teacherRepository;
    private final RoomRepository roomRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final StudentRepository studentRepository;
    private final TimetableReplacementRequestRepository replacementRepository;
    private final TimetableChangeHistoryRepository historyRepository;

    public TimetablePlanningService(TimeTableRepository timetableRepository,
                                    TimeTableSlotRepository slotRepository,
                                    TeacherRepository teacherRepository,
                                    RoomRepository roomRepository,
                                    SchoolClassRepository schoolClassRepository,
                                    StudentRepository studentRepository,
                                    TimetableReplacementRequestRepository replacementRepository,
                                    TimetableChangeHistoryRepository historyRepository) {
        this.timetableRepository = timetableRepository;
        this.slotRepository = slotRepository;
        this.teacherRepository = teacherRepository;
        this.roomRepository = roomRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.studentRepository = studentRepository;
        this.replacementRepository = replacementRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional(readOnly = true)
    public TimetableValidationDto validate(String tenant, Long timetableId) {
        return validate(tenant, timetable(tenant, timetableId));
    }

    public TimetableValidationDto validate(String tenant, TimeTable timetable) {
        List<TimetableConflictDto> conflicts = new ArrayList<>();
        if (timetable.getStartDate() == null
                || (timetable.getEndDate() != null && timetable.getStartDate().isAfter(timetable.getEndDate()))) {
            conflicts.add(conflict("TIMETABLE_WINDOW", null, null, null, timetable.getSchoolClass(),
                    null, timetable.getCode(), "The timetable date window is missing or invalid."));
        }

        List<TimeTableSlot> scheduledSlots = scheduledSlots(timetable.getSlots());
        if (scheduledSlots.isEmpty()) {
            conflicts.add(conflict("EMPTY_TIMETABLE", null, null, null, timetable.getSchoolClass(),
                    null, timetable.getCode(), "At least one scheduled session is required."));
        }
        if (timetable.getSlots() != null
                && timetable.getSlots().stream().filter(Objects::nonNull)
                .anyMatch(slot -> slot.getStatus() == null)) {
            conflicts.add(conflict("INVALID_SLOT", null, null, null, timetable.getSchoolClass(),
                    null, timetable.getCode(), "Every timetable slot must have a status."));
        }
        List<TimeTableSlot> allTenantSlots = slotRepository.findAllWithTimetableByTenant(tenant);
        List<Teacher> teachers = teacherRepository.findScheduleCandidatesByTenant(tenant);
        List<Room> rooms = roomRepository.findScheduleCandidatesByTenant(tenant);
        SchoolClass schoolClass = findClass(tenant, timetable.getSchoolClass());
        validateClass(timetable, schoolClass, conflicts);

        for (TimeTableSlot slot : scheduledSlots) {
            validateSlotResources(tenant, timetable, slot, slot.getTeacher(), slot.getRoom(),
                    schoolClass, teachers, rooms, conflicts);
            validateAgainstOtherTimetables(timetable, slot, allTenantSlots, slot.getTeacher(), slot.getRoom(),
                    conflicts);
        }
        validateInternalConflicts(timetable, scheduledSlots, conflicts);

        return TimetableValidationDto.builder()
                .valid(conflicts.isEmpty())
                .checkedConstraints(CHECKED_CONSTRAINTS)
                .conflicts(conflicts)
                .build();
    }

    @Transactional(readOnly = true)
    public List<TimetableReplacementCandidateDto> replacementCandidates(String tenant,
                                                                        Long timetableId,
                                                                        Long slotId) {
        TimeTable timetable = timetable(tenant, timetableId);
        TimeTableSlot slot = slot(timetable, slotId);
        ensureReplaceable(timetable, slot);

        SchoolClass schoolClass = findClass(tenant, timetable.getSchoolClass());
        Integer classSize = classSize(tenant, schoolClass);
        List<TimeTableSlot> allTenantSlots = slotRepository.findAllWithTimetableByTenant(tenant);
        List<Teacher> teachers = teacherRepository.findScheduleCandidatesByTenant(tenant);
        List<Room> rooms = roomRepository.findScheduleCandidatesByTenant(tenant);
        List<TimetableReplacementCandidateDto> candidates = new ArrayList<>();

        for (Teacher teacher : teachers) {
            if (!isTeacherAvailable(teacher)
                    || !canTeach(teacher, slot.getSubject())) {
                continue;
            }
            for (Room room : rooms) {
                if (room.getStatus() != IEnumRoomStatus.Types.AVAILABLE
                        || !roomCanAccommodate(room, classSize)) {
                    continue;
                }
                if (sameCode(slot.getTeacher(), teacher.getCode())
                        && sameCode(slot.getRoom(), room.getCode())) {
                    continue;
                }
                List<TimetableConflictDto> conflicts = new ArrayList<>();
                validateSlotResources(tenant, timetable, slot, teacher.getCode(), room.getCode(),
                        schoolClass, teachers, rooms, conflicts);
                validateAgainstOtherTimetables(timetable, slot, allTenantSlots, teacher.getCode(),
                        room.getCode(), conflicts);
                validateAgainstSameTimetable(timetable, slot, scheduledSlots(timetable.getSlots()),
                        teacher.getCode(), room.getCode(), conflicts);
                if (conflicts.isEmpty()) {
                    candidates.add(TimetableReplacementCandidateDto.builder()
                            .teacherCode(teacher.getCode())
                            .teacherName(teacherName(teacher))
                            .roomCode(room.getCode())
                            .roomName(room.getName())
                            .build());
                }
            }
        }
        return candidates;
    }

    public TimetableReplacementRequestDto requestReplacement(String tenant, Long timetableId,
                                                             TimetableReplacementRequestCreateDto request,
                                                             String actor) {
        require(request != null && request.getSlotId() != null, HttpStatus.BAD_REQUEST,
                "A timetable slot is required.");
        require(hasText(request.getReason()), HttpStatus.BAD_REQUEST,
                "A reason is required for a replacement request.");

        TimeTable timetable = timetable(tenant, timetableId);
        TimeTableSlot slot = slot(timetable, request.getSlotId());
        ensureReplaceable(timetable, slot);
        String teacherCode = hasText(request.getNewTeacherCode())
                ? request.getNewTeacherCode().trim() : slot.getTeacher();
        String roomCode = hasText(request.getNewRoomCode())
                ? request.getNewRoomCode().trim() : slot.getRoom();
        require(!sameCode(teacherCode, slot.getTeacher()) || !sameCode(roomCode, slot.getRoom()),
                HttpStatus.BAD_REQUEST, "The proposed replacement does not change the assigned resources.");

        TimetableReplacementCandidateDto candidate = replacementCandidates(tenant, timetableId, slot.getId())
                .stream()
                .filter(item -> sameCode(item.getTeacherCode(), teacherCode)
                        && sameCode(item.getRoomCode(), roomCode))
                .findFirst()
                .orElseThrow(() -> conflictStatus("The proposed replacement is not compatible with the timetable."));

        TimetableReplacementRequest replacement = new TimetableReplacementRequest();
        replacement.setTenant(tenant);
        replacement.setTimetableCode(timetable.getCode());
        replacement.setSlotId(slot.getId());
        replacement.setPreviousTeacher(slot.getTeacher());
        replacement.setNewTeacher(candidate.getTeacherCode());
        replacement.setPreviousRoom(slot.getRoom());
        replacement.setNewRoom(candidate.getRoomCode());
        replacement.setReason(request.getReason().trim());
        replacement.setStatus(IEnumTimetableReplacementStatus.Types.PENDING_APPROVAL);
        replacement.setRequestedBy(actorName(actor));
        replacement.setRequestedAt(LocalDateTime.now());
        return toReplacementDto(replacementRepository.save(replacement));
    }

    @Transactional(readOnly = true)
    public List<TimetableReplacementRequestDto> replacementRequests(String tenant, Long timetableId) {
        TimeTable timetable = timetable(tenant, timetableId);
        return replacementRepository.findByTenantAndTimetableCode(tenant, timetable.getCode()).stream()
                .map(this::toReplacementDto)
                .toList();
    }

    public TimetableReplacementRequestDto approveReplacement(String tenant, Long requestId,
                                                             TimetableReplacementDecisionDto decision,
                                                             String actor) {
        TimetableReplacementRequest request = replacement(tenant, requestId);
        require(request.getStatus() == IEnumTimetableReplacementStatus.Types.PENDING_APPROVAL,
                HttpStatus.CONFLICT, "Only a pending replacement request can be approved.");
        TimeTable timetable = timetable(tenant, request.getTimetableCode());
        TimeTableSlot slot = slot(timetable, request.getSlotId());
        ensureReplaceable(timetable, slot);
        require(sameCode(slot.getTeacher(), request.getPreviousTeacher())
                        && sameCode(slot.getRoom(), request.getPreviousRoom()),
                HttpStatus.CONFLICT, "The timetable slot changed after this replacement was requested.");

        List<TimetableConflictDto> conflicts = validateProposedSlot(tenant, timetable, slot,
                request.getNewTeacher(), request.getNewRoom());
        require(conflicts.isEmpty(), HttpStatus.CONFLICT,
                "The proposed replacement is no longer compatible with the timetable.");

        Teacher teacher = teacherRepository.findScheduleCandidatesByTenant(tenant).stream()
                .filter(item -> sameCode(item.getCode(), request.getNewTeacher()))
                .findFirst().orElseThrow(() -> notFound("Replacement teacher not found."));
        Room room = roomRepository.findScheduleCandidatesByTenant(tenant).stream()
                .filter(item -> sameCode(item.getCode(), request.getNewRoom()))
                .findFirst().orElseThrow(() -> notFound("Replacement room not found."));

        slot.setTeacher(request.getNewTeacher());
        slot.setRoom(request.getNewRoom());
        slot.setOwner(teacherName(teacher));
        slot.setLocation(room.getName());
        slotRepository.saveAndFlush(slot);

        TimetableChangeHistory change = new TimetableChangeHistory();
        change.setTenant(tenant);
        change.setTimetableCode(timetable.getCode());
        change.setSlotId(slot.getId());
        change.setChangeType(IEnumTimetableChangeType.Types.REPLACEMENT_APPROVED);
        change.setChangedBy(actorName(actor));
        change.setChangedAt(LocalDateTime.now());
        change.setPreviousTeacher(request.getPreviousTeacher());
        change.setNewTeacher(request.getNewTeacher());
        change.setPreviousRoom(request.getPreviousRoom());
        change.setNewRoom(request.getNewRoom());
        change.setDetails(request.getReason());
        historyRepository.save(change);

        request.setStatus(IEnumTimetableReplacementStatus.Types.APPROVED);
        review(request, decision, actor);
        return toReplacementDto(replacementRepository.save(request));
    }

    public TimetableReplacementRequestDto rejectReplacement(String tenant, Long requestId,
                                                            TimetableReplacementDecisionDto decision,
                                                            String actor) {
        TimetableReplacementRequest request = replacement(tenant, requestId);
        require(request.getStatus() == IEnumTimetableReplacementStatus.Types.PENDING_APPROVAL,
                HttpStatus.CONFLICT, "Only a pending replacement request can be rejected.");
        timetable(tenant, request.getTimetableCode());
        request.setStatus(IEnumTimetableReplacementStatus.Types.REJECTED);
        review(request, decision, actor);
        return toReplacementDto(replacementRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<TimetableChangeHistoryDto> history(String tenant, Long timetableId) {
        TimeTable timetable = timetable(tenant, timetableId);
        return historyRepository.findByTenantAndTimetableCode(tenant, timetable.getCode()).stream()
                .map(this::toHistoryDto)
                .toList();
    }

    public void recordLifecycleChange(String tenant, TimeTable timetable,
                                      IEnumTimetableChangeType.Types changeType, String actor) {
        TimetableChangeHistory history = new TimetableChangeHistory();
        history.setTenant(tenant);
        history.setTimetableCode(timetable.getCode());
        history.setChangeType(changeType);
        history.setChangedBy(actorName(actor));
        history.setChangedAt(LocalDateTime.now());
        history.setDetails(changeType == IEnumTimetableChangeType.Types.PUBLISHED
                ? "Timetable published after validation."
                : "Timetable closed.");
        historyRepository.save(history);
    }

    private List<TimetableConflictDto> validateProposedSlot(String tenant, TimeTable timetable,
                                                            TimeTableSlot slot, String teacherCode,
                                                            String roomCode) {
        List<TimetableConflictDto> conflicts = new ArrayList<>();
        SchoolClass schoolClass = findClass(tenant, timetable.getSchoolClass());
        List<Teacher> teachers = teacherRepository.findScheduleCandidatesByTenant(tenant);
        List<Room> rooms = roomRepository.findScheduleCandidatesByTenant(tenant);
        validateSlotResources(tenant, timetable, slot, teacherCode, roomCode,
                schoolClass, teachers, rooms, conflicts);
        validateAgainstOtherTimetables(timetable, slot,
                slotRepository.findAllWithTimetableByTenant(tenant), teacherCode, roomCode, conflicts);
        validateAgainstSameTimetable(timetable, slot, scheduledSlots(timetable.getSlots()),
                teacherCode, roomCode, conflicts);
        return conflicts;
    }

    private void validateClass(TimeTable timetable, SchoolClass schoolClass,
                               List<TimetableConflictDto> conflicts) {
        if (schoolClass == null) {
            conflicts.add(conflict("CLASS_NOT_FOUND", null, null, timetable.getSchoolClass(),
                    timetable.getSchoolClass(), null, timetable.getCode(),
                    "The timetable class does not exist in this tenant."));
        } else if (schoolClass.getStatus() != IEnumClassStatus.Types.ACTIVE) {
            conflicts.add(conflict("CLASS_INACTIVE", null, null, schoolClass.getCode(),
                    schoolClass.getCode(), null, timetable.getCode(),
                    "The timetable class is not active."));
        }
    }

    private void validateSlotResources(String tenant, TimeTable timetable, TimeTableSlot slot,
                                       String teacherCode, String roomCode, SchoolClass schoolClass,
                                       List<Teacher> teachers, List<Room> rooms,
                                       List<TimetableConflictDto> conflicts) {
        if (slot.getDayOfWeek() == null || slot.getStartTime() == null || slot.getEndTime() == null
                || !slot.getStartTime().isBefore(slot.getEndTime())
                || slot.getStartTime().getMinute() % 5 != 0
                || slot.getEndTime().getMinute() % 5 != 0
                || slot.getStartTime().getSecond() != 0 || slot.getEndTime().getSecond() != 0
                || slot.getStartTime().getNano() != 0 || slot.getEndTime().getNano() != 0) {
            conflicts.add(conflict("INVALID_SLOT", slot.getId(), null, null, timetable.getSchoolClass(),
                    null, timetable.getCode(),
                    "A scheduled slot must have a day and valid times aligned to the five-minute timetable grid."));
        }
        Teacher teacher = findTeacher(teachers, teacherCode);
        if (teacher == null) {
            conflicts.add(conflict("TEACHER_NOT_FOUND", slot.getId(), null, teacherCode,
                    timetable.getSchoolClass(), null, timetable.getCode(),
                    "The assigned teacher does not exist in this tenant."));
        } else {
            if (!isTeacherAvailable(teacher)) {
                conflicts.add(conflict("TEACHER_UNAVAILABLE", slot.getId(), null, teacherCode,
                        timetable.getSchoolClass(), null, timetable.getCode(),
                        "The assigned teacher or linked staff member is not available for scheduling."));
            }
            if (!canTeach(teacher, slot.getSubject())) {
                conflicts.add(conflict("TEACHER_SUBJECT", slot.getId(), null, teacherCode,
                        timetable.getSchoolClass(), null, timetable.getCode(),
                        "The assigned teacher is not qualified for the slot subject."));
            }
        }

        Room room = findRoom(rooms, roomCode);
        if (room == null) {
            conflicts.add(conflict("ROOM_NOT_FOUND", slot.getId(), null, roomCode,
                    timetable.getSchoolClass(), null, timetable.getCode(),
                    "The assigned room does not exist in this tenant."));
        } else {
            if (room.getStatus() != IEnumRoomStatus.Types.AVAILABLE) {
                conflicts.add(conflict("ROOM_INACTIVE", slot.getId(), null, roomCode,
                        timetable.getSchoolClass(), null, timetable.getCode(),
                        "The assigned room is not available."));
            }
            if (!roomCanAccommodate(room, classSize(tenant, schoolClass))) {
                conflicts.add(conflict("ROOM_CAPACITY", slot.getId(), null, roomCode,
                        timetable.getSchoolClass(), null, timetable.getCode(),
                        "The room capacity is unknown or below the class size."));
            }
        }
    }

    private void validateAgainstOtherTimetables(TimeTable timetable, TimeTableSlot slot,
                                                List<TimeTableSlot> allSlots, String teacherCode,
                                                String roomCode,
                                                List<TimetableConflictDto> conflicts) {
        for (TimeTableSlot other : allSlots) {
            TimeTable otherTimetable = other.getTimeTableRef();
            if (otherTimetable == null || sameTimetable(timetable, otherTimetable)
                    || !isPublishedOrDraft(otherTimetable)
                    || other.getStatus() != IEnumTimeSlotStatus.Types.SCHEDULED
                    || !timeSlotsOverlap(slot, other)
                    || !dateWindowsOverlap(timetable, otherTimetable, slot.getDayOfWeek())) {
                continue;
            }
            addResourceConflicts(timetable, slot, otherTimetable, other, teacherCode, roomCode, conflicts);
        }
    }

    private void validateAgainstSameTimetable(TimeTable timetable, TimeTableSlot slot,
                                              List<TimeTableSlot> timetableSlots, String teacherCode,
                                              String roomCode,
                                              List<TimetableConflictDto> conflicts) {
        for (TimeTableSlot other : timetableSlots) {
            if (Objects.equals(slot.getId(), other.getId())
                    || (slot.getId() == null && slot == other)
                    || other.getStatus() != IEnumTimeSlotStatus.Types.SCHEDULED
                    || !timeSlotsOverlap(slot, other)) {
                continue;
            }
            addResourceConflicts(timetable, slot, timetable, other, teacherCode, roomCode, conflicts);
        }
    }

    private void validateInternalConflicts(TimeTable timetable, List<TimeTableSlot> slots,
                                           List<TimetableConflictDto> conflicts) {
        for (int i = 0; i < slots.size(); i++) {
            for (int j = i + 1; j < slots.size(); j++) {
                TimeTableSlot first = slots.get(i);
                TimeTableSlot second = slots.get(j);
                if (timeSlotsOverlap(first, second)) {
                    addResourceConflicts(timetable, first, timetable, second,
                            first.getTeacher(), first.getRoom(), conflicts);
                }
            }
        }
    }

    private void addResourceConflicts(TimeTable timetable, TimeTableSlot slot,
                                      TimeTable conflictingTimetable, TimeTableSlot conflictingSlot,
                                      String teacherCode, String roomCode,
                                      List<TimetableConflictDto> conflicts) {
        String classCode = timetable.getSchoolClass();
        String conflictingClassCode = conflictingTimetable.getSchoolClass();
        String overlapDetails = slotContext(slot) + " conflicts with " + slotContext(conflictingSlot)
                + " in timetable " + conflictingTimetable.getCode() + ".";
        if (sameCode(classCode, conflictingClassCode)) {
            conflicts.add(conflict("CLASS", slot.getId(), conflictingSlot.getId(), classCode,
                    classCode, conflictingClassCode, conflictingTimetable.getCode(),
                    "Class " + classCode + " has overlapping sessions: " + overlapDetails));
        }
        if (sameCode(teacherCode, conflictingSlot.getTeacher())) {
            conflicts.add(conflict("TEACHER", slot.getId(), conflictingSlot.getId(), teacherCode,
                    classCode, conflictingClassCode, conflictingTimetable.getCode(),
                    "Teacher " + teacherCode + " has overlapping sessions: " + overlapDetails));
        }
        if (sameCode(roomCode, conflictingSlot.getRoom())) {
            conflicts.add(conflict("ROOM", slot.getId(), conflictingSlot.getId(), roomCode,
                    classCode, conflictingClassCode, conflictingTimetable.getCode(),
                    "Room " + roomCode + " has overlapping sessions: " + overlapDetails));
        }
    }

    private String slotContext(TimeTableSlot slot) {
        return slot.getDayOfWeek() + " " + slot.getStartTime() + "-" + slot.getEndTime()
                + " (slot " + slot.getId() + ")";
    }

    private boolean roomCanAccommodate(Room room, Integer classSize) {
        if (classSize == null || room.getCapacity() == null) {
            return false;
        }
        return room.getCapacity() >= classSize;
    }

    private Integer classSize(String tenant, SchoolClass schoolClass) {
        if (schoolClass == null) {
            return null;
        }
        if (schoolClass.getMaxStudents() != null) {
            return schoolClass.getMaxStudents();
        }
        List<String> studentCodes = studentRepository.findCodesInClass(tenant, schoolClass.getCode());
        return studentCodes == null ? 0 : studentCodes.size();
    }

    private boolean canTeach(Teacher teacher, String subjectCode) {
        if (!hasText(subjectCode) || teacher.getStaffRef() == null) {
            return false;
        }
        Staff staff = teacher.getStaffRef();
        if (sameCode(staff.getMainSubject(), subjectCode)) {
            return true;
        }
        return staff.getSecondarySubjects() != null && staff.getSecondarySubjects().stream()
                .anyMatch(subject -> sameCode(subject.getCode(), subjectCode));
    }

    private boolean isTeacherAvailable(Teacher teacher) {
        if (teacher == null || teacher.getStatus() != IEnumTeacherStatus.Types.ACTIVE
                || teacher.getStaffRef() == null) {
            return false;
        }
        IEnumStaffStatus.Types staffStatus = teacher.getStaffRef().getStatus();
        return staffStatus == IEnumStaffStatus.Types.ACTIVE
                || staffStatus == IEnumStaffStatus.Types.PROBATION;
    }

    private SchoolClass findClass(String tenant, String classCode) {
        if (!hasText(classCode)) {
            return null;
        }
        return schoolClassRepository.findByTenantAndCode(tenant, classCode).orElse(null);
    }

    private TimeTable timetable(String tenant, Long id) {
        return timetableRepository.findByTenantAndIdWithSlots(tenant, id)
                .orElseThrow(() -> notFound("Timetable not found."));
    }

    private TimeTable timetable(String tenant, String code) {
        return timetableRepository.findByTenantAndCodeWithSlots(tenant, code)
                .orElseThrow(() -> notFound("Timetable not found."));
    }

    private TimeTableSlot slot(TimeTable timetable, Long slotId) {
        if (timetable.getSlots() == null) {
            throw notFound("Timetable slot not found.");
        }
        return timetable.getSlots().stream()
                .filter(item -> Objects.equals(item.getId(), slotId))
                .findFirst()
                .orElseThrow(() -> notFound("Timetable slot not found."));
    }

    private void ensureReplaceable(TimeTable timetable, TimeTableSlot slot) {
        require(timetable.getStatus() == IEnumTimetableStatus.Types.ACTIVE,
                HttpStatus.CONFLICT, "Replacement requests are allowed only for active timetables.");
        require(timetable.getEndDate() == null || !timetable.getEndDate().isBefore(LocalDate.now()),
                HttpStatus.CONFLICT, "An expired timetable cannot be changed.");
        require(slot.getStatus() == IEnumTimeSlotStatus.Types.SCHEDULED,
                HttpStatus.CONFLICT, "Only a scheduled slot can be replaced.");
    }

    private TimetableReplacementRequest replacement(String tenant, Long requestId) {
        return replacementRepository.findByTenantAndId(tenant, requestId)
                .orElseThrow(() -> notFound("Replacement request not found."));
    }

    private List<TimeTableSlot> scheduledSlots(List<TimeTableSlot> slots) {
        if (slots == null) {
            return List.of();
        }
        return slots.stream()
                .filter(Objects::nonNull)
                .filter(slot -> slot.getStatus() == IEnumTimeSlotStatus.Types.SCHEDULED)
                .toList();
    }

    private boolean isPublishedOrDraft(TimeTable timetable) {
        return timetable.getStatus() == IEnumTimetableStatus.Types.ACTIVE
                || timetable.getStatus() == IEnumTimetableStatus.Types.DRAFT;
    }

    private boolean sameTimetable(TimeTable first, TimeTable second) {
        return (first.getId() != null && Objects.equals(first.getId(), second.getId()))
                || sameCode(first.getCode(), second.getCode());
    }

    private boolean dateWindowsOverlap(TimeTable first, TimeTable second, DayOfWeek dayOfWeek) {
        LocalDate firstStart = first.getStartDate();
        LocalDate secondStart = second.getStartDate();
        if (firstStart == null || secondStart == null) {
            return true;
        }
        LocalDate firstEnd = first.getEndDate() == null ? LocalDate.MAX : first.getEndDate();
        LocalDate secondEnd = second.getEndDate() == null ? LocalDate.MAX : second.getEndDate();
        LocalDate overlapStart = firstStart.isAfter(secondStart) ? firstStart : secondStart;
        LocalDate overlapEnd = firstEnd.isBefore(secondEnd) ? firstEnd : secondEnd;
        if (overlapStart.isAfter(overlapEnd)) {
            return false;
        }
        long daysToOccurrence = Math.floorMod(dayOfWeek.getValue() - overlapStart.getDayOfWeek().getValue(), 7);
        return daysToOccurrence <= ChronoUnit.DAYS.between(overlapStart, overlapEnd);
    }

    private boolean timeSlotsOverlap(TimeTableSlot first, TimeTableSlot second) {
        return first.getDayOfWeek() != null && first.getDayOfWeek() == second.getDayOfWeek()
                && first.getStartTime() != null && first.getEndTime() != null
                && second.getStartTime() != null && second.getEndTime() != null
                && first.getStartTime().isBefore(second.getEndTime())
                && first.getEndTime().isAfter(second.getStartTime());
    }

    private Teacher findTeacher(List<Teacher> teachers, String code) {
        return teachers.stream().filter(item -> sameCode(item.getCode(), code)).findFirst().orElse(null);
    }

    private Room findRoom(List<Room> rooms, String code) {
        return rooms.stream().filter(item -> sameCode(item.getCode(), code)).findFirst().orElse(null);
    }

    private String teacherName(Teacher teacher) {
        Staff staff = teacher.getStaffRef();
        if (staff == null) {
            return teacher.getCode();
        }
        String name = ((staff.getFirstName() == null ? "" : staff.getFirstName()) + " "
                + (staff.getLastName() == null ? "" : staff.getLastName())).trim();
        return hasText(name) ? name : teacher.getCode();
    }

    private void review(TimetableReplacementRequest request, TimetableReplacementDecisionDto decision,
                        String actor) {
        request.setReviewedBy(actorName(actor));
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewComment(decision == null ? null : trimToNull(decision.getComment()));
    }

    private TimetableReplacementRequestDto toReplacementDto(TimetableReplacementRequest request) {
        return TimetableReplacementRequestDto.builder()
                .id(request.getId())
                .timetableCode(request.getTimetableCode())
                .slotId(request.getSlotId())
                .previousTeacher(request.getPreviousTeacher())
                .newTeacher(request.getNewTeacher())
                .previousRoom(request.getPreviousRoom())
                .newRoom(request.getNewRoom())
                .reason(request.getReason())
                .status(request.getStatus())
                .requestedBy(request.getRequestedBy())
                .requestedAt(request.getRequestedAt())
                .reviewedBy(request.getReviewedBy())
                .reviewedAt(request.getReviewedAt())
                .reviewComment(request.getReviewComment())
                .build();
    }

    private TimetableChangeHistoryDto toHistoryDto(TimetableChangeHistory history) {
        return TimetableChangeHistoryDto.builder()
                .id(history.getId())
                .timetableCode(history.getTimetableCode())
                .slotId(history.getSlotId())
                .changeType(history.getChangeType())
                .changedBy(history.getChangedBy())
                .changedAt(history.getChangedAt())
                .previousTeacher(history.getPreviousTeacher())
                .newTeacher(history.getNewTeacher())
                .previousRoom(history.getPreviousRoom())
                .newRoom(history.getNewRoom())
                .details(history.getDetails())
                .build();
    }

    private TimetableConflictDto conflict(String type, Long slotId, Long conflictingSlotId,
                                          String resourceCode, String classCode,
                                          String conflictingClassCode, String timetableCode,
                                          String description) {
        return TimetableConflictDto.builder()
                .type(type)
                .slotId(slotId)
                .conflictingSlotId(conflictingSlotId)
                .resourceCode(resourceCode)
                .classCode(classCode)
                .conflictingClassCode(conflictingClassCode)
                .conflictingTimetableCode(timetableCode)
                .description(description)
                .build();
    }

    private void require(boolean valid, HttpStatus status, String message) {
        if (!valid) {
            throw new ResponseStatusException(status, message);
        }
    }

    private ResponseStatusException conflictStatus(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private String actorName(String actor) {
        return hasText(actor) ? actor.trim() : "unknown";
    }

    private String trimToNull(String value) {
        return hasText(value) ? value.trim() : null;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private boolean sameCode(String first, String second) {
        return first != null && second != null && first.equalsIgnoreCase(second);
    }
}
