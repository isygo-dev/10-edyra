package eu.isygoit.repository;

import eu.isygoit.model.StudentAttendance;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentAttendanceRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<StudentAttendance, Long> {
}
