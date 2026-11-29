package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

/**
 * Feign client for the Student module of the edyra-studio service.
 * <p>
 * Mirrors {@link InstitutionFeignService} for consistency across the studio domain.
 * Exposes the full facade surface: CRUD + Image + File + MultiFile.
 */
@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-student",
        path = "/api/v1/private/student"
)
public interface StudentFeignService extends StudentFacadeServiceApi {
}