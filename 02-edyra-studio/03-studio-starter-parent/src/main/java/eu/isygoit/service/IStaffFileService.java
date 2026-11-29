package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IFileTenantServiceOperations;
import eu.isygoit.model.Staff;

/**
 * Single-file upload / retrieval service for {@link Staff}.
 * <p>
 * Mirrors {@link IInstitutionFileService} for consistency across the studio domain.
 */
public interface IStaffFileService extends IFileTenantServiceOperations<Long, Staff> {
}