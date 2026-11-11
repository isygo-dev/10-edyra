package eu.isygoit.repository;

import eu.isygoit.enums.IEnumGradingPolicyState;
import eu.isygoit.model.AcademicGradingPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicGradingPolicyRepository extends JpaRepository<AcademicGradingPolicy, Long> {

    @Query("select p from AcademicGradingPolicy p where lower(p.tenant) = lower(coalesce(:tenant, '')) order by p.revision desc")
    List<AcademicGradingPolicy> findAllByTenant(@Param("tenant") String tenant);

    @Query("select max(p.revision) from AcademicGradingPolicy p where lower(p.tenant) = lower(coalesce(:tenant, ''))")
    Integer findMaxRevisionByTenant(@Param("tenant") String tenant);

    @Query("select p from AcademicGradingPolicy p where p.id = :id and lower(p.tenant) = lower(coalesce(:tenant, ''))")
    Optional<AcademicGradingPolicy> findByTenantAndId(@Param("tenant") String tenant, @Param("id") Long id);

    @Query("select count(p) from AcademicGradingPolicy p where lower(p.tenant) = lower(coalesce(:tenant, '')) and p.state = :state")
    long countByTenantAndState(@Param("tenant") String tenant,
                               @Param("state") IEnumGradingPolicyState.Types state);

    @Query("select p from AcademicGradingPolicy p where lower(p.tenant) = lower(coalesce(:tenant, '')) " +
            "and p.state = :state order by p.revision desc")
    List<AcademicGradingPolicy> findByTenantAndState(@Param("tenant") String tenant,
                                                     @Param("state") IEnumGradingPolicyState.Types state);
}
