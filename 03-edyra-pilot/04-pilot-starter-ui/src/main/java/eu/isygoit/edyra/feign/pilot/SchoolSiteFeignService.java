package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.SchoolSiteServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(configuration = FeignConfig.class, name = "edyra-pilot-service",
        contextId = "edyra-pilot-school-site", path = "/api/v1/private/school-site")
public interface SchoolSiteFeignService extends SchoolSiteServiceApi {
}
