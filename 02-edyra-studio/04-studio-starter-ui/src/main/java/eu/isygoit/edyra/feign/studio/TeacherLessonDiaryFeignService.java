package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.TeacherLessonDiaryServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-lesson-diary",
        path = "/api/v1/private/teacher-lesson-diary")
public interface TeacherLessonDiaryFeignService extends TeacherLessonDiaryServiceApi {
}
