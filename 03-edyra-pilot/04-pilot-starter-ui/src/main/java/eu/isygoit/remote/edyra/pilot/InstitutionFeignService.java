package eu.isygoit.remote.edyra.pilot;

import eu.isygoit.api.InstitutionFacadeServiceApi;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(configuration = FeignConfig.class, name = "edyra-pilot-service", contextId = "edyra-pilot-institution", path = "/api/v1/private/institution")
public interface InstitutionFeignService extends InstitutionFacadeServiceApi {

}
