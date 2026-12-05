package eu.isygoit.repository;

import eu.isygoit.model.TimeTableSlot;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TimeTableSlotRepository extends JpaPagingAndSortingRepository<TimeTableSlot, Long> {

    @Query("SELECT s.department as department, AVG(EXTRACT(HOUR FROM slot.endTime) - EXTRACT(HOUR FROM slot.startTime)) as avgHours " +
            "FROM TimeTableSlot slot JOIN slot.timeTableRef tt JOIN slot.teacherRef t JOIN t.staffRef s " +
            "WHERE lower(tt.tenant) = lower(coalesce(:tenant, '')) " +
            "GROUP BY s.department")
    List<DepartmentWorkloadView> findWorkloadByDepartment(@Param("tenant") String tenant);

    @Query("SELECT DISTINCT slot FROM TimeTableSlot slot JOIN FETCH slot.timeTableRef tt " +
            "WHERE lower(tt.tenant) = lower(coalesce(:tenant, ''))")
    List<TimeTableSlot> findAllWithTimetableByTenant(@Param("tenant") String tenant);

    @Query("SELECT DISTINCT slot FROM TimeTableSlot slot JOIN FETCH slot.timeTableRef tt "
            + "LEFT JOIN FETCH slot.subjectRef "
            + "WHERE lower(tt.tenant) = lower(coalesce(:tenant, '')) AND slot.id IN :slotIds")
    List<TimeTableSlot> findWithSubjectsByTenantAndIds(@Param("tenant") String tenant,
                                                       @Param("slotIds") List<Long> slotIds);

    /**
     * Only the SCHEDULED slots (the only ones every validation consumer looks at), so cancelled/replaced history is not
     * loaded and scanned on each validation.
     */
    @Query("SELECT DISTINCT slot FROM TimeTableSlot slot JOIN FETCH slot.timeTableRef tt "
            + "WHERE lower(tt.tenant) = lower(coalesce(:tenant, '')) AND slot.status = :status")
    List<TimeTableSlot> findAllWithTimetableByTenantAndStatus(@Param("tenant") String tenant,
                                                              @Param("status") eu.isygoit.enums.IEnumTimeSlotStatus.Types status);

    /**
     * All SCHEDULED slots of a teacher in the PUBLISHED (ACTIVE) timetables, with what a teacher agenda displays
     * (class, subject, room) fetched. Bounded by the teacher's own weekly load.
     */
    @Query("SELECT DISTINCT slot FROM TimeTableSlot slot JOIN FETCH slot.timeTableRef tt "
            + "LEFT JOIN FETCH tt.schoolClassRef LEFT JOIN FETCH slot.subjectRef LEFT JOIN FETCH slot.roomRef "
            + "WHERE lower(tt.tenant) = lower(coalesce(:tenant, '')) AND lower(slot.teacher) = lower(coalesce(:teacher, '')) "
            + "AND tt.status = :timetableStatus AND slot.status = :slotStatus")
    List<TimeTableSlot> findForTeacher(@Param("tenant") String tenant,
                                       @Param("teacher") String teacher,
                                       @Param("timetableStatus") eu.isygoit.enums.IEnumTimetableStatus.Types timetableStatus,
                                       @Param("slotStatus") eu.isygoit.enums.IEnumTimeSlotStatus.Types slotStatus);

    @Query("SELECT DISTINCT slot FROM TimeTableSlot slot JOIN FETCH slot.timeTableRef tt "
            + "LEFT JOIN FETCH tt.schoolClassRef LEFT JOIN FETCH slot.subjectRef LEFT JOIN FETCH slot.roomRef "
            + "WHERE lower(tt.tenant) = lower(coalesce(:tenant, '')) "
            + "AND lower(tt.code) = lower(coalesce(:timetableCode, '')) AND slot.id = :slotId "
            + "AND tt.status = :timetableStatus AND slot.status = :slotStatus")
    Optional<TimeTableSlot> findForCover(@Param("tenant") String tenant,
                                         @Param("timetableCode") String timetableCode,
                                         @Param("slotId") Long slotId,
                                         @Param("timetableStatus")
                                         eu.isygoit.enums.IEnumTimetableStatus.Types timetableStatus,
                                         @Param("slotStatus")
                                         eu.isygoit.enums.IEnumTimeSlotStatus.Types slotStatus);

    interface DepartmentWorkloadView {
        String getDepartment();

        Double getAvgHours();
    }
}