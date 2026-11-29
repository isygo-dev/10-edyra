package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Staff;

import java.util.List;

/**
 * CRUD service for {@link Staff}.
 * <p>
 * Mirrors {@link IInstitutionService} for consistency across the studio domain.
 */
public interface IStaffService extends ICrudTenantServiceOperations<Long, Staff> {

    List<Staff> findAllTeacherList(String tenant, boolean notLinked);
}