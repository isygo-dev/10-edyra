package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.MessageFacadeServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-message",
        path = "/api/v1/private/message"
)
public interface MessageFeignService extends MessageFacadeServiceApi {
}