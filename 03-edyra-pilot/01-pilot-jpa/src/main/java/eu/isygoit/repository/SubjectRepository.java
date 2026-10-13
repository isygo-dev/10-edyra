package eu.isygoit.repository;

import eu.isygoit.model.Subject;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubjectRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Subject, Long> {

}