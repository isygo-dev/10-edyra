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

}