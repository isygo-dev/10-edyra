package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IMultiFileTenantServiceOperations;
import eu.isygoit.model.Department;

/**
 * Multi-file upload / retrieval service for {@link Department}.
 * <p>Mirrors {@link IStudentMultiFileService} for consistency across the studio domain.
 */
public interface IDepartmentMultiFileService extends IMultiFileTenantServiceOperations<Long, Department> {
}