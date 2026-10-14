package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.dto.data.StudentLocationDto;
import eu.isygoit.model.Student;

import java.util.List;

/**
 * CRUD service for {@link Student}.
 * <p>
 * Mirrors {@link IInstitutionService} for consistency across the pilot domain.
 */
public interface IStudentService extends ICrudTenantServiceOperations<Long, Student> {

    /**
     * The address and, for known cities, the city centroid of every student of the tenant that has a city.
     */
    List<StudentLocationDto> findLocations(String tenant);
}
