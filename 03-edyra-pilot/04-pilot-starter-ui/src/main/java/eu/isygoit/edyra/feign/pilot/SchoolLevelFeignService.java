package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(configuration = FeignConfig.class, name = "edyra-pilot-service", contextId = "edyra-pilot-schoollevel", path = "/api/v1/private/school-level")
public interface SchoolLevelFeignService extends SchoolLevelFacadeServiceApi {

}
