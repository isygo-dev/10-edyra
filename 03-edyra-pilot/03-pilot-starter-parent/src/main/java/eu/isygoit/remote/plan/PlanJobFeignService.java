package eu.isygoit.remote.plan;

import eu.isygoit.api.PlanJobServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(configuration = FeignConfig.class, name = "plan-service",
        contextId = "plan-job", path = "/api/v1/private/plan/job")
public interface PlanJobFeignService extends PlanJobServiceApi {
}
