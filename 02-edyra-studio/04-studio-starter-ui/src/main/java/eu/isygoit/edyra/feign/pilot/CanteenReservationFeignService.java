package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.CanteenReservationServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(configuration = FeignConfig.class, name = "edyra-studio-service",
        contextId = "edyra-studio-canteen-reservation", path = "/api/v1/private/canteen-reservation")
public interface CanteenReservationFeignService extends CanteenReservationServiceApi {
}
