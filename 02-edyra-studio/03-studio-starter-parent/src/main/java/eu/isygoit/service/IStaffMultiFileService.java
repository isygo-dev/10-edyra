package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IMultiFileTenantServiceOperations;
import eu.isygoit.model.Staff;

/**
 * Multi-file upload / retrieval service for {@link Staff}.
 * <p>
 * Mirrors {@link IInstitutionMultiFileService} for consistency across the studio domain.
 */
public interface IStaffMultiFileService extends IMultiFileTenantServiceOperations<Long, Staff> {
}