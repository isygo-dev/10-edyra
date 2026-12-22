package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;


@FeignClient(configuration = FeignConfig.class, name = "edyra-pilot-service", contextId = "edyra-pilot-schoolyear", path = "/api/v1/private/school-year")
public interface SchoolYearFeignService extends SchoolYearFacadeServiceApi {

}
