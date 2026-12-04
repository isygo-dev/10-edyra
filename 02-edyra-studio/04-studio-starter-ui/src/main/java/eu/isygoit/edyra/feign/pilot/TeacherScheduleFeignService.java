package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

/**
 * Feign client for the signed-in teacher's agenda (lessons of the day, own events) of the edyra-pilot service.
 */
@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-teacher-schedule",
        path = "/api/v1/private/teacher-schedule"
)
public interface TeacherScheduleFeignService extends TeacherScheduleServiceApi {
}
