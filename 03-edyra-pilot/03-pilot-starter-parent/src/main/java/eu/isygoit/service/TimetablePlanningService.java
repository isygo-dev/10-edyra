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
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@Transactional
public class TimetablePlanningService {

    private static final List<String> CHECKED_CONSTRAINTS = List.of(
            "Valid timetable date window and slot time intervals aligned to the five-minute grid",
            "At least one scheduled session",
            "Class is active and has no overlapping scheduled slot",
            "Teacher is active and qualified for the subject; linked staff must be ACTIVE or PROBATION",
            "Teacher candidate, working-day, recurring and dated availability, and workload limits are respected",
            "Teacher has no overlapping scheduled slot",
            "Room is AVAILABLE, satisfies demand type, equipment, accessibility and capacity, is available for every occurrence, and has no overlapping slot"
    );
    private static final Set<String> WEEK_PATTERNS = Set.of("DEFAULT", "A", "B");

    private final TimeTableRepository timetableRepository;
    private final TimeTableSlotRepository slotRepository;
    private final TeacherRepository teacherRepository;
    private final RoomRepository roomRepository;
    private final ResourceRepository resourceRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final StudentRepository studentRepository;
    private final TeachingRequirementRepository teachingRequirementRepository;
    private final TeacherPlanningProfileRepository teacherPlanningProfileRepository;
    private final TeacherAbsenceRequestRepository absenceRequestRepository;
    private final TimetableReplacementRequestRepository replacementRepository;
    private final TimetableChangeHistoryRepository historyRepository;

