package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.exception.BadRequestException;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Room;
import eu.isygoit.model.RoomAvailabilityPeriod;
import eu.isygoit.model.RoomSchoolYearClosedDate;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.RoomRepository;
import eu.isygoit.repository.SchoolSiteRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.service.IRoomService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = RoomRepository.class)
public class RoomService
        extends CodeAssignableTenantService<Long, Room, RoomRepository>
        implements IRoomService {

    @Autowired
    private SchoolSiteRepository siteRepository;

    @Autowired
    private SchoolYearRepository schoolYearRepository;

    @Override
    @Transactional(readOnly = true)
    public java.util.List<String> findEquipment(String tenant) {
        return repository().findDistinctEquipmentByTenant(tenant).stream()
                .filter(java.util.Objects::nonNull)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .collect(java.util.stream.Collectors.toCollection(
                        () -> new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER)))
                .stream().toList();
    }

    @Override
    @Transactional
    public Room create(String tenant, Room room) {
        validate(tenant, room);
        return super.create(tenant, room);
    }

    @Override
    @Transactional
    public Room update(String tenant, Room room) {
        validate(tenant, room);
        return super.update(tenant, room);
    }

    private void validate(String tenant, Room room) {
        if (room.getSite() != null) {
            String site = room.getSite().trim();
            if (site.isEmpty()) {
                room.setSite(null);
            } else {
                room.setSite(site);
                if (siteRepository.countByTenantAndCode(tenant, site) == 0) {
                    throw new BadRequestException("The selected school site is unavailable.");
                }
            }
        }
        List<RoomAvailabilityPeriod> periods = room.getAvailabilityPeriods();
        if (periods != null) {
            for (RoomAvailabilityPeriod period : periods) {
                if (period == null || period.getDayOfWeek() == null || period.getStartTime() == null
                        || period.getEndTime() == null || !period.getStartTime().isBefore(period.getEndTime())
                        || (period.getValidFrom() != null && period.getValidUntil() != null
                        && period.getValidFrom().isAfter(period.getValidUntil()))) {
                    throw new BadRequestException("Room availability periods must have valid days, times and dates.");
                }
                period.setSchoolYear(canonicalSchoolYear(tenant, period.getSchoolYear()));
            }
            for (int i = 0; i < periods.size(); i++) {
                RoomAvailabilityPeriod first = periods.get(i);
                for (int j = i + 1; j < periods.size(); j++) {
                    RoomAvailabilityPeriod second = periods.get(j);
                    boolean datesOverlap = first.getValidUntil() == null || second.getValidFrom() == null
                            || !first.getValidUntil().isBefore(second.getValidFrom());
                    datesOverlap &= second.getValidUntil() == null || first.getValidFrom() == null
                            || !second.getValidUntil().isBefore(first.getValidFrom());
                    if (sameSchoolYear(first.getSchoolYear(), second.getSchoolYear())
                            && first.getDayOfWeek() == second.getDayOfWeek() && datesOverlap
                            && first.getStartTime().isBefore(second.getEndTime())
                            && second.getStartTime().isBefore(first.getEndTime())) {
                        throw new BadRequestException("Room availability periods must not overlap.");
                    }
                }
            }
        }
        if (room.getSchoolYearClosedDates() != null) {
            for (RoomSchoolYearClosedDate closedDate : room.getSchoolYearClosedDates()) {
                if (closedDate == null || closedDate.getDate() == null) {
                    throw new BadRequestException("Room closure dates must include a valid date and school year.");
                }
                closedDate.setSchoolYear(canonicalSchoolYear(tenant, closedDate.getSchoolYear()));
            }
        }
    }

    private String canonicalSchoolYear(String tenant, String schoolYear) {
        if (schoolYear == null) {
            return null;
        }
        if (schoolYear.isBlank()) {
            throw new BadRequestException("Room availability and closures must reference a valid school year.");
        }
        return schoolYearRepository.findByTenantAndCode(tenant, schoolYear.trim())
                .map(eu.isygoit.model.SchoolYear::getCode)
                .orElseThrow(() -> new BadRequestException(
                        "Room availability and closures must reference a valid school year."));
    }

    private boolean sameSchoolYear(String first, String second) {
        return first == null ? second == null : second != null && first.equalsIgnoreCase(second);
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(Room.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("ROOM")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}