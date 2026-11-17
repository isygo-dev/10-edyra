package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.MessageFacadeServiceApi;
import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-message",
        path = "/api/v1/private/message"
)
public interface MessageFeignService extends MessageFacadeServiceApi {
}