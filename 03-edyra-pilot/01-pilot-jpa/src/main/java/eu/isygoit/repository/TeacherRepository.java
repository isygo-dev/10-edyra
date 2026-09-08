package eu.isygoit.repository;

import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.model.Teacher;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Teacher, Long> {

    Optional<Teacher> findByTenantAndEmail(String tenant, String email);

    List<Teacher> findByTenantAndStatus(String tenant, IEnumTeacherStatus.Types status);
}