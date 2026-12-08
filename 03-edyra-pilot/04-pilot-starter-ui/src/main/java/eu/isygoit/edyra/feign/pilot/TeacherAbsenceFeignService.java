package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.TeacherAbsenceServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-teacher-absence",
        path = "/api/v1/private/teacher-absences")
public interface TeacherAbsenceFeignService extends TeacherAbsenceServiceApi {
}
