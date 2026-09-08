package eu.isygoit.repository;

import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.model.Assignment;
import eu.isygoit.model.Enrollment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AssignmentRepository extends JpaPagingAndSortingTenantAssignableRepository<Assignment, Long> {

    List<Assignment> findByTenantAndEnrollmentOrderByAssignmentDateDesc(String tenant, Enrollment enrollment);

    List<Assignment> findByTenantAndEnrollmentAndEndDateIsNull(String tenant, Enrollment enrollment);

    List<Assignment> findByTenantAndStatus(String tenant, IEnumAssignmentStatus.Types status);

    List<Assignment> findByTenantAndEndDateBefore(String tenant, LocalDate date);
}