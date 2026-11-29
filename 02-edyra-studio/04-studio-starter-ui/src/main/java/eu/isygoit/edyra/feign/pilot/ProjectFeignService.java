package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.ProjectServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-project",
        path = "/api/v1/private/project"
)
public interface ProjectFeignService extends ProjectServiceApi {
}