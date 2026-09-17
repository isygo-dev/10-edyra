package eu.isygoit.api;

/**
 * Aggregated API surface for the Staff module.
 * <p>
 * Mirrors {@link InstitutionFacadeServiceApi} for consistency across the pilot domain.
 */
public interface StaffFacadeServiceApi extends StaffServiceApi,
        StaffMultiFileServiceApi,
        StaffFileServiceApi,
        StaffImageServiceApi {
}