package eu.isygoit.repository;

import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.model.Enrollment;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.Student;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaPagingAndSortingTenantAssignableRepository<Enrollment, Long> {

    Optional<Enrollment> findByTenantAndStudentAndSchoolYear(String tenant, Student student, SchoolYear schoolYear);

    List<Enrollment> findByTenantAndStudent(String tenant, Student student);

    List<Enrollment> findByTenantAndSchoolYear(String tenant, SchoolYear schoolYear);

    List<Enrollment> findByTenantAndStatus(String tenant, IEnumEnrollmentStatus.Types status);
}