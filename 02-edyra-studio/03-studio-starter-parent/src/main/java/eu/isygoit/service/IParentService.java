package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Parent;
import eu.isygoit.model.Student;

import java.util.List;

/**
 * CRUD service for {@link Parent}.
 * <p>
 * Mirrors {@link IInstitutionService} for consistency across the studio domain.
 */
public interface IParentService extends ICrudTenantServiceOperations<Long, Parent> {

    /**
     * The students that have this parent as father or mother in any family unit. Empty when the parent does not
     * exist in the tenant.
     */
    List<Student> findChildren(String tenant, Long parentId);
}
