package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-student-facade",
        path = "/api/v1/private/student"
)
public interface StudentFacadeFeignService extends StudentFacadeServiceApi {
}
