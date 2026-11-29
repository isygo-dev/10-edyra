package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.TimeTableConfigurationServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-timetable-configuration",
        path = "/api/v1/private/timetable-configuration")
public interface TimeTableConfigurationFeignService extends TimeTableConfigurationServiceApi {
}
