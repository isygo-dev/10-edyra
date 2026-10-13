package eu.isygoit.repository;

import eu.isygoit.model.Enrollment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EnrollmentRepository extends JpaPagingAndSortingTenantAssignableRepository<Enrollment, Long> {

}