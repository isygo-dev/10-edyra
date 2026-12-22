package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;


@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-teacher",
        path = "/api/v1/private/teacher"
)
public interface TeacherFeignService extends TeacherServiceApi {
}