    public TimetablePlanningService(TimeTableRepository timetableRepository,
                                    TimeTableSlotRepository slotRepository,
                                    TeacherRepository teacherRepository,
                                    RoomRepository roomRepository,
                                    ResourceRepository resourceRepository,
                                    SchoolClassRepository schoolClassRepository,
                                    StudentRepository studentRepository,
                                    TeachingRequirementRepository teachingRequirementRepository,
                                    TeacherPlanningProfileRepository teacherPlanningProfileRepository,
                                    TeacherAbsenceRequestRepository absenceRequestRepository,
                                    TimetableReplacementRequestRepository replacementRepository,
                                    TimetableChangeHistoryRepository historyRepository) {
        this.timetableRepository = timetableRepository;
        this.slotRepository = slotRepository;
        this.teacherRepository = teacherRepository;
        this.roomRepository = roomRepository;
        this.resourceRepository = resourceRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.studentRepository = studentRepository;
        this.teachingRequirementRepository = teachingRequirementRepository;
        this.teacherPlanningProfileRepository = teacherPlanningProfileRepository;
        this.absenceRequestRepository = absenceRequestRepository;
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
        List<TimeTableSlot> allTenantSlots = slotRepository.findAllWithTimetableByTenantAndStatus(tenant, IEnumTimeSlotStatus.Types.SCHEDULED);
        List<Teacher> teachers = teacherRepository.findScheduleCandidatesByTenant(tenant);
        List<Room> rooms = roomRepository.findScheduleCandidatesByTenant(tenant);
        Map<Long, Set<String>> equipmentCodesByRoom = roomEquipmentCodesByRoom(tenant);
        SchoolClass schoolClass = findClass(tenant, timetable.getSchoolClass());
        List<TeacherPlanningProfile> profiles = profilesForClass(tenant, schoolClass);
        List<SchoolClass> schoolYearClasses = classesForYear(tenant, schoolClass);
        Map<String, TeachingRequirement> requirementCache = new HashMap<>();
        validateClass(timetable, schoolClass, conflicts);

        for (TimeTableSlot slot : scheduledSlots) {
            validateSlotResources(tenant, timetable, slot, slot.getTeacher(), slot.getRoom(),
                    schoolClass, teachers, rooms, profiles, schoolYearClasses, allTenantSlots,
                    requirementCache, equipmentCodesByRoom, conflicts);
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
        List<TimeTableSlot> allTenantSlots = slotRepository.findAllWithTimetableByTenantAndStatus(tenant, IEnumTimeSlotStatus.Types.SCHEDULED);
        List<Teacher> teachers = teacherRepository.findScheduleCandidatesByTenant(tenant);
        List<Room> rooms = roomRepository.findScheduleCandidatesByTenant(tenant);
        Map<Long, Set<String>> equipmentCodesByRoom = roomEquipmentCodesByRoom(tenant);
        List<TeacherPlanningProfile> profiles = profilesForClass(tenant, schoolClass);
        List<SchoolClass> schoolYearClasses = classesForYear(tenant, schoolClass);
        Map<String, TeachingRequirement> requirementCache = new HashMap<>();
        List<TimetableReplacementCandidateDto> candidates = new ArrayList<>();

        for (Teacher teacher : teachers) {
            if (!isTeacherAvailable(teacher)
                    || !canTeachSubject(teacher, slot.getSubject())
                    || !canTeachLevel(teacher, schoolClass == null ? null : schoolClass.getSchoolLevel())) {
                continue;
            }
            for (Room room : rooms) {
                if (room.getStatus() != IEnumRoomStatus.Types.AVAILABLE) {
                    continue;
                }
                if (sameCode(slot.getTeacher(), teacher.getCode())
                        && sameCode(slot.getRoom(), room.getCode())) {
                    continue;
                }
                List<TimetableConflictDto> conflicts = new ArrayList<>();
                validateSlotResources(tenant, timetable, slot, teacher.getCode(), room.getCode(),
                        schoolClass, teachers, rooms, profiles, schoolYearClasses, allTenantSlots,
                        requirementCache, equipmentCodesByRoom, conflicts);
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
        boolean datedCover = request.getReplacementDate() != null;
        if (datedCover) {
            ensureCoverDate(timetable, slot, request.getReplacementDate());
            boolean alreadyRequested = replacementRepository.findByTenantAndTimetableCode(tenant, timetable.getCode())
                    .stream()
                    .anyMatch(existing -> request.getReplacementDate().equals(existing.getReplacementDate())
                            && slot.getId().equals(existing.getSlotId())
                            && existing.getStatus() != IEnumTimetableReplacementStatus.Types.REJECTED);
            require(!alreadyRequested, HttpStatus.CONFLICT,
                    "A replacement request already exists for this lesson date.");
        }

        TimetableReplacementCandidateDto candidate = null;
        if (!datedCover) {
            String teacherCode = hasText(request.getNewTeacherCode())
                    ? request.getNewTeacherCode().trim() : slot.getTeacher();
            String roomCode = hasText(request.getNewRoomCode())
                    ? request.getNewRoomCode().trim() : slot.getRoom();
            require(!sameCode(teacherCode, slot.getTeacher()) || !sameCode(roomCode, slot.getRoom()),
                    HttpStatus.BAD_REQUEST, "The proposed replacement does not change the assigned resources.");
            candidate = replacementCandidates(tenant, timetableId, slot.getId())
                    .stream()
                    .filter(item -> sameCode(item.getTeacherCode(), teacherCode)
                            && sameCode(item.getRoomCode(), roomCode))
                    .findFirst()
                    .orElseThrow(() -> conflictStatus(
                            "The proposed replacement is not compatible with the timetable."));
        }

        TimetableReplacementRequest replacement = new TimetableReplacementRequest();
        replacement.setTenant(tenant);
        replacement.setTimetableCode(timetable.getCode());
        replacement.setSlotId(slot.getId());
        replacement.setReplacementDate(request.getReplacementDate());
        replacement.setPreviousTeacher(slot.getTeacher());
        replacement.setNewTeacher(candidate == null ? null : candidate.getTeacherCode());
        replacement.setPreviousRoom(slot.getRoom());
        replacement.setNewRoom(candidate == null ? null : candidate.getRoomCode());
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
        if (request.getReplacementDate() != null) {
            ensureCoverDate(timetable, slot, request.getReplacementDate());
        }
        require(sameCode(slot.getTeacher(), request.getPreviousTeacher())
                        && sameCode(slot.getRoom(), request.getPreviousRoom()),
                HttpStatus.CONFLICT, "The timetable slot changed after this replacement was requested.");

        String newTeacher = request.getNewTeacher();
        String newRoom = request.getNewRoom();
        if (request.getReplacementDate() != null) {
            require(decision != null && hasText(decision.getNewTeacherCode())
                            && hasText(decision.getNewRoomCode()),
                    HttpStatus.BAD_REQUEST, "The administrator must assign a replacement teacher and room.");
            TimetableReplacementCandidateDto candidate = replacementCandidates(tenant, timetable.getId(), slot.getId())
                    .stream()
                    .filter(item -> sameCode(item.getTeacherCode(), decision.getNewTeacherCode())
                            && sameCode(item.getRoomCode(), decision.getNewRoomCode()))
                    .findFirst()
                    .orElseThrow(() -> conflictStatus(
                            "The assigned replacement is not compatible with the timetable."));
            newTeacher = candidate.getTeacherCode();
            newRoom = candidate.getRoomCode();
            require(!sameCode(newTeacher, slot.getTeacher()), HttpStatus.BAD_REQUEST,
                    "A cover must be assigned to a different teacher.");
        }

        String assignedTeacherCode = newTeacher;
        String assignedRoomCode = newRoom;
        List<TimetableConflictDto> conflicts = validateProposedSlot(
                tenant, timetable, slot, assignedTeacherCode, assignedRoomCode);
        require(conflicts.isEmpty(), HttpStatus.CONFLICT,
                "The proposed replacement is no longer compatible with the timetable.");

        Teacher teacher = teacherRepository.findScheduleCandidatesByTenant(tenant).stream()
                .filter(item -> sameCode(item.getCode(), assignedTeacherCode))
                .findFirst().orElseThrow(() -> notFound("Replacement teacher not found."));
        Room room = roomRepository.findScheduleCandidatesByTenant(tenant).stream()
                .filter(item -> sameCode(item.getCode(), assignedRoomCode))
                .findFirst().orElseThrow(() -> notFound("Replacement room not found."));

        if (request.getReplacementDate() == null) {
            slot.setTeacher(assignedTeacherCode);
            slot.setRoom(assignedRoomCode);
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
            change.setNewTeacher(assignedTeacherCode);
            change.setPreviousRoom(request.getPreviousRoom());
            change.setNewRoom(assignedRoomCode);
            change.setDetails(request.getReason());
            historyRepository.save(change);
        } else {
            request.setNewTeacher(assignedTeacherCode);
            request.setNewRoom(assignedRoomCode);
        }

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
        Map<Long, Set<String>> equipmentCodesByRoom = roomEquipmentCodesByRoom(tenant);
        List<TimeTableSlot> allTenantSlots = slotRepository.findAllWithTimetableByTenantAndStatus(tenant, IEnumTimeSlotStatus.Types.SCHEDULED);
        List<TeacherPlanningProfile> profiles = profilesForClass(tenant, schoolClass);
        List<SchoolClass> schoolYearClasses = classesForYear(tenant, schoolClass);
        Map<String, TeachingRequirement> requirementCache = new HashMap<>();
        validateSlotResources(tenant, timetable, slot, teacherCode, roomCode,
                schoolClass, teachers, rooms, profiles, schoolYearClasses, allTenantSlots,
                requirementCache, equipmentCodesByRoom, conflicts);
        validateAgainstOtherTimetables(timetable, slot, allTenantSlots, teacherCode, roomCode, conflicts);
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
                                       List<TeacherPlanningProfile> profiles,
                                       List<SchoolClass> schoolYearClasses,
                                       List<TimeTableSlot> allTenantSlots,
                                       Map<String, TeachingRequirement> requirementCache,
                                       Map<Long, Set<String>> equipmentCodesByRoom,
                                       List<TimetableConflictDto> conflicts) {
        if (slot.getDayOfWeek() == null || slot.getStartTime() == null || slot.getEndTime() == null
                || !slot.getStartTime().isBefore(slot.getEndTime())
                || !WEEK_PATTERNS.contains(normalizePattern(slot.getWeekPattern()))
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
            if (!canTeachSubject(teacher, slot.getSubject())) {
                conflicts.add(conflict("TEACHER_SUBJECT", slot.getId(), null, teacherCode,
                        timetable.getSchoolClass(), null, timetable.getCode(),
                        "The assigned teacher is not qualified for the slot subject."));
            }
            if (!canTeachLevel(teacher, schoolClass == null ? null : schoolClass.getSchoolLevel())) {
                conflicts.add(conflict("TEACHER_LEVEL", slot.getId(), null, teacherCode,
                        timetable.getSchoolClass(), null, timetable.getCode(),
                        "The assigned teacher is not qualified for the class level."));
            }
            validateTeacherPlanningProfile(timetable, slot, teacherCode, schoolClass, teacher,
                    profiles, schoolYearClasses, allTenantSlots, conflicts);
            if (hasApprovedAbsence(tenant, timetable, slot, teacherCode)) {
                conflicts.add(conflict("TEACHER_APPROVED_ABSENCE", slot.getId(), null, teacherCode,
                        timetable.getSchoolClass(), null, timetable.getCode(),
                        "The assigned teacher has an approved absence during this timetable occurrence."));
            }
        }
        TeachingRequirement requirement = validateTeachingRequirement(tenant, timetable, slot, schoolClass, teacherCode,
                requirementCache, conflicts);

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
            Integer requiredHeadcount = classSize(tenant, schoolClass);
            if (!roomCanAccommodate(room, requiredHeadcount)) {
                conflicts.add(conflict("ROOM_CAPACITY", slot.getId(), null, roomCode,
                        timetable.getSchoolClass(), null, timetable.getCode(),
                        "The room capacity is unknown or below the class size."));
            }
            if (requirement != null) {
                if (hasText(requirement.getRequiredRoomType())
                        && (room.getType() == null || !room.getType().name()
                        .equalsIgnoreCase(requirement.getRequiredRoomType().trim()))) {
                    conflicts.add(conflict("ROOM_TYPE", slot.getId(), null, roomCode,
                            timetable.getSchoolClass(), null, timetable.getCode(),
                            "The assigned room does not match the required room type."));
                }
                Set<String> availableEquipmentCodes = equipmentCodesByRoom.getOrDefault(room.getId(), Set.of());
                List<String> missingEquipmentCodes = requirement.getRequiredEquipmentCodes() == null ? List.of()
                        : requirement.getRequiredEquipmentCodes().stream()
                        .filter(this::hasText)
                        .filter(code -> availableEquipmentCodes.stream().noneMatch(
                                available -> sameCode(available, code)))
                        .toList();
                if (!missingEquipmentCodes.isEmpty()) {
                    conflicts.add(conflict("ROOM_EQUIPMENT", slot.getId(), null, roomCode,
                            timetable.getSchoolClass(), null, timetable.getCode(),
                            "The assigned room is missing required equipment: "
                                    + String.join(", ", missingEquipmentCodes) + "."));
                }
                if (Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom())
                        && !Boolean.TRUE.equals(room.getAccessible())) {
                    conflicts.add(conflict("ROOM_ACCESSIBILITY", slot.getId(), null, roomCode,
                            timetable.getSchoolClass(), null, timetable.getCode(),
                            "The teaching requirement needs an accessible room."));
                }
            }
            if (!roomAvailableForSlot(room, schoolClass, timetable, slot)) {
                conflicts.add(conflict("ROOM_UNAVAILABLE", slot.getId(), null, roomCode,
                        timetable.getSchoolClass(), null, timetable.getCode(),
                        "The room is closed or outside its configured availability for this session."));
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

    private Map<Long, Set<String>> roomEquipmentCodesByRoom(String tenant) {
        List<IEnumResourceCategory.Types> categories = List.of(
                IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE,
                IEnumResourceCategory.Types.MATERIEL_PEDAGOGIQUE,
                IEnumResourceCategory.Types.INFORMATIQUE,
                IEnumResourceCategory.Types.AUDIOVISUEL,
                IEnumResourceCategory.Types.MOBILIER);
        List<IEnumResourceStatus.Types> statuses = List.of(
                IEnumResourceStatus.Types.AVAILABLE, IEnumResourceStatus.Types.ASSIGNED);
        Map<Long, Set<String>> result = new HashMap<>();
        resourceRepository.findRoomEquipmentByTenant(tenant, categories, statuses).stream()
                .filter(resource -> resource.getRoomId() != null && hasText(resource.getCode()))
                .forEach(resource -> result.computeIfAbsent(resource.getRoomId(), key -> new HashSet<>())
                        .add(resource.getCode()));
        return result;
    }

    private boolean roomAvailableForSlot(Room room, SchoolClass schoolClass, TimeTable timetable, TimeTableSlot slot) {
        if (slot.getDayOfWeek() == null || slot.getStartTime() == null || slot.getEndTime() == null
                || timetable.getStartDate() == null) {
            return true;
        }
        LocalDate timetableStartDate = timetable.getStartDate();
        LocalDate timetableEndDate = timetable.getEndDate();
        List<RoomAvailabilityPeriod> configuredPeriods = room.getAvailabilityPeriods() == null
                ? List.of() : room.getAvailabilityPeriods();
        List<RoomAvailabilityPeriod> periods = configuredPeriods.stream()
                .filter(period -> period.getSchoolYear() != null
                        && schoolClass != null && schoolClass.getSchoolYear() != null
                        && period.getSchoolYear().equalsIgnoreCase(schoolClass.getSchoolYear()))
                .toList();
        if (periods.stream().anyMatch(period -> period == null || period.getDayOfWeek() == null
                || period.getStartTime() == null || period.getEndTime() == null
                || !period.getStartTime().isBefore(period.getEndTime())
                || (period.getValidFrom() != null && period.getValidUntil() != null
                && period.getValidFrom().isAfter(period.getValidUntil())))) {
            return false;
        }

        if (timetableEndDate == null) {
            // No end date → treat the timetable as open-ended (infinite).
            if (configuredPeriods.isEmpty()) {
                return true;
            }
            // Determine a finite horizon for the iteration below:
            //   • if at least one matching period is open-ended (no validUntil),
            //     use a default horizon of one school year,
            //   • otherwise bound by the latest validUntil across matching periods.
            boolean hasOpenEndedPeriod = periods.stream()
                    .anyMatch(p -> p.getValidUntil() == null);
            LocalDate latestValidUntil = periods.stream()
                    .map(RoomAvailabilityPeriod::getValidUntil)
                    .filter(Objects::nonNull)
                    .max(Comparator.naturalOrder())
                    .orElse(null);

            if (hasOpenEndedPeriod || latestValidUntil == null) {
                timetableEndDate = timetableStartDate.plusYears(1);
            } else {
                if (latestValidUntil.isBefore(timetableStartDate)) {
                    return false;
                }
                timetableEndDate = latestValidUntil;
            }
        }
        if (timetableEndDate.isBefore(timetableStartDate)) {
            return false;
        }
        long offset = Math.floorMod(slot.getDayOfWeek().getValue() - timetableStartDate.getDayOfWeek().getValue(), 7);
        LocalDate occurrence = timetableStartDate.plusDays(offset);
        for (; !occurrence.isAfter(timetableEndDate); occurrence = occurrence.plusWeeks(1)) {
            LocalDate current = occurrence;
            if (isClosed(room, current, schoolClass)) {
                return false;
            }
            if (!configuredPeriods.isEmpty() && periods.stream().noneMatch(period ->
                    period.getDayOfWeek() == current.getDayOfWeek()
                            && (period.getValidFrom() == null || !current.isBefore(period.getValidFrom()))
                            && (period.getValidUntil() == null || !current.isAfter(period.getValidUntil()))
                            && !slot.getStartTime().isBefore(period.getStartTime())
                            && !slot.getEndTime().isAfter(period.getEndTime()))) {
                return false;
            }
        }
        return true;
    }

    private boolean isClosed(Room room, LocalDate date, SchoolClass schoolClass) {
        String schoolYear = schoolClass == null ? null : schoolClass.getSchoolYear();
        List<RoomSchoolYearClosedDate> closedDates = room.getSchoolYearClosedDates();
        return closedDates != null && closedDates.stream()
                .anyMatch(closedDate -> closedDate != null && date.equals(closedDate.getDate())
                        && schoolYear != null && closedDate.getSchoolYear() != null
                        && schoolYear.equalsIgnoreCase(closedDate.getSchoolYear()));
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

    private boolean canTeachSubject(Teacher teacher, String subjectCode) {
        if (!hasText(subjectCode)) {
            return false;
        }
        if (sameCode(teacher.getMainSubject(), subjectCode)) {
            return true;
        }
        if (teacher.getSecondarySubjects() != null && teacher.getSecondarySubjects().stream()
                .anyMatch(subject -> sameCode(subject.getCode(), subjectCode))) {
            return true;
        }
        return false;
    }

    private boolean canTeachLevel(Teacher teacher, String levelCode) {
        if (!hasText(levelCode) || teacher.getTeachingLevels() == null || teacher.getTeachingLevels().isEmpty()) {
            return true;
        }
        return teacher.getTeachingLevels().stream()
                .anyMatch(level -> sameCode(level.getCode(), levelCode));
    }

    private TeachingRequirement validateTeachingRequirement(String tenant, TimeTable timetable, TimeTableSlot slot,
                                                            SchoolClass schoolClass, String teacherCode,
                                                            Map<String, TeachingRequirement> requirementCache,
                                                            List<TimetableConflictDto> conflicts) {
        if (!hasText(slot.getTeachingRequirement())) {
            return null;
        }
        String requirementCode = slot.getTeachingRequirement().toLowerCase(java.util.Locale.ROOT);
        if (!requirementCache.containsKey(requirementCode)) {
            requirementCache.put(requirementCode, teachingRequirementRepository
                    .findByTenantAndCode(tenant, slot.getTeachingRequirement()).orElse(null));
        }
        TeachingRequirement requirement = requirementCache.get(requirementCode);
        boolean validTarget = requirement != null
                && sameCode(requirement.getSchoolYear(), schoolClass == null ? null : schoolClass.getSchoolYear())
                && sameCode(requirement.getSchoolLevel(), schoolClass == null ? null : schoolClass.getSchoolLevel())
                && sameCode(requirement.getSubject(), slot.getSubject());
        if (!validTarget) {
            conflicts.add(conflict("TEACHING_REQUIREMENT", slot.getId(), null,
                    slot.getTeachingRequirement(), timetable.getSchoolClass(), null, timetable.getCode(),
                    "The linked teaching requirement does not match this class, school year, and subject."));
            return null;
        }
        List<String> candidates = requirement.getCandidateTeacherCodes();
        if (candidates != null && !candidates.isEmpty()
                && candidates.stream().noneMatch(code -> sameCode(code, teacherCode))) {
            conflicts.add(conflict("TEACHER_NOT_CANDIDATE", slot.getId(), null, teacherCode,
                    timetable.getSchoolClass(), null, timetable.getCode(),
                    "The assigned teacher is not a candidate for the linked teaching requirement."));
        }
        return requirement;
    }

    private void validateTeacherPlanningProfile(TimeTable timetable, TimeTableSlot slot, String teacherCode,
                                                SchoolClass schoolClass, Teacher teacher,
                                                List<TeacherPlanningProfile> profiles,
                                                List<SchoolClass> schoolYearClasses,
                                                List<TimeTableSlot> allTenantSlots,
                                                List<TimetableConflictDto> conflicts) {
        TeacherPlanningProfile profile = profiles.stream()
                .filter(item -> sameCode(item.getTeacher(), teacherCode))
                .findFirst().orElse(null);
        if (profile == null) {
            return;
        }

        if (!isWorkingDay(profile, slot.getWeekPattern(), slot.getDayOfWeek())) {
            conflicts.add(conflict("TEACHER_WORKING_DAY", slot.getId(), null, teacherCode,
                    timetable.getSchoolClass(), null, timetable.getCode(),
                    "The assigned teacher does not work on this day and week pattern."));
        }
        if (profile.getWeeklyRules() != null) {
            for (TeacherWeeklyTimeRule rule : profile.getWeeklyRules()) {
                if (rule.getType() == TeacherWeeklyTimeRule.Type.UNAVAILABLE
                        && rule.getDayOfWeek() == slot.getDayOfWeek()
                        && appliesToPattern(rule.getWeekPattern(), slot.getWeekPattern())
                        && overlaps(slot.getStartTime(), slot.getEndTime(),
                        rule.getStartTime(), rule.getEndTime())) {
                    conflicts.add(conflict("TEACHER_RECURRING_UNAVAILABLE", slot.getId(), null, teacherCode,
                            timetable.getSchoolClass(), null, timetable.getCode(),
                            "The assigned teacher is unavailable during this recurring time range."));
                    break;
                }
            }
        }
        if (profile.getDatedUnavailabilities() != null) {
            for (TeacherDatedUnavailability period : profile.getDatedUnavailabilities()) {
                if (hasMatchingOccurrence(timetable, slot, period)
                        && (period.getStartTime() == null
                        || overlaps(slot.getStartTime(), slot.getEndTime(),
                        period.getStartTime(), period.getEndTime()))) {
                    conflicts.add(conflict("TEACHER_DATED_UNAVAILABLE", slot.getId(), null, teacherCode,
                            timetable.getSchoolClass(), null, timetable.getCode(),
                            "The assigned teacher is unavailable on a date covered by this timetable."));
                    break;
                }
            }
        }
        validateWorkloadLimits(timetable, slot, teacherCode, schoolClass, profile,
                schoolYearClasses, allTenantSlots, conflicts);
    }

    private void validateWorkloadLimits(TimeTable timetable, TimeTableSlot currentSlot, String teacherCode,
                                        SchoolClass schoolClass,
                                        TeacherPlanningProfile profile, List<SchoolClass> schoolYearClasses,
                                        List<TimeTableSlot> allTenantSlots,
                                        List<TimetableConflictDto> conflicts) {
        List<TimeTableSlot> workloadSlots = new ArrayList<>();
        Set<String> classCodes = schoolYearClasses.stream()
                .map(SchoolClass::getCode).filter(Objects::nonNull)
                .map(code -> code.toLowerCase(java.util.Locale.ROOT))
                .collect(java.util.stream.Collectors.toSet());
        if (schoolClass != null && schoolClass.getCode() != null) {
            classCodes.add(schoolClass.getCode().toLowerCase(java.util.Locale.ROOT));
        }
        if (timetable.getSlots() != null) {
            workloadSlots.addAll(scheduledSlots(timetable.getSlots()));
        }
        Set<String> includedSlotKeys = new HashSet<>();
        for (TimeTableSlot existing : allTenantSlots) {
            TimeTable otherTimetable = existing.getTimeTableRef();
            if (otherTimetable == null || sameTimetable(timetable, otherTimetable)
                    || otherTimetable.getSchoolClass() == null
                    || !classCodes.contains(otherTimetable.getSchoolClass().toLowerCase(java.util.Locale.ROOT))
                    || sameCode(otherTimetable.getSchoolClass(), timetable.getSchoolClass())
                    || otherTimetable.getStatus() != IEnumTimetableStatus.Types.ACTIVE
                    || existing.getStatus() != IEnumTimeSlotStatus.Types.SCHEDULED
                    || !dateRangesOverlap(timetable, otherTimetable)) {
                continue;
            }
            String key = otherTimetable.getCode() + ":" + existing.getId();
            if (includedSlotKeys.add(key)) {
                workloadSlots.add(existing);
            }
        }

        List<String> weekPatterns = workloadSlots.stream()
                .map(TimeTableSlot::getWeekPattern)
                .filter(pattern -> "A".equals(normalizePattern(pattern))
                        || "B".equals(normalizePattern(pattern)))
                .map(this::normalizePattern)
                .distinct()
                .toList();
        if (weekPatterns.isEmpty()) {
            weekPatterns = List.of("DEFAULT");
        } else {
            weekPatterns = List.of("A", "B");
        }
        for (String pattern : weekPatterns) {
            List<TimeTableSlot> effectiveSlots = workloadSlots.stream()
                    .filter(item -> sameCode(item.getTeacher(), teacherCode)
                            || sameSlot(item, currentSlot))
                    .filter(item -> appliesToPattern(normalizePattern(item.getWeekPattern()), pattern))
                    .toList();
            int weeklyMinutes = effectiveSlots.stream().mapToInt(this::durationMinutes).sum();
            if (profile.getMaxWeeklyMinutes() != null && weeklyMinutes > profile.getMaxWeeklyMinutes()) {
                addWorkloadConflict("TEACHER_WEEKLY_LIMIT", timetable, currentSlot, teacherCode,
                        "The assigned teacher exceeds the weekly teaching-time limit.", conflicts);
            }
            Map<DayOfWeek, List<TimeTableSlot>> byDay = new HashMap<>();
            for (TimeTableSlot item : effectiveSlots) {
                byDay.computeIfAbsent(item.getDayOfWeek(), ignored -> new ArrayList<>()).add(item);
            }
            if (profile.getMaxDaysPerWeek() != null && byDay.size() > profile.getMaxDaysPerWeek()) {
                addWorkloadConflict("TEACHER_DAYS_LIMIT", timetable, currentSlot, teacherCode,
                        "The assigned teacher exceeds the maximum working days per week.", conflicts);
            }
            for (Map.Entry<DayOfWeek, List<TimeTableSlot>> entry : byDay.entrySet()) {
                int dailyMinutes = entry.getValue().stream().mapToInt(this::durationMinutes).sum();
                if (profile.getMaxDailyMinutes() != null && dailyMinutes > profile.getMaxDailyMinutes()) {
                    addWorkloadConflict("TEACHER_DAILY_LIMIT", timetable, currentSlot, teacherCode,
                            "The assigned teacher exceeds the daily teaching-time limit.", conflicts);
                    break;
                }
                if (profile.getMaxConsecutiveSessions() != null
                        && longestConsecutiveRun(entry.getValue()) > profile.getMaxConsecutiveSessions()) {
                    addWorkloadConflict("TEACHER_CONSECUTIVE_LIMIT", timetable, currentSlot, teacherCode,
                            "The assigned teacher exceeds the maximum consecutive sessions.", conflicts);
                    break;
                }
            }
        }
    }

    private void addWorkloadConflict(String type, TimeTable timetable, TimeTableSlot slot,
                                     String teacherCode, String description,
                                     List<TimetableConflictDto> conflicts) {
        if (conflicts.stream().noneMatch(item -> type.equals(item.getType())
                && Objects.equals(item.getSlotId(), slot.getId()))) {
            conflicts.add(conflict(type, slot.getId(), null, teacherCode, timetable.getSchoolClass(),
                    null, timetable.getCode(), description));
        }
    }

    private int longestConsecutiveRun(List<TimeTableSlot> slots) {
        List<TimeTableSlot> ordered = slots.stream()
                .sorted(Comparator.comparing(TimeTableSlot::getStartTime,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        int longest = 0;
        int current = 0;
        LocalTime previousEnd = null;
        for (TimeTableSlot item : ordered) {
            if (previousEnd != null && previousEnd.equals(item.getStartTime())) {
                current++;
            } else {
                current = 1;
            }
            longest = Math.max(longest, current);
            previousEnd = item.getEndTime();
        }
        return longest;
    }

    private int durationMinutes(TimeTableSlot slot) {
        if (slot.getStartTime() == null || slot.getEndTime() == null) {
            return 0;
        }
        return (int) ChronoUnit.MINUTES.between(slot.getStartTime(), slot.getEndTime());
    }

    private boolean isWorkingDay(TeacherPlanningProfile profile, String weekPattern, DayOfWeek day) {
        if (profile.getWorkingDays() == null || profile.getWorkingDays().isEmpty() || day == null) {
            return true;
        }
        String normalizedPattern = normalizePattern(weekPattern);
        TeacherWorkingDay exact = profile.getWorkingDays().stream()
                .filter(item -> item.getDayOfWeek() == day
                        && normalizedPattern.equals(normalizePattern(item.getWeekPattern())))
                .findFirst().orElse(null);
        if (exact != null) {
            return Boolean.TRUE.equals(exact.getWorking());
        }
        TeacherWorkingDay defaultDay = profile.getWorkingDays().stream()
                .filter(item -> item.getDayOfWeek() == day
                        && "DEFAULT".equals(normalizePattern(item.getWeekPattern())))
                .findFirst().orElse(null);
        if (defaultDay != null) {
            return Boolean.TRUE.equals(defaultDay.getWorking());
        }
        boolean hasExactPatternRules = profile.getWorkingDays().stream()
                .anyMatch(item -> normalizedPattern.equals(normalizePattern(item.getWeekPattern())));
        if (hasExactPatternRules) {
            return false;
        }
        boolean hasDefaultRules = profile.getWorkingDays().stream()
                .anyMatch(item -> "DEFAULT".equals(normalizePattern(item.getWeekPattern())));
        return !hasDefaultRules;
    }

    private boolean hasMatchingOccurrence(TimeTable timetable, TimeTableSlot slot,
                                          TeacherDatedUnavailability period) {
        if (period.getDateFrom() == null || period.getDateUntil() == null
                || slot.getDayOfWeek() == null) {
            return false;
        }
        LocalDate start = timetable.getStartDate() == null || timetable.getStartDate().isBefore(period.getDateFrom())
                ? period.getDateFrom() : timetable.getStartDate();
        LocalDate timetableEnd = timetable.getEndDate();
        LocalDate end = timetableEnd == null || timetableEnd.isAfter(period.getDateUntil())
                ? period.getDateUntil() : timetableEnd;
        if (start.isAfter(end)) {
            return false;
        }
        long offset = Math.floorMod(slot.getDayOfWeek().getValue() - start.getDayOfWeek().getValue(), 7);
        return offset <= ChronoUnit.DAYS.between(start, end);
    }

    private boolean hasApprovedAbsence(String tenant, TimeTable timetable,
                                       TimeTableSlot slot, String teacherCode) {
        if (teacherCode == null || teacherCode.isBlank() || slot.getDayOfWeek() == null) {
            return false;
        }
        LocalDate from = timetable.getStartDate() == null ? LocalDate.now() : timetable.getStartDate();
        LocalDate to = timetable.getEndDate() == null ? from.plusYears(5) : timetable.getEndDate();
        if (from.isAfter(to)) {
            return false;
        }
        return absenceRequestRepository.findApprovedForTeacherBetween(tenant, teacherCode, from, to,
                        IEnumTeacherAbsenceStatus.Types.APPROVED).stream()
                .anyMatch(request -> hasMatchingOccurrence(timetable, slot,
                        new TeacherDatedUnavailability(request.getDateFrom(), request.getDateUntil(), null, null)));
    }

    private boolean dateRangesOverlap(TimeTable first, TimeTable second) {
        if (first.getStartDate() == null || second.getStartDate() == null) {
            return true;
        }
        LocalDate firstEnd = first.getEndDate() == null ? LocalDate.MAX : first.getEndDate();
        LocalDate secondEnd = second.getEndDate() == null ? LocalDate.MAX : second.getEndDate();
        return !first.getStartDate().isAfter(secondEnd) && !second.getStartDate().isAfter(firstEnd);
    }

    private boolean overlaps(LocalTime firstStart, LocalTime firstEnd,
                             LocalTime secondStart, LocalTime secondEnd) {
        return firstStart != null && firstEnd != null && secondStart != null && secondEnd != null
                && firstStart.isBefore(secondEnd) && firstEnd.isAfter(secondStart);
    }

    private boolean appliesToPattern(String rulePattern, String slotPattern) {
        String normalizedRule = normalizePattern(rulePattern);
        String normalizedSlot = normalizePattern(slotPattern);
        return "DEFAULT".equals(normalizedRule) || normalizedRule.equals(normalizedSlot);
    }

    private boolean weekPatternsOverlap(String first, String second) {
        String normalizedFirst = normalizePattern(first);
        String normalizedSecond = normalizePattern(second);
        return "DEFAULT".equals(normalizedFirst) || "DEFAULT".equals(normalizedSecond)
                || normalizedFirst.equals(normalizedSecond);
    }

    private String normalizePattern(String pattern) {
        return hasText(pattern) ? pattern.trim().toUpperCase(java.util.Locale.ROOT) : "DEFAULT";
    }

    private boolean sameSlot(TimeTableSlot first, TimeTableSlot second) {
        return first == second || first.getId() != null && Objects.equals(first.getId(), second.getId());
    }

    private List<TeacherPlanningProfile> profilesForClass(String tenant, SchoolClass schoolClass) {
        if (schoolClass == null || !hasText(schoolClass.getSchoolYear())) {
            return List.of();
        }
        return teacherPlanningProfileRepository.findAllWithRulesByTenantAndSchoolYear(
                tenant, schoolClass.getSchoolYear());
    }

    private List<SchoolClass> classesForYear(String tenant, SchoolClass schoolClass) {
        if (schoolClass == null || !hasText(schoolClass.getSchoolYear())) {
            return List.of();
        }
        return schoolClassRepository.findByTenantAndSchoolYear(tenant, schoolClass.getSchoolYear());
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

    private void ensureCoverDate(TimeTable timetable, TimeTableSlot slot, LocalDate date) {
        require(timetable.getStatus() == IEnumTimetableStatus.Types.ACTIVE,
                HttpStatus.CONFLICT, "A dated cover can only be requested for a published timetable.");
        require(date != null && !date.isBefore(LocalDate.now()), HttpStatus.BAD_REQUEST,
                "A cover date cannot be in the past.");
        require(!TeacherScheduleService.lessonsOn(List.of(slot), date).isEmpty(),
                HttpStatus.BAD_REQUEST, "The selected slot does not take place on that date.");
        require(!date.equals(LocalDate.now()) || slot.getEndTime() == null
                        || !LocalTime.now().isAfter(slot.getEndTime()),
                HttpStatus.CONFLICT, "The selected lesson has already ended.");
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
                && weekPatternsOverlap(first.getWeekPattern(), second.getWeekPattern())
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
                .replacementDate(request.getReplacementDate())
                .previousTeacher(request.getPreviousTeacher())
                .newTeacher(request.getNewTeacher())
                .previousRoom(request.getPreviousRoom())
                .newRoom(request.getNewRoom())
                .reason(request.getReason())
                .coverWork(request.getCoverWork())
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
