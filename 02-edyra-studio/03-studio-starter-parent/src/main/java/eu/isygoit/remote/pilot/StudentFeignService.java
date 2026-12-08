package eu.isygoit.remote.pilot;

import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "studio-pilot-student",
        path = "/api/v1/private/student")
public interface StudentFeignService extends StudentFacadeServiceApi {
}
