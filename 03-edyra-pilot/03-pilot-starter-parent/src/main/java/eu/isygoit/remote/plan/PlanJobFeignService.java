package eu.isygoit.remote.plan;

import eu.isygoit.api.PlanJobServiceApi;
import eu.isygoit.config.FeignConfig;
import eu.isygoit.dto.data.PlanJobDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(configuration = FeignConfig.class, name = "plan-service",
        contextId = "plan-job", path = "/api/v1/private/plan/job")
public interface PlanJobFeignService extends PlanJobServiceApi {

    @GetMapping("/{id}")
    ResponseEntity<PlanJobDto> getWithIncludes(
            @PathVariable("id") Long id,
            @RequestParam("include") String include);
}
