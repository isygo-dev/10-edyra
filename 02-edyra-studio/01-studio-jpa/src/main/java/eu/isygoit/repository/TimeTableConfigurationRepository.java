package eu.isygoit.repository;

import eu.isygoit.model.TimeTableConfiguration;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TimeTableConfigurationRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<TimeTableConfiguration, Long> {

    @Query("select c from TimeTableConfiguration c " +
            "where lower(c.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(c.schoolYear) = lower(coalesce(:schoolYear, '')) " +
            "and c.site is null")
    Optional<TimeTableConfiguration> findSchoolWideByScope(@Param("tenant") String tenant,
                                                           @Param("schoolYear") String schoolYear);

    @Query("select c from TimeTableConfiguration c " +
            "where lower(c.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(c.schoolYear) = lower(coalesce(:schoolYear, '')) " +
            "and lower(c.site) = lower(:site)")
    Optional<TimeTableConfiguration> findSiteByScope(@Param("tenant") String tenant,
                                                     @Param("schoolYear") String schoolYear,
                                                     @Param("site") String site);

    @Query("select c from TimeTableConfiguration c " +
            "where lower(c.tenant) = lower(coalesce(:tenant, '')) and c.id = :id")
    Optional<TimeTableConfiguration> findByTenantAndId(@Param("tenant") String tenant,
                                                       @Param("id") Long id);
}