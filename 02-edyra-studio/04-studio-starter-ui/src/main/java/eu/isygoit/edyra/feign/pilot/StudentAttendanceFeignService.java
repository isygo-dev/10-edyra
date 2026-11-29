package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.StudentAttendanceServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-student-attendance",
        path = "/api/v1/private/student-attendance"
)
public interface StudentAttendanceFeignService extends StudentAttendanceServiceApi {
}
