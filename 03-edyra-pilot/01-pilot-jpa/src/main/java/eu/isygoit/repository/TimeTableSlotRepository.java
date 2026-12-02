package eu.isygoit.repository;

import eu.isygoit.model.TimeTableSlot;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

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

    /**
     * Only the SCHEDULED slots (the only ones every validation consumer looks at), so cancelled/replaced history is not
     * loaded and scanned on each validation.
     */
    @Query("SELECT DISTINCT slot FROM TimeTableSlot slot JOIN FETCH slot.timeTableRef tt "
            + "WHERE lower(tt.tenant) = lower(coalesce(:tenant, '')) AND slot.status = :status")
    List<TimeTableSlot> findAllWithTimetableByTenantAndStatus(@Param("tenant") String tenant,
                                                              @Param("status") eu.isygoit.enums.IEnumTimeSlotStatus.Types status);

    interface DepartmentWorkloadView {
        String getDepartment();

        Double getAvgHours();
    }
}