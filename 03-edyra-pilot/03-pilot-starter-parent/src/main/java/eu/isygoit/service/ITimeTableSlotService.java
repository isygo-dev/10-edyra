package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.TimeTableSlot;

public interface ITimeTableSlotService extends ICrudTenantServiceOperations<Long, TimeTableSlot> {
}