package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;


@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-subject",
        path = "/api/v1/private/subject"
)
public interface SubjectFeignService extends SubjectServiceApi {
}