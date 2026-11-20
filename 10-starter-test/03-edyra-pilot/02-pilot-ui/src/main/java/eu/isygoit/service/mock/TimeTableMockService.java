package eu.isygoit.service.mock;

import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.*;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Thin mock service exposing the store's timetables.
 * <p>
 * Seeding is entirely handled by {@link MockStore#initTimetables()} —
 * this class only routes CRUD calls to that shared state so every
 * mock service sees the same objects.
 */
@Service
@Profile("test")
public class TimeTableMockService implements TimeTableServiceApi {

    private final MockStore store;
    private final List<TimetableReplacementRequestDto> replacementRequests = new ArrayList<>();
    private final List<TimetableChangeHistoryDto> changeHistory = new ArrayList<>();
    private final AtomicLong replacementRequestIdGen = new AtomicLong(1L);
    private final AtomicLong changeHistoryIdGen = new AtomicLong(1L);
    private final AtomicLong planRunIdGen = new AtomicLong(1L);
    private final AtomicLong planJobIdGen = new AtomicLong(1L);
    private final Map<Long, TimeTablePlanRunDto> planRuns = new HashMap<>();
    private final Map<String, Long> planRunIdsByClientRef = new HashMap<>();

    public TimeTableMockService(MockStore store) {
        this.store = store;
    }

    private TimetableDto saveInternal(TimetableDto d) {
        if (d == null) return null;
        if (d.getId() == null) {
            d.setId(store.timetableIdGen.getAndIncrement());
            if (d.getSlots() == null) d.setSlots(new ArrayList<>());
            store.getTimetables().add(d);
        } else {
            store.findTimetable(d.getId()).ifPresent(existing -> {
                int idx = store.getTimetables().indexOf(existing);
                if (idx >= 0) store.getTimetables().set(idx, d);
            });
        }
        return d;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<TimetableMinDto>> findAllList() {
        return MockResponses.listCast(store.getTimetables());
    }

    @Override
    public ResponseEntity<List<TimetableDto>> findAllListFull() {
        return MockResponses.list(store.getTimetables());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<TimetableMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getTimetables(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<TimetableDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getTimetables(), page, size);
    }

    @Override
    public ResponseEntity<TimetableDto> findById(Long id) {
        return store.findTimetable(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getTimetables().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<TimetableDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getTimetables(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<TimetableDto> create(TimetableDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<TimetableDto>> createBatch(List<TimetableDto> objects) {
        List<TimetableDto> created = new ArrayList<>();
        for (TimetableDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<TimetableDto> update(Long id, TimetableDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        String timetableCode = store.findTimetable(id).map(TimetableDto::getCode).orElse(null);
        store.getTimetables().removeIf(t -> Objects.equals(t.getId(), id));
        if (timetableCode != null) {
            store.getTimetableSlots().removeIf(s -> Objects.equals(s.getTimetable(), timetableCode));
            replacementRequests.removeIf(request -> Objects.equals(request.getTimetableCode(), timetableCode));
            changeHistory.removeIf(change -> Objects.equals(change.getTimetableCode(), timetableCode));
        }
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        for (Long id : ids) delete(id);
        return MockResponses.noContent();
    }

    @Override
    public TimetableValidationDto validate(Long id) {
        TimetableDto timetable = requireTimetable(id);
        List<TimetableConflictDto> conflicts = new ArrayList<>();
        if (timetable.getStartDate() == null
                || (timetable.getEndDate() != null && timetable.getStartDate().isAfter(timetable.getEndDate()))) {
            conflicts.add(conflict("TIMETABLE_WINDOW", timetable, null, null,
                    "The timetable date window is missing or invalid."));
        }
        List<TimetableSlotDto> scheduledSlots = scheduledSlots(timetable);
        if (scheduledSlots.isEmpty()) {
            conflicts.add(conflict("EMPTY_TIMETABLE", timetable, null, null,
                    "At least one scheduled session is required."));
        }
        if (timetable.getSlots() != null) {
            for (TimetableSlotDto slot : timetable.getSlots()) {
                if (slot != null && slot.getStatus() == null) {
                    conflicts.add(conflict("INVALID_SLOT", timetable, slot.getId(), null,
                            "Every timetable slot must have a status."));
                }
            }
        }
        for (int i = 0; i < scheduledSlots.size(); i++) {
            TimetableSlotDto slot = scheduledSlots.get(i);
            if (slot.getStartTime() == null || slot.getEndTime() == null
                    || !slot.getStartTime().isBefore(slot.getEndTime())) {
                conflicts.add(conflict("INVALID_SLOT_TIME", timetable, slot.getId(), null,
                        "Every scheduled slot must have a valid start and end time."));
            }
            addScheduleConflicts(timetable, slot, slot.getTeacher(), slot.getRoom(), conflicts, true);
            for (int j = i + 1; j < scheduledSlots.size(); j++) {
                TimetableSlotDto other = scheduledSlots.get(j);
                if (overlaps(slot, other)) {
                    if (hasText(slot.getTeacher()) && sameCode(slot.getTeacher(), other.getTeacher())) {
                        conflicts.add(conflict("TEACHER_CONFLICT", timetable, slot.getId(), other.getId(),
                                "A teacher is assigned to overlapping sessions."));
                    }
                    if (hasText(slot.getRoom()) && sameCode(slot.getRoom(), other.getRoom())) {
                        conflicts.add(conflict("ROOM_CONFLICT", timetable, slot.getId(), other.getId(),
                                "A room is assigned to overlapping sessions."));
                    }
                    if (timetable.getSchoolClass() != null) {
                        conflicts.add(conflict("CLASS_CONFLICT", timetable, slot.getId(), other.getId(),
                                "A class has overlapping sessions."));
                    }
                }
            }
        }
        return TimetableValidationDto.builder()
                .valid(conflicts.isEmpty())
                .checkedConstraints(Arrays.asList(
                        "Valid timetable date window and slot time intervals",
                        "At least one scheduled session",
                        "No overlapping scheduled slot for the same class",
                        "Teacher and room assignments have no overlapping scheduled slot"))
                .conflicts(conflicts)
                .build();
    }

    @Override
    public List<TimetableReplacementCandidateDto> replacementCandidates(Long id, Long slotId) {
        TimetableDto timetable = requireTimetable(id);
        TimetableSlotDto slot = requireSlot(timetable, slotId);
        ensureReplaceable(timetable);
        List<TimetableReplacementCandidateDto> candidates = new ArrayList<>();
        for (var teacher : store.getTeachers()) {
            if (teacher.getStatus() != IEnumTeacherStatus.Types.ACTIVE) continue;
            for (var room : store.getRooms()) {
                if (room.getStatus() != IEnumRoomStatus.Types.AVAILABLE
                        || (Objects.equals(slot.getTeacher(), teacher.getCode())
                        && Objects.equals(slot.getRoom(), room.getCode()))) {
                    continue;
                }
                List<TimetableConflictDto> conflicts = new ArrayList<>();
                addScheduleConflicts(timetable, slot, teacher.getCode(), room.getCode(), conflicts, false);
                if (conflicts.isEmpty()) {
                    candidates.add(TimetableReplacementCandidateDto.builder()
                            .teacherCode(teacher.getCode())
                            .teacherName(teacher.getStaffRef() == null
                                    ? teacher.getCode() : teacher.getStaffRef().getFullName())
                            .roomCode(room.getCode())
                            .roomName(room.getName())
                            .build());
                }
            }
        }
        return candidates;
    }

    @Override
    public TimetableReplacementRequestDto requestReplacement(
            Long id, TimetableReplacementRequestCreateDto request) {
        if (request == null || request.getSlotId() == null || request.getReason() == null
                || request.getReason().trim().isEmpty()) {
            throw new IllegalArgumentException("A slot and a reason are required for a replacement request.");
        }
        TimetableDto timetable = requireTimetable(id);
        TimetableSlotDto slot = requireSlot(timetable, request.getSlotId());
        ensureReplaceable(timetable);
        String newTeacher = hasText(request.getNewTeacherCode()) ? request.getNewTeacherCode().trim()
                : slot.getTeacher();
        String newRoom = hasText(request.getNewRoomCode()) ? request.getNewRoomCode().trim() : slot.getRoom();
        if (sameCode(newTeacher, slot.getTeacher()) && sameCode(newRoom, slot.getRoom())) {
            throw new IllegalArgumentException("The proposed replacement must change a teacher or room.");
        }
        TimetableReplacementCandidateDto candidate = replacementCandidates(id, slot.getId()).stream()
                .filter(item -> sameCode(item.getTeacherCode(), newTeacher)
                        && sameCode(item.getRoomCode(), newRoom))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("The proposed replacement is not compatible."));
        TimetableReplacementRequestDto replacement = TimetableReplacementRequestDto.builder()
                .id(replacementRequestIdGen.getAndIncrement())
                .timetableCode(timetable.getCode())
                .slotId(slot.getId())
                .previousTeacher(slot.getTeacher())
                .newTeacher(candidate.getTeacherCode())
                .previousRoom(slot.getRoom())
                .newRoom(candidate.getRoomCode())
                .reason(request.getReason().trim())
                .status(IEnumTimetableReplacementStatus.Types.PENDING_APPROVAL)
                .requestedBy("mock")
                .requestedAt(LocalDateTime.now())
                .build();
        replacementRequests.add(replacement);
        return replacement;
    }

    @Override
    public List<TimetableReplacementRequestDto> replacementRequests(Long id) {
        String code = requireTimetable(id).getCode();
        return replacementRequests.stream()
                .filter(request -> Objects.equals(request.getTimetableCode(), code))
                .collect(Collectors.toList());
    }

    @Override
    public TimetableReplacementRequestDto approveReplacement(
            Long requestId, TimetableReplacementDecisionDto decision) {
        TimetableReplacementRequestDto request = requirePendingRequest(requestId);
        TimetableDto timetable = requireTimetableByCode(request.getTimetableCode());
        TimetableSlotDto slot = requireSlot(timetable, request.getSlotId());
        if (!sameCode(slot.getTeacher(), request.getPreviousTeacher())
                || !sameCode(slot.getRoom(), request.getPreviousRoom())) {
            throw new IllegalStateException("The timetable slot changed after this request was created.");
        }
        TimetableReplacementCandidateDto candidate = replacementCandidates(timetable.getId(), slot.getId()).stream()
                .filter(item -> sameCode(item.getTeacherCode(), request.getNewTeacher())
                        && sameCode(item.getRoomCode(), request.getNewRoom()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "The proposed replacement is no longer compatible."));
        slot.setTeacher(request.getNewTeacher());
        slot.setRoom(request.getNewRoom());
        slot.setOwner(candidate.getTeacherName());
        slot.setLocation(candidate.getRoomName());
        request.setStatus(IEnumTimetableReplacementStatus.Types.APPROVED);
        review(request, decision);
        changeHistory.add(TimetableChangeHistoryDto.builder()
                .id(changeHistoryIdGen.getAndIncrement())
                .timetableCode(timetable.getCode())
                .slotId(slot.getId())
                .changeType(IEnumTimetableChangeType.Types.REPLACEMENT_APPROVED)
                .changedBy(request.getReviewedBy())
                .changedAt(request.getReviewedAt())
                .previousTeacher(request.getPreviousTeacher())
                .newTeacher(request.getNewTeacher())
                .previousRoom(request.getPreviousRoom())
                .newRoom(request.getNewRoom())
                .details(request.getReason())
                .build());
        return request;
    }

    @Override
    public TimetableReplacementRequestDto rejectReplacement(
            Long requestId, TimetableReplacementDecisionDto decision) {
        TimetableReplacementRequestDto request = requirePendingRequest(requestId);
        requireTimetableByCode(request.getTimetableCode());
        request.setStatus(IEnumTimetableReplacementStatus.Types.REJECTED);
        review(request, decision);
        return request;
    }

    @Override
    public List<TimetableChangeHistoryDto> history(Long id) {
        String code = requireTimetable(id).getCode();
        return changeHistory.stream()
                .filter(change -> Objects.equals(change.getTimetableCode(), code))
                .collect(Collectors.toList());
    }

    @Override
    public synchronized TimeTablePlanRunDto generatePlan(TimeTablePlanGenerationRequestDto request) {
        if (request == null || !hasText(request.getSchoolYear()) || !hasText(request.getClientRef())) {
            throw new IllegalArgumentException("A school year and idempotency clientRef are required.");
        }
        if (hasText(request.getSite())) {
            throw new IllegalArgumentException("The test mock only supports school-wide generation.");
        }

        String schoolYear = request.getSchoolYear().trim();
        String clientRef = request.getClientRef().trim();
        Long existingId = planRunIdsByClientRef.get(clientRef);
        if (existingId != null) {
            TimeTablePlanRunDto existing = planRuns.get(existingId);
            if (!Objects.equals(existing.getSchoolYear(), schoolYear)) {
                throw new IllegalArgumentException("The clientRef is already associated with another school year.");
            }
            return copyPlanRun(existing);
        }

        TimeTablePlanRunDto run = TimeTablePlanRunDto.builder()
                .id(planRunIdGen.getAndIncrement())
                .schoolYear(schoolYear)
                .clientRef(clientRef)
                .planJobId(planJobIdGen.getAndIncrement())
                .status("ACCEPTED")
                .message("The mock Plan job is accepted; refresh reports that no solver is connected.")
                .generatedTimetableCount(0)
                .build();
        planRuns.put(run.getId(), run);
        planRunIdsByClientRef.put(clientRef, run.getId());
        return copyPlanRun(run);
    }

    @Override
    public synchronized TimeTablePlanRunDto refreshPlan(Long runId) {
        TimeTablePlanRunDto run = planRuns.get(runId);
        if (run == null) {
            throw new NoSuchElementException("Plan generation run not found: " + runId);
        }
        if ("ACCEPTED".equals(run.getStatus())) {
            completeMockSimulation(run);
        }
        return copyPlanRun(run);
    }

    @Override
    public List<TimetableDto> planTimetables(Long runId) {
        return List.of();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public List<TimetableDto> findByClassCode(String classCode) {
        if (classCode == null) return Collections.emptyList();
        return store.getTimetables().stream()
                .filter(t -> classCode.equals(t.getSchoolClass()))
                .collect(Collectors.toList());
    }

    public TimetableSlotDto addSlot(Long timetableId, TimetableSlotDto s) {
        TimetableDto tt = store.findTimetable(timetableId)
                .orElseThrow(() -> new NoSuchElementException("Emploi du temps non trouvé : " + timetableId));
        s.setId(store.timetableSlotIdGen.getAndIncrement());
        s.setTimetable(tt.getCode());
        if (tt.getSlots() == null) tt.setSlots(new ArrayList<>());
        tt.getSlots().add(s);
        store.getTimetableSlots().add(s);
        return s;
    }

    public TimetableSlotDto updateSlot(Long timetableId, TimetableSlotDto s) {
        TimetableDto tt = store.findTimetable(timetableId)
                .orElseThrow(() -> new NoSuchElementException("Emploi du temps non trouvé : " + timetableId));
        if (tt.getSlots() != null) {
            for (int i = 0; i < tt.getSlots().size(); i++) {
                if (Objects.equals(tt.getSlots().get(i).getId(), s.getId())) {
                    s.setTimetable(tt.getCode());
                    tt.getSlots().set(i, s);
                    store.getTimetableSlots().removeIf(slot -> Objects.equals(slot.getId(), s.getId()));
                    store.getTimetableSlots().add(s);
                    return s;
                }
            }
        }
        throw new NoSuchElementException("Créneau non trouvé : " + s.getId());
    }

    public void deleteSlot(Long timetableId, Long slotId) {
        TimetableDto tt = store.findTimetable(timetableId)
                .orElseThrow(() -> new NoSuchElementException("Emploi du temps non trouvé : " + timetableId));
        if (tt.getSlots() != null) {
            tt.getSlots().removeIf(s -> Objects.equals(s.getId(), slotId));
        }
        store.getTimetableSlots().removeIf(s -> Objects.equals(s.getId(), slotId));
    }

    public List<TimetableSlotDto> getSlotsForDay(Long timetableId, DayOfWeek day) {
        return store.findTimetable(timetableId)
                .map(tt -> tt.getSlots() == null
                        ? Collections.<TimetableSlotDto>emptyList()
                        : tt.getSlots().stream()
                        .filter(s -> s.getDayOfWeek() == day)
                        .sorted(Comparator.comparing(TimetableSlotDto::getStartTime))
                        .collect(Collectors.toList()))
                .orElse(Collections.emptyList());
    }

    public TimetableDto closeAndCreateNew(Long timetableId, LocalDate closingDate) {
        TimetableDto old = store.findTimetable(timetableId)
                .orElseThrow(() -> new NoSuchElementException("Emploi du temps non trouvé : " + timetableId));

        old.setEndDate(closingDate);
        old.setStatus(IEnumTimetableStatus.Types.CLOSED);

        TimetableDto next = TimetableDto.builder()
                .id(store.timetableIdGen.getAndIncrement())
                .code(old.getCode() + "-next")
                .name(old.getName() + " (suite)")
                .schoolClass(old.getSchoolClass())
                .schoolClassName(old.getSchoolClassName())
                .startDate(closingDate.plusDays(1))
                .status(IEnumTimetableStatus.Types.ACTIVE)
                .slots(new ArrayList<>())
                .build();

        if (old.getSlots() != null) {
            for (TimetableSlotDto s : old.getSlots()) {
                TimetableSlotDto copy = TimetableSlotDto.builder()
                        .id(store.timetableSlotIdGen.getAndIncrement())
                        .timetable(next.getCode())
                        .title(s.getTitle())
                        .description(s.getDescription())
                        .owner(s.getOwner())
                        .location(s.getLocation())
                        .subject(s.getSubject())
                        .teacher(s.getTeacher())
                        .room(s.getRoom())
                        .dayOfWeek(s.getDayOfWeek())
                        .startTime(s.getStartTime())
                        .endTime(s.getEndTime())
                        .status(IEnumTimeSlotStatus.Types.SCHEDULED)
                        .build();
                next.getSlots().add(copy);
                store.getTimetableSlots().add(copy);
            }
        }
        store.getTimetables().add(next);
        return next;
    }

    private TimetableDto requireTimetable(Long id) {
        return store.findTimetable(id)
                .orElseThrow(() -> new NoSuchElementException("Emploi du temps non trouvé : " + id));
    }

    private TimetableDto requireTimetableByCode(String code) {
        return store.getTimetables().stream()
                .filter(timetable -> Objects.equals(timetable.getCode(), code))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Emploi du temps non trouvé : " + code));
    }

    private TimetableSlotDto requireSlot(TimetableDto timetable, Long slotId) {
        if (timetable.getSlots() == null) {
            throw new NoSuchElementException("Créneau non trouvé : " + slotId);
        }
        return timetable.getSlots().stream()
                .filter(slot -> Objects.equals(slot.getId(), slotId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Créneau non trouvé : " + slotId));
    }

    private TimetableReplacementRequestDto requirePendingRequest(Long requestId) {
        TimetableReplacementRequestDto request = replacementRequests.stream()
                .filter(item -> Objects.equals(item.getId(), requestId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Demande de remplacement non trouvée : " + requestId));
        if (request.getStatus() != IEnumTimetableReplacementStatus.Types.PENDING_APPROVAL) {
            throw new IllegalStateException("Only a pending replacement request can be reviewed.");
        }
        return request;
    }

    private void ensureReplaceable(TimetableDto timetable) {
        if (timetable.getStatus() != IEnumTimetableStatus.Types.ACTIVE) {
            throw new IllegalStateException("Only active timetables can be changed through replacement requests.");
        }
    }

    private TimeTablePlanRunDto copyPlanRun(TimeTablePlanRunDto run) {
        return TimeTablePlanRunDto.builder()
                .id(run.getId())
                .schoolYear(run.getSchoolYear())
                .clientRef(run.getClientRef())
                .planJobId(run.getPlanJobId())
                .status(run.getStatus())
                .resultStatus(run.getResultStatus())
                .message(run.getMessage())
                .generatedTimetableCount(run.getGeneratedTimetableCount())
                .appliedAt(run.getAppliedAt())
                .build();
    }

    private void completeMockSimulation(TimeTablePlanRunDto run) {
        SchoolYearDto year = store.schoolYears.stream()
                .filter(item -> Objects.equals(item.getCode(), run.getSchoolYear()))
                .findFirst().orElse(null);
        List<SchoolClassDto> classes = store.schoolClasses.stream()
                .filter(item -> item.getStatus() == IEnumClassStatus.Types.ACTIVE)
                .filter(item -> Objects.equals(item.getSchoolYear(), run.getSchoolYear()))
                .sorted(Comparator.comparing(SchoolClassDto::getCode, String.CASE_INSENSITIVE_ORDER))
                .toList();
        List<TimetableDto> templates = store.getTimetables().stream()
                .filter(timetable -> timetable.getStatus() == IEnumTimetableStatus.Types.ACTIVE
                        || timetable.getStatus() == IEnumTimetableStatus.Types.DRAFT)
                .filter(timetable -> timetable.getSlots() != null
                        && timetable.getSlots().stream().anyMatch(slot ->
                        slot.getStatus() == IEnumTimeSlotStatus.Types.SCHEDULED))
                .toList();
        if (year == null || year.getStartDate() == null || classes.isEmpty() || templates.isEmpty()) {
            run.setStatus("INFEASIBLE");
            run.setResultStatus("INFEASIBLE");
            run.setMessage("The mock has no active classes or sample timetable for this school year.");
            return;
        }

        for (int index = 0; index < classes.size(); index++) {
            SchoolClassDto schoolClass = classes.get(index);
            TimetableDto template = templates.stream()
                    .filter(timetable -> Objects.equals(timetable.getSchoolClass(), schoolClass.getCode()))
                    .findFirst()
                    .orElse(templates.get(index % templates.size()));
            String code = "TT-PLAN-" + run.getId() + "-" + schoolClass.getCode();
            TimetableDto draft = TimetableDto.builder()
                    .id(store.timetableIdGen.getAndIncrement())
                    .code(code)
                    .name("Simulation - " + schoolClass.getName() + " - " + year.getName())
                    .schoolClass(schoolClass.getCode())
                    .schoolClassName(schoolClass.getName())
                    .startDate(year.getStartDate())
                    .endDate(year.getEndDate())
                    .status(IEnumTimetableStatus.Types.DRAFT)
                    .slots(new ArrayList<>())
                    .build();
            for (TimetableSlotDto source : template.getSlots()) {
                if (source.getStatus() != IEnumTimeSlotStatus.Types.SCHEDULED) {
                    continue;
                }
                TimetableSlotDto slot = TimetableSlotDto.builder()
                        .id(store.timetableSlotIdGen.getAndIncrement())
                        .title(source.getTitle())
                        .description("Mock simulation sample")
                        .owner(source.getOwner())
                        .location(source.getLocation())
                        .dayOfWeek(source.getDayOfWeek())
                        .startTime(source.getStartTime())
                        .endTime(source.getEndTime())
                        .expectedHeadcount(source.getExpectedHeadcount())
                        .status(IEnumTimeSlotStatus.Types.SCHEDULED)
                        .timetable(code)
                        .weekPattern("DEFAULT")
                        .subject(source.getSubject())
                        .teacher(source.getTeacher())
                        .teachingRequirement(source.getTeachingRequirement())
                        .room(source.getRoom())
                        .build();
                draft.getSlots().add(slot);
                store.getTimetableSlots().add(slot);
            }
            store.getTimetables().add(draft);
        }
        run.setStatus("SUCCEEDED");
        run.setResultStatus("FEASIBLE");
        run.setGeneratedTimetableCount(classes.size());
        run.setAppliedAt(Instant.now());
        run.setMessage("Mock simulation created drafts from sample timetables; no solver was invoked.");
    }

    private List<TimetableSlotDto> scheduledSlots(TimetableDto timetable) {
        if (timetable.getSlots() == null) return Collections.emptyList();
        return timetable.getSlots().stream()
                .filter(Objects::nonNull)
                .filter(slot -> slot.getStatus() == IEnumTimeSlotStatus.Types.SCHEDULED)
                .collect(Collectors.toList());
    }

    private void addScheduleConflicts(TimetableDto timetable, TimetableSlotDto slot,
                                      String teacherCode, String roomCode,
                                      List<TimetableConflictDto> conflicts,
                                      boolean skipSameTimetable) {
        for (TimetableDto otherTimetable : store.getTimetables()) {
            boolean sameTimetable = timetable == otherTimetable
                    || (timetable.getCode() != null
                    && Objects.equals(timetable.getCode(), otherTimetable.getCode()));
            if (skipSameTimetable && sameTimetable) continue;
            if (!sameTimetable && (otherTimetable.getStatus() != IEnumTimetableStatus.Types.ACTIVE
                    && otherTimetable.getStatus() != IEnumTimetableStatus.Types.DRAFT
                    || !dateWindowsOverlap(timetable, otherTimetable))) {
                continue;
            }
            if (otherTimetable.getSlots() == null) continue;
            for (TimetableSlotDto other : otherTimetable.getSlots()) {
                if (other == null || Objects.equals(other.getId(), slot.getId())
                        || other.getStatus() != IEnumTimeSlotStatus.Types.SCHEDULED
                        || !overlaps(slot, other)) {
                    continue;
                }
                if (hasText(teacherCode) && sameCode(teacherCode, other.getTeacher())) {
                    conflicts.add(conflict("TEACHER_CONFLICT", timetable, slot.getId(), other.getId(),
                            "A teacher is assigned to overlapping sessions."));
                }
                if (hasText(roomCode) && sameCode(roomCode, other.getRoom())) {
                    conflicts.add(conflict("ROOM_CONFLICT", timetable, slot.getId(), other.getId(),
                            "A room is assigned to overlapping sessions."));
                }
                if (hasText(timetable.getSchoolClass())
                        && sameCode(timetable.getSchoolClass(), otherTimetable.getSchoolClass())) {
                    conflicts.add(conflict("CLASS_CONFLICT", timetable, slot.getId(), other.getId(),
                            "A class has overlapping sessions."));
                }
            }
        }
    }

    private TimetableConflictDto conflict(String type, TimetableDto timetable, Long slotId,
                                          Long conflictingSlotId, String description) {
        return TimetableConflictDto.builder()
                .type(type)
                .slotId(slotId)
                .conflictingSlotId(conflictingSlotId)
                .classCode(timetable.getSchoolClass())
                .conflictingTimetableCode(timetable.getCode())
                .description(description)
                .build();
    }

    private boolean overlaps(TimetableSlotDto first, TimetableSlotDto second) {
        return first.getDayOfWeek() != null && first.getDayOfWeek() == second.getDayOfWeek()
                && first.getStartTime() != null && first.getEndTime() != null
                && second.getStartTime() != null && second.getEndTime() != null
                && first.getStartTime().isBefore(second.getEndTime())
                && first.getEndTime().isAfter(second.getStartTime());
    }

    private boolean dateWindowsOverlap(TimetableDto first, TimetableDto second) {
        if (first.getStartDate() == null || second.getStartDate() == null) return true;
        LocalDate firstEnd = first.getEndDate() == null ? LocalDate.MAX : first.getEndDate();
        LocalDate secondEnd = second.getEndDate() == null ? LocalDate.MAX : second.getEndDate();
        return !first.getStartDate().isAfter(secondEnd) && !second.getStartDate().isAfter(firstEnd);
    }

    private boolean sameCode(String first, String second) {
        return first == null ? second == null : second != null && first.equalsIgnoreCase(second);
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private void review(TimetableReplacementRequestDto request, TimetableReplacementDecisionDto decision) {
        request.setReviewedBy("mock");
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewComment(decision == null ? null : decision.getComment());
    }
}
