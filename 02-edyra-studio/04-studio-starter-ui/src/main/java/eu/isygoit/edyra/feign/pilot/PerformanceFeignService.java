package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.PerformanceServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-performance",
        path = "/api/v1/private/performance"
)
public interface PerformanceFeignService extends PerformanceServiceApi {
}