package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.StudentHealthEventServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-student-health-event",
        path = "/api/v1/private/student-health-event"
)
public interface StudentHealthEventFeignService extends StudentHealthEventServiceApi {
}
