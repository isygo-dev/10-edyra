package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.InstitutionProfileServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-institutionprofile",
        path = "/api/v1/private/institution-profile"
)
public interface InstitutionProfileFeignService extends InstitutionProfileServiceApi {
}