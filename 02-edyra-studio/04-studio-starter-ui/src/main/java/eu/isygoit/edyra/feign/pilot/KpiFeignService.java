package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.KpiServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-kpi",
        path = "/api/v1/private/kpi"
)
public interface KpiFeignService extends KpiServiceApi {
}