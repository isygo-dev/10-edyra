package eu.isygoit.repository;

import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.model.*;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.List;

@Repository
public interface TimetableSlotRepository extends JpaPagingAndSortingTenantAssignableRepository<TimetableSlot, Long> {

    List<TimetableSlot> findByTimetableOrderByDayOfWeekAscStartTimeAsc(Timetable timetable);

    List<TimetableSlot> findByTenantAndTeacherAndDayOfWeekAndStatus(
            String tenant, Teacher teacher, DayOfWeek dayOfWeek, IEnumTimeSlotStatus.Types status);

    List<TimetableSlot> findByTenantAndRoomAndDayOfWeekAndStatus(
            String tenant, Room room, DayOfWeek dayOfWeek, IEnumTimeSlotStatus.Types status);

    @Query("SELECT s FROM TimetableSlot s WHERE s.timetable.tenant = :tenant AND s.timetable.schoolClass = :class AND s.status = :status")
    List<TimetableSlot> findActiveSlotsForClass(@Param("tenant") String tenant, @Param("class") SchoolClass schoolClass, @Param("status") IEnumTimeSlotStatus.Types status);

    @Modifying
    @Transactional
    void deleteByTimetableId(Long timetableId);
}