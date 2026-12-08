package eu.isygoit.repository;

import eu.isygoit.model.StudentAttendanceChangeHistory;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StudentAttendanceChangeHistoryRepository
        extends JpaPagingAndSortingTenantAssignableRepository<StudentAttendanceChangeHistory, Long> {

    List<StudentAttendanceChangeHistory>
    findByTenantIgnoreCaseAndClassCodeIgnoreCaseAndSlotIdAndAttendanceDateOrderByChangedAtDesc(
            String tenant, String classCode, Long slotId, LocalDate attendanceDate);
}
