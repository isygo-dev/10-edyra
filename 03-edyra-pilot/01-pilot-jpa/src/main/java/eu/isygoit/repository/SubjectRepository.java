package eu.isygoit.repository;

import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.model.Subject;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubjectRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Subject, Long> {

    List<Subject> findByTenantAndStatus(String tenant, IEnumSubjectStatus.Types status);
}