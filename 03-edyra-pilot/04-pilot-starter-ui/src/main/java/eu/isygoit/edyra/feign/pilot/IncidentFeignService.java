package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-incident",
        path = "/api/v1/private/incident"
)
public interface IncidentFeignService extends IncidentServiceApi {
}