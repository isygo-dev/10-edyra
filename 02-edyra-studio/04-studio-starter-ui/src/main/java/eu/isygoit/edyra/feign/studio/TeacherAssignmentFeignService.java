package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.TeacherAssignmentServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-assignment",
        path = "/api/v1/private/teacher-assignments")
public interface TeacherAssignmentFeignService extends TeacherAssignmentServiceApi {
}
