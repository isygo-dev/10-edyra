package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.TeacherPlanningProfileServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-teacher-planning-profile",
        path = "/api/v1/private/teacher-planning-profile")
public interface TeacherPlanningProfileFeignService extends TeacherPlanningProfileServiceApi {
}
