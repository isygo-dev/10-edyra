package eu.isygoit.remote.pilot;

import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "studio-pilot-teacher-schedule",
        path = "/api/v1/private/teacher-schedule")
public interface TeacherScheduleFeignService extends TeacherScheduleServiceApi {
}
