package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;


@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-teacher-attendance",
        path = "/api/v1/private/teacher-attendance"
)
public interface TeacherAttendanceFeignService extends TeacherAttendanceServiceApi {
}
