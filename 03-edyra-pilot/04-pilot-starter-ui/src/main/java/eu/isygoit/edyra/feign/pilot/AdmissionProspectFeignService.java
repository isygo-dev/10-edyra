package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.AdmissionProspectServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-admission-prospect",
        path = "/api/v1/private/admission-prospect"
)
public interface AdmissionProspectFeignService extends AdmissionProspectServiceApi {
}
