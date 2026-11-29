package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.RiskAssessmentServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-riskassessment",
        path = "/api/v1/private/risk-assessment"
)
public interface RiskAssessmentFeignService extends RiskAssessmentServiceApi {
}