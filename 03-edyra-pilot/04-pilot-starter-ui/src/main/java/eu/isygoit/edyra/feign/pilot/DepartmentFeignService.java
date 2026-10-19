package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

/**
 * Feign client for the Department module of the edyra-pilot service.
 * <p>Mirrors {@link StudentFeignService} for consistency across the pilot domain.
 * Exposes the full facade surface: CRUD + Image + File + MultiFile.
 */
@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-department",
        path = "/api/v1/private/department"
)
public interface DepartmentFeignService extends DepartmentFacadeServiceApi {
}