package eu.isygoit.api;

/**
 * Aggregated API surface for the Department module.
 * <p>Mirrors {@link StudentFacadeServiceApi} for consistency across the studio domain.
 */
public interface DepartmentFacadeServiceApi extends DepartmentServiceApi,
        DepartmentMultiFileServiceApi,
        DepartmentFileServiceApi,
        DepartmentImageServiceApi {
}