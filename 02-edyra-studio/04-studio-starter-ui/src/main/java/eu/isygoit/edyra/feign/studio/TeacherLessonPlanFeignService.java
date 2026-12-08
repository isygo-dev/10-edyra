package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.TeacherLessonPlanServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-lesson-plan",
        path = "/api/v1/private/teacher-lesson-plans")
public interface TeacherLessonPlanFeignService extends TeacherLessonPlanServiceApi {
}
