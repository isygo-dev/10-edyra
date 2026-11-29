package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.dto.data.AddressMapDto;
import eu.isygoit.model.Student;

import java.util.List;

/**
 * CRUD service for {@link Student}.
 * <p>
 * Mirrors {@link IInstitutionService} for consistency across the studio domain.
 */
public interface IStudentService extends ICrudTenantServiceOperations<Long, Student> {

    /**
     * The address and, for known cities, the city centroid of every student of the tenant that has a city.
     */
    List<AddressMapDto> findLocations(String tenant);

    /**
     * Active students of the given classes (business codes), ordered by last name then first name, one entry per
     * student and class; blank codes are ignored.
     */
    List<eu.isygoit.dto.data.StudentLookupDto> lookupByClasses(String tenant, List<String> classCodes);
}
