package eu.isygoit.repository;

import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.model.Student;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Student, Long> {

    Optional<Student> findByTenantAndEmail(String tenant, String email);

    List<Student> findByTenantAndStatus(String tenant, IEnumStudentStatus.Types status);

    @Query("SELECT s FROM Student s WHERE LOWER(s.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Student> searchByTenant(@Param("tenant") String tenant, @Param("search") String search, Pageable pageable);
}