package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.TimeTable;

public interface ITimeTableService extends ICrudTenantServiceOperations<Long, TimeTable> {
}