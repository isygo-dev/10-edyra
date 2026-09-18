package eu.isygoit.service;

import eu.isygoit.com.rest.service.ICrudServiceOperations;
import eu.isygoit.model.InstitutionProfile;

/**
 * CRUD service for {@link InstitutionProfile}.
 * <p>
 * Owns the identity / address / branding block of the institution, kept
 * separate from {@link IInstitutionService} so that profile updates do not
 * touch the tenant-level institution aggregate.
 */
public interface IInstitutionProfileService extends ICrudServiceOperations<Long, InstitutionProfile> {
}