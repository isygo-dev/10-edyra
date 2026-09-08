package eu.isygoit.repository;

import eu.isygoit.model.SchoolLevel;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SchoolLevelRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolLevel, Long> {

    List<SchoolLevel> findByTenantAndActiveTrue(String tenant);
}