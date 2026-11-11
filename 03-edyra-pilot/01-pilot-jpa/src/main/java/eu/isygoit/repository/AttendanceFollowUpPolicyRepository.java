package eu.isygoit.repository;

import eu.isygoit.enums.IEnumFollowUpPolicyState;
import eu.isygoit.model.AttendanceFollowUpPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceFollowUpPolicyRepository extends JpaRepository<AttendanceFollowUpPolicy, Long> {

    @Query("SELECT p FROM AttendanceFollowUpPolicy p WHERE lower(p.tenant) = lower(coalesce(:tenant, '')) " +
            "ORDER BY p.revision DESC")
    List<AttendanceFollowUpPolicy> findAllByTenantOrderByRevisionDesc(@Param("tenant") String tenant);

    @Query("SELECT p FROM AttendanceFollowUpPolicy p WHERE lower(p.tenant) = lower(coalesce(:tenant, '')) " +
            "AND p.state = :state ORDER BY p.revision DESC")
    List<AttendanceFollowUpPolicy> findByTenantAndStateOrderByRevisionDesc(
            @Param("tenant") String tenant,
            @Param("state") IEnumFollowUpPolicyState.Types state);

    @Query("SELECT MAX(p.revision) FROM AttendanceFollowUpPolicy p WHERE lower(p.tenant) = lower(coalesce(:tenant, ''))")
    Integer findMaxRevisionByTenant(@Param("tenant") String tenant);

    @Query("SELECT p FROM AttendanceFollowUpPolicy p WHERE p.id = :id AND lower(p.tenant) = lower(coalesce(:tenant, ''))")
    Optional<AttendanceFollowUpPolicy> findByTenantAndId(@Param("tenant") String tenant,
                                                         @Param("id") Long id);
}
