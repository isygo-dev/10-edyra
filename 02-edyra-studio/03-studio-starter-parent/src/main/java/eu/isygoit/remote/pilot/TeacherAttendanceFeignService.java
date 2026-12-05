package eu.isygoit.remote.pilot;

import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "studio-pilot-teacher-attendance",
        path = "/api/v1/private/teacher-attendance")
public interface TeacherAttendanceFeignService extends TeacherAttendanceServiceApi {
}
