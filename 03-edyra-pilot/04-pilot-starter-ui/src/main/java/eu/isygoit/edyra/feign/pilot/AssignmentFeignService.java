package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.AssignmentServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-assignment",
        path = "/api/v1/private/assignment"
)
public interface AssignmentFeignService extends AssignmentServiceApi {
}