package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.ComplianceServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-compliance",
        path = "/api/v1/private/compliance"
)
public interface ComplianceFeignService extends ComplianceServiceApi {
}