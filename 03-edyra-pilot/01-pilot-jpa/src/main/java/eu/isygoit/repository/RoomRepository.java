package eu.isygoit.repository;

import eu.isygoit.model.Room;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Room, Long> {

}