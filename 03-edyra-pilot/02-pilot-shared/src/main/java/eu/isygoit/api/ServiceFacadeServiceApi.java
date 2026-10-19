package eu.isygoit.api;

/**
 * Aggregated API surface for the Service module.
 * <p>Mirrors {@link StudentFacadeServiceApi} for consistency across the pilot domain.
 */
public interface ServiceFacadeServiceApi extends ServiceServiceApi,
        ServiceMultiFileServiceApi,
        ServiceFileServiceApi,
        ServiceImageServiceApi {
}