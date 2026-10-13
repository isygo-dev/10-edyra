package eu.isygoit.repository;

import eu.isygoit.model.Settings;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SettingsRepository extends JpaPagingAndSortingTenantAssignableRepository<Settings, Long> {

}