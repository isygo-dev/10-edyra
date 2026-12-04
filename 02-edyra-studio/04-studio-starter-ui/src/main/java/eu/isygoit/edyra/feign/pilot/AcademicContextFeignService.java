package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.AcademicContextServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

/**
 * Feign client for the academic context (school years and periods) of the edyra-pilot service.
 */
@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-academic-context",
        path = "/api/v1/private/academic-context"
)
public interface AcademicContextFeignService extends AcademicContextServiceApi {
}
