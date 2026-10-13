package eu.isygoit.repository;

import eu.isygoit.model.Student;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Student, Long> {

}