package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-schoolclass",
        path = "/api/v1/private/school-class"
)
public interface SchoolClassFeignService extends SchoolClassServiceApi {
}