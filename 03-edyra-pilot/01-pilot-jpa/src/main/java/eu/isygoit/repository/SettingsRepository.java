package eu.isygoit.repository;

import eu.isygoit.model.Settings;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface SettingsRepository extends JpaPagingAndSortingTenantAssignableRepository<Settings, Long> {

    Optional<Settings> findByTenant(String tenant);

    @Modifying
    @Transactional
    void deleteByTenant(@Param("tenant") String tenant);
}