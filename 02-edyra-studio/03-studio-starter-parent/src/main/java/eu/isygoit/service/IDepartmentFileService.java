package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IFileTenantServiceOperations;
import eu.isygoit.model.Department;

/**
 * Single-file upload / retrieval service for {@link Department}.
 * <p>Mirrors {@link IStudentFileService} for consistency across the studio domain.
 */
public interface IDepartmentFileService extends IFileTenantServiceOperations<Long, Department> {
}