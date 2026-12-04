package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

/**
 * Feign client for the Service module of the edyra-pilot service (Pilot-owned data, consumed through edyra-pilot-shared).
 * Exposes the full facade surface: CRUD + Image + File + MultiFile.
 */
@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-service",
        path = "/api/v1/private/service"
)
public interface ServiceFeignService extends ServiceFacadeServiceApi {
}