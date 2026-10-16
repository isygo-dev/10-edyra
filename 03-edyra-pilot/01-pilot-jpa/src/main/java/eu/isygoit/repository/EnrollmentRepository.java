package eu.isygoit.repository;

import eu.isygoit.model.Enrollment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EnrollmentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Enrollment, Long> {

}