package eu.isygoit.repository;

import eu.isygoit.model.Room;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Room, Long> {

    @Query("SELECT COUNT(r) FROM Room r WHERE lower(r.tenant) = lower(:tenant)")
    long countByTenant(@Param("tenant") String tenant);
}