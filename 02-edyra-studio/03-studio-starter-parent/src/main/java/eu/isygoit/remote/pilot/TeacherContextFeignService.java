package eu.isygoit.remote.pilot;

import eu.isygoit.api.TeacherContextServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "studio-pilot-teacher-context",
        path = "/api/v1/private/teacher-context")
public interface TeacherContextFeignService extends TeacherContextServiceApi {
}
