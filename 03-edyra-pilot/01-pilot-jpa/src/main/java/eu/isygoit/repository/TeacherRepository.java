package eu.isygoit.repository;

import eu.isygoit.model.Teacher;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeacherRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Teacher, Long> {

}