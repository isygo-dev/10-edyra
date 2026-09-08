package eu.isygoit.repository;

import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.model.Room;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Room, Long> {

    List<Room> findByTenantAndStatus(String tenant, IEnumRoomStatus.Types status);

    List<Room> findByTenantAndBuilding(String tenant, String building);
}