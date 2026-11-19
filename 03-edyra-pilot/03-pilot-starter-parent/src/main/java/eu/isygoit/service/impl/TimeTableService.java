package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumTimetableChangeType;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.TimeTableRepository;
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

import java.util.List;
import java.util.Objects;
import java.util.Optional;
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
        return super.create(tenant, timetable);
    }

    @Override
    @Transactional
    public List<TimeTable> createBatch(String tenant, List<TimeTable> timetables) {
        return timetables.stream().map(timetable -> create(tenant, timetable)).toList();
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

        TimeTable updated = super.update(tenant, timetable);
        if (oldStatus == IEnumTimetableStatus.Types.DRAFT && newStatus == IEnumTimetableStatus.Types.ACTIVE) {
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