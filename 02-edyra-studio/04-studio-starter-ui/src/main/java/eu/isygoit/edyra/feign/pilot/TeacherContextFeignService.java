package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.TeacherContextServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

/**
 * Feign client for the teacher context of the edyra-pilot service (Pilot-owned data, consumed through
 * edyra-pilot-shared).
 */
@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-teacher-context",
        path = "/api/v1/private/teacher-context"
)
public interface TeacherContextFeignService extends TeacherContextServiceApi {
}
