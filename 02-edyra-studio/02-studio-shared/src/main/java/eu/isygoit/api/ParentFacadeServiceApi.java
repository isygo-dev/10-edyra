package eu.isygoit.api;

/**
 * Aggregated API surface for the Parent module.
 * <p>
 * Mirrors {@link InstitutionFacadeServiceApi} for consistency across the studio domain.
 */
public interface ParentFacadeServiceApi extends ParentServiceApi,
        ParentMultiFileServiceApi,
        ParentFileServiceApi,
        ParentImageServiceApi {
}