package eu.isygoit.api;

/**
 * Aggregated API surface for the Parent module.
 * <p>
 * Mirrors {@link InstitutionFacadeServiceApi} for consistency across the pilot domain.
 */
public interface ParentFacadeServiceApi extends ParentServiceApi,
        ParentMultiFileServiceApi,
        ParentFileServiceApi,
        ParentImageServiceApi {
}