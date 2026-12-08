package eu.isygoit.repository;

import eu.isygoit.model.StudentAttendanceCorrectionRequest;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentAttendanceCorrectionRequestRepository
        extends JpaPagingAndSortingTenantAssignableRepository<StudentAttendanceCorrectionRequest, Long> {

    Optional<StudentAttendanceCorrectionRequest>
    findByTenantIgnoreCaseAndClassCodeIgnoreCaseAndSlotIdAndAttendanceDateAndStudentCodeIgnoreCaseAndRequestState(
            String tenant, String classCode, Long slotId, java.time.LocalDate attendanceDate,
            String studentCode, String requestState);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<StudentAttendanceCorrectionRequest> findByTenantIgnoreCaseAndId(String tenant, Long id);

    List<StudentAttendanceCorrectionRequest>
    findByTenantIgnoreCaseAndRequestStateOrderByRequestedAtAsc(String tenant, String requestState);
}
