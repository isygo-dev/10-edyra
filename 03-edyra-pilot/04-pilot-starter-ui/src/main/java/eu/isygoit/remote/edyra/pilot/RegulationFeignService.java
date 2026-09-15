package eu.isygoit.remote.edyra.pilot;

import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(configuration = FeignConfig.class, name = "edyra-pilot-service", contextId = "edyra-pilot-regulation", path = "/api/v1/private/regulation")
public interface RegulationFeignService extends RegulationServiceApi {

}
