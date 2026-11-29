package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.StudentParentLinkServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-studentparentlink",
        path = "/api/v1/private/student-parent-link"
)
public interface StudentParentLinkFeignService extends StudentParentLinkServiceApi {
}