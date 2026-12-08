package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Staff;

/**
 * CRUD service for {@link Staff}.
 * <p>
 * Mirrors {@link IInstitutionService} for consistency across the studio domain.
 */
public interface IStaffService extends ICrudTenantServiceOperations<Long, Staff> {
}