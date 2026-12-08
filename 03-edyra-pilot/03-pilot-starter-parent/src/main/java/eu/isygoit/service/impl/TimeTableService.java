package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.dto.data.TimetablePublicationDto;
import eu.isygoit.enums.IEnumTimetableChangeType;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.enums.TimetableSlotSource;
import eu.isygoit.model.*;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.repository.TimeTableRepository;
import eu.isygoit.repository.TimetablePublicationRecordRepository;
import eu.isygoit.service.ITimeTableService;
import eu.isygoit.service.TimetablePlanningService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = TimeTableRepository.class)
public class TimeTableService
        extends CodeAssignableTenantService<Long, TimeTable, TimeTableRepository>
        implements ITimeTableService {

    @Autowired
    private TimetablePlanningService planningService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private TimetablePublicationRecordRepository publicationRepository;

    @Autowired
    private SchoolClassRepository schoolClassRepository;

    @Autowired
    private TimeTableRepository timeTableRepository;

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(TimeTable.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("TT")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }

    @Override
    @Transactional
    public TimeTable create(String tenant, TimeTable timetable) {
        if (timetable.getStatus() == null) {
            timetable.setStatus(IEnumTimetableStatus.Types.DRAFT);
        }
        if (timetable.getStatus() != IEnumTimetableStatus.Types.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A timetable must be created as a draft before it can be published.");
        }
        assignCodeIfEmpty(timetable);
        synchronizeSlotTimetableCodes(timetable.getSlots(), timetable.getCode());
        archiveSupersededDrafts(tenant, timetable);
        return super.create(tenant, timetable);
    }

    @Transactional
    public TimeTable replacePlanDraft(String tenant, TimeTable existing, TimeTable replacement) {
        if (existing == null || replacement == null || existing.getId() == null
                || existing.getStatus() != IEnumTimetableStatus.Types.DRAFT
                || !Objects.equals(existing.getTenant(), tenant)
                || !Objects.equals(existing.getPlanningRunId(), replacement.getPlanningRunId())
                || !Objects.equals(existing.getSchoolClass(), replacement.getSchoolClass())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only the matching draft timetable from this planning run can be replaced.");
        }
        existing.setName(replacement.getName());
        existing.setSchoolClass(replacement.getSchoolClass());
        existing.setPlanningRunId(replacement.getPlanningRunId());
        existing.setScenarioId(replacement.getScenarioId());
        existing.setStartDate(replacement.getStartDate());
        existing.setEndDate(replacement.getEndDate());
        existing.setQualityJson(replacement.getQualityJson());
        if (existing.getSlots() == null) {
            existing.setSlots(new ArrayList<>());
        } else {
            existing.getSlots().clear();
        }
        synchronizeSlotTimetableCodes(replacement.getSlots(), existing.getCode());
        existing.getSlots().addAll(replacement.getSlots());
        return timeTableRepository.save(existing);
    }

    private void synchronizeSlotTimetableCodes(List<TimeTableSlot> slots, String timetableCode) {
        if (slots == null || slots.isEmpty()) {
            return;
        }
        if (timetableCode == null || timetableCode.isBlank()) {
            throw new IllegalStateException("Cannot persist timetable slots without a timetable code.");
        }
        slots.forEach(slot -> slot.setTimetable(timetableCode));
    }

    private void archiveSupersededDrafts(String tenant, TimeTable timetable) {
        if (timetable.getSchoolClass() == null || timetable.getSchoolClass().isBlank()) {
            return;
        }
        List<TimeTable> superseded = timeTableRepository.findSupersedableDrafts(tenant, timetable.getSchoolClass(),
                timetable.getStartDate(), timetable.getEndDate());
        if (superseded == null || superseded.isEmpty()) {
            return;
        }
        superseded.forEach(old -> old.setStatus(IEnumTimetableStatus.Types.ARCHIVED));
        timeTableRepository.saveAll(superseded);
        log.info("Archived {} superseded draft timetable(s) tenant={} class={}", superseded.size(), tenant,
                timetable.getSchoolClass());
    }

    @Override
    @Transactional
    public List<TimeTable> createBatch(String tenant, List<TimeTable> timetables) {
        timetables.forEach(timetable -> {
            if (timetable.getStatus() == null) {
                timetable.setStatus(IEnumTimetableStatus.Types.DRAFT);
            }
            assignCodeIfEmpty(timetable);
            synchronizeSlotTimetableCodes(timetable.getSlots(), timetable.getCode());
            archiveSupersededDrafts(tenant, timetable);
        });
        return super.createBatch(tenant, timetables);
    }

    @Override
    @Transactional
    public TimeTable update(String tenant, TimeTable timetable) {
        TimeTable original = findById(tenant, timetable.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Timetable not found."));
        IEnumTimetableStatus.Types oldStatus = original.getStatus();
        IEnumTimetableStatus.Types newStatus = timetable.getStatus();

        if (oldStatus == IEnumTimetableStatus.Types.DRAFT
                && newStatus == IEnumTimetableStatus.Types.ACTIVE) {
            var validation = planningService.validate(tenant, timetable);
            if (!validation.isValid()) {
                String reasons = validation.getConflicts().stream()
                        .map(conflict -> conflict.getDescription())
                        .filter(Objects::nonNull)
                        .distinct()
                        .collect(Collectors.joining("; "));
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Timetable publication blocked by conflicts: " + reasons);
            }
        } else if (oldStatus == IEnumTimetableStatus.Types.ACTIVE
                && newStatus == IEnumTimetableStatus.Types.CLOSED) {
            if (hasSlotChanges(original.getSlots(), timetable.getSlots())
                    || hasTimetableIdentityChanges(original, timetable)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "A published timetable can only be closed without changing its schedule.");
            }
        } else if (oldStatus == IEnumTimetableStatus.Types.CLOSED
                || oldStatus == IEnumTimetableStatus.Types.ARCHIVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Closed or archived timetables are read-only.");
        } else if (oldStatus != newStatus) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Invalid timetable status transition: " + oldStatus + " -> " + newStatus);
        } else if (oldStatus == IEnumTimetableStatus.Types.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Published timetables are read-only; use the replacement approval workflow.");
        }

        prepareDraftSlots(original, timetable);
        synchronizeSlotTimetableCodes(timetable.getSlots(), original.getCode());
        TimeTable updated = super.update(tenant, timetable);
        if (oldStatus == IEnumTimetableStatus.Types.DRAFT && newStatus == IEnumTimetableStatus.Types.ACTIVE) {
            savePublicationRecord(tenant, updated);
            planningService.recordLifecycleChange(tenant, updated, IEnumTimetableChangeType.Types.PUBLISHED,
                    actor());
            eventPublisher.publishEvent(new TimetablePublishedEvent(tenant, updated.getCode()));
        } else if (oldStatus == IEnumTimetableStatus.Types.ACTIVE
                && newStatus == IEnumTimetableStatus.Types.CLOSED) {
            planningService.recordLifecycleChange(tenant, updated, IEnumTimetableChangeType.Types.CLOSED,
                    actor());
        }
        return updated;
    }

    private void prepareDraftSlots(TimeTable original, TimeTable updated) {
        Map<Long, TimeTableSlot> originalById = (original.getSlots() == null ? List.<TimeTableSlot>of()
                : original.getSlots()).stream()
                .filter(slot -> slot.getId() != null)
                .collect(Collectors.toMap(TimeTableSlot::getId, slot -> slot));
        Instant now = Instant.now();
        String actor = actor();
        for (TimeTableSlot slot : updated.getSlots() == null ? List.<TimeTableSlot>of() : updated.getSlots()) {
            TimeTableSlot previous = slot.getId() == null ? null : originalById.get(slot.getId());
            if (previous == null) {
                slot.setSource(TimetableSlotSource.MANUAL);
                slot.setPlanTaskId(null);
                if (slot.isLocked()) {
                    slot.setLockedAt(now);
                    slot.setLockedBy(actor);
                }
                continue;
            }

            boolean scheduleChanged = !sameSlot(previous, slot);
            slot.setPlanTaskId(previous.getPlanTaskId());
            slot.setSource(scheduleChanged ? TimetableSlotSource.MANUAL : previous.getSource());
            if (slot.isLocked()) {
                if (!previous.isLocked() || previous.getLockedAt() == null) {
                    slot.setLockedAt(now);
                    slot.setLockedBy(actor);
                } else {
                    slot.setLockedAt(previous.getLockedAt());
                    slot.setLockedBy(previous.getLockedBy());
                }
            } else {
                slot.setLockedAt(null);
                slot.setLockedBy(null);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<TimetablePublicationDto> publicationHistory(String tenant, Long timetableId) {
        TimeTable timetable = findById(tenant, timetableId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Timetable not found."));
        if (timetable.getSchoolClass() == null || timetable.getSchoolClass().isBlank()) {
            return List.of();
        }
        String schoolYear = schoolClassRepository.findByTenantAndCode(tenant, timetable.getSchoolClass())
                .map(SchoolClass::getSchoolYear)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "The school class for this timetable no longer exists."));
        return publicationRepository.findByTenantAndSchoolYearAndSchoolClassOrderByPublishedAtDescIdDesc(
                        tenant, schoolYear, timetable.getSchoolClass())
                .stream()
                .map(this::toPublicationDto)
                .toList();
    }

    private void savePublicationRecord(String tenant, TimeTable timetable) {
        if (timetable.getSchoolClass() == null || timetable.getSchoolClass().isBlank()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A published timetable must be associated with a school class.");
        }

        String schoolYear = schoolClassRepository.findByTenantAndCode(tenant, timetable.getSchoolClass())
                .map(SchoolClass::getSchoolYear)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "The school class for this timetable could not be resolved."));
        if (schoolYear == null || schoolYear.isBlank()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The school class for this timetable has no school year.");
        }
        TimetablePublicationRecord previous = publicationRepository
                .findFirstByTenantAndSchoolYearAndSchoolClassOrderByPublishedAtDescIdDesc(
                        tenant, schoolYear, timetable.getSchoolClass())
                .orElse(null);
        Map<String, Object> snapshot = publicationSnapshot(timetable, schoolYear);
        TimetablePublicationRecord record = TimetablePublicationRecord.builder()
                .tenant(tenant)
                .timetableId(timetable.getId())
                .timetableCode(timetable.getCode())
                .schoolClass(timetable.getSchoolClass())
                .schoolYear(schoolYear)
                .planRunId(timetable.getPlanningRunId())
                .scenarioId(timetable.getScenarioId())
                .previousPublicationId(previous == null ? null : previous.getId())
                .publishedAt(Instant.now())
                .publishedBy(actor())
                .snapshotJson(snapshot)
                .diffJson(publicationDiff(previous == null ? null : previous.getSnapshotJson(), snapshot))
                .build();
        publicationRepository.save(record);
    }

    private Map<String, Object> publicationSnapshot(TimeTable timetable, String schoolYear) {
        List<TimeTableSlot> slots = timetable.getSlots() == null
                ? List.of()
                : timetable.getSlots().stream()
                .sorted(Comparator.comparingInt((TimeTableSlot slot) -> slot.getDayOfWeek().getValue())
                        .thenComparing(TimeTableSlot::getStartTime))
                .toList();
        Map<String, Integer> occurrences = new TreeMap<>();
        List<Map<String, Object>> assignments = new ArrayList<>(slots.size());
        for (TimeTableSlot slot : slots) {
            String identity = slot.getTeachingRequirement() != null && !slot.getTeachingRequirement().isBlank()
                    ? "requirement:" + slot.getTeachingRequirement().trim().toLowerCase(Locale.ROOT)
                    : slot.getSubject() != null && !slot.getSubject().isBlank()
                    ? "subject:" + slot.getSubject().trim().toLowerCase(Locale.ROOT)
                    : "slot:" + Objects.toString(slot.getId(), Integer.toString(assignments.size()));
            int occurrence = occurrences.merge(identity, 1, Integer::sum);
            Map<String, Object> assignment = new LinkedHashMap<>();
            assignment.put("key", identity + "#" + occurrence);
            assignment.put("requirement", slot.getTeachingRequirement());
            assignment.put("subject", slot.getSubject());
            assignment.put("day", slot.getDayOfWeek().name());
            assignment.put("weekPattern", slot.getWeekPattern());
            assignment.put("start", slot.getStartTime().toString());
            assignment.put("end", slot.getEndTime().toString());
            assignment.put("teacher", slot.getTeacher());
            assignment.put("room", slot.getRoom());
            assignments.add(assignment);
        }

        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("timetableId", timetable.getId());
        snapshot.put("timetableCode", timetable.getCode());
        snapshot.put("schoolClass", timetable.getSchoolClass());
        snapshot.put("schoolYear", schoolYear);
        snapshot.put("scenarioId", timetable.getScenarioId());
        snapshot.put("planRunId", timetable.getPlanningRunId());
        snapshot.put("assignments", assignments);
        return snapshot;
    }

    private Map<String, Object> publicationDiff(Map<String, Object> previous, Map<String, Object> current) {
        Map<String, Map<String, Object>> oldAssignments = assignmentsByKey(previous);
        Map<String, Map<String, Object>> newAssignments = assignmentsByKey(current);
        List<Map<String, Object>> added = new ArrayList<>();
        List<Map<String, Object>> removed = new ArrayList<>();
        List<Map<String, Object>> changed = new ArrayList<>();

        for (Map.Entry<String, Map<String, Object>> entry : newAssignments.entrySet()) {
            Map<String, Object> oldAssignment = oldAssignments.get(entry.getKey());
            if (oldAssignment == null) {
                added.add(entry.getValue());
            } else if (!Objects.equals(oldAssignment, entry.getValue())) {
                Map<String, Object> change = new LinkedHashMap<>();
                change.put("key", entry.getKey());
                change.put("before", oldAssignment);
                change.put("after", entry.getValue());
                changed.add(change);
            }
        }
        for (Map.Entry<String, Map<String, Object>> entry : oldAssignments.entrySet()) {
            if (!newAssignments.containsKey(entry.getKey())) {
                removed.add(entry.getValue());
            }
        }

        Map<String, Object> diff = new LinkedHashMap<>();
        diff.put("added", added);
        diff.put("removed", removed);
        diff.put("changed", changed);
        diff.put("addedCount", added.size());
        diff.put("removedCount", removed.size());
        diff.put("changedCount", changed.size());
        return diff;
    }

    private Map<String, Map<String, Object>> assignmentsByKey(Map<String, Object> snapshot) {
        Map<String, Map<String, Object>> assignments = new TreeMap<>();
        if (snapshot == null || !(snapshot.get("assignments") instanceof List<?> entries)) {
            return assignments;
        }
        for (Object entry : entries) {
            if (entry instanceof Map<?, ?> values && values.get("key") instanceof String key) {
                Map<String, Object> assignment = new LinkedHashMap<>();
                values.forEach((field, value) -> assignment.put(String.valueOf(field), value));
                assignments.put(key, assignment);
            }
        }
        return assignments;
    }

    private TimetablePublicationDto toPublicationDto(TimetablePublicationRecord record) {
        return new TimetablePublicationDto(
                record.getId(),
                record.getTimetableId(),
                record.getTimetableCode(),
                record.getSchoolClass(),
                record.getSchoolYear(),
                record.getPlanRunId(),
                record.getScenarioId(),
                record.getPreviousPublicationId(),
                record.getPublishedAt(),
                record.getPublishedBy(),
                record.getSnapshotJson(),
                record.getDiffJson());
    }

    @Override
    @Transactional
    public List<TimeTable> updateBatch(String tenant, List<TimeTable> timetables) {
        return timetables.stream().map(timetable -> update(tenant, timetable)).toList();
    }

    private boolean hasSlotChanges(List<TimeTableSlot> original, List<TimeTableSlot> updated) {
        List<TimeTableSlot> originalSlots = original == null ? List.of() : original;
        List<TimeTableSlot> updatedSlots = updated == null ? List.of() : updated;
        if (originalSlots.size() != updatedSlots.size()) {
            return true;
        }
        for (TimeTableSlot originalSlot : originalSlots) {
            Optional<TimeTableSlot> changed = updatedSlots.stream()
                    .filter(slot -> Objects.equals(slot.getId(), originalSlot.getId()))
                    .findFirst();
            if (changed.isEmpty() || !sameSlot(originalSlot, changed.get())) {
                return true;
            }
        }
        return false;
    }

    private boolean sameSlot(TimeTableSlot first, TimeTableSlot second) {
        return first.getDayOfWeek() == second.getDayOfWeek()
                && Objects.equals(first.getStartTime(), second.getStartTime())
                && Objects.equals(first.getEndTime(), second.getEndTime())
                && Objects.equals(first.getStatus(), second.getStatus())
                && sameCode(first.getSubject(), second.getSubject())
                && sameCode(first.getTeacher(), second.getTeacher())
                && sameCode(first.getRoom(), second.getRoom())
                && Objects.equals(first.getTitle(), second.getTitle())
                && Objects.equals(first.getLocation(), second.getLocation())
                && Objects.equals(first.getOwner(), second.getOwner())
                && Objects.equals(first.getDescription(), second.getDescription());
    }

    private boolean hasTimetableIdentityChanges(TimeTable original, TimeTable updated) {
        return !Objects.equals(original.getName(), updated.getName())
                || !sameCode(original.getSchoolClass(), updated.getSchoolClass())
                || !Objects.equals(original.getStartDate(), updated.getStartDate());
    }

    private boolean sameCode(String first, String second) {
        return first == null ? second == null : second != null && first.equalsIgnoreCase(second);
    }

    private String actor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? "unknown" : authentication.getName();
    }
}