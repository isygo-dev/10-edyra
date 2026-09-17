package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Student;

/**
 * CRUD service for {@link Student}.
 * <p>
 * Mirrors {@link IInstitutionService} for consistency across the pilot domain.
 */
public interface IStudentService extends ICrudTenantServiceOperations<Long, Student> {
}