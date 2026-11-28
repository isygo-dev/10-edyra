package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.CanteenMenu;

import java.time.LocalDate;
import java.util.List;

public interface ICanteenMenuService extends ICrudTenantServiceOperations<Long, CanteenMenu> {

    List<CanteenMenu> findByWeek(LocalDate date);
}
