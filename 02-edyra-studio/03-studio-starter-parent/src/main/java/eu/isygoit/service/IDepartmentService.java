package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Department;

/**
 * CRUD service for {@link Department}.
 * <p>Mirrors {@link IStudentService} for consistency across the studio domain.
 */
public interface IDepartmentService extends ICrudTenantServiceOperations<Long, Department> {
}