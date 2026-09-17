package eu.isygoit.api;

/**
 * Aggregated API surface for the Student module.
 * <p>
 * Mirrors {@link InstitutionFacadeServiceApi} for consistency across the pilot domain.
 */
public interface StudentFacadeServiceApi extends StudentServiceApi,
        StudentMultiFileServiceApi,
        StudentFileServiceApi,
        StudentImageServiceApi {
}