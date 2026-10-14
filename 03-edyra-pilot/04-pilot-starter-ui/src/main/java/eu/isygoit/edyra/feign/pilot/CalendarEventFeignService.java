package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-calendarevent",
        path = "/api/v1/private/calendar-event"
)
public interface CalendarEventFeignService extends CalendarEventFacadeServiceApi {
}