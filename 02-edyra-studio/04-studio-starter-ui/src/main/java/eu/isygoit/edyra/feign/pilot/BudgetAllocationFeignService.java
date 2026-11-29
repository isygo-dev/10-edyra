package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-budgetallocation",
        path = "/api/v1/private/budget-allocation"
)
public interface BudgetAllocationFeignService extends BudgetAllocationFacadeServiceApi {
}