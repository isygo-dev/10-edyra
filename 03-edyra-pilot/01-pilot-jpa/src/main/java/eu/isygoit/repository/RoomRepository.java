package eu.isygoit.repository;

import eu.isygoit.model.Room;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Room, Long> {

    @Query("SELECT DISTINCT e FROM Room r JOIN r.equipment e WHERE lower(r.tenant) = lower(coalesce(:tenant, ''))")
    List<String> findDistinctEquipmentByTenant(@Param("tenant") String tenant);

    @Query("SELECT COUNT(r) FROM Room r WHERE lower(r.tenant) = lower(coalesce(:tenant, ''))")
    long countByTenant(@Param("tenant") String tenant);

    @Query("SELECT COUNT(r) FROM Room r WHERE lower(r.tenant) = lower(coalesce(:tenant, '')) AND r.status = :status")
    long countByTenantAndStatus(@Param("tenant") String tenant, @Param("status") eu.isygoit.enums.IEnumRoomStatus.Types status);

    @Query("SELECT r FROM Room r LEFT JOIN FETCH r.siteRef WHERE lower(r.tenant) = lower(coalesce(:tenant, ''))")
    List<Room> findScheduleCandidatesByTenant(@Param("tenant") String tenant);

    @Query("SELECT r FROM Room r WHERE lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "AND lower(r.code) = lower(coalesce(:code, ''))")
    Optional<Room> findByTenantAndCode(@Param("tenant") String tenant, @Param("code") String code);

    @Query("SELECT COUNT(r) FROM Room r WHERE lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "AND lower(r.site) = lower(coalesce(:site, ''))")
    long countByTenantAndSite(@Param("tenant") String tenant, @Param("site") String site);
}