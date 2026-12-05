package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.TeacherCoverLessonPlanServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;


@FeignClient(configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-cover-lesson-plan",
        path = "/api/v1/private/teacher-cover-plans")
public interface TeacherCoverLessonPlanFeignService extends TeacherCoverLessonPlanServiceApi {
}
