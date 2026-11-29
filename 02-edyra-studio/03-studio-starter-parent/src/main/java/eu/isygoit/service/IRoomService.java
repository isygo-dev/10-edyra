package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Room;

public interface IRoomService extends ICrudTenantServiceOperations<Long, Room> {

    /**
     * Distinct, trimmed, case-insensitively sorted equipment values declared on the tenant's rooms.
     */
    java.util.List<String> findEquipment(String tenant);
}